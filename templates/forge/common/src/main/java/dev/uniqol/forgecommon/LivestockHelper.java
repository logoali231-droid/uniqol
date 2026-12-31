package dev.uniqol.forgecommon;

import dev.uniqol.core.LivestockFeedPolicy;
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
        List<LivestockFeedPolicy.FeedAssignment> feedPlan = LivestockFeedPolicy.plan(
                available, animals.size(), MAX_ANIMALS, (animalIndex, slot) -> {
                    ItemStack stack = stackAt(player, slot);
                    return !stack.isEmpty() && animals.get(animalIndex).isFood(stack);
                });

        if (player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.uniqol.feed_pouch_preview", feedPlan.size()));
            ForgeEventBridge.cancel(event, InteractionResult.SUCCESS);
            return true;
        }

        int fed = 0;
        for (LivestockFeedPolicy.FeedAssignment assignment : feedPlan) {
            Animal animal = animals.get(assignment.animalIndex());
            int slot = assignment.inventorySlot();
            ItemStack food = stackAt(player, slot);
            animal.setInLove(player);
            food.shrink(1);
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


    private static ItemStack stackAt(Player player, int slot) {
        int inventorySize = player.getInventory().getContainerSize();
        return slot == inventorySize ? player.getOffhandItem() : player.getInventory().getItem(slot);
    }
}