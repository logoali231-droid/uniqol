package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

public final class SurvivalHelpers {
    private static final Map<UUID, Long> LAST_GROWTH_TICK = new HashMap<>();

    private SurvivalHelpers() {
    }

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isDeadOrDying()) {
            return;
        }

        if (player.tickCount % 10 == 0 && UniqolConfig.HOTBAR_RESTOCK.get()) {
            refillHotbar(player.getInventory());
        }
        if (player.tickCount % 200 == 0 && UniqolConfig.LOW_HEALTH_REMINDER.get()
                && player.getHealth() <= 6.0F && player.getFoodData().needsFood()
                && hasFood(player.getInventory())) {
            player.sendSystemMessage(Component.translatable("message.uniqol.food_reminder"));
        }
        if (player.tickCount % 200 == 0 && UniqolConfig.REPAIR_WARNINGS.get()
                && hasRepairKit(player) && hasLowDurabilityTool(player.getInventory())) {
            player.sendSystemMessage(Component.translatable("message.uniqol.repair_warning"));
        }
        UUID playerId = player.getUUID();
        long lastGrowthTick = LAST_GROWTH_TICK.getOrDefault(playerId, (long) player.tickCount - 40L);
        if (player.tickCount % 10 == 0
                && FeaturePolicy.shouldGrow(UniqolConfig.SQUAT_GROWTH.get(), player.isCrouching(), true,
                        player.tickCount, lastGrowthTick, 40)
                && growNearbyCrop(player)) {
            LAST_GROWTH_TICK.put(playerId, (long) player.tickCount);
        }
    }

    public static void clearPlayer(UUID playerId) {
        LAST_GROWTH_TICK.remove(playerId);
    }

    private static void refillHotbar(Inventory inventory) {
        boolean changed = false;
        for (int hotbarSlot = 0; hotbarSlot < 9; hotbarSlot++) {
            ItemStack target = inventory.getItem(hotbarSlot);
            if (target.isEmpty() || target.getCount() >= target.getMaxStackSize()) {
                continue;
            }

            for (int sourceSlot = 9; sourceSlot < inventory.getContainerSize()
                    && target.getCount() < target.getMaxStackSize(); sourceSlot++) {
                ItemStack source = inventory.getItem(sourceSlot);
                if (!source.isEmpty() && ItemStack.isSameItemSameComponents(target, source)) {
                    int moved = Math.min(target.getMaxStackSize() - target.getCount(), source.getCount());
                    target.grow(moved);
                    source.shrink(moved);
                    if (source.isEmpty()) {
                        inventory.setItem(sourceSlot, ItemStack.EMPTY);
                    }
                    changed = true;
                }
            }
        }
        if (changed) {
            inventory.setChanged();
        }
    }

    private static boolean hasFood(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).has(DataComponents.FOOD)) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasRepairKit(ServerPlayer player) {
        if (player.getOffhandItem().is(ModItems.FIELD_REPAIR_KIT.get())) {
            return true;
        }
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            if (player.getInventory().getItem(slot).is(ModItems.FIELD_REPAIR_KIT.get())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasLowDurabilityTool(Inventory inventory) {
        for (int slot = 0; slot < 9; slot++) {
            ItemStack stack = inventory.getItem(slot);
            int maxDamage = stack.getMaxDamage();
            if (stack.isDamageableItem() && maxDamage > 0
                    && stack.getDamageValue() >= maxDamage * 0.8) {
                return true;
            }
        }
        return false;
    }

    private static boolean growNearbyCrop(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level) || !player.mayBuild()) {
            return false;
        }

        BlockPos center = player.blockPosition();
        BlockPos cropPos = BlockPos.betweenClosedStream(center.offset(-2, -1, -2), center.offset(2, 2, 2))
                .map(BlockPos::immutable)
                .filter(pos -> level.mayInteract(player, pos))
                .filter(pos -> level.getBlockState(pos).getBlock() instanceof CropBlock crop
                        && !crop.isMaxAge(level.getBlockState(pos)))
                .min(Comparator.comparingDouble(pos -> player.distanceToSqr(
                        pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)))
                .orElse(null);
        if (cropPos == null) {
            return false;
        }

        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack boneMeal = inventory.getItem(slot);
            if (boneMeal.is(Items.BONE_MEAL)
                    && BoneMealItem.applyBonemeal(boneMeal, level, cropPos, player)) {
                inventory.setChanged();
                return true;
            }
        }
        return false;
    }
}