package dev.uniqol.fabric;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class OreVeinMining {
    private static final int MAX_RADIUS = 6;
    private static final int MAX_VEIN = 16;
    private static final TagKey<net.minecraft.block.Block> COMMON_ORES = TagKey.of(RegistryKeys.BLOCK,
            Identifier.of("c", "ores"));
    private static final TagKey<net.minecraft.block.Block> FORGE_ORES = TagKey.of(RegistryKeys.BLOCK,
            Identifier.of("forge", "ores"));

    private OreVeinMining() {
    }

    public static ActionResult interact(PlayerEntity player, World world, Hand hand,
            BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)
                || player.isSpectator() || !player.isSneaking()
                || !player.getMainHandStack().isIn(ItemTags.PICKAXES)
                || !isHarvestableOre(player, world.getBlockState(hit.getBlockPos()))
                || !world.canPlayerModifyAt(player, hit.getBlockPos())) {
            return ActionResult.PASS;
        }

        BlockPos start = hit.getBlockPos().toImmutable();
        List<BlockPos> vein = findConnectedOres(serverWorld, player, start);
        ItemStack pickaxe = player.getMainHandStack();
        int mined = 0;
        for (BlockPos pos : vein) {
            if (pickaxe.isEmpty() || !serverWorld.isChunkLoaded(pos)) {
                break;
            }
            BlockState state = serverWorld.getBlockState(pos);
            if (!isHarvestableOre(player, state) || !serverWorld.canPlayerModifyAt(player, pos)) {
                continue;
            }
            var blockEntity = serverWorld.getBlockEntity(pos);
            if (serverWorld.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL)) {
                Block.dropStacks(state, serverWorld, pos, blockEntity, player, pickaxe);
                pickaxe.damage(1, player, EquipmentSlot.MAINHAND);
                mined++;
            }
        }
        if (mined > 0) {
            player.sendMessage(Text.translatable("message.uniqol.ores_mined", mined), false);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    private static List<BlockPos> findConnectedOres(ServerWorld world, PlayerEntity player, BlockPos start) {
        List<BlockPos> ores = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);
        while (!queue.isEmpty() && ores.size() < MAX_VEIN) {
            BlockPos pos = queue.removeFirst();
            if (!world.isChunkLoaded(pos) || !isHarvestableOre(player, world.getBlockState(pos))
                    || !world.canPlayerModifyAt(player, pos)) {
                continue;
            }
            ores.add(pos);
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
                        if (isHarvestableOre(player, world.getBlockState(next))) {
                            queue.addLast(next);
                        }
                    }
                }
            }
        }
        return ores;
    }

    private static boolean isOre(BlockState state) {
        return state.isIn(COMMON_ORES) || state.isIn(FORGE_ORES)
                || state.isIn(BlockTags.COAL_ORES) || state.isIn(BlockTags.COPPER_ORES)
                || state.isIn(BlockTags.DIAMOND_ORES) || state.isIn(BlockTags.EMERALD_ORES)
                || state.isIn(BlockTags.GOLD_ORES) || state.isIn(BlockTags.IRON_ORES)
                || state.isIn(BlockTags.LAPIS_ORES) || state.isOf(Blocks.NETHER_GOLD_ORE)
                || state.isOf(Blocks.NETHER_QUARTZ_ORE) || state.isIn(BlockTags.REDSTONE_ORES)
                || state.isOf(Blocks.ANCIENT_DEBRIS);
    }

    private static boolean isHarvestableOre(PlayerEntity player, BlockState state) {
        return isOre(state) && state.isIn(BlockTags.PICKAXE_MINEABLE)
                && player.getMainHandStack().isSuitableFor(state);
    }
}