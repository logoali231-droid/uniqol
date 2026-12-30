package dev.uniqol.neoforge;

import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class UniqolConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SATCHEL_RADIUS;
    public static final ModConfigSpec.IntValue SEED_SOWER_RADIUS;
    public static final ModConfigSpec.IntValue MAX_SEED_PLANTS;
    public static final ModConfigSpec.IntValue FEED_POUCH_RANGE;
    public static final ModConfigSpec.IntValue FEED_POUCH_MAX_ANIMALS;
    public static final ModConfigSpec.IntValue FORAGER_RANGE;
    public static final ModConfigSpec.IntValue FORAGER_MAX_ITEMS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FORAGER_FILTER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CROP_FILTER;
    public static final ModConfigSpec.BooleanValue RESERVE_REPLANT_SEED;
    public static final ModConfigSpec.IntValue MAX_TREE_LOGS;
    public static final ModConfigSpec.IntValue MAX_ORE_VEIN;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> POUCH_FILTER;
    public static final ModConfigSpec.BooleanValue LOW_HEALTH_REMINDER;
    public static final ModConfigSpec.BooleanValue HOTBAR_RESTOCK;
    public static final ModConfigSpec.BooleanValue SQUAT_GROWTH;
    public static final ModConfigSpec.BooleanValue REPAIR_WARNINGS;
    public static final ModConfigSpec.BooleanValue CREATE_RECIPE_BRIDGE;
    public static final ModConfigSpec.IntValue LINKED_CONTAINER_RANGE;
    public static final ModConfigSpec.BooleanValue AUTO_ATTACK;
    public static final ModConfigSpec.BooleanValue AUTO_SHIELD;
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec CLIENT_SPEC;

    static {
        BUILDER.push("farming");
        SATCHEL_RADIUS = BUILDER
                .comment("Farmer's Satchel radius in blocks; 1 is the original 3x3 area.")
                .defineInRange("satchel_radius", 1, 1, 3);
        CROP_FILTER = BUILDER
                .comment("Optional block ID or #tag allowlist for the Farmer's Satchel; empty means all supported crops.")
                .defineList("crop_filter", List.of(), value -> value instanceof String);
        RESERVE_REPLANT_SEED = BUILDER
                .comment("Reserve one seed from harvest drops for replanting vanilla wheat, carrot, potato, and beetroot crops.")
                .define("reserve_replant_seed", false);
        SEED_SOWER_RADIUS = BUILDER
                .comment("Seed Sower planting radius around the clicked farmland block.")
                .defineInRange("seed_sower_radius", 1, 1, 2);
        MAX_SEED_PLANTS = BUILDER
                .comment("Maximum crops planted by one crouch-right-click with the Seed Sower.")
                .defineInRange("max_seed_plants", 9, 1, 25);
        BUILDER.pop();

        BUILDER.push("livestock");
        FEED_POUCH_RANGE = BUILDER.defineInRange("feed_pouch_range", 6, 2, 8);
        FEED_POUCH_MAX_ANIMALS = BUILDER.defineInRange("feed_pouch_max_animals", 4, 1, 8);
        BUILDER.pop();

        BUILDER.push("foraging");
        FORAGER_RANGE = BUILDER.defineInRange("forager_range", 3, 1, 4);
        FORAGER_MAX_ITEMS = BUILDER.defineInRange("forager_max_items", 16, 1, 32);
        FORAGER_FILTER = BUILDER
                .comment("Optional item ID or #tag allowlist for the Forager's Pouch; empty means all dropped items.")
                .defineList("forager_filter", List.of(), value -> value instanceof String);
        BUILDER.pop();

        BUILDER.push("gathering");
        MAX_TREE_LOGS = BUILDER
                .comment("Maximum connected logs felled by one crouch-right-click with an axe.")
                .defineInRange("max_tree_logs", 32, 1, 128);
        MAX_ORE_VEIN = BUILDER
                .comment("Maximum connected ore blocks mined by one crouch-right-click with a pickaxe; 0 disables ore gathering.")
                .defineInRange("max_ore_vein", 16, 0, 64);
        BUILDER.pop();

        BUILDER.push("hunting");
        POUCH_FILTER = BUILDER
                .comment("Optional item ID or #tag allowlist for the Hunter's Pouch; empty means all drops.")
                .defineList("pouch_filter", List.of(), value -> value instanceof String);
        LINKED_CONTAINER_RANGE = BUILDER
                .comment("Maximum distance for routing Hunter's Pouch overflow to its linked container.")
                .defineInRange("linked_container_range", 32, 8, 64);
        BUILDER.pop();

        BUILDER.push("survival");
        LOW_HEALTH_REMINDER = BUILDER
                .comment("Periodically remind players to eat when low on health and hungry.")
                .define("low_health_reminder", true);
        HOTBAR_RESTOCK = BUILDER
                .comment("Automatically refill partially used hotbar stacks from matching inventory stacks.")
                .define("hotbar_restock", false);
        SQUAT_GROWTH = BUILDER
                .comment("When enabled, crouching near crops consumes bone meal to grow one nearby crop every two seconds.")
                .define("squat_growth", false);
        REPAIR_WARNINGS = BUILDER
                .comment("Remind players carrying a Field Repair Kit when a hotbar tool is nearly broken.")
                .define("repair_warnings", true);
        BUILDER.pop();

        BUILDER.push("compatibility");
        CREATE_RECIPE_BRIDGE = BUILDER
                .comment("When Create is installed, allow the Field Kiln to run single-output, guaranteed Create milling/crushing recipes.")
                .define("create_recipe_bridge", false);
        BUILDER.pop();

        SPEC = BUILDER.build();

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        clientBuilder.push("controls");
        AUTO_ATTACK = clientBuilder
                .comment("Allow the repeat-attack key to repeatedly attack a targeted hostile mob on this client.")
                .define("auto_attack", false);
        AUTO_SHIELD = clientBuilder
                .comment("Allow the shield-assist key to raise an equipped shield on this client.")
                .define("auto_shield", false);
        clientBuilder.pop();
        CLIENT_SPEC = clientBuilder.build();
    }

    private UniqolConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC);
        container.registerConfig(ModConfig.Type.CLIENT, CLIENT_SPEC);
    }
}