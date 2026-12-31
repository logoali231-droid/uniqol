package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class SeedSower {
    private SeedSower() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getEntity();
        if (!UniqolConfig.SEED_SOWER_ENABLED.get()
                || !player.isCrouching() || player.isSpectator() || !player.mayBuild()
                || !player.getMainHandItem().is(ModItems.SEED_SOWER.get())) {
            return;
        }

        Inventory inventory = player.getInventory();
        Item seedItem = firstCropSeed(inventory);
        if (seedItem == null) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.seed_sower_no_seed"));
            return;
        }

        Block crop = ((BlockItem) seedItem).getBlock();
        BlockState cropState = crop.defaultBlockState();
        int radius = UniqolConfig.SEED_SOWER_RADIUS.get();
        int seedCount = countSeeds(inventory, seedItem);
        int limit = FeaturePolicy.boundedBatchCount(UniqolConfig.MAX_SEED_PLANTS.get(), seedCount,
                UniqolConfig.MAX_SEED_PLANTS.get());
        int planted = 0;
        for (int x = -radius; x <= radius && planted < limit; x++) {
            for (int z = -radius; z <= radius && planted < limit; z++) {
                BlockPos soilPos = event.getPos().offset(x, 0, z);
                BlockPos cropPos = soilPos.above();
                if (!level.hasChunkAt(soilPos) || !level.hasChunkAt(cropPos)
                        || !level.getBlockState(cropPos).isAir()
                        || !player.mayBuild() || !level.mayInteract(player, cropPos)
                        || !cropState.canSurvive(level, cropPos)) {
                    continue;
                }

                int seedSlot = findSeedSlot(inventory, seedItem);
                if (seedSlot < 0) {
                    break;
                }
                if (level.setBlock(cropPos, cropState, Block.UPDATE_ALL)) {
                    ItemStack seeds = inventory.getItem(seedSlot);
                    seeds.shrink(1);
                    if (seeds.isEmpty()) {
                        inventory.setItem(seedSlot, ItemStack.EMPTY);
                    }
                    planted++;
                }
            }
        }

        if (planted > 0) {
            inventory.setChanged();
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.seed_sower_complete", planted));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static Item firstCropSeed(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem
                    && blockItem.getBlock() instanceof CropBlock) {
                return stack.getItem();
            }
        }
        return null;
    }

    private static int findSeedSlot(Inventory inventory, Item seedItem) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            if (inventory.getItem(slot).is(seedItem)) {
                return slot;
            }
        }
        return -1;
    }

    private static int countSeeds(Inventory inventory, Item seedItem) {
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(seedItem)) {
                count += stack.getCount();
            }
        }
        return count;
    }
}