package org.crossconnect.client;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Client-side NeoForge companion mod for connecting to
 * JavaBedrockCrossConnectionNeoForgeMod MC 26.3 servers.
 */
@Mod(CrossConnectClientMod.MOD_ID)
public final class CrossConnectClientMod {
    public static final String MOD_ID = "crossconnect_client";
    private static final Logger LOGGER = LogUtils.getLogger();

    public CrossConnectClientMod() {
        String version = ModList.get()
                .getModContainerById(MOD_ID)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("dev");
        LOGGER.info("Initialized JavaBedrockCrossConnection NeoForge Client ({})", version);
        if (ModList.get().isLoaded("hydraulic")) {
            LOGGER.info("Detected Hydraulic client compatibility module.");
        }
        if (ModList.get().isLoaded("connector")) {
            LOGGER.info("Detected Sinytra Connector (Fabric-on-NeoForge).");
        }
    }
}
