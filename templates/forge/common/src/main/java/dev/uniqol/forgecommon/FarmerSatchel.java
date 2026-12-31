package dev.uniqol.forgecommon;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class FarmerSatchel {
    private static final int RADIUS = 1;

    private FarmerSatchel() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getEntity();
        if (player.isSpectator() || !player.mayBuild()
                || !player.getMainHandItem().is(ForgeModItems.FARMER_SATCHEL.get())) {
            return;
        }

        int harvested = 0;
        BlockPos center = event.getPos();
        for (int x = -RADIUS; x <= RADIUS; x++) {
            for (int z = -RADIUS; z <= RADIUS; z++) {
                BlockPos pos = center.offset(x, 0, z);
                if (!level.hasChunkAt(pos) || !level.mayInteract(player, pos)) {
                    continue;
                }

                BlockState state = level.getBlockState(pos);
                BlockState replanted = replantedState(state);
                if (replanted == null) {
                    continue;
                }
                List<ItemStack> drops = new ArrayList<>(Block.getDrops(
                        state, level, pos, level.getBlockEntity(pos), player, player.getMainHandItem()));
                if (!level.setBlock(pos, replanted, Block.UPDATE_ALL)) {
                    continue;
                }
                for (ItemStack drop : drops) {
                    if (!drop.isEmpty()) {
                        Block.popResource(level, pos, drop);
                    }
                }
                harvested++;
            }
        }

        if (harvested > 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.satchel_harvested", harvested));
            ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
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