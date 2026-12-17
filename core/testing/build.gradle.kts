plugins {
    alias(libs.plugins.boerse.jvm.library)
}

dependencies {
    api(projects.core.domain)
    api(libs.junit)
    api(libs.truth)
    api(libs.turbine)
    api(libs.kotlinx.coroutines.test)
}
