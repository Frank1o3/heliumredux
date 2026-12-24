package com.frank1o3.heliumredux.client.compat;

import com.frank1o3.heliumredux.client.HeliumReduxClient;
import net.fabricmc.loader.api.FabricLoader;

public final class SodiumIntegration {
    private static volatile boolean available;

    private SodiumIntegration() {
    }

    public static void initialize() {
        available = FabricLoader.getInstance().isModLoaded("sodium");
        if (available) {
            SodiumHooks.register();
            HeliumReduxClient.LOGGER.info("Sodium integration enabled");
        } else {
            HeliumReduxClient.LOGGER.info("Sodium not present; using standalone Minecraft render hooks");
        }
    }

    public static boolean isAvailable() {
        return available;
    }

    private static final class SodiumHooks {
        private static void register() {
            com.frank1o3.heliumredux.client.render.BlockEntityDistanceCulling.register();
        }
    }
}
