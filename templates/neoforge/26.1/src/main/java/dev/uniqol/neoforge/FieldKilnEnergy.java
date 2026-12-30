package dev.uniqol.neoforge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;

public final class FieldKilnEnergy {
    public static final int CAPACITY = 100_000;
    private static final int MAX_TRANSFER = CAPACITY;
    private static final String ENERGY_KEY = "uniqol_energy";

    private FieldKilnEnergy() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.Energy.ITEM, (stack, itemAccess) -> {
            SimpleEnergyHandler handler = new SimpleEnergyHandler(
                    CAPACITY, MAX_TRANSFER, MAX_TRANSFER, stored(stack)) {
                @Override
                protected void onEnergyChanged(int previousAmount) {
                    setStored(stack, getAmountAsInt());
                }
            };
            return handler;
        }, ModItems.FIELD_KILN.get());
    }

    public static EnergyHandler getEnergy(ItemStack stack) {
        return ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
    }

    private static int stored(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0;
        }
        return Math.max(0, Math.min(CAPACITY, data.copyTag().getIntOr(ENERGY_KEY, 0)));
    }

    private static void setStored(ItemStack stack, int amount) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putInt(ENERGY_KEY, Math.max(0, Math.min(CAPACITY, amount)));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }
}