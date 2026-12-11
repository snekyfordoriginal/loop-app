# 🏆 Bonusové výzvy

Volitelné úkoly na doma nebo pro ty, kdo jsou se základem hotoví dřív.
Výzvy jsou na sobě nezávislé – vyber si, co tě baví. Kód, který by byl zbytečně složitý,
je předpřipravený ve složkách `extras/` – stačí ho napojit.

| # | Výzva | Obtížnost | Kde |
|---|-------|-----------|-----|
| 1 | Foťák a galerie | ⭐⭐⭐ | Android + server |
| 2 | Double-tap animace lajku | ⭐⭐ | Android |
| 3 | Zapamatování přezdívky | ⭐⭐ | Android |
| 4 | Záložky Vyhledávání a Top memy | ⭐⭐⭐ | Android + server |
| 5 | Pull-to-Refresh | ⭐ | Android |
| 6 | Memy přežijí restart serveru | ⭐⭐ | server |

---

## 1. 📷 Foťák a galerie ⭐⭐⭐

Místo vkládání URL si uživatel vyfotí meme nebo ho vybere z galerie.

**Už je hotové:**
- `androidApp/.../extras/MediaHelper.kt` – `rememberGalleryPicker { bytes -> }` a `rememberCameraLauncher { bytes -> }`
  (oprávnění, dočasný soubor, zmenšení na 1080 px, JPEG 80 %)
- `AndroidManifest.xml` + `res/xml/file_paths.xml` – FileProvider a oprávnění CAMERA
- `ApiClient.uploadImage(bytes)` – nahraje fotku a vrátí její URL
- `server/.../extras/UploadRoutes.kt` – `POST /upload` a servírování `/uploads/…` (už zapojené v `Routing.kt`)

**Tvůj úkol:**
1. V `NewPostScreen.kt` odkomentuj blok `// TODO(BONUS)` s tlačítky „Vyfotit“ a „Vybrat z galerie“ a doplň importy.
2. Po nahrání se URL sama vyplní do pole `imageUrl` – náhled se zobrazí automaticky.
3. Během nahrávání ukaž `CircularProgressIndicator` (proměnná `isUploading`) a zablokuj tlačítko „Publikovat“.
4. Ošetři chybu nahrávání (Toast nebo červený text).

> Tip: V emulátoru má foťák virtuální scénu – v ní se dá chodit (Alt/Option + WASD).

---

## 2. ❤️ Double-tap animace lajku ⭐⭐

Dvojklik na obrázek = lajk + velké srdíčko, které vyskočí a zmizí.

**Už je hotové:** nic – tohle je čistý Compose.

**Tvůj úkol (v `PostCard.kt`):**
1. Obrázek obal do `Box` a přidej mu
   `Modifier.pointerInput(Unit) { detectTapGestures(onDoubleTap = { onLikeClick(); showHeart = true }) }`.
2. Stav: `var showHeart by remember { mutableStateOf(false) }`.
3. Doprostřed `Box`u dej `AnimatedVisibility(visible = showHeart, enter = scaleIn() + fadeIn(), exit = fadeOut())`
   s velkou ikonou `Icons.Filled.Favorite` (např. 96 dp, bílá).
4. `LaunchedEffect(showHeart) { if (showHeart) { delay(800); showHeart = false } }`.
5. *(Hardcore)* Ať srdíčko při kliknutí na ikonu „pulzne“ – `animateFloatAsState` + `Modifier.scale(…)`.

---

## 3. 💾 Zapamatování přezdívky ⭐⭐

Ať uživatel nemusí psát přezdívku pokaždé znovu.

**Už je hotové:**
- `androidApp/.../extras/UserPreferences.kt` – DataStore, klíč `nickname`, kostra `nicknameFlow` a `saveNickname()`
- `AppContainer.userPreferences` – instance připravená k použití
- závislost `datastore-preferences` v Gradlu

