// Kořenový build skript – pouze deklaruje pluginy (apply false),
// aby se načetly jednou a všechny moduly sdílely stejné verze.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.compose.compiler) apply false
}
