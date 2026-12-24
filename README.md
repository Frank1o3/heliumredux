# Helium Redux

Helium Redux is a Fabric performance mod for Minecraft 26.4. It combines client rendering optimizations with conservative server-side optimizations and integrates with Sodium when Sodium is present on the client.

## Current feature

- **Block entity distance culling:** uses Sodium's block-entity render predicate API when available, or Minecraft's block-entity render-state submission hook otherwise. Selected block entities are skipped beyond a configurable distance, with shorter limits for expensive portals, spawners, beacons, and conduits.
- **16-block region prechecks:** rejects entire distant entity regions before per-entity distance calculations, with no effect on close or gameplay-critical entities.
- **Ambient particle controls:** skips selected vanilla weather and ambient particle types before creating particle objects when they are distant or over the configured per-tick cap, with distance-based density reduction. Combat and other gameplay particles are left alone.
- **Adaptive render quality:** optional FPS feedback gradually increases distant ambient-particle reduction and shortens enabled entity and block-entity render distances below the target. The target follows the configured FPS cap and VSync refresh rate, with user-set maximum reductions.
- **Adaptive recovery safeguards:** adaptive pressure recovers more slowly than it increases, ignores stale frame samples after pauses or stalls, and exposes snapshot counters for culling diagnostics.
- **Frame and region caching:** camera state and distant 16-block region decisions are reused across entity hot paths. The bounded region cache uses on-demand primitive storage to avoid per-query key allocations.
- **Armor stand and nametag culling:** distant armor stands can be hidden with protected display states preserved, and normal nametags have an independent render distance.
- **Performance presets:** Vanilla, Balanced, and Low-end presets coordinate the existing render, particle, and adaptive-quality settings.
- **Entity detail culling:** distant living entity equipment and render layers can be skipped independently on an Entity Details Sodium page.
- **Separate diagnostics menu:** periodic culling logging can be enabled or disabled from a dedicated Diagnostics Sodium page.
- **Map and frame batching:** distant item-frame map submission can be suppressed independently from normal frame rendering.
- **Entity shadow culling:** distant entities can skip shadow extraction and shadow-piece generation.
- **Graphics capability reporting:** reads the active RenderPearl device's backend, device type, driver hints, enabled features, limits, and extensions. Optional draw tiers are based on reported capabilities, not GPU model names or API-version guesses.
- **Diagnostic rate snapshots:** cumulative and rolling per-second culling counts are available to diagnostics consumers and logged every 30 seconds.
- **Mob render distance:** skips rendering non-player living entities beyond a configurable radius. Living entities within eight blocks of the camera remain visible, and boss or custom-named entities are protected. This complements occlusion culling; it does not change entity simulation or player rendering. The setting is available in Sodium's options screen.
- **Dropped item render distance:** optional distance culling for item drops and experience orbs, useful in dense farms. It is disabled by default and only affects rendering.
- **Display entity render distance:** optional distance culling for block, item, and text display entities, item frames, and paintings. It is disabled by default so distant visual details remain visible unless the user opts in.
- **Projectile render distance:** optional distance culling for arrows, tridents, and other projectile entities. It is disabled by default and only affects rendering.
- **Vehicle render distance:** optional distance culling for boats and minecarts. It is disabled by default and only affects rendering.

Distance thresholds and feature toggles are stored in `config/heliumredux.json` through FranklyLib. When Sodium is installed, its settings screen exposes the supported options; without Sodium, the same settings remain available in the JSON file.

## Graphics backends and compatibility

Sodium is optional. Its public block-entity render-predicate API is isolated in an optional adapter and used only when Sodium is loaded. Without Sodium, Helium applies block-entity distance culling through Minecraft's `BlockEntityRenderDispatcher.submit` hook, alongside its other vanilla render hooks. This avoids making core rendering behavior depend on Sodium's classes or mixins.

On an initialized renderer, Helium Redux snapshots the public RenderPearl `DeviceInfo`: backend/device/vendor/driver strings, integrated/discrete device type, supported feature flags, limits, driver hints, and underlying extensions. Capability tiers describe **available operations**, not expected performance:

