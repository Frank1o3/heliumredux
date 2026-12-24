package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.compat.SodiumIntegration;
import com.frank1o3.heliumredux.client.render.BlockEntityDistanceRules;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public abstract class BlockEntityRenderDispatcherMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void heliumredux$cullDistantBlockEntity(
            BlockEntityRenderState renderState,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            CameraRenderState cameraRenderState,
            CallbackInfo ci
    ) {
        if (SodiumIntegration.isAvailable()
                || cameraRenderState == null
                || !cameraRenderState.initialized) {
            return;
        }
        if (!BlockEntityDistanceRules.shouldRender(
                renderState.blockEntityType,
                renderState.blockPos,
                cameraRenderState.pos)) {
            ci.cancel();
        }
    }
}
