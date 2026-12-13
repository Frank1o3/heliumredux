package com.frank1o3.heliumredux.client.mixin;

import com.frank1o3.heliumredux.client.render.RenderContextSnapshot;
import com.frank1o3.heliumredux.client.render.RenderDistanceSnapshot;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.state.ItemFrameRenderState;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemFrameRenderer.class)
public abstract class ItemFrameRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/world/entity/decoration/ItemFrame;Lnet/minecraft/client/renderer/entity/state/ItemFrameRenderState;F)V",
            at = @At("TAIL")
    )
    private void heliumredux$suppressDistantMapRefresh(
            ItemFrame frame,
            ItemFrameRenderState state,
            float partialTick,
            CallbackInfo ci
    ) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (!settings.mapFrameRefreshCulling || !RenderContextSnapshot.hasCamera()) {
            return;
        }

        var camera = RenderContextSnapshot.cameraPosition();
        double dx = frame.getX() - camera.x;
        double dy = frame.getY() - camera.y;
        double dz = frame.getZ() - camera.z;
        if (dx * dx + dy * dy + dz * dz > settings.mapFrameRefreshDistanceSquared) {
            state.mapId = null;
        }
    }
}
