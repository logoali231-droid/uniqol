# Uniqol

Uniqol is a template-driven Minecraft QoL mod project. Its shared Java core holds feature policy and target compatibility metadata; the Minecraft-facing modules are kept separate because Fabric, Forge, and NeoForge APIs, mappings, and Java requirements change between releases.

## Planned feature set

- **Squat-grow:** crouching triggers a controlled growth attempt on nearby growable crops.
- **Right-click harvest:** mature crops are harvested and replanted when the platform adapter can safely perform both operations.
- **Auto-attack:** repeat attacks only while the player holds attack, with normal reach and cooldown checks.
- **Auto-shield:** raise an available shield when a threat is detected, without interrupting another item use.
- **Portable stations:** a stick item opens supported crafting and processing stations.
- **Early automation:** the Farmer's Satchel harvests and replants a 3×3 patch of mature crops, including berries, cocoa, and nether wart. Sneak-right-click a log with an axe to fell up to 32 connected logs; carry the Hunter's Pouch in either hand to collect drops from your kills; use the Field Cook Kit to cook an inventory stack of meat or potatoes using coal or charcoal.
- **Uniqol Field Guide:** craft a book with paper and right-click it for step-by-step instructions for the implemented tools; it also clearly distinguishes planned ideas from available features.

## Future QoL ideas

These are brainstorming candidates, not implemented features:

- **Farm planning:** configurable harvest radius, crop filters, and optional seed reservation/replanting for the Farmer's Satchel.
- **Responsible resource gathering:** a capped ore-vein helper and a configurable tree-felling limit, both respecting tool durability and block permissions.
- **Food and survival helpers:** optional low-health food reminders, hotbar restock for torches/tools, and a cooking queue with a fuel preview.
- **Mob-grind sorting:** filters for the Hunter's Pouch and optional routing of overflow to a nearby player-selected container.
- **Portable utility kit:** a genuinely portable crafting menu and small processing stations, with recipes/feature toggles balanced for early game.
- **Player control:** per-feature settings and keybinds, with explicit opt-in for growth boosts, repeat attacks, and shield assistance.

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

The root Gradle build validates the version-neutral policy core and compatibility catalog without loading Minecraft runtime dependencies. Fabric 1.21.1 and Forge 1.20.1/1.21.1/26.1 have right-click crop harvesting; NeoForge 1.21.1 and 26.1 include the expanded farming, woodcutting, mob-loot, and food helpers. Fabric 1.20.1 and 26.1 remain compatibility metadata profiles.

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