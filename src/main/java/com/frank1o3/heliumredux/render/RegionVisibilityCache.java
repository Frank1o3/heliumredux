package com.frank1o3.heliumredux.render;

import java.util.Arrays;

/** Reuses region distance checks without allocating a key for each entity query. */
public final class RegionVisibilityCache {
    private static final int INITIAL_CAPACITY = 64;
    private static final int MAX_CAPACITY = 4096;

    private int[] regionXs = new int[INITIAL_CAPACITY];
    private int[] regionZs = new int[INITIAL_CAPACITY];
    private long[] distanceKeys = new long[INITIAL_CAPACITY];
    private byte[] values = new byte[INITIAL_CAPACITY];
    private int size;
    private long cachedFrame = Long.MIN_VALUE;

    public boolean isEntirelyBeyond(
            int regionX,
            int regionZ,
            double cameraX,
            double cameraZ,
            double maxDistanceSquared,
            long frameId
    ) {
        if (cachedFrame != frameId) {
            clear();
            cachedFrame = frameId;
        }

        long distanceKey = Double.doubleToLongBits(maxDistanceSquared);
        int start = hash(regionX, regionZ, distanceKey) & (values.length - 1);
        int slot = start;
        for (int probes = 0; probes < values.length; probes++) {
            byte cached = values[slot];
            if (cached == 0) {
                if (size >= values.length * 3 / 4) {
                    if (values.length < MAX_CAPACITY) {
                        grow();
                        return isEntirelyBeyond(regionX, regionZ, cameraX, cameraZ,
                                maxDistanceSquared, frameId);
                    }
                    clear();
                    return store(start, regionX, regionZ, distanceKey,
                            isBeyond(regionX, regionZ, cameraX, cameraZ, maxDistanceSquared));
                }
                return store(slot, regionX, regionZ, distanceKey,
                        isBeyond(regionX, regionZ, cameraX, cameraZ, maxDistanceSquared));
            }
            if (regionXs[slot] == regionX
                    && regionZs[slot] == regionZ
                    && distanceKeys[slot] == distanceKey) {
                return cached == 2;
            }
            slot = (slot + 1) & (values.length - 1);
        }

        clear();
        return store(start, regionX, regionZ, distanceKey,
                isBeyond(regionX, regionZ, cameraX, cameraZ, maxDistanceSquared));
    }

    private boolean store(int slot, int regionX, int regionZ, long distanceKey, boolean beyond) {
        regionXs[slot] = regionX;
        regionZs[slot] = regionZ;
        distanceKeys[slot] = distanceKey;
        values[slot] = beyond ? (byte) 2 : (byte) 1;
        size++;
        return beyond;
    }

    private void clear() {
        Arrays.fill(values, (byte) 0);
        size = 0;
    }

    private void grow() {
        int[] oldRegionXs = regionXs;
        int[] oldRegionZs = regionZs;
        long[] oldDistanceKeys = distanceKeys;
        byte[] oldValues = values;
        int newCapacity = Math.min(oldValues.length * 2, MAX_CAPACITY);

        regionXs = new int[newCapacity];
        regionZs = new int[newCapacity];
        distanceKeys = new long[newCapacity];
        values = new byte[newCapacity];
        size = 0;

        for (int oldSlot = 0; oldSlot < oldValues.length; oldSlot++) {
            byte value = oldValues[oldSlot];
            if (value == 0) {
                continue;
            }
            int slot = hash(oldRegionXs[oldSlot], oldRegionZs[oldSlot], oldDistanceKeys[oldSlot])
                    & (newCapacity - 1);
            while (values[slot] != 0) {
                slot = (slot + 1) & (newCapacity - 1);
            }
            regionXs[slot] = oldRegionXs[oldSlot];
            regionZs[slot] = oldRegionZs[oldSlot];
            distanceKeys[slot] = oldDistanceKeys[oldSlot];
            values[slot] = value;
            size++;
        }
    }

    private static boolean isBeyond(int regionX, int regionZ, double cameraX,
                                    double cameraZ, double maxDistanceSquared) {
        double regionMinX = regionX * 16.0;
        double regionMinZ = regionZ * 16.0;
        double closestX = Math.max(regionMinX - cameraX, 0.0);
        closestX = Math.max(closestX, cameraX - (regionMinX + 16.0));
        double closestZ = Math.max(regionMinZ - cameraZ, 0.0);
        closestZ = Math.max(closestZ, cameraZ - (regionMinZ + 16.0));
        return closestX * closestX + closestZ * closestZ > maxDistanceSquared;
    }

    private static int hash(int regionX, int regionZ, long distanceKey) {
        long hash = distanceKey ^ ((long) regionX << 32) ^ (regionZ & 0xffffffffL);
        hash ^= hash >>> 30;
        hash *= 0xbf58476d1ce4e5b9L;
        hash ^= hash >>> 27;
        hash *= 0x94d049bb133111ebL;
        hash ^= hash >>> 31;
        return (int) hash;
    }
}
