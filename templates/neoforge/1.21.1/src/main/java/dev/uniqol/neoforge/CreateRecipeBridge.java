package dev.uniqol.neoforge;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.neoforged.fml.ModList;

public final class CreateRecipeBridge {
    private static final List<String> RECIPE_PATHS = List.of("milling", "crushing");

    private CreateRecipeBridge() {
    }

    public static ItemStack processingResult(ServerLevel level, SingleRecipeInput input) {
        if (!UniqolConfig.CREATE_RECIPE_BRIDGE.get() || !ModList.get().isLoaded("create")) {
            return ItemStack.EMPTY;
        }
        for (String path : RECIPE_PATHS) {
            ResourceLocation id = ResourceLocation.tryParse("create:" + path);
            if (id == null) {
                continue;
            }
            RecipeType<?> type = BuiltInRegistries.RECIPE_TYPE.getOptional(id).orElse(null);
            if (type == null) {
                continue;
            }
            try {
                Recipe<?> recipe = findRecipe(level, type, input);
                if (recipe != null) {
                    if (matches(recipe, input, level)) {
                        ItemStack result = guaranteedOutput(recipe);
                        if (!result.isEmpty()) {
                            return result;
                        }
                    }
                }
            } catch (RuntimeException exception) {
                return ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Recipe<?> findRecipe(ServerLevel level, RecipeType<?> type, SingleRecipeInput input) {
        Object holder = level.getRecipeManager().getRecipeFor((RecipeType) type, input, level).orElse(null);
        return holder instanceof RecipeHolder<?> recipeHolder ? recipeHolder.value() : null;
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static boolean matches(Recipe<?> recipe, SingleRecipeInput input, ServerLevel level) {
        return ((Recipe) recipe).matches(input, level);
    }

    private static ItemStack guaranteedOutput(Recipe<?> recipe) {
        try {
            Method resultsMethod = recipe.getClass().getMethod("getRollableResults");
            Object value = resultsMethod.invoke(recipe);
            if (!(value instanceof List<?> results) || results.size() != 1) {
                return ItemStack.EMPTY;
            }
            Object result = results.getFirst();
            float chance = ((Number) result.getClass().getMethod("getChance").invoke(result)).floatValue();
            if (chance < 1.0F) {
                return ItemStack.EMPTY;
            }
            Object stack = result.getClass().getMethod("getStack").invoke(result);
            return stack instanceof ItemStack itemStack ? itemStack.copy() : ItemStack.EMPTY;
        } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException
                | ClassCastException exception) {
            return ItemStack.EMPTY;
        }
    }
}