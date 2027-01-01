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

rootProject.name = "FruitStore"
include(":app")
include(":core:common")
include(":core:model")
include(":core:network")
include(":core:data")
include(":core:datastore")
include(":core:ui")
include(":core:testing")
include(":core:navigation")
include(":core:database")
include(":feature:login")
include(":feature:home")
include(":core:domain")
