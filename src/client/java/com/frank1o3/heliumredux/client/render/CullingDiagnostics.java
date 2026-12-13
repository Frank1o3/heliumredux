package com.frank1o3.heliumredux.client.render;

import java.util.concurrent.atomic.LongAdder;

/** Lightweight lifetime counters for Helium Redux culling decisions. */
public final class CullingDiagnostics {
    private static final long REPORT_INTERVAL_NANOS = 30_000_000_000L;
    private static long lastReportNanos;
    private static long windowStartNanos;
    private static volatile boolean loggingEnabled = true;
    private static final LongAdder WINDOW_BLOCK_ENTITY_CHECKS = new LongAdder();
    private static final LongAdder WINDOW_BLOCK_ENTITIES_CULLED = new LongAdder();
    private static final LongAdder WINDOW_ENTITY_CHECKS = new LongAdder();
    private static final LongAdder WINDOW_ENTITIES_CULLED = new LongAdder();
    private static final LongAdder WINDOW_PARTICLE_CHECKS = new LongAdder();
    private static final LongAdder WINDOW_PARTICLES_CULLED = new LongAdder();
    private static final LongAdder BLOCK_ENTITY_CHECKS = new LongAdder();
    private static final LongAdder BLOCK_ENTITIES_CULLED = new LongAdder();
    private static final LongAdder ENTITY_CHECKS = new LongAdder();
    private static final LongAdder ENTITIES_CULLED = new LongAdder();
    private static final LongAdder PARTICLE_CHECKS = new LongAdder();
    private static final LongAdder PARTICLES_CULLED = new LongAdder();

    private CullingDiagnostics() {
    }

    public static void setLoggingEnabled(boolean enabled) {
        loggingEnabled = enabled;
    }

    public static void recordBlockEntity(boolean culled) {
        BLOCK_ENTITY_CHECKS.increment();
        WINDOW_BLOCK_ENTITY_CHECKS.increment();
        if (culled) BLOCK_ENTITIES_CULLED.increment();
        if (culled) WINDOW_BLOCK_ENTITIES_CULLED.increment();
    }

    public static void recordEntity(boolean culled) {
        ENTITY_CHECKS.increment();
        WINDOW_ENTITY_CHECKS.increment();
        if (culled) ENTITIES_CULLED.increment();
        if (culled) WINDOW_ENTITIES_CULLED.increment();
    }

    public static void recordParticle(boolean culled) {
        PARTICLE_CHECKS.increment();
        WINDOW_PARTICLE_CHECKS.increment();
        if (culled) PARTICLES_CULLED.increment();
        if (culled) WINDOW_PARTICLES_CULLED.increment();
    }

    public static Snapshot snapshot() {
        return new Snapshot(
                BLOCK_ENTITY_CHECKS.sum(), BLOCK_ENTITIES_CULLED.sum(),
                ENTITY_CHECKS.sum(), ENTITIES_CULLED.sum(),
                PARTICLE_CHECKS.sum(), PARTICLES_CULLED.sum(),
                AdaptiveRenderQuality.getPressurePercent());
    }

    public static RateSnapshot snapshotPerSecond() {
        long now = System.nanoTime();
        long elapsed = windowStartNanos == 0L ? 1_000_000_000L : now - windowStartNanos;
        double seconds = Math.max(1.0, elapsed / 1_000_000_000.0);
        return new RateSnapshot(
                WINDOW_BLOCK_ENTITY_CHECKS.sum() / seconds,
                WINDOW_BLOCK_ENTITIES_CULLED.sum() / seconds,
                WINDOW_ENTITY_CHECKS.sum() / seconds,
                WINDOW_ENTITIES_CULLED.sum() / seconds,
                WINDOW_PARTICLE_CHECKS.sum() / seconds,
                WINDOW_PARTICLES_CULLED.sum() / seconds);
    }

    public static void reset() {
        BLOCK_ENTITY_CHECKS.reset();
        BLOCK_ENTITIES_CULLED.reset();
        ENTITY_CHECKS.reset();
        ENTITIES_CULLED.reset();
        PARTICLE_CHECKS.reset();
        PARTICLES_CULLED.reset();
        resetWindow();
        lastReportNanos = 0L;
    }

    private static void resetWindow() {
        windowStartNanos = System.nanoTime();
        WINDOW_BLOCK_ENTITY_CHECKS.reset();
        WINDOW_BLOCK_ENTITIES_CULLED.reset();
        WINDOW_ENTITY_CHECKS.reset();
        WINDOW_ENTITIES_CULLED.reset();
        WINDOW_PARTICLE_CHECKS.reset();
        WINDOW_PARTICLES_CULLED.reset();
    }

    public static void logSummaryIfDue(java.util.function.Consumer<String> logger) {
        if (!loggingEnabled) {
            return;
        }
        long now = System.nanoTime();
        if (lastReportNanos != 0L && now - lastReportNanos < REPORT_INTERVAL_NANOS) return;
        lastReportNanos = now;
        Snapshot snapshot = snapshot();
        logger.accept("Culling diagnostics: blockEntities="
                + snapshot.blockEntitiesCulled() + "/" + snapshot.blockEntityChecks()
                + ", entities=" + snapshot.entitiesCulled() + "/" + snapshot.entityChecks()
                + ", particles=" + snapshot.particlesCulled() + "/" + snapshot.particleChecks()
                + ", adaptivePressure=" + snapshot.adaptivePressurePercent() + "%");
        if (windowStartNanos == 0L) resetWindow();
        else if (now - windowStartNanos >= REPORT_INTERVAL_NANOS) {
            RateSnapshot rates = snapshotPerSecond();
            logger.accept("Culling window: blockEntities="
                    + WINDOW_BLOCK_ENTITIES_CULLED.sum() + "/" + WINDOW_BLOCK_ENTITY_CHECKS.sum()
                    + ", entities=" + WINDOW_ENTITIES_CULLED.sum() + "/" + WINDOW_ENTITY_CHECKS.sum()
                    + ", particles=" + WINDOW_PARTICLES_CULLED.sum() + "/" + WINDOW_PARTICLE_CHECKS.sum()
                    + ", ratesPerSecond=blockEntities:" + String.format(java.util.Locale.ROOT, "%.1f", rates.blockEntitiesCulledPerSecond())
                    + "/%.1f".formatted(rates.blockEntityChecksPerSecond())
                    + ", entities:" + String.format(java.util.Locale.ROOT, "%.1f", rates.entitiesCulledPerSecond())
                    + "/%.1f".formatted(rates.entityChecksPerSecond())
                    + ", particles:" + String.format(java.util.Locale.ROOT, "%.1f", rates.particlesCulledPerSecond())
                    + "/%.1f".formatted(rates.particleChecksPerSecond()));
            resetWindow();
        }
    }

    public record Snapshot(
            long blockEntityChecks, long blockEntitiesCulled,
            long entityChecks, long entitiesCulled,
            long particleChecks, long particlesCulled,
            int adaptivePressurePercent) {
    }

    public record RateSnapshot(
            double blockEntityChecksPerSecond,
            double blockEntitiesCulledPerSecond,
            double entityChecksPerSecond,
            double entitiesCulledPerSecond,
            double particleChecksPerSecond,
            double particlesCulledPerSecond) {
    }
}
