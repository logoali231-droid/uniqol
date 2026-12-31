package dev.uniqol.neoforge;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NeoForgeUniqol.MOD_ID);
    public static final DeferredItem<Item> FARMER_SATCHEL =
            ITEMS.registerItem("farmer_satchel", Item::new);
    public static final DeferredItem<Item> HUNTER_POUCH =
            ITEMS.registerItem("hunter_pouch", Item::new);
    public static final DeferredItem<Item> FIELD_COOK_KIT =
            ITEMS.registerItem("field_cook_kit", Item::new);
    public static final DeferredItem<Item> FIELD_GUIDE =
            ITEMS.registerItem("field_guide", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> PORTABLE_WORKBENCH =
            ITEMS.registerItem("portable_workbench", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> FIELD_KILN =
            ITEMS.registerItem("field_kiln", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> SEED_SOWER =
            ITEMS.registerItem("seed_sower", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> FEED_POUCH =
            ITEMS.registerItem("feed_pouch", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> FORAGER_POUCH =
            ITEMS.registerItem("forager_pouch", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> FISHING_HELPER =
            ITEMS.registerItem("fishing_helper", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> FIELD_REPAIR_KIT =
            ITEMS.registerItem("field_repair_kit", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> PANTRY_PLANNER =
            ITEMS.registerItem("pantry_planner", properties -> new Item(properties.stacksTo(1)));
    public static final DeferredItem<Item> ORE_MINER_WHISTLE =
            ITEMS.registerItem("ore_miner_whistle", properties -> new OreMinerWhistleItem(properties.stacksTo(1)));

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