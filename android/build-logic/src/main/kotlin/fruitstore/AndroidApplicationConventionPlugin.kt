package fruitstore

import com.android.build.api.dsl.ApplicationExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        project.pluginManager.apply("com.android.application")
        project.configureAndroid()

        val targetApi = project.libs.version("targetSdk").toInt()
        project.extensions.configure<ApplicationExtension> {
            defaultConfig.targetSdk = targetApi
        }
    }
}
