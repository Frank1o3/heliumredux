package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import com.frank1o3.heliumredux.client.render.AdaptiveRenderQuality;
import com.frank1o3.heliumredux.client.render.CullingDiagnostics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.decoration.painting.Painting;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void heliumredux$cullDistantMobs(
            E entity, Frustum frustum, double x, double y, double z, float partialTick,
            CallbackInfoReturnable<Boolean> cir
    ) {
        if (entity instanceof Player) {
            return;
        }
        if (entity.hasCustomName()
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss) {
            return;
        }

        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        double maxDistanceSquared;
        if (entity instanceof LivingEntity) {
            if (!settings.mobCulling) {
                return;
            }
            maxDistanceSquared = settings.mobDistanceSquared;
        } else if (entity instanceof ItemEntity || entity instanceof ExperienceOrb) {
            if (!settings.droppedItemCulling) {
                return;
            }
            maxDistanceSquared = settings.droppedItemDistanceSquared;
        } else if (entity instanceof Display || entity instanceof ItemFrame || entity instanceof Painting) {
            if (!settings.displayEntityCulling) {
                return;
            }
            maxDistanceSquared = settings.displayEntityDistanceSquared;
        } else if (entity instanceof Projectile) {
            if (!settings.projectileCulling) {
                return;
            }
            maxDistanceSquared = settings.projectileDistanceSquared;
        } else if (entity instanceof VehicleEntity) {
            if (!settings.vehicleCulling) {
                return;
            }
            maxDistanceSquared = settings.vehicleDistanceSquared;
        } else {
            return;
        }

        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        Vec3 cameraPosition = client.gameRenderer.mainCamera().position();
        var bounds = entity.getBoundingBox();
        double dx = (bounds.minX + bounds.maxX) * 0.5 - cameraPosition.x;
        double dy = (bounds.minY + bounds.maxY) * 0.5 - cameraPosition.y;
        double dz = (bounds.minZ + bounds.maxZ) * 0.5 - cameraPosition.z;
        if (dx * dx + dy * dy + dz * dz <= 64.0) {
            return;
        }
        double distanceScale = AdaptiveRenderQuality.getEntityDistanceScale(settings);
        double effectiveMaxDistanceSquared = maxDistanceSquared * distanceScale * distanceScale;
        if (isRegionEntirelyBeyond(entity, cameraPosition, effectiveMaxDistanceSquared)) {
            CullingDiagnostics.recordEntity(true);
            cir.setReturnValue(false);
            return;
        }
        if (dx * dx + dy * dy + dz * dz > effectiveMaxDistanceSquared) {
            CullingDiagnostics.recordEntity(true);
            cir.setReturnValue(false);
            return;
        }
        CullingDiagnostics.recordEntity(false);
    }

    private static boolean isRegionEntirelyBeyond(Entity entity, Vec3 cameraPosition,
                                                   double effectiveMaxDistanceSquared) {
        int regionX = Math.floorDiv((int) Math.floor(entity.getX()), 16);
        int regionZ = Math.floorDiv((int) Math.floor(entity.getZ()), 16);
        double regionMinX = regionX * 16.0;
        double regionMinZ = regionZ * 16.0;
        double closestX = Math.max(regionMinX - cameraPosition.x, 0.0);
        closestX = Math.max(closestX, cameraPosition.x - (regionMinX + 16.0));
        double closestZ = Math.max(regionMinZ - cameraPosition.z, 0.0);
        closestZ = Math.max(closestZ, cameraPosition.z - (regionMinZ + 16.0));
        return closestX * closestX + closestZ * closestZ > effectiveMaxDistanceSquared;
    }
}
