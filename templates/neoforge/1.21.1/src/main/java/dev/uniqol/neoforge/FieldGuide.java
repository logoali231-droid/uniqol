package dev.uniqol.neoforge;

import dev.uniqol.core.GuidebookNavigation;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FieldGuide {
    private static final Map<UUID, Integer> CURRENT_PAGE = new ConcurrentHashMap<>();
    private static final List<Component> ENTRIES = List.of(
            Component.translatable("guide.uniqol.title").withStyle(ChatFormatting.GOLD),
            Component.translatable("guide.uniqol.tools").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.harvest").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.seed_sower").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.livestock").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.woodcutting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.mining").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.hunting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.foraging").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.fishing").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.repair").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.pantry").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.cooking").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.stations").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.survival").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.growth").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.ore_miner").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.controls").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.config").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.compatibility").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.troubleshooting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.philosophy").withStyle(ChatFormatting.YELLOW));

    private FieldGuide() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || !event.getEntity().getItemInHand(event.getHand()).is(ModItems.FIELD_GUIDE.get())) {
            return;
        }

        Player player = event.getEntity();
        int previousPage = CURRENT_PAGE.getOrDefault(player.getUUID(), -1);
        int page = GuidebookNavigation.nextPage(previousPage, player.isCrouching(), ENTRIES.size());
        CURRENT_PAGE.put(player.getUUID(), page);
        player.sendSystemMessage(Component.translatable("guide.uniqol.page", page + 1, ENTRIES.size())
                .withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(ENTRIES.get(page));
        player.sendSystemMessage(Component.translatable("guide.uniqol.navigation")
                .withStyle(ChatFormatting.GRAY));
        if (page == 19) {
            CompatDiagnostics.send(player);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    public static void clearPlayer(UUID playerId) {
        CURRENT_PAGE.remove(playerId);
    }
}