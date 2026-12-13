package com.frank1o3.heliumredux.mixin;

import com.frank1o3.heliumredux.config.ServerConfig;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmorStand.class)
public abstract class ArmorStandPushMixin {
    @Inject(method = "pushEntities", at = @At("HEAD"), cancellable = true)
    private void heliumredux$skipMarkerPush(CallbackInfo ci) {
        ArmorStand stand = (ArmorStand) (Object) this;
        if (ServerConfig.get().markerArmorStandPushCulling && stand.isMarker()) {
            ci.cancel();
        }
    }
}
