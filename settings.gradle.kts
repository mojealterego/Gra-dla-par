pluginManagement {
    repositories {
        // Punkt 122: io.github.webrtc-sdk:android (org.webrtc) jest na
        // Maven Central; google() dla AndroidX. Lokalny mirror zostaje
        // jako pierwszy (build offline w tym środowisku).
        maven { url = uri("file:///home/hatch/workspace/tools/android/local-maven") }
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        // Punkt 122: io.github.webrtc-sdk:android (org.webrtc) jest na
        // Maven Central; google() dla AndroidX. Lokalny mirror zostaje
        // jako pierwszy (build offline w tym środowisku).
        maven { url = uri("file:///home/hatch/workspace/tools/android/local-maven") }
        google()
        mavenCentral()
    }
}
rootProject.name = "GraDlaPar"
include(":app")
