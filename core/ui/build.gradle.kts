plugins {
    alias(libs.plugins.boerse.android.library)
    alias(libs.plugins.boerse.android.compose)
}

android {
    namespace = "io.github.soheilrezvani.boerse.core.ui"
}

dependencies {
    api(projects.core.domain)
    implementation(projects.core.designsystem)
}
