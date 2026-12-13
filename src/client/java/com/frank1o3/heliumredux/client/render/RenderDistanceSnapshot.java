package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.config.ReduxConfig;

/** Immutable render settings read by entity and block-entity culling hot paths. */
public final class RenderDistanceSnapshot {
    private static volatile RenderDistanceSnapshot current = from(new ReduxConfig());

    public final boolean blockEntityCulling;
    public final double blockEntityDistanceSquared;
    public final double expensiveBlockEntityScale;
    public final double animatedBlockEntityScale;
    public final double decorativeBlockEntityScale;
    public final boolean mobCulling;
    public final double mobDistanceSquared;
    public final boolean droppedItemCulling;
    public final double droppedItemDistanceSquared;
    public final boolean displayEntityCulling;
    public final double displayEntityDistanceSquared;
    public final boolean projectileCulling;
    public final double projectileDistanceSquared;
    public final boolean vehicleCulling;
    public final double vehicleDistanceSquared;
    public final boolean adaptiveEntityCulling;
    public final int adaptiveEntityMaxDistanceReductionPercent;
    public final boolean armorStandCulling;
    public final double armorStandDistanceSquared;
    public final boolean nametagCulling;
    public final double nametagDistanceSquared;
    public final boolean equipmentLayerCulling;
    public final double equipmentLayerDistanceSquared;
    public final boolean mapFrameRefreshCulling;
    public final double mapFrameRefreshDistanceSquared;
    public final boolean shadowCulling;
    public final double shadowDistanceSquared;
    public final boolean backendAdaptiveQuality;
    public final boolean gpuDiagnostics;

    private RenderDistanceSnapshot(ReduxConfig config) {
        blockEntityCulling = config.blockEntityDistanceCulling;
        blockEntityDistanceSquared = square(config.blockEntityRenderDistance);
        expensiveBlockEntityScale = config.expensiveBlockEntityDistancePercent / 100.0;
        animatedBlockEntityScale = config.animatedBlockEntityDistancePercent / 100.0;
        decorativeBlockEntityScale = config.decorativeBlockEntityDistancePercent / 100.0;
        mobCulling = config.mobDistanceCulling;
        mobDistanceSquared = square(config.mobRenderDistance);
        droppedItemCulling = config.droppedItemDistanceCulling;
        droppedItemDistanceSquared = square(config.droppedItemRenderDistance);
        displayEntityCulling = config.displayEntityDistanceCulling;
        displayEntityDistanceSquared = square(config.displayEntityRenderDistance);
        projectileCulling = config.projectileDistanceCulling;
        projectileDistanceSquared = square(config.projectileRenderDistance);
        vehicleCulling = config.vehicleDistanceCulling;
        vehicleDistanceSquared = square(config.vehicleRenderDistance);
        adaptiveEntityCulling = config.adaptiveEntityCulling;
        adaptiveEntityMaxDistanceReductionPercent = config.adaptiveEntityMaxDistanceReductionPercent;
        armorStandCulling = config.armorStandCulling;
        armorStandDistanceSquared = square(config.armorStandRenderDistance);
        nametagCulling = config.nametagCulling;
        nametagDistanceSquared = square(config.nametagRenderDistance);
        equipmentLayerCulling = config.equipmentLayerCulling;
        equipmentLayerDistanceSquared = square(config.equipmentLayerRenderDistance);
        mapFrameRefreshCulling = config.mapFrameRefreshCulling;
        mapFrameRefreshDistanceSquared = square(config.mapFrameRefreshDistance);
        shadowCulling = config.shadowCulling;
        shadowDistanceSquared = square(config.shadowRenderDistance);
        backendAdaptiveQuality = config.backendAdaptiveQuality;
        gpuDiagnostics = config.gpuDiagnostics;
    }

    public static RenderDistanceSnapshot get() {
        return current;
    }

    public static void refresh(ReduxConfig config) {
        current = from(config);
    }

    private static RenderDistanceSnapshot from(ReduxConfig config) {
        return new RenderDistanceSnapshot(config);
    }

    private static double square(double value) {
        return value * value;
    }
}
