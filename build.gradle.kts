plugins {
    // Applies the obfuscated or unobfuscated Loom variant depending on the Minecraft version.
    id("dev.kikugie.loom-back-compat")
}

repositories {
    mavenCentral()
    maven("https://maven.fabricmc.net/")
}

dependencies {
    minecraft("com.mojang:minecraft:${project.property("mod.mc_title")}")
    // Minecraft ships unobfuscated from 26.1 onward, so there's no Yarn mappings to remap against.
    if (project.hasProperty("deps.yarn")) {
        mappings("net.fabricmc:yarn:${project.property("deps.yarn")}:v2")
    }
    // loom-back-compat aliases modImplementation to implementation on unobfuscated versions.
    modImplementation("net.fabricmc:fabric-loader:${project.property("deps.fabric_loader")}")
}

val mcVersion = project.property("mod.mc_title").toString()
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
