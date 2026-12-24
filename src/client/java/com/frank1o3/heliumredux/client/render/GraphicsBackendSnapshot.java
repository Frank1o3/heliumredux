package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.render.GraphicsCapabilityTier;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.device.DeviceFeatures;
import com.mojang.renderpearl.api.device.DeviceInfo;
import com.mojang.renderpearl.api.device.DeviceLimits;
import com.mojang.renderpearl.api.device.DeviceType;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.device.HintsAndWorkarounds;

import java.util.Set;

/** Read-only graphics capabilities exposed by Minecraft's public RenderPearl API. */
public final class GraphicsBackendSnapshot {
    public enum Backend {
        VULKAN,
        OPENGL,
        UNKNOWN
    }

    private static volatile GraphicsBackendSnapshot current = unknown();
    private static GpuDevice currentDevice;

    private final Backend backend;
    private final String backendName;
    private final String backendDescription;
    private final String deviceName;
    private final String vendorName;
    private final String driverInfo;
    private final DeviceType deviceType;
    private final boolean zeroToOneDepth;
    private final float timestampPeriod;
    private final int maxAnisotropy;
    private final int minUniformOffsetAlignment;
    private final int maxTextureSize;
    private final int maxMultiDrawDirectInterleavedDrawCount;
    private final int maxDrawIndirectDrawCount;
    private final int maxTexelBufferElements;
    private final long maxMemoryAllocationSize;
    private final Set<String> underlyingExtensions;
    private final boolean dxgiSurface;
    private final boolean wireframeAvailable;
    private final boolean shaderDrawParameters;
    private final boolean multiDrawDirect;
    private final boolean multiDrawIndirectReported;
    private final boolean multiDrawIndirect;
    private final boolean drawIndirect;
    private final boolean nonZeroFirstInstance;
    private final boolean persistentMapping;
    private final boolean writeToBufferIsSlow;
    private final boolean anisotropyHasKnownIssues;
    private final boolean explicitDepthRequired;
    private final boolean multiDrawIndirectHasKnownIssues;
    private final GraphicsCapabilityTier capabilityTier;

    private GraphicsBackendSnapshot(
            Backend backend,
            String backendName,
            String backendDescription,
            String deviceName,
            String vendorName,
            String driverInfo,
            DeviceType deviceType,
            boolean zeroToOneDepth,
            float timestampPeriod,
            int maxAnisotropy,
            int minUniformOffsetAlignment,
            int maxTextureSize,
            int maxMultiDrawDirectInterleavedDrawCount,
            int maxDrawIndirectDrawCount,
            int maxTexelBufferElements,
            long maxMemoryAllocationSize,
            Set<String> underlyingExtensions,
            boolean dxgiSurface,
            boolean wireframeAvailable,
            boolean shaderDrawParameters,
            boolean multiDrawDirect,
            boolean multiDrawIndirectReported,
            boolean multiDrawIndirect,
            boolean drawIndirect,
            boolean nonZeroFirstInstance,
            boolean persistentMapping,
            boolean writeToBufferIsSlow,
            boolean anisotropyHasKnownIssues,
            boolean explicitDepthRequired,
            boolean multiDrawIndirectHasKnownIssues,
            GraphicsCapabilityTier capabilityTier
    ) {
        this.backend = backend;
        this.backendName = backendName;
        this.backendDescription = backendDescription;
        this.deviceName = deviceName;
        this.vendorName = vendorName;
        this.driverInfo = driverInfo;
        this.deviceType = deviceType;
        this.zeroToOneDepth = zeroToOneDepth;
        this.timestampPeriod = timestampPeriod;
        this.maxAnisotropy = maxAnisotropy;
        this.minUniformOffsetAlignment = minUniformOffsetAlignment;
        this.maxTextureSize = maxTextureSize;
        this.maxMultiDrawDirectInterleavedDrawCount = maxMultiDrawDirectInterleavedDrawCount;
        this.maxDrawIndirectDrawCount = maxDrawIndirectDrawCount;
        this.maxTexelBufferElements = maxTexelBufferElements;
        this.maxMemoryAllocationSize = maxMemoryAllocationSize;
        this.underlyingExtensions = Set.copyOf(underlyingExtensions);
        this.dxgiSurface = dxgiSurface;
        this.wireframeAvailable = wireframeAvailable;
        this.shaderDrawParameters = shaderDrawParameters;
        this.multiDrawDirect = multiDrawDirect;
        this.multiDrawIndirectReported = multiDrawIndirectReported;
        this.multiDrawIndirect = multiDrawIndirect;
        this.drawIndirect = drawIndirect;
        this.nonZeroFirstInstance = nonZeroFirstInstance;
        this.persistentMapping = persistentMapping;
        this.writeToBufferIsSlow = writeToBufferIsSlow;
        this.anisotropyHasKnownIssues = anisotropyHasKnownIssues;
        this.explicitDepthRequired = explicitDepthRequired;
        this.multiDrawIndirectHasKnownIssues = multiDrawIndirectHasKnownIssues;
        this.capabilityTier = capabilityTier;
    }

