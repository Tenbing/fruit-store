plugins {
    id("fruitstore.android.library")
    id("fruitstore.android.compose")
}

android {
    namespace = "com.tenbing.fruitstore.feature.home"
}

dependencies {
    implementation(project(":core:ui"))
    implementation(project(":core:model"))
}