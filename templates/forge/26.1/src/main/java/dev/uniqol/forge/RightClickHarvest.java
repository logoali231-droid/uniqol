package dev.uniqol.forge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class RightClickHarvest {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();

    private RightClickHarvest() {
    }

    public static boolean onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return false;
        }

        Player player = event.getEntity();
        if (player.isSpectator()) {
            return false;
        }

        var level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CropBlock crop)) {
            return false;
        }

        boolean mayModify = player.mayBuild() && level.mayInteract(player, pos);
        if (!FeaturePolicy.shouldHarvest(CONFIG.isEnabled(Feature.RIGHT_CLICK_HARVEST), true,
                crop.isMaxAge(state), mayModify)) {
            return false;
        }
        if (!(level instanceof ServerLevel serverLevel)) {
            return false;
        }

        Block.dropResources(state, serverLevel, pos, serverLevel.getBlockEntity(pos), player,
                player.getItemInHand(event.getHand()));
        level.setBlock(pos, crop.getStateForAge(0), Block.UPDATE_ALL);
        dev.uniqol.forgecommon.ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
        return true;
    }
}