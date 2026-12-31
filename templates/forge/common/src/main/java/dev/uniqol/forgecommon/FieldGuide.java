package dev.uniqol.forgecommon;

import dev.uniqol.core.GuidebookNavigation;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class FieldGuide {
    private static final Map<UUID, Integer> CURRENT_PAGE = new ConcurrentHashMap<>();
    private static final List<Component> ENTRIES = List.of(
            Component.translatable("guide.uniqol.start").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.harvest").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.seed_sower").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.livestock").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.forager").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.satchel").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.woodcutting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.mining").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.safety").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.limits").withStyle(ChatFormatting.YELLOW));

    private FieldGuide() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || !event.getEntity().getItemInHand(event.getHand()).is(ForgeModItems.FIELD_GUIDE.get())) {
            return;
        }

        Player player = event.getEntity();
        int currentPage = CURRENT_PAGE.getOrDefault(player.getUUID(), -1);
        int page = GuidebookNavigation.nextPage(currentPage, player.isCrouching(), ENTRIES.size());
        CURRENT_PAGE.put(player.getUUID(), page);
        player.sendSystemMessage(Component.translatable("guide.uniqol.page", page + 1, ENTRIES.size())
                .withStyle(ChatFormatting.GOLD));
        player.sendSystemMessage(ENTRIES.get(page));
        player.sendSystemMessage(Component.translatable("guide.uniqol.navigation")
                .withStyle(ChatFormatting.GRAY));
        ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
    }

    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        CURRENT_PAGE.remove(event.getEntity().getUUID());
    }
}