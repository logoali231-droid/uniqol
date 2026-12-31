package dev.uniqol.forgecommon;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ForgeTagKeys {
    private ForgeTagKeys() {
    }

    @SuppressWarnings("unchecked")
    public static TagKey<Block> block(String namespace, String path) {
        Object identifier = createIdentifier(namespace, path);
        for (Method method : TagKey.class.getMethods()) {
            if (!method.getName().equals("create") || method.getParameterCount() != 2
                    || !method.getParameterTypes()[0].isInstance(Registries.BLOCK)
                    || !method.getParameterTypes()[1].isInstance(identifier)) {
                continue;
            }
            try {
                return (TagKey<Block>) method.invoke(null, Registries.BLOCK, identifier);
            } catch (IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Could not create block tag " + namespace + ":" + path, exception);
            }
        }
        throw new IllegalStateException("No compatible block-tag factory found for " + namespace + ":" + path);
    }

    private static Object createIdentifier(String namespace, String path) {
        for (String className : new String[] {
                "net.minecraft.resources.Identifier", "net.minecraft.resources.ResourceLocation"}) {
            try {
                Class<?> identifierClass = Class.forName(className);
                for (String factoryName : new String[] {"fromNamespaceAndPath", "of"}) {
                    try {
                        Method factory = identifierClass.getMethod(factoryName, String.class, String.class);
                        return factory.invoke(null, namespace, path);
                    } catch (NoSuchMethodException ignored) {
                        // Try the next factory or the legacy constructor.
                    }
                }
                Constructor<?> constructor = identifierClass.getConstructor(String.class, String.class);
                return constructor.newInstance(namespace, path);
            } catch (ClassNotFoundException | NoSuchMethodException ignored) {
                // Continue to the alternate identifier class.
            } catch (InstantiationException | IllegalAccessException | InvocationTargetException exception) {
                throw new IllegalStateException("Could not create identifier " + namespace + ":" + path, exception);
            }
        }
        throw new IllegalStateException("No supported identifier type found for " + namespace + ":" + path);
    }
}