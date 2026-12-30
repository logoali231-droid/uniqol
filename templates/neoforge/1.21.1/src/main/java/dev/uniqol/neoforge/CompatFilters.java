package dev.uniqol.neoforge;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class CompatFilters {
    private CompatFilters() {
    }

    public static boolean matchesBlock(List<? extends String> filters, BlockState state) {
        String blockId = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        return filters.stream().anyMatch(filter -> {
            if (filter.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(filter.substring(1));
                return tagId != null && state.is(TagKey.create(Registries.BLOCK, tagId));
            }
            return filter.equals(blockId);
        });
    }

    public static boolean matchesItem(List<? extends String> filters, ItemStack stack) {
        String itemId = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return filters.stream().anyMatch(filter -> {
            if (filter.startsWith("#")) {
                ResourceLocation tagId = ResourceLocation.tryParse(filter.substring(1));
                return tagId != null && stack.is(TagKey.create(Registries.ITEM, tagId));
            }
            return filter.equals(itemId);
        });
    }
}