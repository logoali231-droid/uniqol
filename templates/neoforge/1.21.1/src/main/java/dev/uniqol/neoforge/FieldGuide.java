package dev.uniqol.neoforge;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FieldGuide {
    private static final List<Component> ENTRIES = List.of(
            Component.translatable("guide.uniqol.title").withStyle(ChatFormatting.GOLD),
            Component.translatable("guide.uniqol.tools").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.harvest").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.woodcutting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.hunting").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.cooking").withStyle(ChatFormatting.YELLOW),
            Component.translatable("guide.uniqol.planned").withStyle(ChatFormatting.GRAY));

    private FieldGuide() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!(event.getLevel() instanceof ServerLevel)
                || !event.getEntity().getItemInHand(event.getHand()).is(ModItems.FIELD_GUIDE.get())) {
            return;
        }

        Player player = event.getEntity();
        ENTRIES.forEach(player::sendSystemMessage);
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }
}