    public static GraphicsBackendSnapshot get() {
        return current;
    }

    public static synchronized void refresh() {
        GpuDevice device = RenderSystem.tryGetDevice();
        if (device == null) {
            if (currentDevice != null || current.backend() != Backend.UNKNOWN) {
                current = unknown();
            }
            currentDevice = null;
            return;
        }
        if (device == currentDevice) {
            return;
        }

        current = from(device.getDeviceInfo(), RenderSystem.getBackendDescription(),
                RenderSystem.isWireframeAvailable());
        currentDevice = device;
    }

    static GraphicsBackendSnapshot from(DeviceInfo info, String description, boolean wireframeAvailable) {
        DeviceFeatures features = info.features();
        DeviceLimits limits = info.limits();
        HintsAndWorkarounds hints = info.hintsAndWorkarounds();

        boolean indirectHasKnownIssues = hints != null && hints.multiDrawIndirectHasKnownIssues();
        boolean indirectReported = features.multiDrawIndirect();
        boolean indirectAvailable = indirectReported
                && features.drawIndirect()
                && limits.maxDrawIndirectDrawCount() > 0
                && !indirectHasKnownIssues;
        boolean directAvailable = features.multiDrawDirectSeparate()
                || (features.multiDrawDirectInterleaved()
                && limits.maxMultiDrawDirectInterleavedDrawCount() > 1);
        GraphicsCapabilityTier tier = GraphicsCapabilityTier.from(
                features.multiDrawDirectInterleaved(),
                features.multiDrawDirectSeparate(),
                limits.maxMultiDrawDirectInterleavedDrawCount(),
                indirectReported,
                features.drawIndirect(),
                limits.maxDrawIndirectDrawCount(),
                indirectHasKnownIssues);

        String backendName = orEmpty(info.backendName());
        String backendDescription = orEmpty(description);
        return new GraphicsBackendSnapshot(
                classify(backendName, backendDescription),
                backendName,
                backendDescription,
                first(info.name(), backendDescription),
                orEmpty(info.vendorName()),
                orEmpty(info.driverInfo()),
                info.type() == null ? DeviceType.OTHER : info.type(),
                info.isZZeroToOne(),
                info.timestampPeriod(),
                limits.maxAnisotropy(),
                limits.minUniformOffsetAlignment(),
                limits.maxTextureSize(),
                limits.maxMultiDrawDirectInterleavedDrawCount(),
                limits.maxDrawIndirectDrawCount(),
                limits.maxTexelBufferElements(),
                limits.maxMemoryAllocationSize(),
                info.underlyingExtensions(),
                features.dxgiSurface(),
                wireframeAvailable && features.wireframeFillMode(),
                features.shaderDrawParameters(),
                directAvailable,
                indirectReported,
                indirectAvailable,
                features.drawIndirect(),
                features.nonZeroFirstInstance(),
                features.persistentMapping(),
                hints != null && hints.writeToBufferIsSlow(),
                hints != null && hints.anisotropyHasKnownIssues(),
                hints != null && hints.isExplicitDepthRequired(),
                indirectHasKnownIssues,
                tier);
    }

    public Backend backend() {
        return backend;
    }

    public String backendName() {
        return backendName;
    }

