# CurseForge project setup

## Project name

Uniqol

## Summary

Player-triggered farming, livestock, foraging, configurable QoL helpers, and a damage-immune pathfinding ore miner.

## Description

Uniqol adds practical, survival-friendly quality-of-life helpers that cut down on repetitive early-game tasks without automating away player choices.

Right-click mature crops to harvest and replant them. All six runnable Fabric, Forge, and NeoForge targets include the Seed Sower, Livestock Feed Pouch, Forager's Pouch, Farmer's Satchel, bounded natural-tree felling, capped ore-vein gathering, and a craftable paged Field Guide. The guide advances on right-click and goes back on crouch-right-click; it explains each target's actual controls, limits, and safety rules. NeoForge 1.21.1/26.1 additionally provides its in-game settings screen, configurable crop tools, an invulnerable owner-bound pathfinding Ore Miner, fishing cues, repairs, pantry previews, a filtered Hunter's Pouch with capability-based linked-inventory overflow, recipe-driven cooking, and portable crafting/smelting stations. The Field Kiln accepts FE or coal/charcoal; an optional Create bridge handles only single guaranteed milling/crushing outputs. Optional crouch growth consumes bone meal; client repeat-attack and shield-assist controls are opt-in and target hostile mobs. Generic tags and capabilities do not imply a dedicated GregTech or Ex Nihilo integration; those adapters are not implemented.

Features depend on the loader and Minecraft version:

- **Fabric 1.21.1 and Forge 1.20.1, 1.21.1, and 26.1:** mature-crop harvesting, Seed Sower, Livestock Feed Pouch, Forager's Pouch, Farmer's Satchel, bounded tree felling, capped ore gathering, and paged Field Guide.
- **NeoForge 1.21.1 and 26.1:** all shared tools above, plus configurable farming, fishing cues, repairs, pantry previews, the pathfinding Ore Miner, linked inventory, optional Create integration, cooking/stations, and deeper in-game configuration/diagnostics.

NeoForge's Mods → Uniqol → Config screen provides categorized toggles and adjustable ranges/caps, item/block ID or `#tag` allowlists, seed reservation, crouch growth, linked-inventory routing, repair warnings, and the opt-in Create recipe bridge. Auto-attack and shield-assist toggles are client-local settings. Server settings are editable only by a local-world owner or server operator; crop preferences and pouch links are session-only. Fabric and Forge use fixed conservative limits for their shared helpers. Ore gathering recognizes common `c:ores` and legacy `forge:ores` tags; random or multi-output Create recipes remain for Create machinery. Please download only the file matching both your Minecraft version and mod loader; Forge and NeoForge files are not interchangeable.

## Suggested project settings

- **Main category:** Quality of Life.
- **Additional categories:** Farming and Utility, if available in the category picker.
- **Comments:** Allow comments so players can report compatibility issues and suggest improvements.
- **Unlisted:** Leave unchecked if you want the project discoverable in CurseForge search.
- **Version files:** Upload each built JAR as a separate file and select its exact Minecraft version and loader. Do not advertise a target until its distributable has been built and checked.

## Logo / project image brief

Make a square, high-contrast pixel-art emblem: a small field satchel beside a bright sprout, with a tiny axe and cooked-food accent to hint at the mod's early-game helpers. Use a textured, earthy background rather than a flat or gradient fill; keep the silhouette bold at thumbnail size, and avoid Minecraft branding, game logos, or other trademarked art.