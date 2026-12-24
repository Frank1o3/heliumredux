# Iris 1.12.5 Vulkan compatibility: Haswell

## Finding

Iris `1.12.5+mc26.4.1` rejects this HD Graphics 4600 before shader-pack
compilation. The release artifact was inspected directly (SHA-1
`add77f9aecc9426eb8ed566d90115a2b88c672fa`); its Vulkan feature-set bytecode
matches the Iris source at commit
[`a396565`](https://github.com/IrisShaders/Iris/commit/a396565ebed5bf46c8156c64a720a7b0e5526dc6).

Iris adds two unconditional feature sets to Minecraft's required Vulkan
features. The four core properties below are grouped in Iris's `Iris rendering`
set (nested set name `Iris attachment blending`); the descriptor properties
are in `Iris descriptor heap`:

| Iris requirement | HD 4600 / Mesa 26.3.1 | Result |
|---|---:|---|
| `independentBlend` | supported | pass |
| `fragmentStoresAndAtomics` | supported | pass |
| `vertexPipelineStoresAndAtomics` | **unsupported** | **fail** |
| `shaderStorageImageWriteWithoutFormat` | supported | pass |
| `descriptorBindingSampledImageUpdateAfterBind` | **unsupported** | **fail** |
| `descriptorBindingStorageBufferUpdateAfterBind` | **unsupported** | **fail** |
| `descriptorBindingPartiallyBound` | **unsupported** | **fail** |
| `descriptorBindingUpdateUnusedWhilePending` | **unsupported** | **fail** |
| Storage-buffer and sampled-image dynamic indexing | supported | pass |

The four descriptor features are Vulkan 1.2 descriptor-indexing capabilities;
the device reports `descriptorIndexing = false`. Its Vulkan 1.2 API version
does not imply support for them. The device does support geometry and
tessellation shaders. Iris treats those, pipeline libraries, and several
shader numeric/storage features as optional and filters unsupported options.
The relevant pipeline-library extensions are absent, so that optional
optimization is unavailable. `VK_KHR_portability_subset` is also absent; its
conditional feature checks do not apply.

The two unconditional Iris feature sets require no device extensions. The
runtime rejection lists unsupported feature bits, not an extension, entry-point,
format, limit, or shader-compilation error.

Minecraft itself creates a native Vulkan device on this driver without Iris.
With Iris, Minecraft's `VulkanBackend.checkDeviceSuitability` checks Iris's
required-feature set while selecting a physical device and rejects it before
logical-device creation, shader compilation, or pipeline creation.

## Compatibility path

This cannot be fixed safely in Helium. Iris owns both the required-feature set
and descriptor-heap implementation, and no stable Iris extension point was
found to change device creation. A mixin that merely removes requirements
would still leave unsupported descriptor operations without an implementation.

An upstream Iris change should:

1. Make the descriptor heap an optional capability tier and provide a
   conventional descriptor-set path that does not update descriptors while
   they are in use. Shader packs relying on unbounded/non-uniform resource
   indexing must be rejected individually if that fallback cannot represent
   them.
2. Require `vertexPipelineStoresAndAtomics` only for pipelines whose vertex
   shaders actually write or perform atomics through storage resources.
   Reject only those incompatible packs/passes with a precise diagnostic.
3. Keep unsupported features disabled; do not fabricate feature bits or
   extension names.

These are Iris-side implementation changes, not a Helium fallback. Iris's
backend selector detects the backend chosen by Minecraft; it does not switch
backends itself. Minecraft's startup does fall back to OpenGL when Vulkan
device creation fails, as confirmed in the runtime check below.

## Helium decision and validation status

No Helium Vulkan workaround was added: the missing features are genuine
hardware/driver capabilities, not a Helium-owned optional path. The existing
block-entity distance culling remains the focused rendering-workload reduction
and continues to use the standalone Minecraft hook when Sodium is absent.
The native chunk staging-buffer retry remains an unmeasured candidate; changing
its synchronization without runtime evidence could trade CPU spinning for
retained mesh memory or altered upload timing.

## Runtime confirmation

On the same device, an isolated launch with Iris `1.12.5+mc26.4.1`, Sodium
`0.9.4+mc26.4`, and Helium reproduced the rejection. Minecraft logged all five
missing requirements from the table, followed by `Failed to create backend
Vulkan`. Minecraft then selected OpenGL 4.6; Iris initialized on OpenGL and
the client continued through resource loading. This confirms the feature-set
diagnosis and a working Minecraft OpenGL fallback. No shader pack was
selected, so this does not test Iris's Vulkan shader path.

A separate `-PstandaloneClient` launch had no Sodium mod loaded. Helium logged
that it was using standalone hooks, loaded a world, and ran on native Vulkan
with the HD 4600. No crash was observed. This was a smoke test, not a visual
inspection or controlled performance run.

A third launch with Sodium but no Iris also loaded a temporary world on native
Vulkan. Helium registered its Sodium API handler; a later diagnostics snapshot
recorded 13 of 13 block-entity culling decisions as culled. This confirms the
Sodium hook executes, but does not establish a frame-time benefit or visual
correctness for the culled entities.

The device feature evidence comes from `vulkaninfo` on Intel PCI
`8086:0412`, Vulkan API `1.2.363`, Mesa `26.3.1`. No comparable no-Helium,
standalone, or Sodium frame-time distribution was collected; p50/p95, CPU/GPU
utilization, rebuild rates, upload counts, and visual correctness remain
unmeasured. The staging-buffer retry is still only a source-identified
candidate, not a demonstrated bottleneck.
