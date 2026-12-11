# LEKCE 4 – nasazení do cloudu. Tento soubor je hotový, nic v něm neupravuješ.
# Docker image JEN pro Ktor server (Android modul se vůbec nesestavuje → není potřeba Android SDK).
# Render.com: New → Web Service → vyber repozitář → Runtime „Docker“ → hotovo (Dockerfile je v kořeni).
# Lokálně:  docker build -t loop-server .   &&   docker run -p 8080:8080 loop-server

# ---------- 1) Build ----------
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app

# settings.gradle.kts podle této proměnné vynechá :androidApp
ENV LOOP_SKIP_ANDROID=true

COPY settings.gradle.kts build.gradle.kts gradle.properties ./
COPY gradle/libs.versions.toml gradle/libs.versions.toml
COPY shared shared
COPY server server

RUN gradle :server:installDist --no-daemon --console=plain

# ---------- 2) Runtime ----------
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/server/build/install/server /app

# Render/Railway nastaví PORT samy; 8080 je výchozí hodnota v Application.kt
ENV PORT=8080
EXPOSE 8080

CMD ["/app/bin/server"]
