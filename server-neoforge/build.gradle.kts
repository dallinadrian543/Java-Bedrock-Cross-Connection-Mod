plugins {
    java
    id("net.neoforged.moddev") version (property("moddev_version") as String)
}

val modId = property("mod_id") as String
val modVersion = property("mod_version") as String
val minecraftVersion = property("minecraft_version") as String
val neoforgeVersion = property("neoforge_version") as String

group = "org.crossconnect"
version = "$modVersion+mc$minecraftVersion"

base {
    archivesName.set("JavaBedrockCrossConnection-Server-NeoForge")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

neoForge {
    version = neoforgeVersion
}

val jarJarDir = layout.projectDirectory.dir("libs/jarjar")
val extensionsDir = layout.projectDirectory.dir("libs/extensions")
val optionalExtensionsDir = layout.projectDirectory.dir("libs/extensions-optional")
val packsDir = layout.projectDirectory.dir("libs/packs")

val generatedResourcesDir = layout.buildDirectory.dir("generated/crossconnectResources")

val generateBundleMetadata = tasks.register("generateBundleMetadata") {
    val extDirFile = extensionsDir.asFile
    val optExtDirFile = optionalExtensionsDir.asFile
    val packsDirFile = packsDir.asFile
    val jjDirFile = jarJarDir.asFile
    val outDir = generatedResourcesDir.get().asFile

    outputs.dir(generatedResourcesDir)

    doLast {
        outDir.deleteRecursively()
        outDir.mkdirs()

        // Generate active Geyser extensions index
        val extOut = File(outDir, "assets/$modId/extensions").apply { mkdirs() }
        val activeJars = extDirFile.listFiles { f -> f.isFile && f.extension == "jar" }
            ?.sortedBy { it.name } ?: emptyList()
        activeJars.forEach { it.copyTo(File(extOut, it.name), overwrite = true) }
        File(extOut, "index.txt").writeText(activeJars.joinToString("\n") { it.name })

        // Generate optional Geyser extensions index (e.g., GeyserConnect for online-mode hubs)
        val optOut = File(outDir, "assets/$modId/extensions-optional").apply { mkdirs() }
        val optJars = optExtDirFile.listFiles { f -> f.isFile && f.extension == "jar" }
            ?.sortedBy { it.name } ?: emptyList()
        optJars.forEach { it.copyTo(File(optOut, it.name), overwrite = true) }
        File(optOut, "index.txt").writeText(optJars.joinToString("\n") { it.name })

        // Embed Bedrock resource pack .zip files for auto-extraction into config/Geyser-NeoForge/packs/
        val packOut = File(outDir, "assets/$modId/packs").apply { mkdirs() }
        val packZips = packsDirFile.listFiles { f -> f.isFile && f.extension == "zip" }
            ?.sortedBy { it.name } ?: emptyList()
        packZips.forEach { it.copyTo(File(packOut, it.name), overwrite = true) }
        File(packOut, "index.txt").writeText(packZips.joinToString("\n") { it.name })

        // Bundle Jar-in-Jar mods if staged by CI/local build
        val manifestFile = File(jjDirFile, "metadata.json")
        if (manifestFile.isFile) {
            val jjOut = File(outDir, "META-INF/jarjar").apply { mkdirs() }
            manifestFile.copyTo(File(jjOut, "metadata.json"), overwrite = true)
            jjDirFile.listFiles { f -> f.isFile && f.extension == "jar" }
                ?.forEach { it.copyTo(File(jjOut, it.name), overwrite = true) }
        }
    }
}

tasks.named<ProcessResources>("processResources") {
    dependsOn(generateBundleMetadata)
    from(generatedResourcesDir)

    val replaceProps = mapOf(
        "mod_id" to modId,
        "mod_name" to (property("mod_name") as String),
        "mod_version" to project.version.toString(),
        "minecraft_version" to minecraftVersion,
        "neoforge_version" to neoforgeVersion
    )
    inputs.properties(replaceProps)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(replaceProps)
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.named<Jar>("jar") {
    from(rootProject.file("../LICENSE"))
    from(rootProject.file("../THIRD_PARTY_NOTICES.md"))
    manifest {
        attributes(
            "Specification-Title" to (property("mod_name") as String),
            "Specification-Vendor" to "dallinadrian543",
            "Specification-Version" to "1",
            "Implementation-Title" to project.name,
            "Implementation-Version" to project.version,
            "Implementation-Vendor" to "dallinadrian543"
        )
    }
}
