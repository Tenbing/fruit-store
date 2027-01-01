plugins {
    id("fruitstore.android.library")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.tenbing.fruitstore.core.navigation"
}

dependencies {
    api(libs.androidx.navigation3.runtime)
    implementation(libs.kotlinx.serialization.core)
}