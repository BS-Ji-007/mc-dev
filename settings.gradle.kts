pluginManagement {
    repositories {
        maven {
            name = "Fabric"
            url = uri("https://maven.fabricmc.net/")
        }
        gradlePluginPortal()
    }

    plugins {
        id("net.fabricmc.fabric-loom") version providers.gradleProperty("loom_version")
        // The same Kotlin version as the one inside Fabric Language Kotlin
        id("org.jetbrains.kotlin.jvm") version
            providers.gradleProperty("fabric_kotlin_version").get().substringAfter("+kotlin.")
    }
}

// Should match your modid
rootProject.name = "litesky"