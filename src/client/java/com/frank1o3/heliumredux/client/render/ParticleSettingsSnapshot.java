package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.config.ReduxConfig;

/** Immutable particle filter settings for the particle engine's high-frequency paths. */
public final class ParticleSettingsSnapshot {
    private static volatile ParticleSettingsSnapshot current = new ParticleSettingsSnapshot(new ReduxConfig());

    public final boolean culling;
    public final double cullingDistanceSquared;
    public final double earlyCullDistanceSquared;
    public final int spawnLimit;
    public final boolean lod;
    public final double lodDistanceSquared;
    public final int lodReductionPercent;
    public final boolean adaptiveLod;
    public final int adaptiveTargetFps;
    public final int adaptiveMaxReductionPercent;

    private ParticleSettingsSnapshot(ReduxConfig config) {
        culling = config.ambientParticleCulling;
        cullingDistanceSquared = square(config.ambientParticleDistance);
        double conservativeDistance = config.ambientParticleDistance + 1.0;
        earlyCullDistanceSquared = square(conservativeDistance);
        spawnLimit = config.ambientParticleSpawnLimit;
        lod = config.ambientParticleLod;
        lodDistanceSquared = square(config.ambientParticleLodDistance);
        lodReductionPercent = config.ambientParticleLodReductionPercent;
        adaptiveLod = config.adaptiveAmbientParticleLod;
        adaptiveTargetFps = config.adaptiveParticleTargetFps;
        adaptiveMaxReductionPercent = config.adaptiveParticleMaxReductionPercent;
    }

    public static ParticleSettingsSnapshot get() {
        return current;
    }

    public static void refresh(ReduxConfig config) {
        current = new ParticleSettingsSnapshot(config);
    }

    private static double square(double value) {
        return value * value;
    }
}