    public String backendDescription() {
        return backendDescription;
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

    public DeviceType deviceType() {
        return deviceType;
    }

    public float timestampPeriod() {
        return timestampPeriod;
    }

    public int maxAnisotropy() {
        return maxAnisotropy;
    }

    public int minUniformOffsetAlignment() {
        return minUniformOffsetAlignment;
    }

    public int maxTextureSize() {
        return maxTextureSize;
    }

    public int maxMultiDrawDirectInterleavedDrawCount() {
        return maxMultiDrawDirectInterleavedDrawCount;
    }

    public int maxDrawIndirectDrawCount() {
        return maxDrawIndirectDrawCount;
    }

    public int maxTexelBufferElements() {
        return maxTexelBufferElements;
    }

    /** Maximum size for a single allocation, not currently available memory or a budget. */
    public long maxMemoryAllocationSize() {
        return maxMemoryAllocationSize;
    }

    public Set<String> underlyingExtensions() {
        return underlyingExtensions;
    }

    public boolean multidrawIndirect() {
        return multiDrawIndirect;
    }

    public boolean dxgiSurface() {
        return dxgiSurface;
    }

    public boolean multiDrawIndirectReported() {
        return multiDrawIndirectReported;
    }

    public boolean multiDrawDirect() {
        return multiDrawDirect;
    }

    public boolean drawIndirect() {
        return drawIndirect;
    }

    public boolean nonZeroFirstInstance() {
        return nonZeroFirstInstance;
    }

    public boolean shaderDrawParameters() {
        return shaderDrawParameters;
    }

    public boolean persistentMapping() {
        return persistentMapping;
    }

    public boolean wireframeAvailable() {
        return wireframeAvailable;
    }

    public boolean writeToBufferIsSlow() {
        return writeToBufferIsSlow;
    }

    public boolean anisotropyHasKnownIssues() {
        return anisotropyHasKnownIssues;
    }

    public boolean explicitDepthRequired() {
        return explicitDepthRequired;
    }

    public boolean multiDrawIndirectHasKnownIssues() {
        return multiDrawIndirectHasKnownIssues;
    }

    public GraphicsCapabilityTier capabilityTier() {
        return capabilityTier;
    }

    public String summary() {
        return backend + " api=" + backendName
                + " description=" + backendDescription
                + " device=" + deviceName
                + " vendor=" + vendorName
                + " type=" + deviceType
                + " driver=" + driverInfo
                + " depthRangeZeroToOne=" + zeroToOneDepth
                + " tier=" + capabilityTier
                + " features={dxgiSurface=" + dxgiSurface
                + ",wireframe=" + wireframeAvailable
                + ",shaderDrawParameters=" + shaderDrawParameters
                + ",multiDrawDirect=" + multiDrawDirect
                + ",multiDrawIndirectReported=" + multiDrawIndirectReported
                + ",multiDrawIndirectUsable=" + multiDrawIndirect
                + ",drawIndirect=" + drawIndirect
                + ",nonZeroFirstInstance=" + nonZeroFirstInstance
                + ",persistentMapping=" + persistentMapping
                + ",hints=" + hintsSummary() + "}"
                + " limits={maxAnisotropy=" + maxAnisotropy
                + ",minUniformOffsetAlignment=" + minUniformOffsetAlignment
                + ",maxTextureSize=" + maxTextureSize
                + ",maxMultiDrawDirectInterleavedDrawCount=" + maxMultiDrawDirectInterleavedDrawCount
                + ",maxDrawIndirectDrawCount=" + maxDrawIndirectDrawCount
                + ",maxTexelBufferElements=" + maxTexelBufferElements
                + ",maxSingleAllocationBytes=" + maxMemoryAllocationSize
                + ",timestampPeriod=" + timestampPeriod + "}"
                + " extensions=" + underlyingExtensions.stream().sorted().toList();
    }

    private String hintsSummary() {
        return "writeToBufferIsSlow:" + writeToBufferIsSlow
                + ",anisotropyHasKnownIssues:" + anisotropyHasKnownIssues
                + ",explicitDepthRequired:" + explicitDepthRequired
                + ",multiDrawIndirectHasKnownIssues:" + multiDrawIndirectHasKnownIssues;
    }

    private static Backend classify(String backendName, String description) {
        String combined = (orEmpty(backendName) + " " + orEmpty(description)).toLowerCase(java.util.Locale.ROOT);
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
                "",
                "",
                "Unavailable",
                "",
                "",
                DeviceType.OTHER,
                false,
                0.0F,
                0,
                0,
                0,
                0,
                0,
                0,
                0L,
                Set.of(),
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                false,
                GraphicsCapabilityTier.BASELINE);
    }

    private static String first(String first, String second) {
        return first != null && !first.isBlank() ? first : orEmpty(second);
    }

    private static String orEmpty(String value) {
        return value == null ? "" : value;
    }
}
