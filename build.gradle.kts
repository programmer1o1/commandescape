plugins {
    // Applies the obfuscated or unobfuscated Loom variant depending on the Minecraft version.
    id("dev.kikugie.loom-back-compat")
    id("me.modmuss50.mod-publish-plugin")
}

val mcVersion = project.property("mod.mc_title").toString()

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}

dependencies {
    minecraft("com.mojang:minecraft:$mcVersion")
    // Minecraft ships unobfuscated from 26.1 onward, so there's no Yarn mappings to remap against.
    if (project.hasProperty("deps.yarn")) {
        mappings("net.fabricmc:yarn:${project.property("deps.yarn")}:v2")
    }
    // loom-back-compat aliases modImplementation to implementation on unobfuscated versions.
    modImplementation("net.fabricmc:fabric-loader:${project.property("deps.fabric_loader")}")
}

// Only published from the root "publishModrinth" task, and only for the versions listed there.
if (mcVersion in listOf("1.21.9", "1.21.10", "1.21.11", "26.1", "26.1.1", "26.1.2", "26.2")) {
    publishMods {
        file.set(loomx.modJar.flatMap { it.archiveFile })
        version.set("${project.property("mod.version")}+mc$mcVersion")
        changelog.set("Adds support for Minecraft $mcVersion. No feature or behavior changes in this release.")
        type.set(STABLE)
        modLoaders.add("fabric")
        // Without a token (e.g. running locally) this stays a dry run and never hits the network.
        dryRun.set(providers.environmentVariable("MODRINTH_TOKEN").map { false }.orElse(true))

        modrinth {
            accessToken.set(providers.environmentVariable("MODRINTH_TOKEN"))
            projectId.set("gtJDNtR3")
            minecraftVersions.add(mcVersion)
        }
    }
}

val javaVersionInt = when {
    mcVersion.startsWith("1.19") -> 17
    mcVersion.startsWith("1.20") && mcVersion < "1.20.5" -> 17
    mcVersion.startsWith("26.") -> 25
    else -> 21
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(javaVersionInt)
    }
}

tasks {
    processResources {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE

        inputs.property("version", project.property("mod.version"))
        inputs.property("mc_dep", project.property("mod.mc_dep"))

        filesMatching("fabric.mod.json") {
            expand(mapOf(
                "version" to project.property("mod.version"),
                "mc_dep" to project.property("mod.mc_dep")
            ))
        }
    }

    jar {
        duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    }

    withType<JavaCompile> {
        options.release.set(javaVersionInt)
    }
}

base {
    archivesName.set("${project.property("mod.id")}-mc${project.property("mod.mc_title")}")
}
