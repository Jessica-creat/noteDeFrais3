pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    plugins {
        id("com.android.application") version "8.1.3"
        id("org.jetbrains.kotlin.android") version "1.9.20"
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }

   // versionCatalogs {
      //  create("libs") {
           // from(files("gradle/libs.versions.toml")) // UNE seule fois
       // }
   // }
}

rootProject.name = "NoteFraisApp"
include(":app")
