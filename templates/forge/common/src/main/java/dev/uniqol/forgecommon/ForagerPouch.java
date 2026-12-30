package dev.uniqol.forgecommon;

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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class ForagerPouch {
    private static final int RANGE = 3;
    private static final int MAX_ITEMS = 16;

    private ForagerPouch() {
    }

    public static boolean onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ForgeModItems.FORAGER_POUCH.get())) {
            return false;
        }

        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.isSpectator() || !player.mayBuild()) {
            return false;
        }

        List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class,
                        player.getBoundingBox().inflate(RANGE), item -> isEligible(level, player, item))
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr))
                .limit(MAX_ITEMS).toList();
        if (player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.uniqol.forager_preview", drops.size()));
        } else {
            for (ItemEntity drop : drops) {
                drop.playerTouch(serverPlayer);
            }
            player.sendSystemMessage(Component.translatable("message.uniqol.forager_used", drops.size()));
        }
        ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
        return true;
    }

    private static boolean isEligible(ServerLevel level, Player player, ItemEntity drop) {
        ItemStack stack = drop.getItem();
        if (stack.isEmpty() || drop.hasPickUpDelay() || !level.hasChunkAt(drop.blockPosition())
                || player.distanceToSqr(drop) > (double) RANGE * RANGE
                || !player.mayBuild() || !level.mayInteract(player, drop.blockPosition())) {
            return false;
        }

        Vec3 end = drop.position().add(0.0, drop.getBbHeight() * 0.5, 0.0);
        return level.clip(new ClipContext(player.getEyePosition(), end, ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, player)).getType() == HitResult.Type.MISS;
    }
}