import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            pluginManager.apply("com.google.devtools.ksp")
            dependencies {
                add("ksp", libs.library("hilt-compiler"))
                add("ksp", libs.library("kotlin-metadata-jvm"))
            }

            // Works whatever order the plugins are applied in
            pluginManager.withPlugin("com.android.application") { applyHiltAndroid() }
            pluginManager.withPlugin("com.android.library") { applyHiltAndroid() }

            // hiltViewModel() is only needed where Compose is used
            pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
                dependencies {
                    add("implementation", libs.library("androidx-hilt-lifecycle-viewmodel-compose"))
                }
            }
        }
    }

    private fun Project.applyHiltAndroid() {
        pluginManager.apply("com.google.dagger.hilt.android")
        dependencies {
            add("implementation", libs.library("hilt-android"))
            add("testImplementation", libs.library("hilt-android-testing"))
            add("kspTest", libs.library("hilt-compiler"))
        }
    }
}
