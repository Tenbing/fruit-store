plugins {
    id("fruitstore.android.library")
    id("fruitstore.android.compose")
}

android {
    namespace = "com.tenbing.fruitstore.feature.login"
}

dependencies {
    implementation(project(":core:ui"))
}