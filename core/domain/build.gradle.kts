plugins {
    alias(libs.plugins.boerse.jvm.library)
}
kotlin {
    explicitApi()
}
dependencies {
    api(projects.core.model)
    api(libs.kotlinx.coroutines.core)

    testImplementation(projects.core.testing)
}
