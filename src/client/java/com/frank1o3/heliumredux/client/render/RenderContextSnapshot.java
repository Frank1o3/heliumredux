package com.frank1o3.heliumredux.client.render;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/** Per-frame camera snapshot used by entity, block entity, and particle hot paths. */
public final class RenderContextSnapshot {
    private static volatile Vec3 cameraPosition = Vec3.ZERO;
    private static volatile boolean hasCamera;

    private RenderContextSnapshot() {
    }

    public static void refresh() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            cameraPosition = Vec3.ZERO;
            hasCamera = false;
            return;
        }
        cameraPosition = client.gameRenderer.mainCamera().position();
        hasCamera = true;
    }

    public static Vec3 cameraPosition() {
        Vec3 position = cameraPosition;
        if (!hasCamera) {
            refresh();
            position = cameraPosition;
        }
        return position;
    }

    public static boolean hasCamera() {
        return hasCamera;
    }

    public static void clear() {
        cameraPosition = Vec3.ZERO;
        hasCamera = false;
    }
}
