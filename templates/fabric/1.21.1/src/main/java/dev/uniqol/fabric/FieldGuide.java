package dev.uniqol.fabric;

import dev.uniqol.core.GuidebookNavigation;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public final class FieldGuide {
    private static final Map<UUID, Integer> CURRENT_PAGE = new ConcurrentHashMap<>();
    private static final List<Text> ENTRIES = List.of(
            Text.translatable("guide.uniqol.start").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.harvest").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.seed_sower").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.livestock").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.forager").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.satchel").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.woodcutting").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.mining").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.safety").formatted(Formatting.YELLOW),
            Text.translatable("guide.uniqol.limits").formatted(Formatting.YELLOW));

    private FieldGuide() {
    }

    public static TypedActionResult<ItemStack> use(PlayerEntity player, World world, ItemStack held) {
        if (!(world instanceof ServerWorld)) {
            return TypedActionResult.success(held, world.isClient);
        }

        int currentPage = CURRENT_PAGE.getOrDefault(player.getUuid(), -1);
        int page = GuidebookNavigation.nextPage(currentPage, player.isSneaking(), ENTRIES.size());
        CURRENT_PAGE.put(player.getUuid(), page);
        player.sendMessage(Text.translatable("guide.uniqol.page", page + 1, ENTRIES.size())
                .formatted(Formatting.GOLD), false);
        player.sendMessage(ENTRIES.get(page), false);
        player.sendMessage(Text.translatable("guide.uniqol.navigation").formatted(Formatting.GRAY), false);
        return TypedActionResult.success(held, false);
    }

    public static void clearPlayer(UUID playerId) {
        CURRENT_PAGE.remove(playerId);
    }
}