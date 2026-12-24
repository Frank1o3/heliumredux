package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.HeliumReduxClient;
import net.caffeinemc.mods.sodium.api.blockentity.BlockEntityRenderHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** Limits expensive block entity renderers by player distance through Sodium's public API. */
public final class BlockEntityDistanceCulling {
    private static boolean registered;

    private BlockEntityDistanceCulling() {
    }

    public static void register() {
        if (registered) {
            return;
        }

        var handler = BlockEntityRenderHandler.instance();
        for (String type : new String[]{
                "chest", "sign", "hanging_sign", "banner", "bed", "decorated_pot",
                "skull", "shulker_box"
        }) {
            BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(Identifier.withDefaultNamespace(type))
                    .ifPresent(blockEntityType -> register(handler, blockEntityType));
        }
        for (String type : new String[]{
                "bell", "campfire", "enchanting_table", "beacon",
                "spawner", "trial_spawner", "conduit"
        }) {
            BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(Identifier.withDefaultNamespace(type))
                    .ifPresent(blockEntityType -> register(handler, blockEntityType));
        }
        for (String type : new String[]{"end_portal", "end_gateway"}) {
            BuiltInRegistries.BLOCK_ENTITY_TYPE.getOptional(Identifier.withDefaultNamespace(type))
                    .ifPresent(blockEntityType -> register(handler, blockEntityType));
        }
        registered = true;
        HeliumReduxClient.LOGGER.info("Registered Sodium block entity distance culling");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void register(BlockEntityRenderHandler handler, BlockEntityType<?> type) {
        handler.addRenderPredicate((BlockEntityType) type, BlockEntityDistanceCulling::shouldRender);
    }

    private static boolean shouldRender(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockEntity entity) {
        if (!RenderContextSnapshot.hasCamera()) {
            return true;
        }
        return BlockEntityDistanceRules.shouldRender(
                entity.getType(), pos, RenderContextSnapshot.cameraPosition());
    }
}
