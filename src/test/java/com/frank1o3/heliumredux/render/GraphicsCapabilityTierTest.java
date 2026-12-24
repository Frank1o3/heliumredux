package com.frank1o3.heliumredux.render;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public final class GraphicsCapabilityTierTest {

    @Test
    public void missingFeatureFlagsKeepTheCompatibilityTier() {
        GraphicsCapabilityTier tier = GraphicsCapabilityTier.from(
                false, false, 0,
                false, false, 0,
                false);

        assertEquals(GraphicsCapabilityTier.BASELINE, tier);
    }

    @Test
    public void exposesDirectMultiDrawOnlyWhenTheRendererReportsIt() {
        assertEquals(GraphicsCapabilityTier.BASELINE, GraphicsCapabilityTier.from(
                true, false, 1,
                false, false, 0,
                false));
        assertEquals(GraphicsCapabilityTier.MULTI_DRAW, GraphicsCapabilityTier.from(
                true, false, 2,
                false, false, 0,
                false));
        assertEquals(GraphicsCapabilityTier.MULTI_DRAW, GraphicsCapabilityTier.from(
                false, true, 0,
                false, false, 0,
                false));
    }

    @Test
    public void requiresIndirectFeatureLimitsAndNoKnownDriverWorkaround() {
        assertEquals(GraphicsCapabilityTier.BASELINE, GraphicsCapabilityTier.from(
                false, false, 0,
                true, true, 1,
                false));
        assertEquals(GraphicsCapabilityTier.BASELINE, GraphicsCapabilityTier.from(
                false, false, 0,
                true, false, 8,
                false));
        assertEquals(GraphicsCapabilityTier.BASELINE, GraphicsCapabilityTier.from(
                false, false, 0,
                true, true, 8,
                true));
        assertEquals(GraphicsCapabilityTier.INDIRECT_BATCHING, GraphicsCapabilityTier.from(
                false, false, 0,
                true, true, 8,
                false));
    }
}
