package dev.uniqol.neoforge;

import java.util.List;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class UniqolConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.IntValue SATCHEL_RADIUS;
    public static final ModConfigSpec.BooleanValue RIGHT_CLICK_HARVEST_ENABLED;
    public static final ModConfigSpec.BooleanValue FARMER_SATCHEL_ENABLED;
    public static final ModConfigSpec.BooleanValue SEED_SOWER_ENABLED;
    public static final ModConfigSpec.IntValue SEED_SOWER_RADIUS;
    public static final ModConfigSpec.IntValue MAX_SEED_PLANTS;
    public static final ModConfigSpec.BooleanValue LIVESTOCK_HELPER_ENABLED;
    public static final ModConfigSpec.IntValue FEED_POUCH_RANGE;
    public static final ModConfigSpec.IntValue FEED_POUCH_MAX_ANIMALS;
    public static final ModConfigSpec.BooleanValue FORAGER_POUCH_ENABLED;
    public static final ModConfigSpec.IntValue FORAGER_RANGE;
    public static final ModConfigSpec.IntValue FORAGER_MAX_ITEMS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> FORAGER_FILTER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CROP_FILTER;
    public static final ModConfigSpec.BooleanValue RESERVE_REPLANT_SEED;
    public static final ModConfigSpec.BooleanValue TREE_FELLING_ENABLED;
    public static final ModConfigSpec.IntValue MAX_TREE_LOGS;
    public static final ModConfigSpec.BooleanValue ORE_VEIN_MINING_ENABLED;
    public static final ModConfigSpec.IntValue MAX_ORE_VEIN;
    public static final ModConfigSpec.BooleanValue ORE_MINER_ENABLED;
    public static final ModConfigSpec.IntValue MINER_SCAN_RADIUS;
    public static final ModConfigSpec.IntValue MINER_MAX_WORKING_DISTANCE;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> MINER_ORE_FILTER;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> POUCH_FILTER;
    public static final ModConfigSpec.BooleanValue HUNTER_POUCH_ENABLED;
    public static final ModConfigSpec.BooleanValue LOW_HEALTH_REMINDER;
    public static final ModConfigSpec.BooleanValue HOTBAR_RESTOCK;
    public static final ModConfigSpec.BooleanValue SQUAT_GROWTH;
    public static final ModConfigSpec.BooleanValue REPAIR_WARNINGS;
    public static final ModConfigSpec.BooleanValue CREATE_RECIPE_BRIDGE;
    public static final ModConfigSpec.BooleanValue FIELD_COOK_KIT_ENABLED;
    public static final ModConfigSpec.BooleanValue PORTABLE_WORKBENCH_ENABLED;
    public static final ModConfigSpec.BooleanValue FIELD_KILN_ENABLED;
    public static final ModConfigSpec.BooleanValue FISHING_HELPER_ENABLED;
    public static final ModConfigSpec.BooleanValue FIELD_REPAIR_KIT_ENABLED;
    public static final ModConfigSpec.BooleanValue PANTRY_PLANNER_ENABLED;
    public static final ModConfigSpec.IntValue LINKED_CONTAINER_RANGE;
    public static final ModConfigSpec.BooleanValue AUTO_ATTACK;
    public static final ModConfigSpec.BooleanValue AUTO_SHIELD;
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec CLIENT_SPEC;

    static {
        BUILDER.push("farming");
        RIGHT_CLICK_HARVEST_ENABLED = BUILDER
                .comment("Enable right-click harvesting and replanting of mature crops.")
                .translation("config.uniqol.farming.right_click_harvest_enabled")
                .define("right_click_harvest_enabled", true);
        FARMER_SATCHEL_ENABLED = BUILDER
                .comment("Enable the Farmer's Satchel area harvest and replant helper.")
                .translation("config.uniqol.farming.farmer_satchel_enabled")
                .define("farmer_satchel_enabled", true);
        SEED_SOWER_ENABLED = BUILDER
                .comment("Enable the player-activated Seed Sower.")
                .translation("config.uniqol.farming.seed_sower_enabled")
                .define("seed_sower_enabled", true);
        SATCHEL_RADIUS = BUILDER
                .comment("Farmer's Satchel radius in blocks; 1 is the original 3x3 area.")
                .translation("config.uniqol.farming.satchel_radius")
                .defineInRange("satchel_radius", 1, 1, 3);
        CROP_FILTER = BUILDER
                .comment("Optional block ID or #tag allowlist for the Farmer's Satchel; empty means all supported crops.")
                .translation("config.uniqol.farming.crop_filter")
                .defineList("crop_filter", List.of(), value -> value instanceof String);
        RESERVE_REPLANT_SEED = BUILDER
                .comment("Reserve one seed from harvest drops for replanting vanilla wheat, carrot, potato, and beetroot crops.")
                .translation("config.uniqol.farming.reserve_replant_seed")
                .define("reserve_replant_seed", false);
        SEED_SOWER_RADIUS = BUILDER
                .comment("Seed Sower planting radius around the clicked farmland block.")
                .translation("config.uniqol.farming.seed_sower_radius")
                .defineInRange("seed_sower_radius", 1, 1, 2);
        MAX_SEED_PLANTS = BUILDER
                .comment("Maximum crops planted by one crouch-right-click with the Seed Sower.")
                .translation("config.uniqol.farming.max_seed_plants")
                .defineInRange("max_seed_plants", 9, 1, 25);
        BUILDER.pop();

        BUILDER.push("livestock");
        LIVESTOCK_HELPER_ENABLED = BUILDER
                .comment("Enable the player-activated Livestock Feed Pouch.")
                .translation("config.uniqol.livestock.helper_enabled")
                .define("helper_enabled", true);
        FEED_POUCH_RANGE = BUILDER.translation("config.uniqol.livestock.feed_pouch_range")
                .defineInRange("feed_pouch_range", 6, 2, 8);
        FEED_POUCH_MAX_ANIMALS = BUILDER.translation("config.uniqol.livestock.feed_pouch_max_animals")
                .defineInRange("feed_pouch_max_animals", 4, 1, 8);
        BUILDER.pop();

        BUILDER.push("foraging");
        FORAGER_POUCH_ENABLED = BUILDER
                .comment("Enable the player-activated Forager's Pouch.")
                .translation("config.uniqol.foraging.pouch_enabled")
                .define("pouch_enabled", true);
        FORAGER_RANGE = BUILDER.translation("config.uniqol.foraging.range")
                .defineInRange("forager_range", 3, 1, 4);
        FORAGER_MAX_ITEMS = BUILDER.translation("config.uniqol.foraging.max_items")
                .defineInRange("forager_max_items", 16, 1, 32);
        FORAGER_FILTER = BUILDER
                .comment("Optional item ID or #tag allowlist for the Forager's Pouch; empty means all dropped items.")
                .translation("config.uniqol.foraging.filter")
                .defineList("forager_filter", List.of(), value -> value instanceof String);
        BUILDER.pop();

        BUILDER.push("gathering");
        TREE_FELLING_ENABLED = BUILDER
                .comment("Enable bounded tree felling when crouch-right-clicking a recognized tree with an axe.")
                .translation("config.uniqol.gathering.tree_felling_enabled")
                .define("tree_felling_enabled", true);
        MAX_TREE_LOGS = BUILDER
                .comment("Maximum connected logs felled by one crouch-right-click with an axe.")
                .translation("config.uniqol.gathering.max_tree_logs")
                .defineInRange("max_tree_logs", 32, 1, 128);
        ORE_VEIN_MINING_ENABLED = BUILDER
                .comment("Enable bounded vein mining when crouch-right-clicking a suitable ore with a pickaxe.")
                .translation("config.uniqol.gathering.ore_vein_mining_enabled")
                .define("ore_vein_mining_enabled", true);
        MAX_ORE_VEIN = BUILDER
                .comment("Maximum connected ore blocks mined by one crouch-right-click with a pickaxe; 0 disables ore gathering.")
                .translation("config.uniqol.gathering.max_ore_vein")
                .defineInRange("max_ore_vein", 16, 0, 64);
        ORE_MINER_ENABLED = BUILDER
                .comment("Enable deployment and operation of the player-owned Ore Miner.")
                .translation("config.uniqol.gathering.ore_miner_enabled")
                .define("ore_miner_enabled", true);
        MINER_SCAN_RADIUS = BUILDER
                .comment("Ore Miner scan radius in blocks; scans every 200 ticks using at most 128 shared query-budget units per tick.")
                .translation("config.uniqol.gathering.miner_scan_radius")
                .defineInRange("miner_scan_radius", 8, 4, 12);
        MINER_MAX_WORKING_DISTANCE = BUILDER
                .comment("Maximum distance in blocks that the Ore Miner may work from its deployment anchor.")
                .translation("config.uniqol.gathering.miner_max_working_distance")
                .defineInRange("miner_max_working_distance", 32, 8, 48);
        MINER_ORE_FILTER = BUILDER
                .comment("Optional Ore Miner block ID or #tag allowlist; empty uses vanilla and common ore tags.")
                .translation("config.uniqol.gathering.miner_ore_filter")
                .defineList("miner_ore_filter", List.of(), value -> value instanceof String);
        BUILDER.pop();

        BUILDER.push("hunting");
        HUNTER_POUCH_ENABLED = BUILDER
                .comment("Enable mob-drop collection and linked-container overflow for the Hunter's Pouch.")
                .translation("config.uniqol.hunting.pouch_enabled")
                .define("pouch_enabled", true);
        POUCH_FILTER = BUILDER
                .comment("Optional item ID or #tag allowlist for the Hunter's Pouch; empty means all drops.")
                .translation("config.uniqol.hunting.pouch_filter")
                .defineList("pouch_filter", List.of(), value -> value instanceof String);
        LINKED_CONTAINER_RANGE = BUILDER
                .comment("Maximum distance for routing Hunter's Pouch overflow to its linked container.")
                .translation("config.uniqol.hunting.linked_container_range")
                .defineInRange("linked_container_range", 32, 8, 64);
        BUILDER.pop();

        BUILDER.push("survival");
        LOW_HEALTH_REMINDER = BUILDER
                .comment("Periodically remind players to eat when low on health and hungry.")
                .translation("config.uniqol.survival.low_health_reminder")
                .define("low_health_reminder", true);
        HOTBAR_RESTOCK = BUILDER
                .comment("Automatically refill partially used hotbar stacks from matching inventory stacks.")
                .translation("config.uniqol.survival.hotbar_restock")
                .define("hotbar_restock", false);
        SQUAT_GROWTH = BUILDER
                .comment("When enabled, crouching near crops consumes bone meal to grow one nearby crop every two seconds.")
                .translation("config.uniqol.survival.squat_growth")
                .define("squat_growth", false);
        REPAIR_WARNINGS = BUILDER
                .comment("Remind players carrying a Field Repair Kit when a hotbar tool is nearly broken.")
                .translation("config.uniqol.survival.repair_warnings")
                .define("repair_warnings", true);
        FISHING_HELPER_ENABLED = BUILDER
                .comment("Enable bite and catch notifications while using the Fishing Helper.")
                .translation("config.uniqol.survival.fishing_helper_enabled")
                .define("fishing_helper_enabled", true);
        FIELD_REPAIR_KIT_ENABLED = BUILDER
                .comment("Enable manual repair previews and repairs from the Field Repair Kit.")
                .translation("config.uniqol.survival.field_repair_kit_enabled")
                .define("field_repair_kit_enabled", true);
        PANTRY_PLANNER_ENABLED = BUILDER
                .comment("Enable recipe and fuel previews from the Pantry Planner.")
                .translation("config.uniqol.survival.pantry_planner_enabled")
                .define("pantry_planner_enabled", true);
        BUILDER.pop();

        BUILDER.push("stations");
        FIELD_COOK_KIT_ENABLED = BUILDER
                .comment("Enable the portable recipe-based Field Cook Kit.")
                .translation("config.uniqol.stations.field_cook_kit_enabled")
                .define("field_cook_kit_enabled", true);
        PORTABLE_WORKBENCH_ENABLED = BUILDER
                .comment("Enable the Portable Workbench crafting menu.")
                .translation("config.uniqol.stations.portable_workbench_enabled")
                .define("portable_workbench_enabled", true);
        FIELD_KILN_ENABLED = BUILDER
                .comment("Enable the recipe-based Field Kiln processing.")
                .translation("config.uniqol.stations.field_kiln_enabled")
                .define("field_kiln_enabled", true);
        BUILDER.pop();

        BUILDER.push("compatibility");
        CREATE_RECIPE_BRIDGE = BUILDER
                .comment("When Create is installed, allow the Field Kiln to run single-output, guaranteed Create milling/crushing recipes.")
                .translation("config.uniqol.compatibility.create_recipe_bridge")
                .define("create_recipe_bridge", false);
        BUILDER.pop();

        SPEC = BUILDER.build();

        ModConfigSpec.Builder clientBuilder = new ModConfigSpec.Builder();
        clientBuilder.push("controls");
        AUTO_ATTACK = clientBuilder
                .comment("Allow the repeat-attack key to repeatedly attack a targeted hostile mob on this client.")
                .translation("config.uniqol.controls.auto_attack")
                .define("auto_attack", false);
        AUTO_SHIELD = clientBuilder
                .comment("Allow the shield-assist key to raise an equipped shield on this client.")
                .translation("config.uniqol.controls.auto_shield")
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