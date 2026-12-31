package dev.uniqol.neoforge;

import dev.uniqol.core.FeaturePolicy;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Repairable;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class FieldRepairKit {
    private FieldRepairKit() {
    }

    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!UniqolConfig.FIELD_REPAIR_KIT_ENABLED.get()
                || event.getHand() != InteractionHand.MAIN_HAND
                || !(event.getLevel() instanceof ServerLevel)
                || !event.getItemStack().is(ModItems.FIELD_REPAIR_KIT.get())) {
            return;
        }

        Player player = event.getEntity();
        Inventory inventory = player.getInventory();
        RepairPlan plan = findRepairPlan(inventory);
        if (plan == null) {
            player.sendSystemMessage(Component.translatable("message.uniqol.repair_none"));
        } else if (player.isShiftKeyDown()) {
            sendPreview(player, inventory, plan);
        } else {
            applyRepair(player, inventory, plan);
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    private static RepairPlan findRepairPlan(Inventory inventory) {
        for (int toolSlot = 0; toolSlot < inventory.getContainerSize(); toolSlot++) {
            ItemStack tool = inventory.getItem(toolSlot);
            if (tool.is(ModItems.FIELD_REPAIR_KIT.get()) || !tool.isDamageableItem() || !tool.isDamaged()) {
                continue;
            }
            for (int materialSlot = 0; materialSlot < inventory.getContainerSize(); materialSlot++) {
                ItemStack material = inventory.getItem(materialSlot);
                Repairable repairable = tool.get(DataComponents.REPAIRABLE);
                if (materialSlot != toolSlot && !material.isEmpty() && repairable != null
                        && repairable.isValidRepairItem(material)) {
                    int amount = FeaturePolicy.repairAmount(tool.getDamageValue(), tool.getMaxDamage());
                    return new RepairPlan(toolSlot, materialSlot, amount);
                }
            }
        }
        return null;
    }

    private static void sendPreview(Player player, Inventory inventory, RepairPlan plan) {
        player.sendSystemMessage(Component.translatable("message.uniqol.repair_preview",
                inventory.getItem(plan.toolSlot()).getHoverName(),
                inventory.getItem(plan.materialSlot()).getHoverName(), plan.amount()));
    }

    private static void applyRepair(Player player, Inventory inventory, RepairPlan plan) {
        ItemStack tool = inventory.getItem(plan.toolSlot());
        ItemStack material = inventory.getItem(plan.materialSlot());
        tool.setDamageValue(Math.max(0, tool.getDamageValue() - plan.amount()));
        material.shrink(1);
        if (material.isEmpty()) {
            inventory.setItem(plan.materialSlot(), ItemStack.EMPTY);
        }
        inventory.setChanged();
        player.sendSystemMessage(Component.translatable("message.uniqol.repair_complete",
                tool.getHoverName(), plan.amount()));
    }

    private record RepairPlan(int toolSlot, int materialSlot, int amount) {
    }
}