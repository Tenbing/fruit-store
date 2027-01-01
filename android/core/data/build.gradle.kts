plugins {
    id("fruitstore.android.library")
}

android {
    namespace = "com.tenbing.fruitstore.core.data"
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:database"))
    implementation(libs.kotlinx.coroutines.core)
}