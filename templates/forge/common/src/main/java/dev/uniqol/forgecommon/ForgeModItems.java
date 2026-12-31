package dev.uniqol.forgecommon;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ForgeModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, "uniqol");
    public static final RegistryObject<Item> SEED_SOWER = ITEMS.register("seed_sower",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FEED_POUCH = ITEMS.register("feed_pouch",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FORAGER_POUCH = ITEMS.register("forager_pouch",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FARMER_SATCHEL = ITEMS.register("farmer_satchel",
            () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> FIELD_GUIDE = ITEMS.register("field_guide",
            () -> new Item(new Item.Properties().stacksTo(1)));

    private ForgeModItems() {
    }

    public static void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(SEED_SOWER.get());
            event.accept(FEED_POUCH.get());
            event.accept(FORAGER_POUCH.get());
            event.accept(FARMER_SATCHEL.get());
            event.accept(FIELD_GUIDE.get());
        }
    }
}