- **Baseline:** keep to the existing Minecraft-hook culling and particle controls; no optional GPU batching.
- **Multi-draw:** enabled as a reported tier only when the renderer reports usable direct multi-draw support.
- **Indirect batching:** reported only when multi-draw-indirect and draw-indirect are both enabled, the device limit allows more than one draw, and the renderer reports no known multi-draw-indirect issue.

These are conservative gates for future GPU batching; Helium Redux currently does not issue its own GPU draw batches or allocate GPU buffers. A high API version, vendor string, or device name alone never enables a path. RenderPearl does not currently expose numeric PCI IDs, a normalized API version, shader-language versions, descriptor-count limits, memory heaps, unified/shared-memory details, or a live memory budget through `DeviceInfo`. Its maximum allocation size is only a per-allocation limit; Helium Redux does not estimate GPU memory from system RAM.

Current entity, block-entity, particle, shadow, and layer distance controls are CPU-side checks around Minecraft render hooks and require no specific GPU feature or vendor. The standalone block-entity path operates at Minecraft's render-state submission hook; behavior with renderer replacements that bypass this dispatcher has not been verified.

[VulkanMod](https://github.com/xCollateral/VulkanMod) is a separate Vulkan renderer with its own chunk and shader pipelines. [Iris's current development source](https://github.com/IrisShaders/Iris/tree/26.3-new/common/src/main/java/net/irisshaders/iris) has a renderer abstraction and Vulkan-specific implementation, including renderer-internal Vulkan accessors and shader patching; this is not a general extension API for Helium Redux. Helium Redux does not depend on VulkanMod or Iris, patch their internals, supply replacement shaders, or claim that all of its render hooks work with those backends. Its backend information is diagnostic; renderer-specific optimizations remain disabled unless a public capability and integration path is available and tested. [Beryl](https://modrinth.com/mod/beryl) is the shader project documented by VulkanMod for that renderer.

Helium Redux uses Minecraft's existing chunk-rendering and GPU-resource pipeline rather than replacing it. No Helium Redux code currently changes chunk mesh generation, buffer uploads, shader compilation, or GPU memory allocation. Those paths belong to the active renderer (for example, Minecraft's native RenderPearl path, Sodium, or VulkanMod) and need renderer-specific profiling and integration before modification.

## Companion mods

Redux is intended to sit beside mods that handle other parts of the client. [Entity Culling](https://modrinth.com/mod/entityculling) handles occlusion-based entity and block-entity visibility; [More Culling](https://modrinth.com/mod/moreculling) handles additional block and model culling; [Sodium Extra](https://modrinth.com/mod/sodium-extra) exposes broader particle and visual controls; [Dynamic FPS](https://modrinth.com/mod/dynamic-fps) manages background and idle resource use. Redux adds configurable render distance limits for mobs, dropped items, item frames, and paintings alongside Sodium's block-entity render predicate and an ambient-only particle spawn filter.

These projects are suggested in Fabric metadata, not required dependencies. Redux keeps visual distance limits configurable and disables the less predictable projectile limit by default. Its block-entity culling uses the optional Sodium predicate when available and the standalone Minecraft dispatcher hook otherwise.

## Development

Minecraft, Fabric Loader, Fabric API, Java, FranklyLib, Sodium, and the Sodium API versions are centralized in `gradle.properties`. Settings persistence uses FranklyLib's JSON config holder. The build targets one Minecraft version at a time.

```sh
./gradlew build
./gradlew runClient
./gradlew runClient -PstandaloneClient
```

The `standaloneClient` Gradle property omits Sodium from the development runtime, allowing the vanilla-hook path to be tested independently.

## Attribution

Helium Redux is inspired by QBorder's Helium. The original Helium source is MIT licensed; its copyright and license notice are retained in this project. Redux's code is being implemented for the current Minecraft and Sodium APIs rather than porting the old mixin set wholesale.
