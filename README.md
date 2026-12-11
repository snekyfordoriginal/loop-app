# Loop – školní Meme-Feed 📸

Mini-Instagram pro memy. Za 4 lekce si postavíš **vlastní server** (Ktor), **Android aplikaci**
(Kotlin + Jetpack Compose), která s ním mluví, a nakonec server nasadíš na internet.

| Lekce | Téma | Kde |
|---|---|---|
| 1 | Ktor backend lokálně | `server/` |
| 2 | Android UI & feed napojený na lokální server | `ui/theme`, `ui/feed`, `ApiClient.getPosts()` |
| 3 | Interaktivita – nový příspěvek, lajky, načítání a chyby | `ui/newpost`, `ApiClient.createPost/likePost` |
| 4 | Nasazení do cloudu (Render/Railway) | `Dockerfile`, `BASE_URL` |

Základní implementace lekcí 1–3 i všech šesti bonusových výzev je doplněná. Lekci 4 je potřeba dokončit ve vlastním GitHub/Render účtu; po změně adresy v `ApiClient.kt` aplikaci přesměruj na cloud.

> 💡 V Android Studiu otevři **View → Tool Windows → TODO** a uvidíš všechny úkoly na jednom místě.

---

## Struktura projektu

```
loop/
├── shared/        ← společné datové třídy (PostDto, CreatePostRequest…) pro aplikaci i server
├── androidApp/    ← Android aplikace
│   └── src/main/java/com/codeclub/loop/
│       ├── MainActivity.kt        ← Scaffold, horní lišta, spodní navigace (hotové)
│       ├── AppContainer.kt        ← „ruční DI“ – tady vznikají sdílené objekty
│       ├── data/
│       │   ├── ApiClient.kt       ← komunikace se serverem          (LEKCE 2–4)
│       │   └── MockData.kt        ← testovací memy pro @Preview
│       ├── ui/feed/
│       │   ├── PostCard.kt        ← jeden příspěvek                 (LEKCE 2)
│       │   ├── FeedScreen.kt      ← seznam příspěvků                (LEKCE 2)
│       │   └── FeedViewModel.kt   ← stav feedu                      (LEKCE 2–3)
│       ├── ui/newpost/            ← formulář nového memu            (LEKCE 3)
│       ├── ui/theme/              ← barvy a písma (Color.kt → vlastní paleta) (LEKCE 2)
│       └── extras/                ← jen pro bonusy, základ je nepotřebuje
├── server/        ← Ktor backend
│   ├── src/main/kotlin/com/codeclub/loop/server/
│   │   ├── Application.kt         ← start serveru + pluginy (hotové)
│   │   ├── Routing.kt             ← HTTP endpointy                  (LEKCE 1)
│   │   ├── repository/            ← ukládání příspěvků              (LEKCE 1)
│   │   └── extras/                ← jen pro bonusy
│   └── requests.http              ← testovací požadavky na server   (LEKCE 1)
├── Dockerfile     ← sestavení serveru pro nasazení                  (LEKCE 4)
└── BONUS_CHALLENGES.md            ← volitelné výzvy navíc
```

---

## Jak spustit Android aplikaci

1. Otevři složku projektu v **Android Studiu** (File → Open). Počkej na **Gradle Sync** (poprvé to chvíli trvá).
2. Vytvoř si emulátor: **Device Manager → +** → třeba *Pixel 8, API 35*.
3. Nahoře vyber konfiguraci **androidApp** a klikni na zelený ▶️ **Run**.

Aplikace načítá příspěvky z lokálního serveru. Server musí běžet a emulátor používá `10.0.2.2` místo počítačového `localhost`.

## Jak spustit server

**Varianta A – Android Studio / IntelliJ:** otevři `server/src/main/kotlin/.../Application.kt`
a klikni na zelenou šipku ▶️ vedle `fun main()`.

**Varianta B – terminál:**

```bash
./gradlew :server:run
```

Ověření: otevři v prohlížeči <http://localhost:8080/health> → musí se ukázat `OK`.
Další požadavky vyzkoušíš v souboru [`server/requests.http`](server/requests.http) (zelené šipky vedle požadavků).

> 📱 Emulátor nevidí `localhost` tvého počítače – místo toho používá adresu **`10.0.2.2`**.
> Ta je už nastavená v `ApiClient.kt` (`BASE_URL`).

