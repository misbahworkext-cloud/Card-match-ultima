// Top-level build file. It only declares which plugin versions the whole
// project uses; each module (the `app` module) applies them itself.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}
