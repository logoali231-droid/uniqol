package dev.uniqol.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class FabricUniqol implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.register();
        UseBlockCallback.EVENT.register(RightClickHarvest::interact);
        UseBlockCallback.EVENT.register(AutomationTools::useBlock);
        UseItemCallback.EVENT.register(AutomationTools::useItem);
    }
}