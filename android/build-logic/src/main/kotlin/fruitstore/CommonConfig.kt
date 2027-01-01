package fruitstore

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType

// 读取应用工程的版本目录
internal val Project.libs: VersionCatalog
    get() = extensions.getByType<VersionCatalogsExtension>().named("libs")

internal fun VersionCatalog.version(name: String): String =
    findVersion(name).get().requiredVersion

internal fun Project.configureAndroid() {
    val catalog = libs
    val javaVersion = JavaVersion.toVersion(catalog.version("jvmTarget"))

    extensions.configure<CommonExtension> {
        compileSdk = catalog.version("compileSdk").toInt()
        defaultConfig.minSdk = catalog.version("minSdk").toInt()
        compileOptions.sourceCompatibility = javaVersion
        compileOptions.targetCompatibility = javaVersion
    }

    dependencies.add("implementation", catalog.findLibrary("androidx-core-ktx").get())
    dependencies.add("testImplementation", catalog.findLibrary("junit").get())
}
