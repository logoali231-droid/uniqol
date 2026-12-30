package dev.uniqol.neoforge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

public final class CropPreferences {
    private static final Map<UUID, Identifier> PREFERENCES = new HashMap<>();

    private CropPreferences() {
    }

    public static void toggle(Player player, Block crop) {
        UUID playerId = player.getUUID();
        Identifier cropId = BuiltInRegistries.BLOCK.getKey(crop);
        if (cropId.equals(PREFERENCES.remove(playerId))) {
            player.sendSystemMessage(Component.translatable("message.uniqol.crop_preference_cleared"));
        } else {
            PREFERENCES.put(playerId, cropId);
            player.sendSystemMessage(Component.translatable("message.uniqol.crop_preference_selected",
                    crop.getName()));
        }
    }

    public static boolean allows(UUID playerId, Block crop) {
        Identifier preference = PREFERENCES.get(playerId);
        return preference == null || preference.equals(BuiltInRegistries.BLOCK.getKey(crop));
    }

    public static void clear(UUID playerId) {
        PREFERENCES.remove(playerId);
    }
}