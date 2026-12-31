package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class PantryPlanner {
    private PantryPlanner() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.PANTRY_PLANNER_ENABLED.get()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel level)
                || !event.getItemStack().is(ModItems.PANTRY_PLANNER.get())) {
            return;
        }

        Player player = event.getEntity();
        Inventory inventory = player.getInventory();
        int cookable = 0;
        int fuel = 0;
        List<Component> details = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            if (input.is(Items.COAL) || input.is(Items.CHARCOAL)) {
                fuel += input.getCount();
                continue;
            }
            ItemStack output = foodResult(level, input);
            if (output.isEmpty()) {
                continue;
            }
            cookable += input.getCount();
            if (details.size() < 5) {
                details.add(Component.translatable("message.uniqol.pantry_item", input.getCount(),
                        input.getHoverName(), output.getHoverName(), input.getCount() * output.getCount()));
            }
        }

        if (cookable == 0) {
            player.sendSystemMessage(Component.translatable("message.uniqol.pantry_empty"));
        } else {
            details.forEach(player::sendSystemMessage);
            int requiredFuel = FeaturePolicy.fuelUnitsForBatch(cookable, 8);
            player.sendSystemMessage(Component.translatable("message.uniqol.pantry_fuel",
                    requiredFuel, fuel, Math.max(0, requiredFuel - fuel)));
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static ItemStack foodResult(ServerLevel level, ItemStack input) {
        if (input.isEmpty() || input.is(ModItems.PANTRY_PLANNER.get())) {
            return ItemStack.EMPTY;
        }
        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        var smoking = level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, recipeInput, level);
        if (smoking.isPresent()) {
            ItemStack result = smoking.get().value().assemble(recipeInput, level.registryAccess());
            if (result.has(DataComponents.FOOD)) {
                return result;
            }
        }
        var smelting = level.getRecipeManager().getRecipeFor(RecipeType.SMELTING, recipeInput, level);
        if (smelting.isPresent()) {
            ItemStack result = smelting.get().value().assemble(recipeInput, level.registryAccess());
            if (result.has(DataComponents.FOOD)) {
                return result;
            }
        }
        return ItemStack.EMPTY;
    }
}