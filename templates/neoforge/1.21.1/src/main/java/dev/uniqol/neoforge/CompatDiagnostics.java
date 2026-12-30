package dev.uniqol.neoforge;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;

public final class CompatDiagnostics {
    private CompatDiagnostics() {
    }

    public static void send(Player player) {
        boolean createLoaded = ModList.get().isLoaded("create");
        String createStatus = !createLoaded ? "not installed"
                : UniqolConfig.CREATE_RECIPE_BRIDGE.get() ? "detected; recipe bridge enabled"
                        : "detected; recipe bridge disabled";
        player.sendSystemMessage(Component.translatable("message.uniqol.compat.create", createStatus));
        player.sendSystemMessage(Component.translatable("message.uniqol.compat.filters",
                UniqolConfig.CROP_FILTER.get().size(), UniqolConfig.POUCH_FILTER.get().size(),
                UniqolConfig.FORAGER_FILTER.get().size()));
        player.sendSystemMessage(Component.translatable("message.uniqol.compat.features"));
        player.sendSystemMessage(Component.translatable("message.uniqol.compat.rejections"));
        player.sendSystemMessage(Component.translatable("message.uniqol.compat.create_recipes"));
    }
}
