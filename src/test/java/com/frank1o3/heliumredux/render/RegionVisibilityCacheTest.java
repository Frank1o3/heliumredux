package com.frank1o3.heliumredux.render;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class RegionVisibilityCacheTest {

    @Test
    public void recalculatesWhenTheCameraMovesBetweenFramesWithinTheSameRegion() {
        RegionVisibilityCache cache = new RegionVisibilityCache();

        assertTrue(cache.isEntirelyBeyond(1, 0, 0.1, 0.1, 100.0, 1));
        assertFalse(cache.isEntirelyBeyond(1, 0, 15.9, 0.1, 100.0, 2));
    }

    @Test
    public void separatesDistanceThresholdsWithinTheSameFrame() {
        RegionVisibilityCache cache = new RegionVisibilityCache();

        assertTrue(cache.isEntirelyBeyond(2, 0, 0.0, 0.0, 256.0, 4));
        assertTrue(cache.isEntirelyBeyond(2, 0, 0.0, 0.0, 256.0, 4));
        assertFalse(cache.isEntirelyBeyond(2, 0, 0.0, 0.0, 1024.0, 4));
    }

    @Test
    public void remainsCorrectWhenTheFixedTableFillsAndTurnsOver() {
        RegionVisibilityCache cache = new RegionVisibilityCache();

        for (int regionX = 100; regionX < 4196; regionX++) {
            assertTrue(cache.isEntirelyBeyond(regionX, 0, 0.0, 0.0, 1.0, 1));
        }

        assertFalse(cache.isEntirelyBeyond(0, 0, 0.0, 0.0, 1.0, 1));
        assertTrue(cache.isEntirelyBeyond(4196, 0, 0.0, 0.0, 1.0, 1));
    }
}
