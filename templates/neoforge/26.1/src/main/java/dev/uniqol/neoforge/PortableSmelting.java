package dev.uniqol.neoforge;

import dev.uniqol.core.Feature;
import dev.uniqol.core.FeatureConfig;
import dev.uniqol.core.FeaturePolicy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class PortableSmelting {
    private static final FeatureConfig CONFIG = FeatureConfig.defaults();

    private PortableSmelting() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.FIELD_KILN_ENABLED.get()
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ModItems.FIELD_KILN.get())) {
            return;
        }

        Player player = event.getEntity();
        Inventory inventory = player.getInventory();
        int smeltableCount = countSmeltable(level, inventory);
        if (smeltableCount == 0) {
            return;
        }

        int fuelCount = countFuel(inventory);
        int fuelRequired = FeaturePolicy.fuelUnitsForBatch(smeltableCount, 8);
        int energyRequired = FeaturePolicy.energyUnitsForBatch(smeltableCount, 100);
        EnergyHandler energy = FieldKilnEnergy.getEnergy(event.getItemStack());
        int energyStored = energy == null ? 0 : energy.getAmountAsInt();
        boolean hasEnergy = energy != null && energyStored >= energyRequired;
        boolean hasFuel = fuelCount >= fuelRequired;
        if (player.isCrouching()) {
            player.sendSystemMessage(Component.translatable("message.uniqol.smelt_preview",
                    smeltableCount, energyRequired, energyStored, fuelRequired, fuelCount));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }
        if (!FeaturePolicy.shouldProcessBatch(CONFIG.isEnabled(Feature.EARLY_AUTOMATION), true,
                smeltableCount > 0, FeaturePolicy.hasBatchPower(hasEnergy, hasFuel))) {
            player.sendSystemMessage(Component.translatable("message.uniqol.smelt_fuel_shortage",
                    energyRequired, energyStored, fuelRequired, fuelCount));
            event.setCancellationResult(InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
        }

        if (hasEnergy) {
            try (Transaction transaction = Transaction.openRoot()) {
                if (energy.extract(energyRequired, transaction) != energyRequired) {
                    return;
                }
                transaction.commit();
            }
        } else {
            consumeFuel(inventory, fuelRequired);
        }
        smeltInventory(level, player, inventory);
        inventory.setChanged();
        player.sendSystemMessage(Component.translatable("message.uniqol.smelt_complete", smeltableCount));
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static int countSmeltable(ServerLevel level, Inventory inventory) {
        int total = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            if (!smeltingResult(level, input).isEmpty()) {
                total += input.getCount();
            }
        }
        return total;
    }

    private static ItemStack smeltingResult(ServerLevel level, ItemStack input) {
        if (input.isEmpty() || input.is(Items.COAL) || input.is(Items.CHARCOAL)
                || input.is(ModItems.FIELD_KILN.get())) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        ItemStack vanillaResult = recipe.map(holder -> holder.value().assemble(recipeInput))
                .orElse(ItemStack.EMPTY);
        return vanillaResult.isEmpty() ? CreateRecipeBridge.processingResult(level, recipeInput) : vanillaResult;
    }

    private static void smeltInventory(ServerLevel level, Player player, Inventory inventory) {
        List<ItemStack> overflow = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            ItemStack output = smeltingResult(level, input);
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

    private static int countFuel(Inventory inventory) {
        int total = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void consumeFuel(Inventory inventory, int amount) {
        for (int slot = 0; slot < inventory.getContainerSize() && amount > 0; slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) {
                int consumed = Math.min(amount, stack.getCount());
                stack.shrink(consumed);
                amount -= consumed;
                if (stack.isEmpty()) {
                    inventory.setItem(slot, ItemStack.EMPTY);
                }
            }
        }
    }
}