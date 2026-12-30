package dev.uniqol.forgecommon;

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
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public final class LivestockHelper {
    private static final int RANGE = 6;
    private static final int MAX_ANIMALS = 4;

    private LivestockHelper() {
    }

    public static boolean onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ForgeModItems.FEED_POUCH.get())) {
            return false;
        }

        Player player = event.getEntity();
        if (player.isSpectator() || !player.mayBuild()) {
            return false;
        }

        List<Animal> animals = level.getEntitiesOfClass(Animal.class,
                        player.getBoundingBox().inflate(RANGE), animal -> animal.isAlive()
                                && animal.canFallInLove()
                                && player.distanceToSqr(animal) <= (double) RANGE * RANGE
                                && level.mayInteract(player, animal.blockPosition()))
                .stream().sorted(Comparator.comparingDouble(player::distanceToSqr)).toList();
        Inventory inventory = player.getInventory();
        int[] available = foodCounts(player);
        int maxToFeed = FeaturePolicy.boundedBatchCount(animals.size(),
                totalFeedForAnimals(player, animals, available), MAX_ANIMALS);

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
            ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
            return true;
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
        ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
        return true;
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