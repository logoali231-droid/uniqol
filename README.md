# Uniqol

Uniqol is a template-driven Minecraft QoL mod project. Its shared Java core holds feature policy and target compatibility metadata; the Minecraft-facing modules are kept separate because Fabric, Forge, and NeoForge APIs, mappings, and Java requirements change between releases.

Current project release: `1.1.0`.

## Features in playable builds

- **Right-click harvest:** available on Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1. Right-click a mature crop to harvest and replant it.
- **Early-game farming helpers:** available on Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1. Crouch-right-click farmland with the Seed Sower to plant up to nine of a carried crop seed; use the Livestock Feed Pouch to feed up to four nearby breed-ready animals (crouch to preview); activate the Forager's Pouch to collect up to 16 visible nearby item drops (crouch to preview). Fabric and Forge use fixed conservative limits; NeoForge exposes their ranges, caps, and filters in server config.
- **Farming, woodcutting, and mining (all six runnable targets):** the Farmer's Satchel harvests and replants eligible mature crops, berries, cocoa, or nether wart in a fixed 3×3 area. Crouch-right-click a log with an axe or a pickaxe-mineable ore with a pickaxe for capped connected-block harvesting; tree felling requires a grounded trunk with a natural leaf canopy, reducing accidental damage to nearby wooden builds. Tool tier, durability, and block permissions are respected. NeoForge additionally offers configurable area size, crop preferences, and optional seed reservation.
- **Mob loot and cooking (NeoForge 1.21.1 and 26.1 only):** the Hunter's Pouch collects allowed drops from your kills into your inventory, then a linked nearby inventory capability, leaving any remainder in-world. The Field Cook Kit batches items with a loaded smoker/furnace recipe; crouch-right-click previews the total fuel requirement.
- **Portable stations (NeoForge 1.21.1 and 26.1 only):** craft a Portable Workbench from a crafting table and leather, then right-click to open the full crafting menu anywhere. The Field Cook Kit processes recipe-compatible items; the Field Kiln batch-processes items with a furnace recipe, using 100 FE per input or one coal/charcoal per eight inputs. Its energy capability can be charged by compatible technology mods, and crouch-right-click previews energy and fuel needs.
- **Additional task helpers (NeoForge 1.21.1 and 26.1 only):** the Forager's Pouch supports configurable item filters; the Fishing Helper cues on a bite and reports catches without reeling automatically.
- **Repair and food planning (NeoForge 1.21.1 and 26.1 only):** the Field Repair Kit previews native-compatible materials and repairs on activation, while the Pantry Planner reports carried ingredients and fuel needs for loaded smoking/smelting food recipes without consuming anything. A configurable reminder warns about nearly broken hotbar tools when the repair kit is carried.
- **Survival and control helpers (NeoForge 1.21.1 and 26.1 only):** the low-health reminder is on by default; hotbar restocking, bone-meal-powered crouch growth, repeat attack, and shield assist are configurable. Combat helpers are disabled by default, target hostile mobs only, and use rebindable G/H keys; their toggles are client-local because the controls run on the client.
- **Pathfinding Ore Miner (NeoForge 1.21.1 and 26.1 only):** craft the whistle, carry a pickaxe, and right-click to deploy one nearby owner-bound miner. It scans every 10 seconds in a bounded radius, considers up to 128 shared world-query budget units per server tick, and retains the 32 highest-scoring ores found across the full scan before checking one candidate path per tick. Its configurable 32-block deployment-anchor radius limits both ore targets and approach positions; if displaced outside that area, it stops working and navigates back toward the anchor. It routes to safe, visible adjacent mining positions, stages long trips, and recovers from stalls by replanning, trying another approach, then cooling down the blocked destination; door opening and swimming are enabled, but fence traversal stays off. It only mines when the transferred pickaxe is suitable and the owner may edit the block. Crouch-right-click the whistle within 64 blocks to recall it and get the pickaxe back; the miner ignores all damage.
- **Uniqol Field Guide (all six runnable targets):** craft the book and right-click to read one step-by-step page at a time; crouch-right-click to go back. Pages wrap around and reset when you disconnect. NeoForge adds detailed configuration and compatibility diagnostics pages.

NeoForge has a friendly in-game configuration screen: open the Mods page, select Uniqol, then choose Config. Settings are grouped into Farming, Livestock, Foraging, Gathering, Hunting, Survival and Helpers, Portable Stations, Mod Compatibility, and Combat Controls. Use the toggles to enable or disable each helper and adjust its available range, cap, or allowlist. World/server settings can be changed in single-player or by the server owner; when connected to someone else's server, server-owned options are read-only. Client-only repeat-attack and shield-assist controls are kept separate. The same settings remain available in `uniqol-server.toml` and `uniqol-client.toml` for manual administration. Crop preferences and a Hunter's Pouch container link last for the current player session. Fabric and Forge currently use fixed limits for their shared early-game tools and do not yet include this NeoForge configuration screen.

