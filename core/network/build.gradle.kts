plugins {
    alias(libs.plugins.boerse.android.library)
    alias(libs.plugins.boerse.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.soheilrezvani.boerse.core.network"
    lint {
        disable += "UnsafeOptInUsageError"
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(projects.core.domain)

    testImplementation(libs.okhttp.mockwebserver)
}
