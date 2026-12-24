plugins {
    alias(libs.plugins.boerse.android.application)
    alias(libs.plugins.boerse.android.compose)
    alias(libs.plugins.boerse.hilt)
}

android {
    namespace = "io.github.soheilrezvani.boerse"

    defaultConfig {
        applicationId = "io.github.soheilrezvani.boerse"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.timber)
    implementation(projects.core.designsystem)
    implementation(projects.core.data)
    implementation(projects.core.domain)
    implementation(projects.core.network)
    implementation(projects.core.database)
    implementation(projects.core.security)
    implementation(projects.feature.watchlist)
    implementation(projects.feature.assetdetail)
    implementation(projects.feature.order)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.bundles.lifecycle)
    implementation(libs.bundles.navigation3)
    testImplementation(libs.kotlin.test)
    testImplementation(projects.core.testing)
}
