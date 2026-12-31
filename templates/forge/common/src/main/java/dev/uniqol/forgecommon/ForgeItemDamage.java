package dev.uniqol.forgecommon;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ForgeItemDamage {
    private ForgeItemDamage() {
    }

    public static void hurtAndBreak(ItemStack stack, Player player, EquipmentSlot slot) {
        for (Method method : ItemStack.class.getMethods()) {
            if (!method.getName().equals("hurtAndBreak") || method.getParameterCount() != 3
                    || method.getParameterTypes()[0] != int.class) {
                continue;
            }
            Class<?> callbackType = method.getParameterTypes()[2];
            Object callback;
            if (callbackType == EquipmentSlot.class) {
                callback = slot;
            } else if (callbackType == Consumer.class) {
                callback = (Consumer<Object>) entity -> broadcastBreakEvent(entity, slot);
            } else {
                continue;
            }
            try {
                method.invoke(stack, 1, player, callback);
                return;
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Could not apply tool durability", exception);
            }
        }
        throw new IllegalStateException("No compatible ItemStack.hurtAndBreak method found");
    }

    private static void broadcastBreakEvent(Object entity, EquipmentSlot slot) {
        for (Method method : entity.getClass().getMethods()) {
            if (method.getName().equals("broadcastBreakEvent")
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0] == EquipmentSlot.class) {
                try {
                    method.invoke(entity, slot);
                    return;
                } catch (IllegalAccessException | InvocationTargetException exception) {
                    throw new IllegalStateException("Could not broadcast a broken tool", exception);
                }
            }
        }
        throw new IllegalStateException("No compatible break-event method found");
    }
}