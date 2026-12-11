package com.codeclub.loop.ui.newpost

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.codeclub.loop.AppContainer
import com.codeclub.loop.extras.rememberCameraLauncher
import com.codeclub.loop.extras.rememberGalleryPicker
import kotlinx.coroutines.launch

@Composable
fun NewPostScreen(
    onPostPublished: () -> Unit,
    viewModel: NewPostViewModel = viewModel {
        NewPostViewModel(AppContainer.apiClient, AppContainer.userPreferences)
    },
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedNickname by viewModel.nickname.collectAsStateWithLifecycle(initialValue = "")
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var imageUrl by rememberSaveable { mutableStateOf("") }
    var author by rememberSaveable { mutableStateOf("") }
    var caption by rememberSaveable { mutableStateOf("") }
    var isUploading by rememberSaveable { mutableStateOf(false) }
    var uploadError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(savedNickname) {
        if (author.isBlank() && savedNickname.isNotBlank()) author = savedNickname
    }

    val uploadBytes: (ByteArray) -> Unit = { bytes ->
        scope.launch {
            isUploading = true
            uploadError = null
            try {
                imageUrl = AppContainer.apiClient.uploadImage(bytes)
            } catch (e: Exception) {
                uploadError = "Nahrání obrázku selhalo. Zkontroluj server a připojení."
                Toast.makeText(context, uploadError, Toast.LENGTH_LONG).show()
            } finally {
                isUploading = false
            }
        }
    }
    val pickFromGallery = rememberGalleryPicker(onImagePicked = uploadBytes)
    val takePhoto = rememberCameraLauncher(onPhotoTaken = uploadBytes)

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Nový meme", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = imageUrl, onValueChange = { imageUrl = it },
            label = { Text("URL obrázku") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = takePhoto, enabled = !isUploading, modifier = Modifier.weight(1f)) {
                Text("📷 Vyfotit")
            }
            OutlinedButton(onClick = pickFromGallery, enabled = !isUploading, modifier = Modifier.weight(1f)) {
                Text("🖼️ Galerie")
            }
        }
        if (isUploading) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CircularProgressIndicator(Modifier.size(20.dp))
                Text("Nahrávám obrázek…")
            }
        }
        uploadError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        OutlinedTextField(
            value = author, onValueChange = { author = it },
            label = { Text("Přezdívka") }, singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = caption, onValueChange = { caption = it },
            label = { Text("Popisek") }, minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl, contentDescription = "Náhled obrázku",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(MaterialTheme.shapes.medium),
            )
        }
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { viewModel.publish(author, imageUrl, caption, onSuccess = onPostPublished) },
            enabled = !uiState.isPublishing && !isUploading,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isPublishing || isUploading) CircularProgressIndicator(Modifier.size(20.dp))
            else Text("Publikovat")
        }
    }
}
