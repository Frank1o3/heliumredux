package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {
    @Inject(
            method = "extractShadow",
            at = @At("HEAD"),
            cancellable = true
    )
    private void heliumredux$cullDistantShadows(
            EntityRenderState state,
            Minecraft client,
            Level level,
            CallbackInfo ci
    ) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (settings.shadowCulling
                && state.distanceToCameraSq > settings.shadowDistanceSquared) {
            state.shadowRadius = 0.0F;
            ci.cancel();
        }
    }
}
