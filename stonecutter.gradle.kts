plugins {
    id("dev.kikugie.stonecutter")
    id("me.modmuss50.mod-publish-plugin") version "2.1.1" apply false
}

stonecutter active "1.19.2"

stonecutter parameters {
    swaps["mod_version"] = "\"" + property("mod.version") + "\";"
    swaps["minecraft"] = "\"" + node.metadata.version + "\";"
    constants["release"] = true
}

// Only these versions get published to Modrinth on request — everything else already has a
// release out and carries no feature changes, so there's nothing new worth shipping for them.
val modrinthReleaseVersions = listOf("1.21.9", "1.21.10", "1.21.11", "26.1", "26.1.1", "26.1.2", "26.2")

tasks.register("publishModrinth") {
    group = "publishing"
    description = "Publishes CommandEscape to Modrinth for Minecraft ${modrinthReleaseVersions.first()}-${modrinthReleaseVersions.last()} only."
    dependsOn(modrinthReleaseVersions.map { ":$it:publishMods" })
}
