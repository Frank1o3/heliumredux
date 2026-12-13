package com.frank1o3.heliumredux.client.config;

import com.frank1o3.franklylib.config.ConfigEntry;
import com.frank1o3.franklylib.config.FranklyConfigHolder;
import com.frank1o3.franklylib.config.Range;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Path;

public final class ReduxConfig {
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("heliumredux.json");
    private static volatile FranklyConfigHolder<ReduxConfig> holder;

    @ConfigEntry(comment = "Limit selected block entity rendering by distance")
    public boolean blockEntityDistanceCulling = true;

    @ConfigEntry(comment = "Maximum distance for selected block entity renderers")
    @Range(min = 8, max = 256)
    public int blockEntityRenderDistance = 48;

    @ConfigEntry(comment = "Distance multiplier for expensive block entity renderers")
    @Range(min = 50, max = 100)
    public int expensiveBlockEntityDistancePercent = 75;

    @ConfigEntry(comment = "Distance multiplier for animated block entity renderers")
    @Range(min = 50, max = 100)
    public int animatedBlockEntityDistancePercent = 90;

    @ConfigEntry(comment = "Distance multiplier for decorative block entity renderers")
    @Range(min = 50, max = 100)
    public int decorativeBlockEntityDistancePercent = 100;

    @ConfigEntry(comment = "Skip selected ambient particles spawned beyond the configured distance")
    public boolean ambientParticleCulling = true;

    @ConfigEntry(comment = "Maximum distance for selected ambient particles")
    @Range(min = 32, max = 512)
    public int ambientParticleDistance = 128;

    @ConfigEntry(comment = "Maximum selected ambient particles accepted between particle engine ticks; zero disables the cap")
    @Range(min = 0, max = 10000)
    public int ambientParticleSpawnLimit = 0;

    @ConfigEntry(comment = "Reduce selected ambient particle spawns beyond the configured LOD distance")
    public boolean ambientParticleLod = false;

    @ConfigEntry(comment = "Distance beyond which selected ambient particle spawns are randomly reduced")
    @Range(min = 16, max = 256)
    public int ambientParticleLodDistance = 48;

    @ConfigEntry(comment = "Percentage of selected ambient particle spawns to skip beyond the LOD distance")
    @Range(min = 0, max = 90)
    public int ambientParticleLodReductionPercent = 50;

    @ConfigEntry(comment = "Adapt ambient particle LOD to keep rendered frame rate near a target")
    public boolean adaptiveAmbientParticleLod = false;

    @ConfigEntry(comment = "Target frame rate for adaptive ambient particle LOD")
    @Range(min = 30, max = 240)
    public int adaptiveParticleTargetFps = 60;

    @ConfigEntry(comment = "Maximum ambient particle reduction used by adaptive LOD")
    @Range(min = 10, max = 90)
    public int adaptiveParticleMaxReductionPercent = 70;

    @ConfigEntry(comment = "Skip rendering non-player living entities beyond the configured distance")
    public boolean mobDistanceCulling = true;

    @ConfigEntry(comment = "Maximum render distance for non-player living entities")
    @Range(min = 64, max = 512)
    public int mobRenderDistance = 192;

    @ConfigEntry(comment = "Skip rendering dropped items and experience orbs beyond the configured distance")
    public boolean droppedItemDistanceCulling = false;

    @ConfigEntry(comment = "Maximum render distance for dropped items and experience orbs")
    @Range(min = 32, max = 256)
    public int droppedItemRenderDistance = 96;

    @ConfigEntry(comment = "Skip rendering item frames and paintings beyond the configured distance")
    public boolean displayEntityDistanceCulling = false;

    @ConfigEntry(comment = "Maximum render distance for item frames and paintings")
    @Range(min = 32, max = 256)
    public int displayEntityRenderDistance = 128;

    @ConfigEntry(comment = "Skip rendering projectiles beyond the configured distance")
    public boolean projectileDistanceCulling = false;

    @ConfigEntry(comment = "Maximum render distance for projectiles")
    @Range(min = 32, max = 256)
    public int projectileRenderDistance = 96;

    @ConfigEntry(comment = "Skip rendering vehicles beyond the configured distance")
    public boolean vehicleDistanceCulling = false;

    @ConfigEntry(comment = "Maximum render distance for boats and minecarts")
    @Range(min = 32, max = 256)
    public int vehicleRenderDistance = 128;

    @ConfigEntry(comment = "Adapt selected entity and block entity render distances to frame rate")
    public boolean adaptiveEntityCulling = false;

    @ConfigEntry(comment = "Maximum distance reduction used by adaptive entity culling")
    @Range(min = 10, max = 80)
    public int adaptiveEntityMaxDistanceReductionPercent = 50;

    @ConfigEntry(comment = "Performance preset: 0=vanilla, 1=balanced, 2=low-end")
    @Range(min = 0, max = 2)
    public int performancePreset = 1;

    @ConfigEntry(comment = "Skip rendering distant armor stands")
    public boolean armorStandCulling = true;

    @ConfigEntry(comment = "Maximum render distance for armor stands")
    @Range(min = 32, max = 256)
    public int armorStandRenderDistance = 128;

    @ConfigEntry(comment = "Hide entity nametags beyond the configured distance")
    public boolean nametagCulling = true;

    @ConfigEntry(comment = "Maximum distance for entity nametags")
    @Range(min = 16, max = 256)
    public int nametagRenderDistance = 64;

    @ConfigEntry(comment = "Skip armor and other living entity render layers at distance")
    public boolean equipmentLayerCulling = true;

