plugins {
    alias(libs.plugins.boerse.android.library)
    alias(libs.plugins.boerse.hilt)
}

android {
    namespace = "io.github.soheilrezvani.boerse.core.data"
}

dependencies {
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.database)

    testImplementation(libs.turbine)
    testImplementation(projects.core.testing)
}
