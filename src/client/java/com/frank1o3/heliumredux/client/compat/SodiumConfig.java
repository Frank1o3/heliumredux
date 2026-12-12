package com.frank1o3.heliumredux.client.compat;

import com.frank1o3.heliumredux.client.HeliumReduxClient;
import com.frank1o3.heliumredux.client.config.ReduxConfig;
import com.frank1o3.heliumredux.client.render.ParticleSettingsSnapshot;
import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import net.caffeinemc.mods.sodium.api.config.ConfigEntryPoint;
import net.caffeinemc.mods.sodium.api.config.StorageEventHandler;
import net.caffeinemc.mods.sodium.api.config.option.OptionImpact;
import net.caffeinemc.mods.sodium.api.config.structure.BooleanOptionBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ConfigBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.IntegerOptionBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.ModOptionsBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionGroupBuilder;
import net.caffeinemc.mods.sodium.api.config.structure.OptionPageBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public final class SodiumConfig implements ConfigEntryPoint {
    @Override
    public void registerConfigLate(ConfigBuilder builder) {
        ReduxConfig config = ReduxConfig.get();
        StorageEventHandler storage = ReduxConfig::save;

        ModOptionsBuilder mod = builder.registerModOptions(HeliumReduxClient.MOD_ID);
        mod.setName("Helium Redux");

        OptionPageBuilder page = builder.createOptionPage();
        page.setName(Component.translatable("heliumredux.options.rendering"));

        OptionGroupBuilder group = builder.createOptionGroup();
        group.setName(Component.translatable("heliumredux.options.block_entities"));

        BooleanOptionBuilder enabled = builder.createBooleanOption(id("block_entity_culling"));
        enabled.setName(Component.translatable("heliumredux.option.block_entity_culling"));
        enabled.setTooltip(Component.translatable("heliumredux.option.block_entity_culling.tooltip"));
        enabled.setImpact(OptionImpact.MEDIUM);
        enabled.setDefaultValue(true);
        enabled.setStorageHandler(storage);
        enabled.setBinding(value -> {
                    config.blockEntityDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.blockEntityDistanceCulling);
        group.addOption(enabled);

        IntegerOptionBuilder distance = builder.createIntegerOption(id("block_entity_render_distance"));
        distance.setName(Component.translatable("heliumredux.option.block_entity_render_distance"));
        distance.setTooltip(Component.translatable("heliumredux.option.block_entity_render_distance.tooltip"));
        distance.setImpact(OptionImpact.LOW);
        distance.setDefaultValue(48);
        distance.setRange(8, 256, 8);
        distance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        distance.setStorageHandler(storage);
        distance.setBinding(value -> {
                    config.blockEntityRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.blockEntityRenderDistance);
        group.addOption(distance);

        IntegerOptionBuilder expensive = builder.createIntegerOption(id("expensive_block_entity_distance"));
        expensive.setName(Component.translatable("heliumredux.option.expensive_block_entity_distance"));
        expensive.setTooltip(Component.translatable("heliumredux.option.expensive_block_entity_distance.tooltip"));
        expensive.setImpact(OptionImpact.LOW);
        expensive.setDefaultValue(75);
        expensive.setRange(50, 100, 5);
        expensive.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        expensive.setStorageHandler(storage);
        expensive.setBinding(value -> {
                    config.expensiveBlockEntityDistancePercent = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.expensiveBlockEntityDistancePercent);
        group.addOption(expensive);

        IntegerOptionBuilder animated = builder.createIntegerOption(id("animated_block_entity_distance"));
        animated.setName(Component.translatable("heliumredux.option.animated_block_entity_distance"));
        animated.setTooltip(Component.translatable("heliumredux.option.animated_block_entity_distance.tooltip"));
        animated.setImpact(OptionImpact.LOW);
        animated.setDefaultValue(90);
        animated.setRange(50, 100, 5);
        animated.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        animated.setStorageHandler(storage);
        animated.setBinding(value -> {
                    config.animatedBlockEntityDistancePercent = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.animatedBlockEntityDistancePercent);
        group.addOption(animated);

        IntegerOptionBuilder decorative = builder.createIntegerOption(id("decorative_block_entity_distance"));
        decorative.setName(Component.translatable("heliumredux.option.decorative_block_entity_distance"));
        decorative.setTooltip(Component.translatable("heliumredux.option.decorative_block_entity_distance.tooltip"));
        decorative.setImpact(OptionImpact.LOW);
        decorative.setDefaultValue(100);
        decorative.setRange(50, 100, 5);
        decorative.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        decorative.setStorageHandler(storage);
        decorative.setBinding(value -> {
                    config.decorativeBlockEntityDistancePercent = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.decorativeBlockEntityDistancePercent);
        group.addOption(decorative);

        page.addOptionGroup(group);

        OptionGroupBuilder particles = builder.createOptionGroup();
        particles.setName(Component.translatable("heliumredux.options.particles"));

        BooleanOptionBuilder ambientCulling = builder.createBooleanOption(id("ambient_particle_culling"));
        ambientCulling.setName(Component.translatable("heliumredux.option.ambient_particle_culling"));
        ambientCulling.setTooltip(Component.translatable("heliumredux.option.ambient_particle_culling.tooltip"));
        ambientCulling.setImpact(OptionImpact.LOW);
        ambientCulling.setDefaultValue(true);
        ambientCulling.setStorageHandler(storage);
        ambientCulling.setBinding(value -> {
                    config.ambientParticleCulling = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleCulling);
        particles.addOption(ambientCulling);

        IntegerOptionBuilder particleDistance = builder.createIntegerOption(id("ambient_particle_distance"));
        particleDistance.setName(Component.translatable("heliumredux.option.ambient_particle_distance"));
        particleDistance.setTooltip(Component.translatable("heliumredux.option.ambient_particle_distance.tooltip"));
        particleDistance.setImpact(OptionImpact.LOW);
        particleDistance.setDefaultValue(128);
        particleDistance.setRange(32, 512, 16);
        particleDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        particleDistance.setStorageHandler(storage);
        particleDistance.setBinding(value -> {
                    config.ambientParticleDistance = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleDistance);
        particles.addOption(particleDistance);

        IntegerOptionBuilder particleSpawnLimit = builder.createIntegerOption(id("ambient_particle_spawn_limit"));
        particleSpawnLimit.setName(Component.translatable("heliumredux.option.ambient_particle_spawn_limit"));
        particleSpawnLimit.setTooltip(Component.translatable("heliumredux.option.ambient_particle_spawn_limit.tooltip"));
        particleSpawnLimit.setImpact(OptionImpact.LOW);
        particleSpawnLimit.setDefaultValue(0);
        particleSpawnLimit.setRange(0, 10000, 100);
        particleSpawnLimit.setValueFormatter(value -> value == 0
                ? Component.translatable("heliumredux.option.particle_spawn_limit.unlimited")
                : Component.translatable("heliumredux.option.particle_spawn_limit.value", value));
        particleSpawnLimit.setStorageHandler(storage);
        particleSpawnLimit.setBinding(value -> {
                    config.ambientParticleSpawnLimit = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleSpawnLimit);
        particles.addOption(particleSpawnLimit);

        BooleanOptionBuilder particleLod = builder.createBooleanOption(id("ambient_particle_lod"));
        particleLod.setName(Component.translatable("heliumredux.option.ambient_particle_lod"));
        particleLod.setTooltip(Component.translatable("heliumredux.option.ambient_particle_lod.tooltip"));
        particleLod.setImpact(OptionImpact.LOW);
        particleLod.setDefaultValue(false);
        particleLod.setStorageHandler(storage);
        particleLod.setBinding(value -> {
                    config.ambientParticleLod = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleLod);
        particles.addOption(particleLod);

        IntegerOptionBuilder particleLodDistance = builder.createIntegerOption(id("ambient_particle_lod_distance"));
        particleLodDistance.setName(Component.translatable("heliumredux.option.ambient_particle_lod_distance"));
        particleLodDistance.setTooltip(Component.translatable("heliumredux.option.ambient_particle_lod_distance.tooltip"));
        particleLodDistance.setImpact(OptionImpact.LOW);
        particleLodDistance.setDefaultValue(48);
        particleLodDistance.setRange(16, 256, 16);
        particleLodDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        particleLodDistance.setStorageHandler(storage);
        particleLodDistance.setBinding(value -> {
                    config.ambientParticleLodDistance = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleLodDistance);
        particles.addOption(particleLodDistance);

        IntegerOptionBuilder particleLodReduction = builder.createIntegerOption(id("ambient_particle_lod_reduction"));
        particleLodReduction.setName(Component.translatable("heliumredux.option.ambient_particle_lod_reduction"));
        particleLodReduction.setTooltip(Component.translatable("heliumredux.option.ambient_particle_lod_reduction.tooltip"));
        particleLodReduction.setImpact(OptionImpact.LOW);
        particleLodReduction.setDefaultValue(50);
        particleLodReduction.setRange(0, 90, 10);
        particleLodReduction.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        particleLodReduction.setStorageHandler(storage);
        particleLodReduction.setBinding(value -> {
                    config.ambientParticleLodReductionPercent = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.ambientParticleLodReductionPercent);
        particles.addOption(particleLodReduction);

        BooleanOptionBuilder adaptiveParticleLod = builder.createBooleanOption(id("adaptive_ambient_particle_lod"));
        adaptiveParticleLod.setName(Component.translatable("heliumredux.option.adaptive_ambient_particle_lod"));
        adaptiveParticleLod.setTooltip(Component.translatable("heliumredux.option.adaptive_ambient_particle_lod.tooltip"));
        adaptiveParticleLod.setImpact(OptionImpact.LOW);
        adaptiveParticleLod.setDefaultValue(false);
        adaptiveParticleLod.setStorageHandler(storage);
        adaptiveParticleLod.setBinding(value -> {
                    config.adaptiveAmbientParticleLod = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.adaptiveAmbientParticleLod);
        particles.addOption(adaptiveParticleLod);

        OptionGroupBuilder adaptiveQuality = builder.createOptionGroup();
        adaptiveQuality.setName(Component.translatable("heliumredux.options.adaptive_quality"));

        IntegerOptionBuilder adaptiveTarget = builder.createIntegerOption(id("adaptive_quality_target_fps"));
        adaptiveTarget.setName(Component.translatable("heliumredux.option.adaptive_quality_target_fps"));
        adaptiveTarget.setTooltip(Component.translatable("heliumredux.option.adaptive_quality_target_fps.tooltip"));
        adaptiveTarget.setImpact(OptionImpact.LOW);
        adaptiveTarget.setDefaultValue(60);
        adaptiveTarget.setRange(30, 240, 10);
        adaptiveTarget.setValueFormatter(value -> Component.translatable("heliumredux.option.fps.value", value));
        adaptiveTarget.setStorageHandler(storage);
        adaptiveTarget.setBinding(value -> {
                    config.adaptiveParticleTargetFps = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.adaptiveParticleTargetFps);
        adaptiveQuality.addOption(adaptiveTarget);

        IntegerOptionBuilder adaptiveParticleMaximum = builder.createIntegerOption(id("adaptive_particle_max_reduction"));
        adaptiveParticleMaximum.setName(Component.translatable("heliumredux.option.adaptive_particle_max_reduction"));
        adaptiveParticleMaximum.setTooltip(Component.translatable("heliumredux.option.adaptive_particle_max_reduction.tooltip"));
        adaptiveParticleMaximum.setImpact(OptionImpact.LOW);
        adaptiveParticleMaximum.setDefaultValue(70);
        adaptiveParticleMaximum.setRange(10, 90, 10);
        adaptiveParticleMaximum.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        adaptiveParticleMaximum.setStorageHandler(storage);
        adaptiveParticleMaximum.setBinding(value -> {
                    config.adaptiveParticleMaxReductionPercent = value;
                    ParticleSettingsSnapshot.refresh(config);
                },
                () -> config.adaptiveParticleMaxReductionPercent);
        particles.addOption(adaptiveParticleMaximum);

        page.addOptionGroup(particles);
        page.addOptionGroup(adaptiveQuality);

        OptionGroupBuilder mobs = builder.createOptionGroup();
        mobs.setName(Component.translatable("heliumredux.options.entities"));

        BooleanOptionBuilder adaptiveEntityCulling = builder.createBooleanOption(id("adaptive_entity_culling"));
        adaptiveEntityCulling.setName(Component.translatable("heliumredux.option.adaptive_entity_culling"));
        adaptiveEntityCulling.setTooltip(Component.translatable("heliumredux.option.adaptive_entity_culling.tooltip"));
        adaptiveEntityCulling.setImpact(OptionImpact.MEDIUM);
        adaptiveEntityCulling.setDefaultValue(false);
        adaptiveEntityCulling.setStorageHandler(storage);
        adaptiveEntityCulling.setBinding(value -> {
                    config.adaptiveEntityCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.adaptiveEntityCulling);
        mobs.addOption(adaptiveEntityCulling);

        IntegerOptionBuilder adaptiveEntityReduction = builder.createIntegerOption(id("adaptive_entity_max_distance_reduction"));
        adaptiveEntityReduction.setName(Component.translatable("heliumredux.option.adaptive_entity_max_distance_reduction"));
        adaptiveEntityReduction.setTooltip(Component.translatable("heliumredux.option.adaptive_entity_max_distance_reduction.tooltip"));
        adaptiveEntityReduction.setImpact(OptionImpact.LOW);
        adaptiveEntityReduction.setDefaultValue(50);
        adaptiveEntityReduction.setRange(10, 80, 10);
        adaptiveEntityReduction.setValueFormatter(value -> Component.translatable("heliumredux.option.percent.value", value));
        adaptiveEntityReduction.setStorageHandler(storage);
        adaptiveEntityReduction.setBinding(value -> {
                    config.adaptiveEntityMaxDistanceReductionPercent = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.adaptiveEntityMaxDistanceReductionPercent);
        mobs.addOption(adaptiveEntityReduction);

        BooleanOptionBuilder mobCulling = builder.createBooleanOption(id("mob_distance_culling"));
        mobCulling.setName(Component.translatable("heliumredux.option.mob_distance_culling"));
        mobCulling.setTooltip(Component.translatable("heliumredux.option.mob_distance_culling.tooltip"));
        mobCulling.setImpact(OptionImpact.MEDIUM);
        mobCulling.setDefaultValue(true);
        mobCulling.setStorageHandler(storage);
        mobCulling.setBinding(value -> {
                    config.mobDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.mobDistanceCulling);
        mobs.addOption(mobCulling);

        IntegerOptionBuilder mobDistance = builder.createIntegerOption(id("mob_render_distance"));
        mobDistance.setName(Component.translatable("heliumredux.option.mob_render_distance"));
        mobDistance.setTooltip(Component.translatable("heliumredux.option.mob_render_distance.tooltip"));
        mobDistance.setImpact(OptionImpact.LOW);
        mobDistance.setDefaultValue(192);
        mobDistance.setRange(64, 512, 16);
        mobDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        mobDistance.setStorageHandler(storage);
        mobDistance.setBinding(value -> {
                    config.mobRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.mobRenderDistance);
        mobs.addOption(mobDistance);

        page.addOptionGroup(mobs);

        OptionGroupBuilder drops = builder.createOptionGroup();
        drops.setName(Component.translatable("heliumredux.options.dropped_items"));

        BooleanOptionBuilder dropCulling = builder.createBooleanOption(id("dropped_item_distance_culling"));
        dropCulling.setName(Component.translatable("heliumredux.option.dropped_item_distance_culling"));
        dropCulling.setTooltip(Component.translatable("heliumredux.option.dropped_item_distance_culling.tooltip"));
        dropCulling.setImpact(OptionImpact.MEDIUM);
        dropCulling.setDefaultValue(false);
        dropCulling.setStorageHandler(storage);
        dropCulling.setBinding(value -> {
                    config.droppedItemDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.droppedItemDistanceCulling);
        drops.addOption(dropCulling);

        IntegerOptionBuilder dropDistance = builder.createIntegerOption(id("dropped_item_render_distance"));
        dropDistance.setName(Component.translatable("heliumredux.option.dropped_item_render_distance"));
        dropDistance.setTooltip(Component.translatable("heliumredux.option.dropped_item_render_distance.tooltip"));
        dropDistance.setImpact(OptionImpact.LOW);
        dropDistance.setDefaultValue(96);
        dropDistance.setRange(32, 256, 16);
        dropDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        dropDistance.setStorageHandler(storage);
        dropDistance.setBinding(value -> {
                    config.droppedItemRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.droppedItemRenderDistance);
        drops.addOption(dropDistance);

        page.addOptionGroup(drops);

        OptionGroupBuilder displays = builder.createOptionGroup();
        displays.setName(Component.translatable("heliumredux.options.display_entities"));

        BooleanOptionBuilder displayCulling = builder.createBooleanOption(id("display_entity_distance_culling"));
        displayCulling.setName(Component.translatable("heliumredux.option.display_entity_distance_culling"));
        displayCulling.setTooltip(Component.translatable("heliumredux.option.display_entity_distance_culling.tooltip"));
        displayCulling.setImpact(OptionImpact.LOW);
        displayCulling.setDefaultValue(false);
        displayCulling.setStorageHandler(storage);
        displayCulling.setBinding(value -> {
                    config.displayEntityDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.displayEntityDistanceCulling);
        displays.addOption(displayCulling);

        IntegerOptionBuilder displayDistance = builder.createIntegerOption(id("display_entity_render_distance"));
        displayDistance.setName(Component.translatable("heliumredux.option.display_entity_render_distance"));
        displayDistance.setTooltip(Component.translatable("heliumredux.option.display_entity_render_distance.tooltip"));
        displayDistance.setImpact(OptionImpact.LOW);
        displayDistance.setDefaultValue(128);
        displayDistance.setRange(32, 256, 16);
        displayDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        displayDistance.setStorageHandler(storage);
        displayDistance.setBinding(value -> {
                    config.displayEntityRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.displayEntityRenderDistance);
        displays.addOption(displayDistance);

        page.addOptionGroup(displays);

        OptionGroupBuilder projectiles = builder.createOptionGroup();
        projectiles.setName(Component.translatable("heliumredux.options.projectiles"));

        BooleanOptionBuilder projectileCulling = builder.createBooleanOption(id("projectile_distance_culling"));
        projectileCulling.setName(Component.translatable("heliumredux.option.projectile_distance_culling"));
        projectileCulling.setTooltip(Component.translatable("heliumredux.option.projectile_distance_culling.tooltip"));
        projectileCulling.setImpact(OptionImpact.LOW);
        projectileCulling.setDefaultValue(false);
        projectileCulling.setStorageHandler(storage);
        projectileCulling.setBinding(value -> {
                    config.projectileDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.projectileDistanceCulling);
        projectiles.addOption(projectileCulling);

        IntegerOptionBuilder projectileDistance = builder.createIntegerOption(id("projectile_render_distance"));
        projectileDistance.setName(Component.translatable("heliumredux.option.projectile_render_distance"));
        projectileDistance.setTooltip(Component.translatable("heliumredux.option.projectile_render_distance.tooltip"));
        projectileDistance.setImpact(OptionImpact.LOW);
        projectileDistance.setDefaultValue(96);
        projectileDistance.setRange(32, 256, 16);
        projectileDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        projectileDistance.setStorageHandler(storage);
        projectileDistance.setBinding(value -> {
                    config.projectileRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.projectileRenderDistance);
        projectiles.addOption(projectileDistance);

        page.addOptionGroup(projectiles);

        OptionGroupBuilder vehicles = builder.createOptionGroup();
        vehicles.setName(Component.translatable("heliumredux.options.vehicles"));

        BooleanOptionBuilder vehicleCulling = builder.createBooleanOption(id("vehicle_distance_culling"));
        vehicleCulling.setName(Component.translatable("heliumredux.option.vehicle_distance_culling"));
        vehicleCulling.setTooltip(Component.translatable("heliumredux.option.vehicle_distance_culling.tooltip"));
        vehicleCulling.setImpact(OptionImpact.LOW);
        vehicleCulling.setDefaultValue(false);
        vehicleCulling.setStorageHandler(storage);
        vehicleCulling.setBinding(value -> {
                    config.vehicleDistanceCulling = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.vehicleDistanceCulling);
        vehicles.addOption(vehicleCulling);

        IntegerOptionBuilder vehicleDistance = builder.createIntegerOption(id("vehicle_render_distance"));
        vehicleDistance.setName(Component.translatable("heliumredux.option.vehicle_render_distance"));
        vehicleDistance.setTooltip(Component.translatable("heliumredux.option.vehicle_render_distance.tooltip"));
        vehicleDistance.setImpact(OptionImpact.LOW);
        vehicleDistance.setDefaultValue(128);
        vehicleDistance.setRange(32, 256, 16);
        vehicleDistance.setValueFormatter(value -> Component.translatable("heliumredux.option.distance.value", value));
        vehicleDistance.setStorageHandler(storage);
        vehicleDistance.setBinding(value -> {
                    config.vehicleRenderDistance = value;
                    RenderDistanceSnapshot.refresh(config);
                },
                () -> config.vehicleRenderDistance);
        vehicles.addOption(vehicleDistance);

        page.addOptionGroup(vehicles);
        mod.addPage(page);
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(HeliumReduxClient.MOD_ID, path);
    }
}
