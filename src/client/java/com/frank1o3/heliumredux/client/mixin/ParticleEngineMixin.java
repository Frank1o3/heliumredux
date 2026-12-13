package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.render.ParticleSettingsSnapshot;
import com.frank1o3.heliumredux.client.render.AdaptiveRenderQuality;
import com.frank1o3.heliumredux.client.render.CullingDiagnostics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.BaseAshSmokeParticle;
import net.minecraft.client.particle.CampfireSmokeParticle;
import net.minecraft.client.particle.DripParticle;
import net.minecraft.client.particle.FallingLeavesParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.SnowflakeParticle;
import net.minecraft.client.particle.SuspendedParticle;
import net.minecraft.client.particle.WaterDropParticle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import com.frank1o3.heliumredux.client.render.RenderContextSnapshot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Mixin(ParticleEngine.class)
public abstract class ParticleEngineMixin {
    @Unique
    private static final Map<Class<?>, Boolean> HELIUMREDUX$AMBIENT_TYPE_CACHE = new ConcurrentHashMap<>();
    @Unique
    private static final Set<ParticleType<?>> HELIUMREDUX$EARLY_CULL_TYPES = Set.of(
            ParticleTypes.ASH,
            ParticleTypes.WHITE_ASH,
            ParticleTypes.CRIMSON_SPORE,
            ParticleTypes.WARPED_SPORE,
            ParticleTypes.CAMPFIRE_COSY_SMOKE,
            ParticleTypes.CAMPFIRE_SIGNAL_SMOKE,
            ParticleTypes.DRIPPING_LAVA,
            ParticleTypes.FALLING_LAVA,
            ParticleTypes.LANDING_LAVA,
            ParticleTypes.DRIPPING_WATER,
            ParticleTypes.FALLING_WATER,
            ParticleTypes.DRIPPING_HONEY,
            ParticleTypes.DRIPPING_OBSIDIAN_TEAR,
            ParticleTypes.DRIPPING_DRIPSTONE_LAVA,
            ParticleTypes.FALLING_DRIPSTONE_LAVA,
            ParticleTypes.DRIPPING_DRIPSTONE_WATER,
            ParticleTypes.FALLING_DRIPSTONE_WATER,
            ParticleTypes.CHERRY_LEAVES,
            ParticleTypes.PALE_OAK_LEAVES,
            ParticleTypes.RED_POPLAR_LEAVES,
            ParticleTypes.ORANGE_POPLAR_LEAVES,
            ParticleTypes.YELLOW_POPLAR_LEAVES,
            ParticleTypes.SNOWFLAKE
    );

    @Unique
    private int heliumredux$ambientParticlesAddedThisTick;

    /** Apply distance and spawn-budget filters before known vanilla ambient providers allocate particles. */
    @Inject(method = "createParticle", at = @At("HEAD"), cancellable = true)
    private void heliumredux$cullDistantAmbientBeforeCreation(
            ParticleOptions options, double x, double y, double z,
            double velocityX, double velocityY, double velocityZ,
            CallbackInfoReturnable<Particle> cir
    ) {
        if (!HELIUMREDUX$EARLY_CULL_TYPES.contains(options.getType())) {
            return;
        }

        ParticleSettingsSnapshot settings = ParticleSettingsSnapshot.get();
        int spawnLimit = settings.spawnLimit;
        if (spawnLimit > 0 && heliumredux$ambientParticlesAddedThisTick >= spawnLimit) {
            CullingDiagnostics.recordParticle(true);
            cir.setReturnValue(null);
            return;
        }

        if (!settings.culling) {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        Vec3 cameraPosition = RenderContextSnapshot.cameraPosition();
        double dx = x - cameraPosition.x;
        double dy = y - cameraPosition.y;
        double dz = z - cameraPosition.z;
        if (dx * dx + dy * dy + dz * dz > settings.earlyCullDistanceSquared) {
            CullingDiagnostics.recordParticle(true);
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void heliumredux$resetAmbientParticleBudget(CallbackInfo ci) {
        heliumredux$ambientParticlesAddedThisTick = 0;
    }

    @Inject(method = "add", at = @At("HEAD"), cancellable = true)
    private void heliumredux$cullDistantAmbientParticles(Particle particle, CallbackInfo ci) {
        if (!isAmbientParticle(particle)) {
            return;
        }

        ParticleSettingsSnapshot settings = ParticleSettingsSnapshot.get();

        int adaptiveReduction = AdaptiveRenderQuality.getParticleReductionPercent(settings);
        boolean lodEnabled = settings.lod || adaptiveReduction > 0;
        if (settings.culling || lodEnabled) {
            Minecraft client = Minecraft.getInstance();
            if (client.player != null) {
                Vec3 cameraPosition = RenderContextSnapshot.cameraPosition();
                var bounds = particle.getBoundingBox();
                double dx = (bounds.minX + bounds.maxX) * 0.5 - cameraPosition.x;
                double dy = (bounds.minY + bounds.maxY) * 0.5 - cameraPosition.y;
                double dz = (bounds.minZ + bounds.maxZ) * 0.5 - cameraPosition.z;
                double distanceSquared = dx * dx + dy * dy + dz * dz;

                if (settings.culling && distanceSquared > settings.cullingDistanceSquared) {
                    CullingDiagnostics.recordParticle(true);
                    ci.cancel();
                    return;
                }

                int reductionPercent = settings.lod
                        ? Math.max(settings.lodReductionPercent, adaptiveReduction)
                        : adaptiveReduction;
                if (lodEnabled && distanceSquared > settings.lodDistanceSquared
                        && ThreadLocalRandom.current().nextInt(100) < reductionPercent) {
                    CullingDiagnostics.recordParticle(true);
                    ci.cancel();
                    return;
                }
            }
        }

        int perTickLimit = settings.spawnLimit;
        if (perTickLimit > 0) {
            if (heliumredux$ambientParticlesAddedThisTick >= perTickLimit) {
                CullingDiagnostics.recordParticle(true);
                ci.cancel();
                return;
            }
            heliumredux$ambientParticlesAddedThisTick++;
        }
        CullingDiagnostics.recordParticle(false);
    }

    private static boolean isAmbientParticle(Particle particle) {
        return HELIUMREDUX$AMBIENT_TYPE_CACHE.computeIfAbsent(particle.getClass(), type ->
                BaseAshSmokeParticle.class.isAssignableFrom(type)
                        || CampfireSmokeParticle.class.isAssignableFrom(type)
                        || DripParticle.class.isAssignableFrom(type)
                        || FallingLeavesParticle.class.isAssignableFrom(type)
                        || SnowflakeParticle.class.isAssignableFrom(type)
                        || SuspendedParticle.class.isAssignableFrom(type)
                        || WaterDropParticle.class.isAssignableFrom(type));
    }

}
