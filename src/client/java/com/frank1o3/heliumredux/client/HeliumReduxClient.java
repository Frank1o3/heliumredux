package com.frank1o3.heliumredux.client;

import com.frank1o3.heliumredux.client.config.ReduxConfig;
import com.frank1o3.heliumredux.client.render.BlockEntityDistanceCulling;
import com.frank1o3.heliumredux.client.render.AdaptiveRenderQuality;
import com.frank1o3.heliumredux.client.render.ParticleSettingsSnapshot;
import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import com.frank1o3.heliumredux.client.render.CullingDiagnostics;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HeliumReduxClient implements ClientModInitializer {
    public static final String MOD_ID = "heliumredux";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        ReduxConfig.initialize();
        RenderDistanceSnapshot.refresh(ReduxConfig.get());
        ParticleSettingsSnapshot.refresh(ReduxConfig.get());
        BlockEntityDistanceCulling.register();
        LevelRenderEvents.START_MAIN.register(context -> {
            AdaptiveRenderQuality.onWorldRenderStart();
            CullingDiagnostics.logSummaryIfDue(LOGGER::info);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> ReduxConfig.close());
        LOGGER.info("Helium Redux initialized");
    }
}
