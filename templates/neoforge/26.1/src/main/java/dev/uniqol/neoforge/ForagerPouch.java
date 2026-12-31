package dev.uniqol.neoforge;

import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class ForagerPouch {
    private ForagerPouch() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.FORAGER_POUCH_ENABLED.get()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ModItems.FORAGER_POUCH.get())) {
            return;
        }

        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator() || !player.mayBuild()) {
            return;
        }

        int range = UniqolConfig.FORAGER_RANGE.get();
        int limit = UniqolConfig.FORAGER_MAX_ITEMS.get();
        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class,
                        player.getBoundingBox().inflate(range), item -> isEligible(level, player, item, range))
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).limit(limit).toList();
        if (player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.uniqol.forager_preview", drops.size()));
        } else {
            for (ItemEntity drop : drops) {
                drop.playerTouch(serverPlayer);
            }
            player.sendSystemMessage(Component.translatable("message.uniqol.forager_used", drops.size()));
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static boolean isEligible(ServerLevel level, Player player, ItemEntity drop, int range) {
        ItemStack stack = drop.getItem();
        if (stack.isEmpty() || drop.hasPickUpDelay() || !level.hasChunkAt(drop.blockPosition())
                || player.distanceToSqr(drop) > (double) range * range
                || !player.mayBuild() || !level.mayInteract(player, drop.blockPosition())
                || (!UniqolConfig.FORAGER_FILTER.get().isEmpty()
                        && !CompatFilters.matchesItem(UniqolConfig.FORAGER_FILTER.get(), stack))) {
            return false;
        }

        Vec3 end = drop.position().add(0.0, drop.getBbHeight() * 0.5, 0.0);
        return level.clip(new ClipContext(player.getEyePosition(), end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }
}