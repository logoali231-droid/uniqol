# Changelog

## Unreleased

- Anchor the NeoForge Ore Miner to its deployment area and return it toward the anchor if it leaves its configured work radius.
- Rank the best 32 ores across the complete scan and budget scanning, approach checks, pathfinding, validation, and mining through one per-tick query allowance.

## 1.1.0 - 2026-12-31

- Bring the Farmer's Satchel, conservative natural-tree felling, and capped ore gathering to Fabric 1.21.1 and all three Forge targets.
- Add a craftable, paginated Field Guide to Fabric and Forge and expand NeoForge's guide with settings, compatibility, troubleshooting, and safety sections.
- Preserve per-loader recipes/models and server-side permission checks; require natural trunks and leafy canopy before felling trees.
- Align all six runnable targets and the shared project version on 1.1.0.

## 1.0.0 - 2026-12-30

- Release the current six runnable Fabric, Forge, and NeoForge targets as version 1.0.0.
- Fix livestock feeding so animals without a matching carried food do not block later compatible animals; use the same bounded assignments for previews and feeding.
- Feed only breed-ready animals on Fabric, and cap each NeoForge miner's remembered blocked destinations at 256 entries.

## 0.8.0 - 2026-12-30

- Add an owner-bound NeoForge Ore Miner whistle with a pathfinding miner for 1.21.1 and 26.1.
- Run scans every 200 server ticks, cap work at 128 block checks per tick, and make the miner immune to all damage.
- Rank multiple reachable ore targets, require safe adjacent mining approaches, stage long routes, and recover from stalls with retries, alternative approaches, and logged temporary destination backoff.
- Require reachable visible ore, the transferred pickaxe's tool tier and durability, and owner build permission; add whistle recall and config for radius/ore filters.
- Add NeoForge's in-game configuration screen with localized, categorized toggles and bounded settings for the available feature set.
- Align the root project and all six runnable target artifacts on version 0.8.0.

## 0.7.0 - 2026-12-30

- Port Seed Sower, Livestock Feed Pouch, and Forager's Pouch to Fabric 1.21.1 and Forge 1.20.1, 1.21.1, and 26.1.
- Keep batch sizes bounded and player-triggered; check edit permissions, loaded areas, and line of sight where relevant.
- Require a grounded vertical trunk and natural leaf canopy before tree felling; exclude connected structure logs that do not match the detected tree.
- Share the Forge adapters across the three Forge version templates and add version-correct recipes, item models, and translations.
- Align all six runnable target artifacts and shared-core metadata on version 0.7.0.

## 0.6.0 - 2026-12-30

- Add player-triggered Seed Sower, livestock feeding, Forager's Pouch, fishing bite/catch cues, Field Repair Kit, and Pantry Planner to NeoForge 1.21.1 and 26.1.
- Add an opt-in, no-hard-dependency Create milling/crushing bridge limited to single guaranteed outputs, plus in-game filter and compatibility diagnostics.
- Add server limits, recipes, assets, guide instructions, and shared policy tests for bounded automation and repair amounts.
- Align all runnable mod artifacts and shared-core metadata on version 0.6.0.

## 0.5.0 - 2026-12-30

- Add common `c:ores`/`forge:ores` recognition and `#tag` support to crop and Hunter's Pouch filters.
- Add loader-native inventory capabilities for pouch overflow and FE storage on the Field Kiln.
- Make the Field Cook Kit and Field Kiln use loaded smoker/furnace recipes, including compatible modded and data-pack inputs.
- Fix ore gathering so it only harvests pickaxe-mineable ores when the held pickaxe meets the block's tool requirement.
- Move repeat-attack and shield-assist toggles to client config; align project and target versions at 0.5.0.

## 0.4.0 - 2026-12-30

- Add per-player satchel crop preferences and optional reserved seeds for supported vanilla crops.
- Add portable crafting and ore-smelting stations plus bone-meal-powered crouch growth to NeoForge 1.21.1 and 26.1.
- Add opt-in client repeat-attack and shield-assist keybinds limited to hostile targets.
- Expand recipes, guide text, and project documentation for the completed QoL ideas.
- Align runnable mod artifacts and shared-core metadata on version 0.4.0.

## 0.3.0 - 2026-12-30

- Add NeoForge world config for satchel radius/crop filters, tree and ore caps, pouch filters/container range, and optional survival helpers.
- Add capped connected-ore harvesting, linked-container overflow for the Hunter's Pouch, batch cooking with fuel preview, and hotbar/food reminders.
- Expand the in-game guide and CurseForge/README feature descriptions for NeoForge 1.21.1 and 26.1.
- Align runnable mod artifacts and shared-core metadata on version 0.3.0.

## 0.2.0 - 2026-12-30

- Add NeoForge early-game automation items: Farmer's Satchel, Hunter's Pouch, and Field Cook Kit.
- Add the craftable Uniqol Field Guide with localized usage instructions on NeoForge 1.21.1 and 26.1.
- Retain right-click crop harvesting for Fabric 1.21.1 and Forge 1.20.1, 1.21.1, and 26.1.
- Align all runnable mod artifacts and shared-core metadata on version 0.2.0.