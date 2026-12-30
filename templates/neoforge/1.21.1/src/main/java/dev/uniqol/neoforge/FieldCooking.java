package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FieldCooking {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();
    private static final Map<Item, Item> COOKABLE = Map.of(
            Items.BEEF, Items.COOKED_BEEF,
            Items.PORKCHOP, Items.COOKED_PORKCHOP,
            Items.CHICKEN, Items.COOKED_CHICKEN,
            Items.MUTTON, Items.COOKED_MUTTON,
            Items.RABBIT, Items.COOKED_RABBIT,
            Items.COD, Items.COOKED_COD,
            Items.SALMON, Items.COOKED_SALMON,
            Items.POTATO, Items.BAKED_POTATO);

    private FieldCooking() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel)) {
            return;
        }

        Player player = event.getEntity();
        Inventory inventory = player.getInventory();
        int foodSlot = -1;
        int fuelCount = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (foodSlot < 0 && COOKABLE.containsKey(stack.getItem())) {
                foodSlot = slot;
            }
            if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
                fuelCount += stack.getCount();
            }
        }

        if (foodSlot < 0) {
            return;
        }

        ItemStack rawFood = inventory.getItem(foodSlot);
        int fuelRequired = (rawFood.getCount() + 7) / 8;
        boolean cookKitHeld = player.getMainHandItem().is(ModItems.FIELD_COOK_KIT.get());
        if (!FeaturePolicy.shouldCookFood(CONFIG.isEnabled(Feature.EARLY_AUTOMATION),
                cookKitHeld, true, fuelCount >= fuelRequired)) {
            return;
        }

        inventory.setItem(foodSlot, new ItemStack(COOKABLE.get(rawFood.getItem()), rawFood.getCount()));
        consumeFuel(inventory, fuelRequired);
        inventory.setChanged();
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void consumeFuel(Inventory inventory, int fuelRequired) {
        for (int slot = 0; slot < inventory.getContainerSize() && fuelRequired > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (!stack.is(Items.COAL) && !stack.is(Items.CHARCOAL)) {
                continue;
            }

            int consumed = Math.min(fuelRequired, stack.getCount());
            stack.shrink(consumed);
            fuelRequired -= consumed;
            if (stack.isEmpty()) {
                inventory.setItem(slot, ItemStack.EMPTY);
            }
        }
    }
}