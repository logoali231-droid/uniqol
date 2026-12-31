package dev.uniqol.fabric;

import dev.uniqol.core.TreeStructurePolicy;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class TreeFelling {
    private static final int MAX_RADIUS = 6;
    private static final int MAX_LOGS = 32;

    private TreeFelling() {
    }

    public static ActionResult interact(PlayerEntity player, World world, Hand hand,
            BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)
                || player.isSpectator() || !player.isSneaking()
                || !player.getMainHandStack().isIn(ItemTags.AXES)
                || !world.getBlockState(hit.getBlockPos()).isIn(BlockTags.LOGS)
                || !world.canPlayerModifyAt(player, hit.getBlockPos())) {
            return ActionResult.PASS;
        }

        BlockPos start = hit.getBlockPos().toImmutable();
        List<BlockPos> logs = findConnectedLogs(serverWorld, player, start);
        Set<TreeStructurePolicy.Position> treeLogs = identifyNaturalTreeLogs(serverWorld, logs);
        if (!treeLogs.contains(position(start))) {
            return ActionResult.PASS;
        }

        ItemStack axe = player.getMainHandStack();
        int felled = 0;
        for (BlockPos pos : logs) {
            if (!treeLogs.contains(position(pos)) || axe.isEmpty() || !serverWorld.isChunkLoaded(pos)) {
                continue;
            }
            BlockState state = serverWorld.getBlockState(pos);
            if (!state.isIn(BlockTags.LOGS) || !serverWorld.canPlayerModifyAt(player, pos)) {
                continue;
            }
            var blockEntity = serverWorld.getBlockEntity(pos);
            if (serverWorld.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL)) {
                Block.dropStacks(state, serverWorld, pos, blockEntity, player, axe);
                axe.damage(1, player, EquipmentSlot.MAINHAND);
                felled++;
            }
        }
        if (felled > 0) {
            player.sendMessage(Text.translatable("message.uniqol.tree_felled", felled), false);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private static List<BlockPos> findConnectedLogs(ServerWorld world, PlayerEntity player, BlockPos start) {
        List<BlockPos> logs = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty() && logs.size() < MAX_LOGS) {
            BlockPos pos = queue.removeFirst();
            if (!world.isChunkLoaded(pos) || !world.getBlockState(pos).isIn(BlockTags.LOGS)
                    || !world.canPlayerModifyAt(player, pos)) {
                continue;
            }
            logs.add(pos);
            for (int x = -1; x <= 1; x++) {
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (x == 0 && y == 0 && z == 0) {
                            continue;
                        }
                        BlockPos next = pos.add(x, y, z);
                        if (Math.abs(next.getX() - start.getX()) > MAX_RADIUS
                                || Math.abs(next.getY() - start.getY()) > MAX_RADIUS
                                || Math.abs(next.getZ() - start.getZ()) > MAX_RADIUS
                                || !visited.add(next) || !world.isChunkLoaded(next)) {
                            continue;
                        }
                        if (world.getBlockState(next).isIn(BlockTags.LOGS)) {
                            queue.addLast(next);
                        }
                    }
                }
            }
        }
        return logs;
    }

    private static Set<TreeStructurePolicy.Position> identifyNaturalTreeLogs(ServerWorld world,
            List<BlockPos> logs) {
        Set<TreeStructurePolicy.Position> positions = new HashSet<>();
        Set<TreeStructurePolicy.Position> grounded = new HashSet<>();
        Set<TreeStructurePolicy.Position> leaves = new HashSet<>();
        for (BlockPos pos : logs) {
            TreeStructurePolicy.Position position = position(pos);
            positions.add(position);
            if (isNaturalGround(world.getBlockState(pos.down()))) {
                grounded.add(position);
            }
            for (int x = -2; x <= 2; x++) {
                for (int y = -2; y <= 3; y++) {
                    for (int z = -2; z <= 2; z++) {
                        BlockPos leafPos = pos.add(x, y, z);
                        if (!world.isChunkLoaded(leafPos)) {
                            continue;
                        }
                        BlockState leaf = world.getBlockState(leafPos);
                        if (leaf.isIn(BlockTags.LEAVES)
                                && (!leaf.contains(LeavesBlock.PERSISTENT)
                                || !leaf.get(LeavesBlock.PERSISTENT))) {
                            leaves.add(position(leafPos));
                        }
                    }
                }
            }
        }
        return TreeStructurePolicy.selectNaturalTreeLogs(positions, grounded, leaves);
    }

    private static boolean isNaturalGround(BlockState state) {
        return state.isIn(BlockTags.DIRT) || state.isIn(BlockTags.SAND)
                || state.isOf(Blocks.GRASS_BLOCK) || state.isOf(Blocks.COARSE_DIRT)
                || state.isOf(Blocks.PODZOL) || state.isOf(Blocks.MYCELIUM)
                || state.isOf(Blocks.ROOTED_DIRT) || state.isOf(Blocks.MUD)
                || state.isOf(Blocks.MOSS_BLOCK);
    }

    private static TreeStructurePolicy.Position position(BlockPos pos) {
        return new TreeStructurePolicy.Position(pos.getX(), pos.getY(), pos.getZ());
    }
}