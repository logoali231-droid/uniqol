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

    private ModItems() {
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(FARMER_SATCHEL.get());
            event.accept(HUNTER_POUCH.get());
            event.accept(FIELD_COOK_KIT.get());
            event.accept(FIELD_GUIDE.get());
        }
    }
}