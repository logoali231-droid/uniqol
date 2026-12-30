# Uniqol

Uniqol is a template-driven Minecraft QoL mod project. Its shared Java core holds feature policy and target compatibility metadata; the Minecraft-facing modules are kept separate because Fabric, Forge, and NeoForge APIs, mappings, and Java requirements change between releases.

## Features in playable builds

- **Right-click harvest:** available on Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1. Right-click a mature crop to harvest and replant it.
- **Early-game farming helpers:** available on Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1. Crouch-right-click farmland with the Seed Sower to plant up to nine of a carried crop seed; use the Livestock Feed Pouch to feed up to four nearby breed-ready animals (crouch to preview); activate the Forager's Pouch to collect up to 16 visible nearby item drops (crouch to preview). Fabric and Forge use fixed conservative limits; NeoForge exposes their ranges, caps, and filters in server config.
- **Farming, woodcutting, and mining (NeoForge 1.21.1 and 26.1 only):** the Farmer's Satchel harvests and replants a configurable square of mature crops, berries, cocoa, or nether wart. Crouch-right-click a mature crop with the satchel to set a session-only per-player crop preference; optional seed reservation keeps a dropped seed for vanilla wheat, carrot, potato, or beetroot. Crouch-right-click a log with an axe or a pickaxe-mineable ore with a pickaxe for capped connected-block harvesting; tool tier, durability, and block permissions are respected.
- **Mob loot and cooking (NeoForge 1.21.1 and 26.1 only):** the Hunter's Pouch collects allowed drops from your kills into your inventory, then a linked nearby inventory capability, leaving any remainder in-world. The Field Cook Kit batches items with a loaded smoker/furnace recipe; crouch-right-click previews the total fuel requirement.
- **Portable stations (NeoForge 1.21.1 and 26.1 only):** craft a Portable Workbench from a crafting table and leather, then right-click to open the full crafting menu anywhere. The Field Cook Kit processes recipe-compatible items; the Field Kiln batch-processes items with a furnace recipe, using 100 FE per input or one coal/charcoal per eight inputs. Its energy capability can be charged by compatible technology mods, and crouch-right-click previews energy and fuel needs.
- **Additional task helpers (NeoForge 1.21.1 and 26.1 only):** the Forager's Pouch supports configurable item filters; the Fishing Helper cues on a bite and reports catches without reeling automatically.
- **Repair and food planning (NeoForge 1.21.1 and 26.1 only):** the Field Repair Kit previews native-compatible materials and repairs on activation, while the Pantry Planner reports carried ingredients and fuel needs for loaded smoking/smelting food recipes without consuming anything. A configurable reminder warns about nearly broken hotbar tools when the repair kit is carried.
- **Survival and control helpers (NeoForge 1.21.1 and 26.1 only):** the low-health reminder is on by default; hotbar restocking, bone-meal-powered crouch growth, repeat attack, and shield assist are configurable. Combat helpers are disabled by default, target hostile mobs only, and use rebindable G/H keys; their toggles are client-local because the controls run on the client.
- **Uniqol Field Guide (NeoForge 1.21.1 and 26.1 only):** right-click the craftable book for step-by-step instructions, configuration guidance, station use, and controls.

