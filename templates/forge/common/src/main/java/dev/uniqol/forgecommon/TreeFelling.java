package dev.uniqol.forgecommon;

import dev.uniqol.core.TreeStructurePolicy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class TreeFelling {
    private static final int MAX_RADIUS = 6;
    private static final int MAX_LOGS = 32;

    private TreeFelling() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getEntity();
        BlockPos start = event.getPos().immutable();
        ItemStack axe = player.getMainHandItem();
        if (player.isSpectator() || !player.isCrouching() || !axe.is(ItemTags.AXES)
                || !level.getBlockState(start).is(BlockTags.LOGS)
                || !mayModify(player, level, start)) {
            return;
        }

        List<BlockPos> connectedLogs = findConnectedLogs(level, player, start);
        Set<TreeStructurePolicy.Position> treeLogs = identifyNaturalTreeLogs(level, connectedLogs);
        if (!treeLogs.contains(position(start))) {
            return;
        }

        int felled = 0;
        for (BlockPos pos : connectedLogs) {
            if (!treeLogs.contains(position(pos)) || axe.isEmpty() || !level.hasChunkAt(pos)) {
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!state.is(BlockTags.LOGS) || !mayModify(player, level, pos)) {
                continue;
            }
            var blockEntity = level.getBlockEntity(pos);
            if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
                Block.dropResources(state, level, pos, blockEntity, player, axe);
                ForgeItemDamage.hurtAndBreak(axe, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                felled++;
            }
        }

        if (felled > 0) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.uniqol.tree_felled", felled));
            ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
        }
    }

    private static List<BlockPos> findConnectedLogs(ServerLevel level, Player player, BlockPos start) {
        List<BlockPos> logs = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !level.getBlockState(pos).is(BlockTags.LOGS)
                    || !mayModify(player, level, pos)) {
                continue;
            }
            logs.add(pos);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) {
                            continue;
                        }
                        BlockPos next = pos.offset(x, y, z);
                        if (Math.abs(next.getX() - start.getX()) > MAX_RADIUS
                                || Math.abs(next.getY() - start.getY()) > MAX_RADIUS
                                || Math.abs(next.getZ() - start.getZ()) > MAX_RADIUS
                                || !visited.add(next) || !level.hasChunkAt(next)) {
                            continue;
                        }
                        if (level.getBlockState(next).is(BlockTags.LOGS)) {
                            queue.addLast(next);
                        }
                    }
                }
            }
        }
        return logs;
    }

    private static Set<TreeStructurePolicy.Position> identifyNaturalTreeLogs(ServerLevel level,
            List<BlockPos> connectedLogs) {
        Set<TreeStructurePolicy.Position> positions = new HashSet<>();
        Set<TreeStructurePolicy.Position> groundedLogs = new HashSet<>();
        Set<TreeStructurePolicy.Position> naturalLeaves = new HashSet<>();
        for (BlockPos pos : connectedLogs) {
            TreeStructurePolicy.Position position = position(pos);
            positions.add(position);
            if (isNaturalGround(level.getBlockState(pos.below()))) {
                groundedLogs.add(position);
            }
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 3; y++) {
                    for (int z = -2; z <= 2; z++) {
                        BlockPos leafPos = pos.offset(x, y, z);
                        if (!level.hasChunkAt(leafPos)) {
                            continue;
                        }
                        BlockState leaf = level.getBlockState(leafPos);
                        if (leaf.is(BlockTags.LEAVES)
                                && (!leaf.hasProperty(LeavesBlock.PERSISTENT)
                                || !leaf.getValue(LeavesBlock.PERSISTENT))) {
                            naturalLeaves.add(position(leafPos));
                        }
                    }
                }
            }
        }
        return TreeStructurePolicy.selectNaturalTreeLogs(positions, groundedLogs, naturalLeaves);
    }

    private static boolean isNaturalGround(BlockState state) {
        return state.is(BlockTags.DIRT) || state.is(BlockTags.SAND)
                || state.is(Blocks.GRASS_BLOCK) || state.is(Blocks.COARSE_DIRT)
                || state.is(Blocks.PODZOL) || state.is(Blocks.MYCELIUM)
                || state.is(Blocks.ROOTED_DIRT) || state.is(Blocks.MUD)
                || state.is(Blocks.MOSS_BLOCK);
    }

    private static boolean mayModify(Player player, ServerLevel level, BlockPos pos) {
        return player.mayBuild() && level.mayInteract(player, pos);
    }

    private static TreeStructurePolicy.Position position(BlockPos pos) {
        return new TreeStructurePolicy.Position(pos.getX(), pos.getY(), pos.getZ());
    }
}