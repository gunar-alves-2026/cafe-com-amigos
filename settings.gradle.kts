// Arquivo que diz ao Gradle quais módulos fazem parte do projeto.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "CafeComAmigos"

include(":app")    // Aplicativo Android (Kotlin + Jetpack Compose)
include(":server") // API REST do back-end (Kotlin + Ktor + banco H2)
