package com.frank1o3.heliumredux.client;

import com.frank1o3.heliumredux.client.config.ReduxConfig;
import com.frank1o3.heliumredux.client.render.BlockEntityDistanceCulling;
import com.frank1o3.heliumredux.client.render.AdaptiveRenderQuality;
import com.frank1o3.heliumredux.client.render.ParticleSettingsSnapshot;
import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import com.frank1o3.heliumredux.client.render.CullingDiagnostics;
import com.frank1o3.heliumredux.client.render.RenderContextSnapshot;
import com.frank1o3.heliumredux.client.render.GraphicsBackendSnapshot;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class HeliumReduxClient implements ClientModInitializer {
    public static final String MOD_ID = "heliumredux";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static boolean graphicsBackendLogged;

    @Override
    public void onInitializeClient() {
        ReduxConfig.initialize();
        RenderDistanceSnapshot.refresh(ReduxConfig.get());
        ParticleSettingsSnapshot.refresh(ReduxConfig.get());
        CullingDiagnostics.setLoggingEnabled(ReduxConfig.get().diagnosticsLogging);
        GraphicsBackendSnapshot.refresh();
        if (FabricLoader.getInstance().isModLoaded("sodium")) {
            BlockEntityDistanceCulling.register();
            LOGGER.info("Sodium integration enabled");
        } else {
            LOGGER.info("Sodium not present; Sodium-dependent optimizations disabled");
        }
        LevelRenderEvents.START_MAIN.register(context -> {
            RenderContextSnapshot.refresh();
            GraphicsBackendSnapshot.refresh();
            if (ReduxConfig.get().gpuDiagnostics
                    && !graphicsBackendLogged
                    && GraphicsBackendSnapshot.get().backend()
                    != GraphicsBackendSnapshot.Backend.UNKNOWN) {
                LOGGER.info("Graphics backend: " + GraphicsBackendSnapshot.get().summary());
                graphicsBackendLogged = true;
            }
            AdaptiveRenderQuality.onWorldRenderStart();
            CullingDiagnostics.logSummaryIfDue(LOGGER::info);
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
            RenderContextSnapshot.clear();
            ReduxConfig.close();
        });
        LOGGER.info("Helium Redux initialized");
    }
}
