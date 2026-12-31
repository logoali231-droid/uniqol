package dev.uniqol.fabric;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.CropBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.SweetBerryBushBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class FarmerSatchel {
    private static final int RADIUS = 1;

    private FarmerSatchel() {
    }

    public static ActionResult interact(PlayerEntity player, World world, Hand hand,
            BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)
                || player.isSpectator() || !world.canPlayerModifyAt(player, hit.getBlockPos())
                || !player.getStackInHand(hand).isOf(ModItems.FARMER_SATCHEL)) {
            return ActionResult.PASS;
        }

        int harvested = 0;
        BlockPos center = hit.getBlockPos();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                BlockPos pos = center.add(x, 0, z);
                if (!world.isChunkLoaded(pos) || !world.canPlayerModifyAt(player, pos)) {
                    continue;
                }
                BlockState state = world.getBlockState(pos);
                BlockState replanted = replantedState(state);
                if (replanted == null) {
                    continue;
                }
                List<ItemStack> drops = new ArrayList<>(Block.getDroppedStacks(
                        state, serverWorld, pos, world.getBlockEntity(pos), player, player.getStackInHand(hand)));
                if (!serverWorld.setBlockState(pos, replanted, Block.NOTIFY_ALL)) {
                    continue;
                }
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) {
                        Block.dropStack(serverWorld, pos, drop);
                    }
                }
                harvested++;
            }
        }
        if (harvested > 0) {
            player.sendMessage(Text.translatable("message.uniqol.satchel_harvested", harvested), false);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private static BlockState replantedState(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop && crop.isMature(state)) {
            return state.with(CropBlock.AGE, 0);
        }
        if (state.getBlock() instanceof SweetBerryBushBlock
                && state.get(SweetBerryBushBlock.AGE) == 3) {
            return state.with(SweetBerryBushBlock.AGE, 1);
        }
        if (state.getBlock() instanceof NetherWartBlock && state.get(NetherWartBlock.AGE) == 3) {
            return state.with(NetherWartBlock.AGE, 0);
        }
        if (state.getBlock() instanceof CocoaBlock && state.get(CocoaBlock.AGE) == 2) {
            return state.with(CocoaBlock.AGE, 0);
        }
        return null;
    }
}