package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.render.RenderContextSnapshot;
import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "shouldRenderLayers", at = @At("HEAD"), cancellable = true)
    private void heliumredux$cullDistantEquipmentLayers(
            LivingEntityRenderState state,
            CallbackInfoReturnable<Boolean> cir
    ) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (settings.equipmentLayerCulling
                && state.nameTag == null
                && state.distanceToCameraSq > settings.equipmentLayerDistanceSquared) {
            cir.setReturnValue(false);
        }
    }
    @Inject(
            method = "shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z",
            at = @At("HEAD"),
            cancellable = true
    )
    private void heliumredux$cullDistantNametags(
            Entity entity,
            double distanceSquared,
            CallbackInfoReturnable<Boolean> cir
    ) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (!settings.nametagCulling
                || entity.hasCustomName()
                || entity instanceof EnderDragon
                || entity instanceof WitherBoss) {
            return;
        }

        Vec3 cameraPosition = RenderContextSnapshot.cameraPosition();
        if (!RenderContextSnapshot.hasCamera()) {
            return;
        }
        double dx = entity.getX() - cameraPosition.x;
        double dy = entity.getY() - cameraPosition.y;
        double dz = entity.getZ() - cameraPosition.z;
        if (dx * dx + dy * dy + dz * dz > settings.nametagDistanceSquared) {
            cir.setReturnValue(false);
        }
    }
}
