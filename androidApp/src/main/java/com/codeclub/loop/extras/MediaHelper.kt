package com.codeclub.loop.extras

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

/*
 * BONUS: Focení a výběr fotek z galerie.
 *
 * Tento soubor je HOTOVÝ – nemusíš mu rozumět do detailu, stačí ho použít:
 *
 *   val pickFromGallery = rememberGalleryPicker { jpegBytes -> … }
 *   val takePhoto = rememberCameraLauncher { jpegBytes -> … }
 *
 *   Button(onClick = pickFromGallery) { Text("Galerie") }
 *   Button(onClick = takePhoto) { Text("Foťák") }
 *
 * Obě funkce vrací už zmenšený JPEG (max 1080 px, kvalita 80 %) jako ByteArray,
 * který rovnou pošleš přes AppContainer.apiClient.uploadImage(bytes).
 */

private const val MAX_IMAGE_SIDE_PX = 1080
private const val JPEG_QUALITY = 80

/**
 * Vrátí funkci, která otevře systémový výběr fotek (Photo Picker).
 * Nepotřebuje žádná oprávnění.
 *
 * @param onImagePicked zavolá se na hlavním vlákně se zmenšeným JPEGem.
 */
@Composable
fun rememberGalleryPicker(onImagePicked: (ByteArray) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnImagePicked by rememberUpdatedState(onImagePicked)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult // uživatel nic nevybral
        scope.launch {
            val bytes = withContext(Dispatchers.IO) { compressImage(context, uri) }
            if (bytes != null) {
                currentOnImagePicked(bytes)
            } else {
                Toast.makeText(context, "Obrázek se nepodařilo načíst", Toast.LENGTH_SHORT).show()
            }
        }
    }

    return remember(launcher) {
        {
            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
    }
}

/**
 * Vrátí funkci, která (po případném dotazu na oprávnění CAMERA) spustí fotoaparát.
 * Fotka se uloží do dočasného souboru v cache (viz res/xml/file_paths.xml),
 * zmenší se a předá jako JPEG.
 *
 * @param onPhotoTaken zavolá se na hlavním vlákně se zmenšeným JPEGem.
 */
@Composable
fun rememberCameraLauncher(onPhotoTaken: (ByteArray) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentOnPhotoTaken by rememberUpdatedState(onPhotoTaken)

    // rememberSaveable: Uri přežije, i když Android během focení ukončí naši aktivitu.
    var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture(),
    ) { success ->
        val uri = pendingPhotoUri
        pendingPhotoUri = null
        if (!success || uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                compressImage(context, uri).also { deleteCachedPhoto(context, uri) }
            }
            if (bytes != null) {
                currentOnPhotoTaken(bytes)
            } else {
                Toast.makeText(context, "Fotku se nepodařilo zpracovat", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun launchCamera() {
        val uri = createTempPhotoUri(context)
        pendingPhotoUri = uri
        takePictureLauncher.launch(uri)
    }

    // Protože manifest deklaruje CAMERA, musí být oprávnění udělené, jinak systém focení zakáže.
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCamera()
        } else {
            Toast.makeText(context, "Bez oprávnění k fotoaparátu to nepůjde 📷", Toast.LENGTH_SHORT).show()
        }
    }

    return {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) launchCamera() else permissionLauncher.launch(Manifest.permission.CAMERA)
    }
}

// ---------------------------------------------------------------------------------------------
// Interní pomocné funkce
// ---------------------------------------------------------------------------------------------

private fun createTempPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "camera").apply { mkdirs() }
    val file = File.createTempFile("photo_", ".jpg", dir)
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

private fun deleteCachedPhoto(context: Context, uri: Uri) {
    runCatching { context.contentResolver.delete(uri, null, null) }
}

/**
 * Načte obrázek z [uri], zmenší ho tak, aby delší strana měla max [MAX_IMAGE_SIDE_PX],
 * otočí ho podle EXIF (fotky z foťáku bývají „na boku“) a zkomprimuje do JPEG.
 *
 * Volat mimo hlavní vlákno (Dispatchers.IO). Při chybě vrací null.
 */
internal fun compressImage(context: Context, uri: Uri): ByteArray? = try {
    decodeScaleAndCompress(context, uri)
} catch (e: Exception) {
    null
} catch (e: OutOfMemoryError) {
    null
}

private fun decodeScaleAndCompress(context: Context, uri: Uri): ByteArray? {
    val resolver = context.contentResolver

    // 1) Zjistíme jen rozměry, bez načtení pixelů do paměti.
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    // 2) Hrubé zmenšení už při dekódování (mocniny 2) – chrání před OutOfMemoryError.
    var sampleSize = 1
    while (max(bounds.outWidth, bounds.outHeight) / (sampleSize * 2) >= MAX_IMAGE_SIDE_PX) {
        sampleSize *= 2
    }
    val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val decoded = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOptions)
    } ?: return null

    // 3) Přesné zmenšení na max 1080 px.
    val scale = MAX_IMAGE_SIDE_PX.toFloat() / max(decoded.width, decoded.height)
    val scaled = if (scale < 1f) {
        Bitmap.createScaledBitmap(
            decoded,
            (decoded.width * scale).roundToInt(),
            (decoded.height * scale).roundToInt(),
            true,
        ).also { if (it !== decoded) decoded.recycle() }
    } else {
        decoded
    }

    // 4) Otočení podle EXIF.
    val rotation = readExifRotation(context, uri)
    val rotated = if (rotation != 0) {
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        Bitmap.createBitmap(scaled, 0, 0, scaled.width, scaled.height, matrix, true)
            .also { if (it !== scaled) scaled.recycle() }
    } else {
        scaled
    }

    // 5) Komprese do JPEG.
    return ByteArrayOutputStream().use { out ->
        rotated.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
        rotated.recycle()
        out.toByteArray()
    }
}

private fun readExifRotation(context: Context, uri: Uri): Int = runCatching {
    context.contentResolver.openInputStream(uri)?.use { input ->
        when (
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90
            ExifInterface.ORIENTATION_ROTATE_180 -> 180
            ExifInterface.ORIENTATION_ROTATE_270 -> 270
            else -> 0
        }
    } ?: 0
}.getOrDefault(0)
