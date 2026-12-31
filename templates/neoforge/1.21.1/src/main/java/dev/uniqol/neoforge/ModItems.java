package dev.uniqol.neoforge;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NeoForgeUniqol.MOD_ID);
    public static final DeferredItem<Item> FARMER_SATCHEL =
            ITEMS.registerSimpleItem("farmer_satchel", new Item.Properties());
    public static final DeferredItem<Item> HUNTER_POUCH =
            ITEMS.registerSimpleItem("hunter_pouch", new Item.Properties());
    public static final DeferredItem<Item> FIELD_COOK_KIT =
            ITEMS.registerSimpleItem("field_cook_kit", new Item.Properties());
    public static final DeferredItem<Item> FIELD_GUIDE =
            ITEMS.registerSimpleItem("field_guide", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> PORTABLE_WORKBENCH =
            ITEMS.registerSimpleItem("portable_workbench", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> FIELD_KILN =
            ITEMS.registerSimpleItem("field_kiln", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> SEED_SOWER =
            ITEMS.registerSimpleItem("seed_sower", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> FEED_POUCH =
            ITEMS.registerSimpleItem("feed_pouch", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> FORAGER_POUCH =
            ITEMS.registerSimpleItem("forager_pouch", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> FISHING_HELPER =
            ITEMS.registerSimpleItem("fishing_helper", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> FIELD_REPAIR_KIT =
            ITEMS.registerSimpleItem("field_repair_kit", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> PANTRY_PLANNER =
            ITEMS.registerSimpleItem("pantry_planner", new Item.Properties().stacksTo(1));
    public static final DeferredItem<Item> ORE_MINER_WHISTLE =
            ITEMS.register("ore_miner_whistle", () -> new OreMinerWhistleItem(new Item.Properties().stacksTo(1)));

    private ModItems() {
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FARMER_SATCHEL.get());
            event.accept(HUNTER_POUCH.get());
            event.accept(FIELD_COOK_KIT.get());
            event.accept(FIELD_GUIDE.get());
            event.accept(PORTABLE_WORKBENCH.get());
            event.accept(FIELD_KILN.get());
            event.accept(SEED_SOWER.get());
            event.accept(FEED_POUCH.get());
            event.accept(FORAGER_POUCH.get());
            event.accept(FISHING_HELPER.get());
            event.accept(FIELD_REPAIR_KIT.get());
            event.accept(PANTRY_PLANNER.get());
            event.accept(ORE_MINER_WHISTLE.get());
        }
    }
}
