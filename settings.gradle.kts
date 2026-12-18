pluginManagement {
    includeBuild("build-logic")
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "Boerse"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")
include(":app")
include(
    ":core:model",
    ":core:domain",
    ":core:data",
    ":core:network",
    ":core:database",
    ":core:security",
    ":core:designsystem",
    ":core:ui",
    ":core:testing"
)
include(":feature:watchlist", ":feature:assetdetail", ":feature:order")
