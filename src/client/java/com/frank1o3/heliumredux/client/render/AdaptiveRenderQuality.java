package com.frank1o3.heliumredux.client.render;

import net.minecraft.client.Minecraft;

/** Adjusts optional particle and entity LOD slowly from measured in-world frame rate. */
public final class AdaptiveRenderQuality {
    private static final long SAMPLE_WINDOW_NANOS = 1_000_000_000L;
    private static long sampleStartNanos;
    private static int framesInSample;
    private static volatile int pressurePercent;
    private static long lastPressureChangeNanos;
    private static final long PRESSURE_CHANGE_HOLD_NANOS = 2_000_000_000L;
    private static final double LOW_FPS_THRESHOLD = 0.90;
    private static final double HIGH_FPS_THRESHOLD = 1.08;

    private AdaptiveRenderQuality() {
    }

    public static void onWorldRenderStart() {
        ParticleSettingsSnapshot settings = ParticleSettingsSnapshot.get();
        RenderDistanceSnapshot renderSettings = RenderDistanceSnapshot.get();
        if (!settings.adaptiveLod && !renderSettings.adaptiveEntityCulling) {
            sampleStartNanos = 0L;
            framesInSample = 0;
            pressurePercent = 0;
            lastPressureChangeNanos = 0L;
            return;
        }

        long now = System.nanoTime();
        if (sampleStartNanos == 0L) {
            sampleStartNanos = now;
            framesInSample = 1;
            return;
        }

        framesInSample++;
        long elapsed = now - sampleStartNanos;
        if (elapsed < SAMPLE_WINDOW_NANOS) {
            return;
        }
        if (elapsed > SAMPLE_WINDOW_NANOS * 5L) {
            sampleStartNanos = now;
            framesInSample = 0;
            pressurePercent = 0;
            lastPressureChangeNanos = 0L;
            return;
        }

        Minecraft client = Minecraft.getInstance();
        int configuredLimit = client.getFramerateLimitTracker().getFramerateLimit();
        int targetFps = configuredLimit > 0
                ? Math.min(settings.adaptiveTargetFps, configuredLimit)
                : settings.adaptiveTargetFps;
        if (client.options.enableVsync().get()) {
            var monitor = client.getWindow().findBestMonitor();
            if (monitor != null && monitor.currentMode() != null) {
                int refreshRate = Math.round(monitor.currentMode().getRefreshRate());
                if (refreshRate > 0) {
                    targetFps = Math.min(targetFps, refreshRate);
                }
            }
        }
        double measuredFps = framesInSample * (1_000_000_000.0 / elapsed);

        int desiredPressure = pressurePercent;
        if (measuredFps < targetFps * LOW_FPS_THRESHOLD) {
            double deficit = (targetFps - measuredFps) / (targetFps * 0.5);
            double severity = Math.max(0.0, Math.min(1.0, deficit));
            desiredPressure = (int) Math.round(severity * 100.0);
        } else if (measuredFps >= targetFps * HIGH_FPS_THRESHOLD) {
            desiredPressure = 0;
        }

        int difference = desiredPressure - pressurePercent;
        if (difference != 0
                && (lastPressureChangeNanos == 0L
                || now - lastPressureChangeNanos >= PRESSURE_CHANGE_HOLD_NANOS)) {
            int stepPercent;
            if (renderSettings.backendAdaptiveQuality
                    && GraphicsBackendSnapshot.get().backend()
                    == GraphicsBackendSnapshot.Backend.OPENGL) {
                stepPercent = difference > 0 ? 25 : 25;
            } else {
                stepPercent = difference > 0 ? 35 : 15;
            }
            int step = Math.max(1, (int) Math.ceil(Math.abs(difference) * stepPercent / 100.0));
            pressurePercent += Integer.signum(difference) * step;
            lastPressureChangeNanos = now;
        }

        sampleStartNanos = now;
        framesInSample = 0;
    }

    public static int getParticleReductionPercent(ParticleSettingsSnapshot settings) {
        return settings.adaptiveLod
                ? (pressurePercent * settings.adaptiveMaxReductionPercent + 50) / 100
                : 0;
    }

    public static double getEntityDistanceScale(RenderDistanceSnapshot settings) {
        if (!settings.adaptiveEntityCulling) {
            return 1.0;
        }
        int reduction = (pressurePercent * settings.adaptiveEntityMaxDistanceReductionPercent + 50) / 100;
        return (100.0 - reduction) / 100.0;
    }

    public static int getPressurePercent() {
        return pressurePercent;
    }
}
