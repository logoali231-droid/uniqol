package dev.uniqol.fabric;

import dev.uniqol.core.FeaturePolicy;
import java.util.Comparator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class AutomationTools {
    private static final int SEED_RADIUS = 1;
    private static final int MAX_PLANTS = 9;
    private static final int FEED_RANGE = 6;
    private static final int MAX_ANIMALS = 4;
    private static final int FORAGER_RANGE = 3;
    private static final int MAX_DROPS = 16;

    private AutomationTools() {
    }

    public static ActionResult useBlock(PlayerEntity player, World world, Hand hand,
            net.minecraft.util.hit.BlockHitResult hit) {
        if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)
                || !player.isSneaking() || player.isSpectator()
                || !player.getStackInHand(hand).isOf(ModItems.SEED_SOWER)) {
            return ActionResult.PASS;
        }

        Item seed = firstCropSeed(player);
        if (seed == null) {
            player.sendMessage(Text.translatable("message.uniqol.seed_sower_no_seed"), true);
            return ActionResult.SUCCESS;
        }

        Block crop = ((BlockItem) seed).getBlock();
        BlockState cropState = crop.getDefaultState();
        int seedCount = countSeeds(player, seed);
        int limit = FeaturePolicy.boundedBatchCount(MAX_PLANTS, seedCount, MAX_PLANTS);
        int planted = 0;
        for (int x = -SEED_RADIUS; x <= SEED_RADIUS && planted < limit; x++) {
            for (int z = -SEED_RADIUS; z <= SEED_RADIUS && planted < limit; z++) {
                BlockPos soilPos = hit.getBlockPos().add(x, 0, z);
                BlockPos cropPos = soilPos.up();
                if (!world.isChunkLoaded(soilPos) || !world.isChunkLoaded(cropPos)
                        || !world.getBlockState(cropPos).isAir()
                        || !world.canPlayerModifyAt(player, cropPos)
                        || !cropState.canPlaceAt(world, cropPos)) {
                    continue;
                }

                int slot = findSeedSlot(player, seed);
                if (slot < 0) {
                    break;
                }
                if (serverWorld.setBlockState(cropPos, cropState, Block.NOTIFY_ALL)) {
                    ItemStack stack = player.getInventory().getStack(slot);
                    stack.decrement(1);
                    if (stack.isEmpty()) {
                        player.getInventory().setStack(slot, ItemStack.EMPTY);
                    }
                    planted++;
                }
            }
        }

        if (planted > 0) {
            player.getInventory().markDirty();
            player.sendMessage(Text.translatable("message.uniqol.seed_sower_complete", planted), true);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    public static TypedActionResult<ItemStack> useItem(PlayerEntity player, World world, Hand hand) {
        ItemStack held = player.getStackInHand(hand);
        if (hand != Hand.MAIN_HAND || !(world instanceof ServerWorld serverWorld)
                || player.isSpectator() || !world.canPlayerModifyAt(player, player.getBlockPos())) {
            return TypedActionResult.pass(held);
        }
        if (held.isOf(ModItems.FEED_POUCH)) {
            useFeedPouch(player, serverWorld);
            return TypedActionResult.success(held, false);
        }
        if (held.isOf(ModItems.FORAGER_POUCH) && player instanceof ServerPlayerEntity serverPlayer) {
            useForagerPouch(serverPlayer, serverWorld);
            return TypedActionResult.success(held, false);
        }
        return TypedActionResult.pass(held);
    }

    private static void useFeedPouch(PlayerEntity player, ServerWorld world) {
        List<AnimalEntity> animals = world.getEntitiesByClass(AnimalEntity.class,
                        player.getBoundingBox().expand(FEED_RANGE), animal -> animal.isAlive()
                                && !animal.isInLove()
                                && player.squaredDistanceTo(animal) <= (double) FEED_RANGE * FEED_RANGE
                                && world.canPlayerModifyAt(player, animal.getBlockPos()))
                .stream().sorted(Comparator.comparingDouble(player::squaredDistanceTo)).toList();
        int[] available = foodCounts(player);
        int maxToFeed = FeaturePolicy.boundedBatchCount(animals.size(),
                totalFeedForAnimals(player, animals, available), MAX_ANIMALS);
        if (player.isSneaking()) {
            int preview = 0;
            for (AnimalEntity animal : animals) {
                if (preview >= maxToFeed) {
                    break;
                }
                int slot = findFoodSlot(player, animal, available);
                if (slot >= 0) {
                    available[slot]--;
                    preview++;
                }
            }
            player.sendMessage(Text.translatable("message.uniqol.feed_pouch_preview", preview), true);
            return;
        }

        int fed = 0;
        for (AnimalEntity animal : animals) {
            if (fed >= maxToFeed) {
                break;
            }
            int slot = findFoodSlot(player, animal, available);
            if (slot < 0) {
                continue;
            }
            ItemStack food = stackAt(player, slot);
            animal.lovePlayer(player);
            food.decrement(1);
            available[slot]--;
            fed++;
        }
        player.getInventory().markDirty();
        player.sendMessage(Text.translatable("message.uniqol.feed_pouch_complete", fed), true);
    }

    private static void useForagerPouch(ServerPlayerEntity player, ServerWorld world) {
        List<ItemEntity> drops = world.getEntitiesByClass(ItemEntity.class,
                        player.getBoundingBox().expand(FORAGER_RANGE), drop -> visibleDrop(player, world, drop))
                .stream().sorted(Comparator.comparingDouble(player::squaredDistanceTo))
                .limit(MAX_DROPS).toList();
        if (player.isSneaking()) {
            player.sendMessage(Text.translatable("message.uniqol.forager_preview", drops.size()), true);
            return;
        }
        for (ItemEntity drop : drops) {
            drop.onPlayerCollision(player);
        }
        player.sendMessage(Text.translatable("message.uniqol.forager_used", drops.size()), true);
    }

    private static boolean visibleDrop(PlayerEntity player, ServerWorld world, ItemEntity drop) {
        if (drop.getStack().isEmpty() || !world.isChunkLoaded(drop.getBlockPos())
                || player.squaredDistanceTo(drop) > (double) FORAGER_RANGE * FORAGER_RANGE
                || !world.canPlayerModifyAt(player, drop.getBlockPos())) {
            return false;
        }
        Vec3d end = drop.getPos().add(0.0, drop.getHeight() * 0.5, 0.0);
        return world.raycast(new RaycastContext(player.getEyePos(), end, RaycastContext.ShapeType.COLLIDER,
                RaycastContext.FluidHandling.NONE, player)).getType() == HitResult.Type.MISS;
    }

    private static Item firstCropSeed(PlayerEntity player) {
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem
                    && blockItem.getBlock() instanceof CropBlock) {
                return stack.getItem();
            }
        }
        return null;
    }

    private static int findSeedSlot(PlayerEntity player, Item seed) {
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            if (player.getInventory().getStack(slot).isOf(seed)) {
                return slot;
            }
        }
        return -1;
    }

    private static int countSeeds(PlayerEntity player, Item seed) {
        int count = 0;
        for (int slot = 0; slot < player.getInventory().size(); slot++) {
            ItemStack stack = player.getInventory().getStack(slot);
            if (stack.isOf(seed)) {
                count += stack.getCount();
            }
        }
        return count;
    }

    private static int[] foodCounts(PlayerEntity player) {
        int size = player.getInventory().size() + 1;
        int[] counts = new int[size];
        for (int slot = 0; slot < size; slot++) {
            counts[slot] = stackAt(player, slot).getCount();
        }
        return counts;
    }

    private static int findFoodSlot(PlayerEntity player, AnimalEntity animal, int[] available) {
        for (int slot = 0; slot < available.length; slot++) {
            ItemStack stack = stackAt(player, slot);
            if (available[slot] > 0 && !stack.isEmpty() && animal.isBreedingItem(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private static int totalFeedForAnimals(PlayerEntity player, List<AnimalEntity> animals, int[] available) {
        int total = 0;
        for (int slot = 0; slot < available.length; slot++) {
            ItemStack stack = stackAt(player, slot);
            if (!stack.isEmpty() && animals.stream().anyMatch(animal -> animal.isBreedingItem(stack))) {
                total += available[slot];
            }
        }
        return total;
    }

    private static ItemStack stackAt(PlayerEntity player, int slot) {
        int inventorySize = player.getInventory().size();
        return slot == inventorySize ? player.getOffHandStack() : player.getInventory().getStack(slot);
    }
}