---

## Checklist lekcí

### ✅ Lekce 1 – Ktor backend lokálně
- [x] `repository/PostRepository.kt` – `getAll()`, `add()`, `like()` v `InMemoryPostRepository` + 2–3 úvodní příspěvky
- [x] `Routing.kt` – `GET /posts`, `POST /posts`, `POST /posts/{id}/like`
- [ ] Spusť server (`./gradlew :server:run`) a ověř <http://localhost:8080/health> → `OK`
- [ ] Otestuj vše přes `requests.http` (včetně chybových 400 a 404)

### ✅ Lekce 2 – Android UI & feed
- [ ] *(volitelné)* Barvy podle sebe – návod je nahoře v `ui/theme/Color.kt`, téma v `Theme.kt`
- [x] `PostCard.kt` – avatar v kruhu, přezdívka, obrázek přes `AsyncImage` (Coil), srdíčko s počtem lajků, popisek
- [ ] Průběžně kontroluj **Preview** v `PostCard.kt` (používá `MockData`, server k tomu nepotřebuješ)
- [x] `FeedScreen.kt` – nahraď dočasný `Column` za `LazyColumn`
- [x] `ApiClient.kt` – `getPosts()` volá tvůj lokální server (`BASE_URL = "http://10.0.2.2:8080"`)
- [x] `FeedViewModel.kt` – `try/catch` při načítání → feed ukáže chybu a tlačítko „Zkusit znovu“ místo pádu
- [ ] Server z Lekce 1 musí běžet – ve feedu uvidíš jeho příspěvky 🎉

### ✅ Lekce 3 – Interaktivita
- [x] `NewPostScreen.kt` – pole pro URL obrázku, přezdívku, popisek, náhled obrázku, tlačítko „Publikovat“
- [x] `NewPostViewModel.kt` – validace, stav načítání (`isPublishing`) a chybová hláška (`errorMessage`)
- [x] `ApiClient.kt` – `createPost()` a `likePost()`
- [x] `FeedViewModel.kt` – lajkování („optimistic update“, při chybě vrať lajk zpět)
- [ ] Vyzkoušej chyby: vypni server a zkus publikovat / lajknout

### ⭐ Bonusy – implementováno
- [x] Nahrávání fotky z galerie nebo fotoaparátu přes `POST /upload` (limit 5 MB).
- [x] Dvojklik na obrázek přidá lajk a zobrazí animované srdce.
- [x] Přezdívka se ukládá do DataStore a předvyplní se ve formuláři.
- [x] Záložky Hledat a Top memy; server podporuje `?q=` a `?sort=likes`.
- [x] Pull-to-refresh ve feedu.
- [x] `JsonFilePostRepository` ukládá příspěvky do `server/posts.json` a načítá je po restartu.

### ✅ Lekce 4 – Nasazení do cloudu
- [ ] Nahraj projekt na GitHub (tlačítko **Use this template** → vlastní repozitář)
- [ ] Na [render.com](https://render.com): **New → Web Service** → vyber repozitář → Runtime **Docker** → *Create*
      (Railway funguje stejně: *New Project → Deploy from GitHub*). `Dockerfile` je hotový.
- [ ] Počkej na build, otevři `https://<tvoje-appka>.onrender.com/health` → `OK`
- [ ] V `requests.http` přepni `@host` na cloudovou adresu a otestuj ji
- [ ] V `ApiClient.kt` nastav `BASE_URL` na veřejnou `https://` adresu a pošli apku kamarádům 🚀

> ⏳ Render free tier po 15 minutách nečinnosti server uspí – první požadavek pak trvá ~30–50 s
> (aplikace proto čeká na odpověď až 60 s, viz `HttpTimeout` v `ApiClient.kt`).
> Data v paměti (a nahrané fotky) se při uspání/restartu smažou. Řešení najdeš v `BONUS_CHALLENGES.md`.

---

## Pro učitele: první příprava šablony (jednorázově)

Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`) je už vygenerovaný
(Gradle 8.14.3) – stačí ho commitnout spolu se zbytkem projektu.

Pak na GitHubu v *Settings* zaškrtni **Template repository**.

Docker build wrapper nepotřebuje (používá oficiální image `gradle:8.14.3-jdk21`).
