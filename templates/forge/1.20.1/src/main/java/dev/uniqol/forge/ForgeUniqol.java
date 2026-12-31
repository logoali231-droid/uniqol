package dev.uniqol.forge;

import dev.uniqol.forgecommon.ForgeModItems;
import dev.uniqol.forgecommon.FarmerSatchel;
import dev.uniqol.forgecommon.FieldGuide;
import dev.uniqol.forgecommon.ForagerPouch;
import dev.uniqol.forgecommon.LivestockHelper;
import dev.uniqol.forgecommon.OreVeinMining;
import dev.uniqol.forgecommon.SeedSower;
import dev.uniqol.forgecommon.TreeFelling;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ForgeUniqol.MOD_ID)
public final class ForgeUniqol {
    public static final String MOD_ID = "uniqol";

    public ForgeUniqol() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeModItems.ITEMS.register(modEventBus);
        modEventBus.addListener(ForgeModItems::addToCreativeTab);
        MinecraftForge.EVENT_BUS.addListener(FarmerSatchel::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(RightClickHarvest::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(TreeFelling::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(OreVeinMining::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(SeedSower::onRightClickBlock);
        MinecraftForge.EVENT_BUS.addListener(LivestockHelper::onRightClickItem);
        MinecraftForge.EVENT_BUS.addListener(ForagerPouch::onRightClickItem);
        MinecraftForge.EVENT_BUS.addListener(FieldGuide::onRightClickItem);
        MinecraftForge.EVENT_BUS.addListener(FieldGuide::onPlayerLogout);
    }
}