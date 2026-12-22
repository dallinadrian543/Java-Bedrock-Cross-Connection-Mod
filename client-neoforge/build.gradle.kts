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
    archivesName.set("JavaBedrockCrossConnection-Client-NeoForge")
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

neoForge {
    version = neoforgeVersion
}

val jarJarDir = layout.projectDirectory.dir("libs/jarjar")
val generatedResourcesDir = layout.buildDirectory.dir("generated/crossconnectClientResources")

val generateClientBundleMetadata = tasks.register("generateClientBundleMetadata") {
    val jjDirFile = jarJarDir.asFile
    val outDir = generatedResourcesDir.get().asFile

    outputs.dir(generatedResourcesDir)

    doLast {
        outDir.deleteRecursively()
        outDir.mkdirs()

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
    dependsOn(generateClientBundleMetadata)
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
