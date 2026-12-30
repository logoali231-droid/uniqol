package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import java.util.Comparator;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class LivestockHelper {
    private LivestockHelper() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ModItems.FEED_POUCH.get())) {
            return;
        }

        Player player = event.getEntity();
        if (player.isSpectator() || !player.mayBuild()) {
            return;
        }

        int range = UniqolConfig.FEED_POUCH_RANGE.get();
        int limit = UniqolConfig.FEED_POUCH_MAX_ANIMALS.get();
        List<Animal> animals = level.getEntitiesOfClass(Animal.class,
                        player.getBoundingBox().inflate(range), animal -> animal.isAlive()
                                && animal.canFallInLove()
                                && player.distanceToSqr(animal) <= (double) range * range
                                && level.mayInteract(player, animal.blockPosition()))
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).toList();
        Inventory inventory = player.getInventory();
        int[] available = foodCounts(player);
        int maxToFeed = FeaturePolicy.boundedBatchCount(animals.size(),
                totalFeedForAnimals(player, animals, available), limit);

        if (player.isShiftKeyDown()) {
            int preview = 0;
            for (Animal animal : animals) {
                if (preview >= maxToFeed) {
                    break;
                }
                int slot = findFoodSlot(player, animal, available);
                if (slot >= 0) {
                    available[slot]--;
                    preview++;
                }
            }
            player.sendSystemMessage(Component.translatable("message.uniqol.feed_pouch_preview", preview));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        int fed = 0;
        for (Animal animal : animals) {
            if (fed >= maxToFeed) {
                break;
            }
            int slot = findFoodSlot(player, animal, available);
            if (slot < 0) {
                break;
            }
            ItemStack food = stackAt(player, slot);
            animal.setInLove(player);
            food.shrink(1);
            available[slot]--;
            if (food.isEmpty() && slot < inventory.getContainerSize()) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
            fed++;
        }
        inventory.setChanged();
        player.sendSystemMessage(Component.translatable("message.uniqol.feed_pouch_complete", fed));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static int[] foodCounts(Player player) {
        int size = player.getInventory().getContainerSize() + 1;
        int[] counts = new int[size];
        for (int slot = 0; slot < size; slot++) {
            counts[slot] = stackAt(player, slot).getCount();
        }
        return counts;
    }

    private static int findFoodSlot(Player player, Animal animal, int[] available) {
        for (int slot = 0; slot < available.length; slot++) {
            ItemStack stack = stackAt(player, slot);
            if (available[slot] > 0 && !stack.isEmpty() && animal.isFood(stack)) {
                return slot;
            }
        }
        return -1;
    }

    private static int totalFeedForAnimals(Player player, List<Animal> animals, int[] available) {
        int total = 0;
        for (int slot = 0; slot < available.length; slot++) {
            ItemStack stack = stackAt(player, slot);
            if (!stack.isEmpty() && animals.stream().anyMatch(animal -> animal.isFood(stack))) {
                total += available[slot];
            }
        }
        return total;
    }

    private static ItemStack stackAt(Player player, int slot) {
        int inventorySize = player.getInventory().getContainerSize();
        return slot == inventorySize ? player.getOffhandItem() : player.getInventory().getItem(slot);
    }
}