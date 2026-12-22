package org.crossconnect;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Bootstrap mod for JavaBedrockCrossConnectionNeoForgeMod.
 * Automatically extracts bundled Geyser extensions into config/Geyser-NeoForge/extensions/
 * while preserving user configuration files across updates.
 */
@Mod(CrossConnectMod.MOD_ID)
public final class CrossConnectMod {
    public static final String MOD_ID = "crossconnect";
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String GEYSER_CONFIG_DIR = "Geyser-NeoForge";
    private static final String VERSION_MARKER = ".crossconnect-version";

    public CrossConnectMod() {
        String version = ModList.get()
                .getModContainerById(MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("dev");

        LOGGER.info("Initializing JavaBedrockCrossConnectionNeoForgeMod ({})", version);
        logCompanionStatus("geyser_neoforge");
        logCompanionStatus("hydraulic");
        logCompanionStatus("floodgate");
        logCompanionStatus("connector");

        Path geyserDir = FMLPaths.CONFIGDIR.get().resolve(GEYSER_CONFIG_DIR);
        extractBundledFiles("assets/" + MOD_ID + "/extensions", geyserDir.resolve("extensions"), ".jar", version, "bundled Geyser extension(s)");
        extractBundledFiles("assets/" + MOD_ID + "/extensions-optional", geyserDir.resolve("extensions-optional"), ".jar", version, "optional Geyser extension(s) (move GeyserConnect.jar into extensions/ only for online-mode hub mode without Floodgate)");
        extractBundledFiles("assets/" + MOD_ID + "/packs", geyserDir.resolve("packs"), ".zip", version, "bundled Bedrock resource pack(s)");
    }

    private void logCompanionStatus(String modId) {
        if (ModList.get().isLoaded(modId)) {
            LOGGER.info("Detected loaded companion mod: {}", modId);
        } else {
            LOGGER.debug("Companion mod not loaded: {}", modId);
        }
    }

    private void extractBundledFiles(String resourceBase, Path targetDir, String requiredSuffix, String version, String label) {
        String indexPath = resourceBase + "/index.txt";
        ClassLoader cl = CrossConnectMod.class.getClassLoader();
        try (InputStream indexStream = cl.getResourceAsStream(indexPath)) {
            if (indexStream == null) {
                return;
            }

            Files.createDirectories(targetDir);
            Path markerFile = targetDir.resolve(VERSION_MARKER);
            boolean versionChanged = !Files.isRegularFile(markerFile)
                    || !version.equals(Files.readString(markerFile, StandardCharsets.UTF_8).trim());

            int extracted = 0;
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(indexStream, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String fileName = line.trim();
                    if (fileName.isEmpty() || !fileName.endsWith(requiredSuffix) || fileName.contains("/") || fileName.contains("\\")) {
                        continue;
                    }
                    Path destination = targetDir.resolve(fileName);
                    if (Files.isRegularFile(destination) && !versionChanged) {
                        continue;
                    }
                    try (InputStream fileStream = cl.getResourceAsStream(resourceBase + "/" + fileName)) {
                        if (fileStream != null) {
                            Files.copy(fileStream, destination, StandardCopyOption.REPLACE_EXISTING);
                            extracted++;
                        }
                    }
                }
            }

            if (extracted > 0) {
                Files.writeString(markerFile, version, StandardCharsets.UTF_8);
                LOGGER.info("Extracted {} {} to {}.", extracted, label, targetDir);
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to extract {} from {} to {}", label, resourceBase, targetDir, e);
        }
    }
}
