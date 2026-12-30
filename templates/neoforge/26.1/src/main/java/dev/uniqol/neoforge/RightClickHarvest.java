package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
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
        boolean areaHarvest = satchelHeld && CONFIG.isEnabled(Feature.EARLY_AUTOMATION);
        int radius = areaHarvest ? 1 : 0;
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

                boolean mayModify = player.mayBuild() && level.mayInteract(player, cropPos);
                boolean shouldHarvest = areaHarvest
                        ? FeaturePolicy.shouldHarvestArea(CONFIG.isEnabled(Feature.EARLY_AUTOMATION),
                                true, true, mayModify)
                        : FeaturePolicy.shouldHarvest(CONFIG.isEnabled(Feature.RIGHT_CLICK_HARVEST),
                                true, true, mayModify);
                if (!shouldHarvest) {
                    continue;
                }

                Block.dropResources(state, serverLevel, cropPos, serverLevel.getBlockEntity(cropPos),
                        player, player.getItemInHand(event.getHand()));
                level.setBlock(cropPos, replantedState, Block.UPDATE_ALL);
                harvested = true;
            }
        }

        if (harvested) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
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