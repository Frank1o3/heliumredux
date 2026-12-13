# Helium Redux

Helium Redux is a Fabric performance mod for Minecraft 26.4. It combines client rendering optimizations with conservative server-side optimizations and integrates with Sodium when Sodium is present on the client.

## Current feature

- **Block entity distance culling:** uses Sodium's block entity render predicate API to skip selected block entity renderers beyond a configurable distance, with shorter limits for expensive portals, spawners, beacons, and conduits. The setting is available in Sodium's options screen.
- **16-block region prechecks:** rejects entire distant entity regions before per-entity distance calculations, with no effect on close or gameplay-critical entities.
- **Ambient particle controls:** skips selected vanilla weather and ambient particle types before creating particle objects when they are distant or over the configured per-tick cap, with distance-based density reduction. Combat and other gameplay particles are left alone.
- **Adaptive render quality:** optional FPS feedback gradually increases distant ambient-particle reduction and shortens enabled entity and block-entity render distances below the target. The target follows the configured FPS cap and VSync refresh rate, with user-set maximum reductions.
- **Adaptive recovery safeguards:** adaptive pressure recovers more slowly than it increases, ignores stale frame samples after pauses or stalls, and exposes snapshot counters for culling diagnostics.
- **Frame and region caching:** camera state and distant 16-block region decisions are reused across entity and renderer hot paths.
- **Armor stand and nametag culling:** distant armor stands can be hidden with protected display states preserved, and normal nametags have an independent render distance.
- **Performance presets:** Vanilla, Balanced, and Low-end presets coordinate the existing render, particle, and adaptive-quality settings.
- **Entity detail culling:** distant living entity equipment and render layers can be skipped independently on an Entity Details Sodium page.
- **Separate diagnostics menu:** periodic culling logging can be enabled or disabled from a dedicated Diagnostics Sodium page.
- **Map and frame batching:** distant item-frame map submission can be suppressed independently from normal frame rendering.
- **Entity shadow culling:** distant entities can skip shadow extraction and shadow-piece generation.
- **Graphics backend foundation:** detects Vulkan or OpenGL through Minecraft's public RenderPearl API, reports GPU capabilities, and applies backend-aware adaptive recovery without patching renderer internals.
- **Diagnostic rate snapshots:** cumulative and rolling per-second culling counts are available to diagnostics consumers and logged every 30 seconds.
- **Mob render distance:** skips rendering non-player living entities beyond a configurable radius. Living entities within eight blocks of the camera remain visible, and boss or custom-named entities are protected. This complements occlusion culling; it does not change entity simulation or player rendering. The setting is available in Sodium's options screen.
- **Dropped item render distance:** optional distance culling for item drops and experience orbs, useful in dense farms. It is disabled by default and only affects rendering.
- **Display entity render distance:** optional distance culling for block, item, and text display entities, item frames, and paintings. It is disabled by default so distant visual details remain visible unless the user opts in.
- **Projectile render distance:** optional distance culling for arrows, tridents, and other projectile entities. It is disabled by default and only affects rendering.
- **Vehicle render distance:** optional distance culling for boats and minecarts. It is disabled by default and only affects rendering.

Distance thresholds and feature toggles are available in Sodium's settings and stored in `config/heliumredux.json` through FranklyLib.

## Companion mods

Redux is intended to sit beside mods that handle other parts of the client. [Entity Culling](https://modrinth.com/mod/entityculling) handles occlusion-based entity and block-entity visibility; [More Culling](https://modrinth.com/mod/moreculling) handles additional block and model culling; [Sodium Extra](https://modrinth.com/mod/sodium-extra) exposes broader particle and visual controls; [Dynamic FPS](https://modrinth.com/mod/dynamic-fps) manages background and idle resource use. Redux adds configurable render distance limits for mobs, dropped items, item frames, and paintings alongside Sodium's block-entity render predicate and an ambient-only particle spawn filter.

These projects are suggested in Fabric metadata, not required dependencies. Redux keeps visual distance limits configurable and disables the less predictable projectile limit by default.

## Development

Minecraft, Fabric Loader, Fabric API, Java, FranklyLib, Sodium, and the Sodium API versions are centralized in `gradle.properties`. Settings persistence uses FranklyLib's JSON config holder. The build targets one Minecraft version at a time.

```sh
./gradlew build
./gradlew runClient
```

## Attribution

Helium Redux is inspired by QBorder's Helium. The original Helium source is MIT licensed; its copyright and license notice are retained in this project. Redux's code is being implemented for the current Minecraft and Sodium APIs rather than porting the old mixin set wholesale.
