package dev.uniqol.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;

public final class FabricUniqol implements ModInitializer {
    @Override
    public void onInitialize() {
        ModItems.register();
        UseBlockCallback.EVENT.register(FarmerSatchel::interact);
        UseBlockCallback.EVENT.register(RightClickHarvest::interact);
        UseBlockCallback.EVENT.register(TreeFelling::interact);
        UseBlockCallback.EVENT.register(OreVeinMining::interact);
        UseBlockCallback.EVENT.register(AutomationTools::useBlock);
        UseItemCallback.EVENT.register(AutomationTools::useItem);
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                FieldGuide.clearPlayer(handler.player.getUuid()));
    }
}