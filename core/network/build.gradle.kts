plugins {
    alias(libs.plugins.boerse.android.library)
    alias(libs.plugins.boerse.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "io.github.soheilrezvani.boerse.core.network"
    lint {
        // False positive on @Serializable. The Kotlin compiler still enforces Kotlin opt-in markers.
        disable += "UnsafeOptInUsageError"
    }
}

dependencies {
    api(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)

    testImplementation(libs.okhttp.mockwebserver)
}
