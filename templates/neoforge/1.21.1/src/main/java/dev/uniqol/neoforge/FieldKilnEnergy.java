package dev.uniqol.neoforge;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;

public final class FieldKilnEnergy {
    public static final int CAPACITY = 100_000;
    private static final int MAX_TRANSFER = CAPACITY;
    private static final String ENERGY_KEY = "uniqol_energy";

    private FieldKilnEnergy() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerItem(Capabilities.EnergyStorage.ITEM,
                (stack, context) -> new StackEnergyStorage(stack), ModItems.FIELD_KILN.get());
    }

    private static int stored(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return 0;
        }
        return Math.max(0, Math.min(CAPACITY, data.copyTag().getInt(ENERGY_KEY)));
    }

    private static void setStored(ItemStack stack, int amount) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        CompoundTag tag = data == null ? new CompoundTag() : data.copyTag();
        tag.putInt(ENERGY_KEY, Math.max(0, Math.min(CAPACITY, amount)));
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    private static final class StackEnergyStorage implements IEnergyStorage {
        private final ItemStack stack;

        private StackEnergyStorage(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public int receiveEnergy(int maxReceive, boolean simulate) {
            if (maxReceive <= 0) {
                return 0;
            }
            int current = stored(stack);
            int accepted = Math.min(maxReceive, Math.min(MAX_TRANSFER, CAPACITY - current));
            if (!simulate && accepted > 0) {
                setStored(stack, current + accepted);
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int maxExtract, boolean simulate) {
            if (maxExtract <= 0) {
                return 0;
            }
            int current = stored(stack);
            int extracted = Math.min(maxExtract, Math.min(MAX_TRANSFER, current));
            if (!simulate && extracted > 0) {
                setStored(stack, current - extracted);
            }
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            return stored(stack);
        }

        @Override
        public int getMaxEnergyStored() {
            return CAPACITY;
        }

        @Override
        public boolean canExtract() {
            return true;
        }

        @Override
        public boolean canReceive() {
            return stored(stack) < CAPACITY;
        }
    }
}