# CurseForge project setup

## Project name

Uniqol

## Summary

Player-triggered farming, livestock, foraging, configurable QoL helpers, and a damage-immune pathfinding ore miner.

## Description

Uniqol adds practical, survival-friendly quality-of-life helpers that cut down on repetitive early-game tasks without automating away player choices.

Right-click mature crops to harvest and replant them. Fabric 1.21.1, Forge 1.20.1/1.21.1/26.1, and NeoForge 1.21.1/26.1 also include the Seed Sower, Livestock Feed Pouch, and Forager's Pouch for capped player-triggered planting, feeding, and visible-drop pickup. The NeoForge editions additionally provide an in-game settings screen for toggling and configuring available helpers, plus the Farmer's Satchel, fishing cues, native-rule tool repair, and a read-only Pantry Planner. The Ore Miner whistle deploys an invulnerable, owner-bound miner that searches every 10 seconds, pathfinds to reachable ores, and consumes pickaxe durability; crouch-use the whistle nearby to recall it. Capped axe tree-felling and pickaxe ore gathering, a filtered Hunter's Pouch with capability-based linked-inventory overflow, recipe-driven batch cooking, and portable crafting/smelting stations provide more early-game help. The Field Kiln accepts FE through its energy capability or coal/charcoal; an optional Create bridge handles only single guaranteed milling/crushing outputs. Optional crouch growth consumes bone meal; client repeat-attack and shield-assist controls are opt-in and target hostile mobs. A craftable Field Guide explains the NeoForge tools, filters, settings, and compatibility status in-game. Generic tags and capabilities do not imply a dedicated GregTech or Ex Nihilo integration; those adapters are not implemented.

Features depend on the loader and Minecraft version:

- **Fabric 1.21.1 and Forge 1.20.1, 1.21.1, and 26.1:** right-click mature-crop harvesting plus Seed Sower, Livestock Feed Pouch, and Forager's Pouch.
- **NeoForge 1.21.1 and 26.1:** all shared tools above, plus configurable farming, fishing cues, repairs, pantry previews, the pathfinding Ore Miner, tree/ore gathering, linked inventory, optional Create integration, cooking/stations, and the Field Guide.

NeoForge's Mods → Uniqol → Config screen provides categorized toggles and adjustable ranges/caps, item/block ID or `#tag` allowlists, seed reservation, crouch growth, linked-inventory routing, repair warnings, and the opt-in Create recipe bridge. Auto-attack and shield-assist toggles are client-local settings. Server settings are editable only by a local-world owner or server operator; crop preferences and pouch links are session-only. The NeoForge-only helpers and settings screen are available on NeoForge 1.21.1 and 26.1; Fabric and Forge use fixed conservative limits for the three shared early-game tools. Ore gathering recognizes common `c:ores` and legacy `forge:ores` tags; random or multi-output Create recipes remain for Create machinery. Please download only the file matching both your Minecraft version and mod loader; Forge and NeoForge files are not interchangeable.

## Suggested project settings

- **Main category:** Quality of Life.
- **Additional categories:** Farming and Utility, if available in the category picker.
- **Comments:** Allow comments so players can report compatibility issues and suggest improvements.
- **Unlisted:** Leave unchecked if you want the project discoverable in CurseForge search.
- **Version files:** Upload each built JAR as a separate file and select its exact Minecraft version and loader. Do not advertise a target until its distributable has been built and checked.

## Logo / project image brief

Make a square, high-contrast pixel-art emblem: a small field satchel beside a bright sprout, with a tiny axe and cooked-food accent to hint at the mod's early-game helpers. Use a textured, earthy background rather than a flat or gradient fill; keep the silhouette bold at thumbnail size, and avoid Minecraft branding, game logos, or other trademarked art.