    @ConfigEntry(comment = "Maximum distance for living entity equipment and render layers")
    @Range(min = 16, max = 128)
    public int equipmentLayerRenderDistance = 48;

    @ConfigEntry(comment = "Log Helium Redux culling diagnostics periodically")
    public boolean diagnosticsLogging = true;

    @ConfigEntry(comment = "Suppress distant item frame map refresh work")
    public boolean mapFrameRefreshCulling = false;

    @ConfigEntry(comment = "Maximum distance for item frame map refresh work")
    @Range(min = 16, max = 256)
    public int mapFrameRefreshDistance = 64;

    @ConfigEntry(comment = "Skip extracting shadows for distant entities")
    public boolean shadowCulling = true;

    @ConfigEntry(comment = "Maximum distance for entity shadows")
    @Range(min = 16, max = 128)
    public int shadowRenderDistance = 32;

    @ConfigEntry(comment = "Use detected Vulkan or OpenGL capabilities to tune adaptive quality")
    public boolean backendAdaptiveQuality = true;

    @ConfigEntry(comment = "Log detected graphics backend and capability details")
    public boolean gpuDiagnostics = true;

    public ReduxConfig() {
    }

    public static void initialize() {
        holder();
    }

    public static ReduxConfig get() {
        return holder().get();
    }

    public void applyPerformancePreset(int preset) {
        performancePreset = preset;
        switch (preset) {
            case 0 -> {
                blockEntityDistanceCulling = false;
                ambientParticleCulling = false;
                ambientParticleLod = false;
                adaptiveAmbientParticleLod = false;
                mobDistanceCulling = false;
                armorStandCulling = false;
                nametagCulling = false;
                equipmentLayerCulling = false;
                diagnosticsLogging = true;
                mapFrameRefreshCulling = false;
                shadowCulling = false;
                droppedItemDistanceCulling = false;
                displayEntityDistanceCulling = false;
                projectileDistanceCulling = false;
                vehicleDistanceCulling = false;
                adaptiveEntityCulling = false;
            }
            case 2 -> {
                blockEntityDistanceCulling = true;
                blockEntityRenderDistance = 32;
                expensiveBlockEntityDistancePercent = 50;
                animatedBlockEntityDistancePercent = 70;
                decorativeBlockEntityDistancePercent = 90;
                ambientParticleCulling = true;
                ambientParticleDistance = 64;
                ambientParticleSpawnLimit = 256;
                ambientParticleLod = true;
                ambientParticleLodDistance = 32;
                ambientParticleLodReductionPercent = 70;
                adaptiveAmbientParticleLod = true;
                mobDistanceCulling = true;
                mobRenderDistance = 128;
                armorStandCulling = true;
                armorStandRenderDistance = 96;
                nametagCulling = true;
                nametagRenderDistance = 32;
                equipmentLayerCulling = true;
                equipmentLayerRenderDistance = 24;
                mapFrameRefreshCulling = true;
                mapFrameRefreshDistance = 32;
                shadowCulling = true;
                shadowRenderDistance = 24;
                droppedItemDistanceCulling = true;
                droppedItemRenderDistance = 64;
                displayEntityDistanceCulling = true;
                displayEntityRenderDistance = 96;
                projectileDistanceCulling = true;
                projectileRenderDistance = 64;
                vehicleDistanceCulling = true;
                vehicleRenderDistance = 96;
                adaptiveEntityCulling = true;
                adaptiveEntityMaxDistanceReductionPercent = 80;
            }
            default -> {
                blockEntityDistanceCulling = true;
                blockEntityRenderDistance = 48;
                expensiveBlockEntityDistancePercent = 75;
                animatedBlockEntityDistancePercent = 90;
                decorativeBlockEntityDistancePercent = 100;
                ambientParticleCulling = true;
                ambientParticleDistance = 128;
                ambientParticleSpawnLimit = 0;
                ambientParticleLod = false;
                ambientParticleLodDistance = 48;
                ambientParticleLodReductionPercent = 50;
                adaptiveAmbientParticleLod = false;
                mobDistanceCulling = true;
                mobRenderDistance = 192;
                armorStandCulling = true;
                armorStandRenderDistance = 128;
                nametagCulling = true;
                nametagRenderDistance = 64;
                equipmentLayerCulling = true;
                equipmentLayerRenderDistance = 48;
                mapFrameRefreshCulling = false;
                shadowCulling = true;
                shadowRenderDistance = 32;
                droppedItemDistanceCulling = false;
                displayEntityDistanceCulling = false;
                projectileDistanceCulling = false;
                vehicleDistanceCulling = false;
                adaptiveEntityCulling = false;
                adaptiveEntityMaxDistanceReductionPercent = 50;
            }
        }
    }

    public static void save() {
        holder().save();
    }

    public static synchronized void close() {
        FranklyConfigHolder<ReduxConfig> current = holder;
        if (current != null) {
            current.flushAndClose();
            holder = null;
        }
    }

    private static FranklyConfigHolder<ReduxConfig> holder() {
        FranklyConfigHolder<ReduxConfig> current = holder;
        if (current == null) {
            synchronized (ReduxConfig.class) {
                current = holder;
                if (current == null) {
                    current = FranklyConfigHolder.builder(ReduxConfig.class, ReduxConfig::new)
                            .path(PATH)
                            .autosaveTicks(0)
                            .staleCheckTicks(0)
                            .build();
                    holder = current;
                }
            }
        }
        return current;
    }
}
