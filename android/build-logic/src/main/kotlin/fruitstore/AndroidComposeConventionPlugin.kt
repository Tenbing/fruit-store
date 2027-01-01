package fruitstore

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        check(project.pluginManager.hasPlugin("com.android.application") ||
                project.pluginManager.hasPlugin("com.android.library")) {
            "Apply fruitstore.android.application or fruitstore.android.library before fruitstore.android.compose"
        }
        project.pluginManager.apply("org.jetbrains.kotlin.plugin.compose")
        project.extensions.configure<CommonExtension> {
            buildFeatures.compose = true
        }

        val catalog = project.libs
        with(project.dependencies) {
            add("implementation", platform(catalog.findLibrary("androidx-compose-bom").get()))
            add("implementation", catalog.findBundle("compose-ui").get())
            add("debugImplementation", catalog.findLibrary("androidx-compose-ui-tooling").get())
        }
    }
}
