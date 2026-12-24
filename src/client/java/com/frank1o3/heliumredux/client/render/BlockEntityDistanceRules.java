package com.frank1o3.heliumredux.client.render;

import com.frank1o3.heliumredux.client.config.ReduxConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BlockEntityDistanceRules {
    private static final Map<Identifier, Category> CATEGORY_CACHE = new ConcurrentHashMap<>();

    private enum Category {
        EXPENSIVE,
        ANIMATED,
        DECORATIVE
    }

    private BlockEntityDistanceRules() {
    }

    public static boolean shouldRender(BlockEntityType<?> type, BlockPos pos, Vec3 cameraPosition) {
        RenderDistanceSnapshot settings = RenderDistanceSnapshot.get();
        if (!settings.blockEntityCulling || pos == null || cameraPosition == null) {
            return true;
        }

        double dx = pos.getX() + 0.5 - cameraPosition.x;
        double dy = pos.getY() + 0.5 - cameraPosition.y;
        double dz = pos.getZ() + 0.5 - cameraPosition.z;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        if (distanceSquared <= 64.0) {
            CullingDiagnostics.recordBlockEntity(false);
            return true;
        }

        double categoryScale = categoryScale(type, settings);
        double distanceScale = AdaptiveRenderQuality.getEntityDistanceScale(settings);
        boolean visible = distanceSquared <= settings.blockEntityDistanceSquared
                * categoryScale * categoryScale
                * distanceScale * distanceScale;
        CullingDiagnostics.recordBlockEntity(!visible);
        return visible;
    }

    private static double categoryScale(BlockEntityType<?> type, RenderDistanceSnapshot settings) {
        Identifier id = type == null ? null : BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type);
        Category category = id == null ? Category.DECORATIVE
                : CATEGORY_CACHE.computeIfAbsent(id, key -> switch (key.getPath()) {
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
