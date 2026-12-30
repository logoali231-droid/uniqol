package dev.uniqol.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(NeoForgeUniqol.MOD_ID)
public final class NeoForgeUniqol {
    public static final String MOD_ID = "uniqol";

    public NeoForgeUniqol(IEventBus modEventBus) {
        ModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener(RightClickHarvest::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(TreeFelling::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(MobLootCollection::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(FieldCooking::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(FieldGuide::onRightClickItem);
    }
}