package com.frank1o3.heliumredux;

import com.frank1o3.heliumredux.config.ServerConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HeliumReduxServer implements ModInitializer {
    public static final String MOD_ID = "heliumredux";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static long sampleStartNanos;
    private static int ticksInSample;

    @Override
    public void onInitialize() {
        ServerConfig.initialize();
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            LOGGER.info("Helium Redux server optimizations initialized");
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            ServerConfig.close();
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> recordTick(server));
    }

    private static void recordTick(MinecraftServer server) {
        if (!ServerConfig.get().tickDiagnostics) {
            return;
        }

        long now = System.nanoTime();
        ticksInSample++;
        if (sampleStartNanos == 0L) {
            sampleStartNanos = now;
            return;
        }
        long elapsed = now - sampleStartNanos;
        if (elapsed < 30_000_000_000L) {
            return;
        }
        double mspt = elapsed / 1_000_000.0 / ticksInSample;
        LOGGER.info("Server tick average: %.2f ms/tick".formatted(mspt));
        sampleStartNanos = now;
        ticksInSample = 0;
    }
}
