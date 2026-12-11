# Stav projektu Loop

## Doplněno v této verzi
- Lekce 1: repository, úvodní příspěvky, Ktor routy, validace a HTTP chybové odpovědi.
- Lekce 2: feed s LazyColumn, Coil obrázky, chybový stav a opakování načítání.
- Lekce 3: vytvoření příspěvku, validace, loading/error stav a optimistic like s rollbackem.
- Bonus 1: výběr fotky z galerie nebo fotoaparátu a nahrání na server.
- Bonus 2: double-tap lajk a animované srdce.
- Bonus 3: zapamatování přezdívky pomocí DataStore.
- Bonus 4: vyhledávání a Top 10 memů, včetně serverového filtrování/řazení.
- Bonus 5: pull-to-refresh.
- Bonus 6: souborové úložiště `server/posts.json`.
- Dockerfile a cloudová konfigurace zůstávají připravené.

## Co musíš ještě udělat ručně
1. Otevři projekt v Android Studiu a proveď Gradle Sync / sestavení.
2. Spusť `./gradlew :server:run` a otestuj `server/requests.http`.
3. Nahraj projekt do svého GitHub repozitáře a vytvoř službu na Render/Railway.
4. Až budeš mít veřejnou adresu serveru, změň `BASE_URL` v `androidApp/.../ApiClient.kt` na HTTPS adresu.
5. Otestuj aplikaci s běžícím i vypnutým serverem.

## Omezení ověření
V tomto prostředí se Gradle distribuce nepodařila stáhnout kvůli nedostupnému internetu (`UnknownHostException: services.gradle.org`). Proto zde nebyla potvrzena kompilace ani běh serveru. Nasazení na GitHub/Render také vyžaduje přihlášení do tvých účtů a nebylo provedeno.
