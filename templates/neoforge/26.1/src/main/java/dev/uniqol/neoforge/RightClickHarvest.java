package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class RightClickHarvest {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();

    private RightClickHarvest() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }

        Player player = event.getEntity();
        if (player.isSpectator()) {
            return;
        }

        var level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }

        boolean satchelHeld = player.getItemInHand(event.getHand()).is(ModItems.FARMER_SATCHEL.get());
        if ((satchelHeld && !UniqolConfig.FARMER_SATCHEL_ENABLED.get())
                || (!satchelHeld && !UniqolConfig.RIGHT_CLICK_HARVEST_ENABLED.get())) {
            return;
        }
        boolean areaHarvest = satchelHeld && CONFIG.isEnabled(Feature.EARLY_AUTOMATION);
        if (areaHarvest && player.isCrouching() && replantedState(level.getBlockState(pos)) != null) {
            CropPreferences.toggle(player, level.getBlockState(pos).getBlock());
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        int radius = areaHarvest ? UniqolConfig.SATCHEL_RADIUS.get() : 0;
        boolean harvested = false;
        for (int x = -radius; x <= radius; x++) {
            for (int z = -radius; z <= radius; z++) {
                BlockPos cropPos = pos.offset(x, 0, z);
                if (!level.hasChunkAt(cropPos)) {
                    continue;
                }

                BlockState state = level.getBlockState(cropPos);
                BlockState replantedState = replantedState(state);
                if (replantedState == null) {
                    continue;
                }
                if (areaHarvest && !UniqolConfig.CROP_FILTER.get().isEmpty()
                        && !CompatFilters.matchesBlock(UniqolConfig.CROP_FILTER.get(), state)) {
                    continue;
                }
                if (areaHarvest && !CropPreferences.allows(player.getUUID(), state.getBlock())) {
                    continue;
                }

                boolean mayModify = player.mayBuild() && level.mayInteract(player, cropPos);
                boolean shouldHarvest = areaHarvest
                        ? FeaturePolicy.shouldHarvestArea(CONFIG.isEnabled(Feature.EARLY_AUTOMATION),
                                true, true, mayModify)
                        : FeaturePolicy.shouldHarvest(CONFIG.isEnabled(Feature.RIGHT_CLICK_HARVEST),
                                true, true, mayModify);
                if (!shouldHarvest) {
                    continue;
                }

                if (!dropHarvestResources(state, serverLevel, cropPos, replantedState, player,
                        player.getItemInHand(event.getHand()))) {
                    continue;
                }
                harvested = true;
            }
        }

        if (harvested) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static boolean dropHarvestResources(BlockState state, ServerLevel level, BlockPos pos,
            BlockState replantedState, Player player, ItemStack tool) {
        var drops = Block.getDrops(state, level, pos, level.getBlockEntity(pos), player, tool);
        Item seed = UniqolConfig.RESERVE_REPLANT_SEED.get() ? seedFor(state.getBlock()) : null;
        ItemStack reservedSeed = null;
        if (seed != null) {
            for (ItemStack drop : drops) {
                if (drop.is(seed) && !drop.isEmpty()) {
                    reservedSeed = drop.split(1);
                    break;
                }
            }
            if (!FeaturePolicy.shouldHarvestWithReservedSeed(true, reservedSeed != null)) {
                return false;
            }
        }
        if (!level.setBlock(pos, replantedState, Block.UPDATE_ALL)) {
            return false;
        }
        if (reservedSeed != null) {
            ItemStack remainder = reservedSeed.copy();
            player.getInventory().add(remainder);
            if (!remainder.isEmpty()) {
                Block.popResource(level, pos, remainder);
            }
        }

        for (ItemStack drop : drops) {
            if (!drop.isEmpty()) {
                Block.popResource(level, pos, drop);
            }
        }
        return true;
    }

    private static Item seedFor(Block crop) {
        if (crop == Blocks.WHEAT) {
            return Items.WHEAT_SEEDS;
        }
        if (crop == Blocks.CARROTS) {
            return Items.CARROT;
        }
        if (crop == Blocks.POTATOES) {
            return Items.POTATO;
        }
        if (crop == Blocks.BEETROOTS) {
            return Items.BEETROOT_SEEDS;
        }
        return null;
    }

    private static BlockState replantedState(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
            return crop.getStateForAge(0);
        }
        if (state.getBlock() instanceof SweetBerryBushBlock
                && state.getValue(SweetBerryBushBlock.AGE) == 3) {
            return state.setValue(SweetBerryBushBlock.AGE, 1);
        }
        if (state.getBlock() instanceof NetherWartBlock
                && state.getValue(NetherWartBlock.AGE) == 3) {
            return state.setValue(NetherWartBlock.AGE, 0);
        }
        if (state.getBlock() instanceof CocoaBlock && state.getValue(CocoaBlock.AGE) == 2) {
            return state.setValue(CocoaBlock.AGE, 0);
        }
        return null;
    }
}