## Anti-grind and GregTech coverage

Uniqol's current anti-grind features reduce repetitive actions without making materials or outputs free: bounded crop harvesting/replanting, seed planting and livestock feeding from carried items, pickup assistance, tree/ore gathering that consumes tool durability, recipe-based batch cooking/smelting with fuel or energy costs, hotbar restocking, repair previews, and a slow bounded Ore Miner that uses the player's pickaxe. Filters use registry IDs and tags, while portable processing follows loaded Minecraft furnace/smoker recipes.

There is **no dedicated GregTech integration yet**. The Field Kiln's energy capability can accept energy from compatible mods, and the optional Create bridge handles a narrow set of guaranteed single-output recipes, but Uniqol does not currently inspect GregTech machines or multiblocks, plan GregTech recipe chains, insert batches into GregTech machines, or integrate with Ex Nihilo, Thermal, or Mekanism APIs. Those are future adapter ideas; no GregTech or Ex Nihilo compatibility should be assumed from generic tag/capability support.

The Farmer's Satchel, safe tree felling, capped ore gathering, and paged Field Guide are now shared across Fabric 1.21.1 and Forge 1.20.1/1.21.1/26.1, as well as NeoForge 1.21.1/26.1. The pathfinding Ore Miner, mob-loot collection, cooking, portable stations, fishing cues, repairs, pantry previews, survival helpers, combat controls, and optional recipe/capability integrations remain NeoForge-only. Fabric 1.20.1/26.1 profiles currently contain compatibility metadata only.

## Cross-mod interoperability

- Ore gathering recognizes vanilla ore tags plus `c:ores` and `forge:ores`, the tag-based replacement for the removed Ore Dictionary API. Filters can also target any block or item tag with a `#namespace:tag` value.
- The Hunter's Pouch inserts through the loader's inventory capability API, so compatible modded inventories can receive overflow. The Field Kiln exposes an energy capability and uses loaded furnace recipes; the Field Cook Kit uses loaded smoking/furnace recipes. No Create dependency is required.
- Create ores are vein-mineable when tagged in a recognized ore tag. If Create is installed and the server enables `create_recipe_bridge`, the Field Kiln can run Create milling/crushing recipes that have exactly one guaranteed output; chance-based or multi-output recipes remain for Create machinery.
- The Field Guide reports optional Create detection, active filter counts, capability/recipe support, and common reasons items or blocks may be rejected.

## Future roadmap (not implemented)

- **Anti-Repetition:** Smart Sieve, batch machine input, material counter, bulk transfer, and Crucible Assistant. Optional Ex Nihilo machine support must respect loaded recipes, durability, and output probabilities.
- **Anti-Complexity:** recipe-chain planner, multiblock inspector, machine recipe preview, resource calculator, and production monitor, starting with optional mod adapters rather than hard dependencies.
- **Universal QoL:** crafting queue, inventory deposit, container search, smart crafting, and per-modpack feature configuration.
- **Additional wishlist:** builder/trowel and line placement, auto-torch and hazard cues, ore pulse, quick-stack, loadout swapping, auto-eat, and low-tech machines remain future work. Multi-chunk mining, tunneling, and autonomous helper companions are still out of scope; the current Ore Miner stays within its loaded, bounded scan area and does not break intervening blocks.
- **Safety/test follow-ups:** irrigation and animal-care previews, shared item/tag filters on Fabric and Forge, plus game tests for protection denial, unloaded chunk edges, inventory exhaustion, tree-versus-structure detection, and pickup through walls.

All roadmap entries are proposals, not shipped features. Automation should preserve material costs and recipe probabilities, stay bounded, and avoid unattended world modification unless it has an explicit, player-built machine and permission checks.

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

The root Gradle build validates the version-neutral policy core and compatibility catalog without loading Minecraft runtime dependencies. All six runnable targets include mature-crop harvesting, Seed Sower, Livestock Feed Pouch, Forager's Pouch, Farmer's Satchel, safe tree felling, capped ore gathering, and the paged Field Guide. NeoForge 1.21.1 and 26.1 additionally include the localized feature configuration screen, pathfinding Ore Miner, configurable crop preferences, fishing cues, repairs, pantry previews, mob-loot collection, cooking, portable crafting, growth, survival, combat, and cross-mod capability/recipe helpers. Fabric 1.20.1 and 26.1 remain compatibility metadata profiles.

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