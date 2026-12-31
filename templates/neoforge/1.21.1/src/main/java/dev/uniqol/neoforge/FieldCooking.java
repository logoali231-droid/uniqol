package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FieldCooking {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();
    private static final List<Item> FUEL_ITEMS = List.of(Items.COAL, Items.CHARCOAL);

    private FieldCooking() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.FIELD_COOK_KIT_ENABLED.get()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }

        Player player = event.getEntity();
        if (!player.getMainHandItem().is(ModItems.FIELD_COOK_KIT.get())) {
            return;
        }

        Inventory inventory = player.getInventory();
        int cookableCount = countCookable(level, inventory);
        int fuelCount = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (FUEL_ITEMS.stream().anyMatch(stack::is)) {
                fuelCount += stack.getCount();
            }
        }

        if (cookableCount == 0) {
            return;
        }

        int fuelRequired = FeaturePolicy.fuelUnitsForBatch(cookableCount, 8);
        if (player.isShiftKeyDown()) {
            player.sendSystemMessage(Component.translatable("message.uniqol.cooking_preview",
                    cookableCount, fuelRequired, fuelCount));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (!FeaturePolicy.shouldProcessBatch(CONFIG.isEnabled(Feature.EARLY_AUTOMATION),
                true, cookableCount > 0, fuelCount >= fuelRequired)) {
            player.sendSystemMessage(Component.translatable("message.uniqol.cooking_fuel_shortage",
                    fuelRequired, fuelCount));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        consumeFuel(inventory, fuelRequired);
        cookInventory(level, player, inventory);
        inventory.setChanged();
        player.sendSystemMessage(Component.translatable("message.uniqol.cooking_complete",
                cookableCount));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static void consumeFuel(Inventory inventory, int fuelRequired) {
        for (int slot = 0; slot < inventory.getContainerSize() && fuelRequired > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (FUEL_ITEMS.stream().noneMatch(stack::is)) {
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

    private static int countCookable(ServerLevel level, Inventory inventory) {
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            if (!recipeResult(level, input).isEmpty()) {
                count += input.getCount();
            }
        }
        return count;
    }

    private static ItemStack recipeResult(ServerLevel level, ItemStack input) {
        if (input.isEmpty() || input.is(Items.COAL) || input.is(Items.CHARCOAL)
                || input.is(ModItems.FIELD_COOK_KIT.get())) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        var smokingRecipe = level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, recipeInput, level);
        if (smokingRecipe.isPresent()) {
            return smokingRecipe.get().value().assemble(recipeInput, level.registryAccess());
        }
        var smeltingRecipe = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        return smeltingRecipe.map(holder -> holder.value().assemble(recipeInput, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
    }

    private static void cookInventory(ServerLevel level, Player player, Inventory inventory) {
        List<ItemStack> overflow = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            ItemStack output = recipeResult(level, input);
            if (output.isEmpty()) {
                continue;
            }
            output.setCount(output.getCount() * input.getCount());
            if (output.getCount() > output.getMaxStackSize()) {
                overflow.add(output.split(output.getCount() - output.getMaxStackSize()));
            }
            inventory.setItem(slot, output);
        }
        for (ItemStack stack : overflow) {
            inventory.add(stack);
            if (!stack.isEmpty()) {
                player.drop(stack, false);
            }
        }
    }
}