**Tvůj úkol:**
1. V `UserPreferences.kt` doplň oba `TODO(BONUS)` (čtení přes `dataStore.data.map { … }`, zápis přes `dataStore.edit { … }`).
2. V `NewPostViewModel` přidej do konstruktoru `UserPreferences` (v `NewPostScreen` ho předej z `AppContainer`).
3. Při úspěšném publikování zavolej `userPreferences.saveNickname(author)`.
4. Při otevření formuláře předvyplň pole: např. `val savedNickname by viewModel.nickname.collectAsStateWithLifecycle()`
   a `LaunchedEffect(savedNickname) { if (author.isBlank()) author = savedNickname }`.

---

## 4. 🔍 Záložky Vyhledávání a Top memy ⭐⭐⭐

Dvě nové záložky ve spodní liště.

**Už je hotové:**
- `Routes.kt` – zakomentované `SearchRoute` a `TopPostsRoute`
- `MainActivity.kt` – zakomentovaná místa pro položky lišty a `composable<…>`
- `Routing.kt` – poznámka u `GET /posts` pro query parametry `?q=` a `?sort=likes`

**Tvůj úkol:**
1. **Server:** V `GET /posts` načti `call.request.queryParameters["q"]` a `["sort"]`,
   vyfiltruj (`caption.contains(q, ignoreCase = true)` nebo `author`) a seřaď (`sortedByDescending { it.likes }`).
   Otestuj v `requests.http` (požadavek 2b).
2. **ApiClient:** přidej `suspend fun getPosts(query: String? = null, sort: String? = null)`
   – parametry přidáš přes `httpClient.get(url) { parameter("q", query) }`.
3. **Android:** odkomentuj routy, vytvoř `SearchScreen` (TextField + výsledky; `PostCard` použij znovu!)
   a `TopPostsScreen` (top 10 podle lajků, třeba s pořadím 🥇🥈🥉).
4. Každá obrazovka má vlastní ViewModel podle vzoru `FeedViewModel`.

> Tip pro vyhledávání „při psaní“: ve ViewModelu drž `MutableStateFlow<String>` s dotazem
> a použij `.debounce(300)` – server tak nedostane požadavek po každém písmenku.

---

## 5. 🔄 Pull-to-Refresh ⭐

Stažení feedu dolů načte nové memy.

**Už je hotové:** `FeedViewModel.loadPosts()` a komentář `// TODO(BONUS)` v `FeedScreen.kt`.

**Tvůj úkol:**
1. V `FeedScreen.kt` obal obsah do `PullToRefreshBox(isRefreshing = …, onRefresh = viewModel::loadPosts)`.
2. Přidej `@OptIn(ExperimentalMaterial3Api::class)` nad funkci.
3. *(Vylepšení)* Při obnovování nechceš, aby feed zmizel a ukázal se velký spinner.
   Přidej do `FeedUiState.Success` pole `isRefreshing: Boolean = false` a v `loadPosts()` při
   obnovování jen nastav `isRefreshing = true` místo přepnutí na `Loading`.

---

## 6. 🗄️ Memy přežijí restart serveru ⭐⭐

Teď se při každém restartu serveru všechny příspěvky smažou. Uložíme je do souboru `posts.json`.

**Už je hotové:**
- `server/.../extras/JsonFilePostRepository.kt` – kostra třídy, instance `Json`, zámek `lock`, metoda `save()`

**Tvůj úkol:**
1. Doplň všechna `TODO(BONUS)` v `JsonFilePostRepository.kt` (načtení v `init`, `save()`, `getAll()`, `add()`, `like()`).
2. V `Application.kt` vyměň `InMemoryPostRepository()` za `JsonFilePostRepository()`.
3. Restartuj server a ověř, že memy zůstaly. Podívej se do `server/posts.json` – je to čitelný JSON!

> ⚠️ Na Render free tier se disk při restartu maže. Lokálně to funguje perfektně;
> v cloudu by bylo potřeba připojit „Persistent Disk“ nebo použít databázi (to už je jiná liga 😉).
