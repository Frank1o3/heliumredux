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

    public ReduxConfig() {
    }

    public static void initialize() {
        holder();
    }

    public static ReduxConfig get() {
        return holder().get();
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
