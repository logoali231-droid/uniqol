package dev.uniqol.fabric;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModItems {
    public static final Item SEED_SOWER = register("seed_sower");
    public static final Item FEED_POUCH = register("feed_pouch");
    public static final Item FORAGER_POUCH = register("forager_pouch");
    public static final Item FARMER_SATCHEL = register("farmer_satchel");
    public static final Item FIELD_GUIDE = register("field_guide");

    private ModItems() {
    }

    private static Item register(String name) {
        Identifier id = Identifier.of("uniqol", name);
        return Registry.register(Registries.ITEM, id, new Item(new Item.Settings().maxCount(1)));
    }

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(SEED_SOWER);
            entries.add(FEED_POUCH);
            entries.add(FORAGER_POUCH);
            entries.add(FARMER_SATCHEL);
            entries.add(FIELD_GUIDE);
        });
    }
}