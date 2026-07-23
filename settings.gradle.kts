pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.9.7"
    // Transparently applies the obfuscated or unobfuscated Loom variant per Minecraft version
    // (https://codeberg.org/KikuGie/loom-back-compat) — needed since Minecraft 26.1 dropped obfuscation.
    id("dev.kikugie.loom-back-compat") version "0.4"
}

stonecutter {
    create(rootProject) {
        versions(
            "1.19.2", "1.19.4", "1.20.1", "1.20.4", "1.20.6",
            "1.21.1", "1.21.3", "1.21.4", "1.21.8", "1.21.9",
            "1.21.10", "1.21.11",
            "26.1", "26.1.1", "26.1.2", "26.2"
        )
        vcsVersion = "26.2"
    }
}

rootProject.name = "CommandEscape"