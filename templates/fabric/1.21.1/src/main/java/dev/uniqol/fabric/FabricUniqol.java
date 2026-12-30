package dev.uniqol.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class FabricUniqol implements ModInitializer {
    @Override
    public void onInitialize() {
        UseBlockCallback.EVENT.register(RightClickHarvest::interact);
    }
}