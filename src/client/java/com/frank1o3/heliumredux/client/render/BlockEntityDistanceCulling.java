package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.HeliumReduxClient;
import net.caffeinemc.mods.sodium.api.blockentity.BlockEntityRenderHandler;
import net.minecraft.client.Minecraft;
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
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (!settings.blockEntityCulling) {
            return true;
        }

        var player = Minecraft.getInstance().player;
        if (player == null) {
            return true;
        }

        double distanceScale = AdaptiveRenderQuality.getEntityDistanceScale(settings);
        double categoryScale = categoryScale(entity);
        double dx = pos.getX() + 0.5 - player.getX();
        double dy = pos.getY() + 0.5 - player.getY();
        double dz = pos.getZ() + 0.5 - player.getZ();
        if (dx * dx + dy * dy + dz * dz <= 64.0) {
            CullingDiagnostics.recordBlockEntity(false);
            return true;
        }
        boolean visible = dx * dx + dy * dy + dz * dz
                <= settings.blockEntityDistanceSquared
                * categoryScale * categoryScale
                * distanceScale * distanceScale;
        CullingDiagnostics.recordBlockEntity(!visible);
        return visible;
    }

    private static double categoryScale(BlockEntity entity) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        Identifier id = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(entity.getType());
        if (id == null) return 1.0;
        return switch (id.getPath()) {
            case "spawner", "trial_spawner", "end_portal", "end_gateway", "beacon", "conduit"
                    -> settings.expensiveBlockEntityScale;
            case "bell", "campfire", "enchanting_table", "chest", "shulker_box"
                    -> settings.animatedBlockEntityScale;
            default -> settings.decorativeBlockEntityScale;
        };
    }
}
