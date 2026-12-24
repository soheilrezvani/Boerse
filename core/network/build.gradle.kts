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
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(projects.core.domain)
    implementation(libs.timber)

    testImplementation(projects.core.testing)
    testImplementation(libs.turbine)
    testImplementation(libs.okhttp.mockwebserver)
}
