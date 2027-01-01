import org.gradle.kotlin.dsl.`kotlin-dsl`

plugins {
    `kotlin-dsl`
}

dependencies {
    compileOnly(libs.android.gradle.plugin.api)
    compileOnly(libs.kotlin.gradle.plugin)
}

gradlePlugin {
    plugins {
        register("androidApplication") {
            id = "fruitstore.android.application"
            implementationClass = "fruitstore.AndroidApplicationConventionPlugin"
        }
        register("androidLibrary") {
            id = "fruitstore.android.library"
            implementationClass = "fruitstore.AndroidLibraryConventionPlugin"
        }
        register("androidCompose") {
            id = "fruitstore.android.compose"
            implementationClass = "fruitstore.AndroidComposeConventionPlugin"
        }
        register("jvmLibrary") {
            id = "fruitstore.jvm.library"
            implementationClass = "fruitstore.JvmLibraryConventionPlugin"
        }
    }
}