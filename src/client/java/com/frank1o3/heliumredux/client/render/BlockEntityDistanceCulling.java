package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.HeliumReduxClient;
import net.caffeinemc.mods.sodium.api.blockentity.BlockEntityRenderHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
/** Limits expensive block entity renderers by player distance through Sodium's public API. */
public final class BlockEntityDistanceCulling {
    private static boolean registered;
    private static final Map<Identifier, Category> CATEGORY_CACHE = new ConcurrentHashMap<>();

    private enum Category {
        EXPENSIVE,
        ANIMATED,
        DECORATIVE
    }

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

        Vec3 cameraPosition = RenderContextSnapshot.cameraPosition();
        if (!RenderContextSnapshot.hasCamera()) {
            return true;
        }

        double distanceScale = AdaptiveRenderQuality.getEntityDistanceScale(settings);
        double categoryScale = categoryScale(entity);
        double dx = pos.getX() + 0.5 - cameraPosition.x;
        double dy = pos.getY() + 0.5 - cameraPosition.y;
        double dz = pos.getZ() + 0.5 - cameraPosition.z;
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
        if (id == null) {
            return settings.decorativeBlockEntityScale;
        }
        Category category = CATEGORY_CACHE.computeIfAbsent(id, key -> switch (key.getPath()) {
            case "spawner", "trial_spawner", "end_portal", "end_gateway", "beacon", "conduit"
                    -> Category.EXPENSIVE;
            case "bell", "campfire", "enchanting_table", "chest", "shulker_box"
                    -> Category.ANIMATED;
            default -> Category.DECORATIVE;
        });
        return switch (category) {
            case EXPENSIVE -> settings.expensiveBlockEntityScale;
            case ANIMATED -> settings.animatedBlockEntityScale;
            case DECORATIVE -> settings.decorativeBlockEntityScale;
        };
    }
}