NeoForge gameplay settings are in `uniqol-server.toml` (the world's `serverconfig` folder on dedicated servers). Satchel and Seed Sower radii, seed planting cap, livestock range/cap, Forager's Pouch range/cap/filter, and crop/pouch filters are configurable; filters accept registry IDs or `#namespace:tag` allowlists. Tree/ore caps, seed reservation, squat growth, linked-container range, repair warnings, Create recipe integration, low-health reminders, and hotbar restocking are also configurable there. The Create milling/crushing bridge is off by default and processes only single, guaranteed outputs. Auto-attack and auto-shield are client settings in `uniqol-client.toml`, not server-enforced options. Crop preferences and a Hunter's Pouch container link last for the current player session; crouch-right-click a different crop or container to change them. Fabric and Forge currently use fixed limits for the three shared early-game tools.

Farmer's Satchel, woodcutting/ore gathering, mob-loot collection, cooking, portable stations, fishing cues, repairs, pantry previews, survival helpers, combat controls, and optional cross-mod integrations remain NeoForge 1.21.1/26.1-only. Fabric 1.20.1/26.1 profiles currently contain compatibility metadata only.

## Cross-mod interoperability

- Ore gathering recognizes vanilla ore tags plus `c:ores` and `forge:ores`, the tag-based replacement for the removed Ore Dictionary API. Filters can also target any block or item tag with a `#namespace:tag` value.
- The Hunter's Pouch inserts through the loader's inventory capability API, so compatible modded inventories can receive overflow. The Field Kiln exposes an energy capability and uses loaded furnace recipes; the Field Cook Kit uses loaded smoking/furnace recipes. No Create dependency is required.
- Create ores are vein-mineable when tagged in a recognized ore tag. If Create is installed and the server enables `create_recipe_bridge`, the Field Kiln can run Create milling/crushing recipes that have exactly one guaranteed output; chance-based or multi-output recipes remain for Create machinery.
- The Field Guide reports optional Create detection, active filter counts, capability/recipe support, and common reasons items or blocks may be rejected.

## Follow-up ideas (not implemented)

- **Irrigation Preview:** outline which nearby farmland is hydrated and show gaps before planting; recognize vanilla and modded farmland without changing growth ticks.
- **Animal Care Preview:** show nearby breed-ready animals, compatible carried food, and how many can be fed before consuming anything; keep breeding player-activated.
- **Shared Tool Filters:** bring NeoForge's item/block ID and `#tag` allowlists to Fabric and Forge, with an in-game preview and safe defaults.
- **Cross-loader game tests:** add automated world tests for permission denial, unloaded chunk boundaries, inventory exhaustion, and pickup through walls on each runnable lane.

## CurseForge project listing

See [`CURSEFORGE.md`](CURSEFORGE.md) for copy-ready project text, supported-download guidance, and a short logo-art brief.

## Compatibility matrix

| Loader | Minecraft | Java | Compatibility notes |
| --- | --- | ---: | --- |
| Fabric | 1.20.1 | 17 | Legacy mapped API |
| Fabric | 1.21.1 | 21 | 1.21 API lane |
| Fabric | 26.1 | 25 | Unobfuscated/non-remapping Loom lane |
| Forge | 1.20.1 | 17 | Legacy Forge API lane |
| Forge | 1.21.1 | 21 | Forge 52 API lane |
| Forge | 26.1 | 25 | Forge 62, current unobfuscated API lane |
| NeoForge | 1.21.1 | 21 | Modern NeoForge API lane |
| NeoForge | 26.1 | 25 | Current NeoForge API lane |

NeoForge 1.20.1 is retained as a historical compatibility profile only; the runnable NeoForge lanes are 1.21.1 and 26.1. Minecraft 26.1 is isolated from the 1.21.x mappings/build setup.

## Project status

The root Gradle build validates the version-neutral policy core and compatibility catalog without loading Minecraft runtime dependencies. Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1 have mature-crop harvesting plus the Seed Sower, Livestock Feed Pouch, and Forager's Pouch. NeoForge 1.21.1 and 26.1 additionally include configurable crop preferences, fishing cues, repairs, pantry previews, tree/ore, mob-loot, cooking, portable crafting, growth, survival, combat, and cross-mod capability/recipe helpers. Fabric 1.20.1 and 26.1 remain compatibility metadata profiles.

Run the shared-core checks with:

```shell
./gradlew test
```

Build the Fabric 1.21.1 mod separately with:

```shell
./gradlew -p templates/fabric/1.21.1 build
```

Build the Forge and NeoForge targets separately with:

```shell
./templates/forge/1.20.1/gradlew -p templates/forge/1.20.1 build
./gradlew -p templates/forge/1.21.1 build
./gradlew -p templates/forge/26.1 build
./gradlew -p templates/neoforge/1.21.1 build
./gradlew -p templates/neoforge/26.1 build
```