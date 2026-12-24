import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("net.fabricmc.fabric-loom")
    id("org.jetbrains.kotlin.jvm")
}

// Every version number lives in gradle.properties
fun prop(name: String): String = providers.gradleProperty(name).get()

val javaVersion = prop("java_version").toInt()

// For example 1.0.0+26.3, so jars for different Minecraft versions can't be mixed up
version = "${prop("mod_version")}+${prop("minecraft_version")}"

repositories {
    maven {
        name = "Hypixel"
        url = uri("https://repo.hypixel.net/repository/Hypixel/")
        content { includeGroup("net.hypixel") }
    }
    maven {
        name = "TerraformersMC"
        url = uri("https://maven.terraformersmc.com/releases/")
        content { includeGroup("com.terraformersmc") }
    }
    maven {
        name = "Modrinth"
        url = uri("https://api.modrinth.com/maven")
        content { includeGroup("maven.modrinth") }
    }
}

dependencies {
    minecraft("com.mojang:minecraft:${prop("minecraft_version")}")
    implementation("net.fabricmc:fabric-loader:${prop("loader_version")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${prop("fabric_api_version")}")
    implementation("net.fabricmc:fabric-language-kotlin:${prop("fabric_kotlin_version")}")
    implementation("com.terraformersmc:modmenu:${prop("modmenu_version")}")
    compileOnly("net.hypixel:mod-api:${prop("hypixel_mod_api_version")}")
    // Players install the Hypixel Mod API mod; runClient and the tests need it too
    runtimeOnly("maven.modrinth:hypixel-mod-api:${prop("hypixel_mod_api_mod_version")}")
}

// fabric.mod.json and the mixin config get their versions from gradle.properties
tasks.processResources {
    val values = mapOf(
        "version" to version.toString(),
        "minecraft_version" to prop("minecraft_version"),
        "loader_version" to prop("loader_version"),
        "language_kotlin_version" to prop("fabric_kotlin_version").substringBefore("+"),
        "hypixel_mod_api_version" to prop("hypixel_mod_api_version"),
        "java_version" to javaVersion.toString(),
    )
    inputs.properties(values)

    filesMatching(listOf("fabric.mod.json", "litesky.mixins.json")) {
        expand(values)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.release = javaVersion
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.fromTarget(javaVersion.toString())
    }
}

java {
    withSourcesJar()

    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
}

tasks.jar {
    val projectName = project.name
    inputs.property("projectName", projectName)

    from("LICENSE") {
        rename { "${it}_$projectName" }
    }
}