package dev.uniqol.neoforge;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(NeoForgeUniqol.MOD_ID)
public final class NeoForgeUniqol {
    public static final String MOD_ID = "uniqol";

    public NeoForgeUniqol(IEventBus modEventBus, ModContainer modContainer) {
        UniqolConfig.register(modContainer);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITY_TYPES.register(modEventBus);
        modEventBus.addListener(FieldKilnEnergy::registerCapabilities);
        modEventBus.addListener(ModItems::addToCreativeTab);
        NeoForge.EVENT_BUS.addListener(RightClickHarvest::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(SeedSower::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(LivestockHelper::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(ForagerPouch::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(FishingHelper::onItemFished);
        NeoForge.EVENT_BUS.addListener(FishingHelper::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(FishingHelper::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(FieldRepairKit::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(PantryPlanner::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(TreeFelling::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(OreVeinMining::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(MobLootCollection::onLivingDrops);
        NeoForge.EVENT_BUS.addListener(MobLootCollection::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(MobLootCollection::onPlayerLogout);
        NeoForge.EVENT_BUS.addListener(SurvivalHelpers::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(FieldCooking::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(FieldGuide::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(PortableStations::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(PortableSmelting::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(OreMinerWhistleItem::onRightClickItem);
    }

    @Mod(value = NeoForgeUniqol.MOD_ID, dist = Dist.CLIENT)
    public static final class ClientConfig {
        public ClientConfig(ModContainer modContainer) {
            modContainer.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
        }
    }
}