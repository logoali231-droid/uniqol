package dev.uniqol.forgecommon;

import java.lang.reflect.InvocationTargetException;
import net.minecraft.world.InteractionResult;

public final class ForgeEventBridge {
    private ForgeEventBridge() {
    }

    public static void cancel(Object event, InteractionResult result) {
        invokeIfPresent(event, "setCancellationResult", InteractionResult.class, result);
        invokeIfPresent(event, "setCanceled", boolean.class, true);
    }

    private static void invokeIfPresent(Object target, String methodName,
            Class<?> argumentType, Object argument) {
        try {
            target.getClass().getMethod(methodName, argumentType).invoke(target, argument);
        } catch (NoSuchMethodException ignored) {
            // Forge's event-bus API cancels events through the Boolean listener result.
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Could not apply legacy Forge event cancellation", exception);
        }
    }
}