package dev.uniqol.forge;

import dev.uniqol.forgecommon.ForgeModItems;
import dev.uniqol.forgecommon.FarmerSatchel;
import dev.uniqol.forgecommon.FieldGuide;
import dev.uniqol.forgecommon.ForagerPouch;
import dev.uniqol.forgecommon.LivestockHelper;
import dev.uniqol.forgecommon.OreVeinMining;
import dev.uniqol.forgecommon.SeedSower;
import dev.uniqol.forgecommon.TreeFelling;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ForgeUniqol.MOD_ID)
public final class ForgeUniqol {
    public static final String MOD_ID = "uniqol";

    public ForgeUniqol(FMLJavaModLoadingContext context) {
        var modBusGroup = context.getModBusGroup();
        ForgeModItems.ITEMS.register(modBusGroup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ForgeModItems::addToCreativeTab);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(FarmerSatchel::onRightClickBlock);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(RightClickHarvest::onRightClickBlock);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(TreeFelling::onRightClickBlock);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(OreVeinMining::onRightClickBlock);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(SeedSower::onRightClickBlock);
        PlayerInteractEvent.RightClickItem.BUS.addListener(LivestockHelper::onRightClickItem);
        PlayerInteractEvent.RightClickItem.BUS.addListener(ForagerPouch::onRightClickItem);
        PlayerInteractEvent.RightClickItem.BUS.addListener(FieldGuide::onRightClickItem);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(FieldGuide::onPlayerLogout);
    }
}