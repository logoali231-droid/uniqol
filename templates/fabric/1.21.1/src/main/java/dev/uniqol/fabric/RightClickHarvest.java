package dev.uniqol.fabric;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;

public final class RightClickHarvest {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();

    private RightClickHarvest() {
    }

    public static ActionResult interact(PlayerEntity player, World world, Hand hand,
            BlockHitResult hitResult) {
        if (hand != Hand.MAIN_HAND || player.isSpectator()) {
            return ActionResult.PASS;
        }

        var pos = hitResult.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof CropBlock crop)) {
            return ActionResult.PASS;
        }

        boolean mayModify = world.isClient || world.canPlayerModifyAt(player, pos);
        if (!FeaturePolicy.shouldHarvest(CONFIG.isEnabled(Feature.RIGHT_CLICK_HARVEST), true,
                crop.isMature(state), mayModify)) {
            return ActionResult.PASS;
        }
        if (world.isClient) {
            return ActionResult.SUCCESS;
        }
        if (!(world instanceof ServerWorld serverWorld)) {
            return ActionResult.PASS;
        }

        Block.dropStacks(state, serverWorld, pos, world.getBlockEntity(pos), player,
                player.getStackInHand(hand));
        world.setBlockState(pos, crop.withAge(0), Block.NOTIFY_ALL);
        return ActionResult.SUCCESS;
    }
}