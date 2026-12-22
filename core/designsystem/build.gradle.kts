plugins {
    alias(libs.plugins.boerse.android.library)
    alias(libs.plugins.boerse.android.compose)
    alias(libs.plugins.boerse.android.roborazzi)
}

android {
    namespace = "io.github.soheilrezvani.boerse.core.designsystem"
}
dependencies {
    api(projects.core.model)
}
