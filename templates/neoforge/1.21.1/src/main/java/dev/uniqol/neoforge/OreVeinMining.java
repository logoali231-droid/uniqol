package dev.uniqol.neoforge;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class OreVeinMining {
    private static final int MAX_RADIUS = 6;
    private static final TagKey<Block> COMMON_ORES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("c", "ores"));
    private static final TagKey<Block> FORGE_ORES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("forge", "ores"));

    private OreVeinMining() {
    }

    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }

        Player player = event.getEntity();
        if (!UniqolConfig.ORE_VEIN_MINING_ENABLED.get()
                || player.isSpectator() || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        int maxVein = UniqolConfig.MAX_ORE_VEIN.get();
        BlockPos start = event.getPos().immutable();
        ItemStack pickaxe = player.getMainHandItem();
        BlockState startState = level.getBlockState(start);
        if (maxVein == 0 || !player.isShiftKeyDown() || !pickaxe.is(ItemTags.PICKAXES)
                || !isHarvestableOre(player, startState)
                || !mayModify(player, level, start)) {
            return;
        }

        List<BlockPos> vein = findConnectedOres(level, player, start, maxVein);
        int mined = 0;
        for (BlockPos pos : vein) {
            if (pickaxe.isEmpty() || !level.hasChunkAt(pos)) {
                break;
            }

            BlockState state = level.getBlockState(pos);
            if (!isHarvestableOre(player, state) || !mayModify(player, level, pos)) {
                continue;
            }

            var blockEntity = level.getBlockEntity(pos);
            if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
                Block.dropResources(state, level, pos, blockEntity, player, pickaxe);
                pickaxe.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
                mined++;
            }
        }

        if (mined > 0) {
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
        }
    }

    private static List<BlockPos> findConnectedOres(ServerLevel level, Player player,
            BlockPos start, int maxVein) {
        List<BlockPos> ores = new ArrayList<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        Set<BlockPos> visited = new HashSet<>();
        queue.add(start);
        visited.add(start);

        while (!queue.isEmpty() && ores.size() < maxVein) {
            BlockPos pos = queue.removeFirst();
            if (!level.hasChunkAt(pos) || !isHarvestableOre(player, level.getBlockState(pos))
                    || !mayModify(player, level, pos)) {
                continue;
            }
            ores.add(pos);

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
                        if (isHarvestableOre(player, level.getBlockState(next))) {
                            queue.addLast(next);
                        }
                    }
                }
            }
        }

        return ores;
    }

    private static boolean isOre(BlockState state) {
        return state.is(COMMON_ORES) || state.is(FORGE_ORES)
                || state.is(BlockTags.COAL_ORES) || state.is(BlockTags.COPPER_ORES)
                || state.is(BlockTags.DIAMOND_ORES) || state.is(BlockTags.EMERALD_ORES)
                || state.is(BlockTags.GOLD_ORES) || state.is(BlockTags.IRON_ORES)
                || state.is(BlockTags.LAPIS_ORES) || state.is(Blocks.NETHER_GOLD_ORE)
                || state.is(Blocks.NETHER_QUARTZ_ORE) || state.is(BlockTags.REDSTONE_ORES)
                || state.is(Blocks.ANCIENT_DEBRIS);
    }

    private static boolean isHarvestableOre(Player player, BlockState state) {
        return isOre(state) && state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                && player.hasCorrectToolForDrops(state);
    }

    private static boolean mayModify(Player player, ServerLevel level, BlockPos pos) {
        return player.mayBuild() && level.mayInteract(player, pos);
    }
}