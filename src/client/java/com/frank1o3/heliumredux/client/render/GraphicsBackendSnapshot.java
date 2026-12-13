package com.frank1o3.heliumredux.client.render;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.GpuDevice;

/** Read-only graphics backend capability snapshot using Minecraft's public RenderPearl API. */
public final class GraphicsBackendSnapshot {
    public enum Backend {
        VULKAN,
        OPENGL,
        UNKNOWN
    }

    private static volatile GraphicsBackendSnapshot current = unknown();

    private final Backend backend;
    private final String deviceName;
    private final String vendorName;
    private final String driverInfo;
    private final boolean multidrawIndirect;
    private final boolean wireframeAvailable;

    private GraphicsBackendSnapshot(
            Backend backend,
            String deviceName,
            String vendorName,
            String driverInfo,
            boolean multidrawIndirect,
            boolean wireframeAvailable
    ) {
        this.backend = backend;
        this.deviceName = deviceName;
        this.vendorName = vendorName;
        this.driverInfo = driverInfo;
        this.multidrawIndirect = multidrawIndirect;
        this.wireframeAvailable = wireframeAvailable;
    }

    public static GraphicsBackendSnapshot get() {
        refresh();
        return current;
    }

    public static synchronized void refresh() {
        GpuDevice device = RenderSystem.tryGetDevice();
        if (device == null) {
            current = unknown();
            return;
        }

        DeviceInfo info = device.getDeviceInfo();
        String backendName = info.backendName();
        String description = RenderSystem.getBackendDescription();
        Backend backend = classify(backendName, description);
        current = new GraphicsBackendSnapshot(
                backend,
                first(info.name(), description),
                orEmpty(info.vendorName()),
                orEmpty(info.driverInfo()),
                RenderSystem.isMultidrawIndirectAvailable(),
                RenderSystem.isWireframeAvailable()
        );
    }

    public Backend backend() {
        return backend;
    }

    public String deviceName() {
        return deviceName;
    }

    public String vendorName() {
        return vendorName;
    }

    public String driverInfo() {
        return driverInfo;
    }

    public boolean multidrawIndirect() {
        return multidrawIndirect;
    }

    public boolean wireframeAvailable() {
        return wireframeAvailable;
    }

    public String summary() {
        return backend + " device=" + deviceName
                + " vendor=" + vendorName
                + " multidrawIndirect=" + multidrawIndirect;
    }

    private static Backend classify(String backendName, String description) {
        String combined = (orEmpty(backendName) + " " + orEmpty(description)).toLowerCase();
        if (combined.contains("vulkan")) {
            return Backend.VULKAN;
        }
        if (combined.contains("opengl") || combined.contains("gl ")) {
            return Backend.OPENGL;
        }
        return Backend.UNKNOWN;
    }

    private static GraphicsBackendSnapshot unknown() {
        return new GraphicsBackendSnapshot(
                Backend.UNKNOWN,
                "Unavailable",
                "",
                "",
                false,
                false
        );
    }

    private static String first(String first, String second) {
        if (!first.isBlank()) {
            return first;
        }
        return orEmpty(second);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
