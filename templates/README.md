# Target template contract

Each target profile corresponds to one entry in `dev.uniqol.compat.SupportMatrix`. Profiles that contain only `template.properties` are compatibility metadata, not standalone build projects yet. Runnable target projects compile shared core sources from `src/main/java` against that game's mappings and loader API; keep callbacks at the loader boundary and delegate eligibility/cooldown decisions to `dev.uniqol.core.FeaturePolicy`.

Runnable adapters include `fabric/1.21.1`, `forge/1.20.1`, `forge/1.21.1`, `forge/26.1`, `neoforge/1.21.1`, and `neoforge/26.1`. Each has an independent Gradle build and implements server-authoritative right-click harvesting for mature `CropBlock` crops. The Seed Sower, Livestock Feed Pouch, and Forager's Pouch are available on every runnable target; Forge shares their adapters under `forge/common`, while Fabric uses a Yarn-specific adapter. Forge 1.20.1 has its own Gradle 8.14.4 wrapper because ForgeGradle 6 does not support Gradle 9. The other Fabric profiles and NeoForge 1.20.1 still contain compatibility metadata only.

All six runnable adapters register the Seed Sower, Livestock Feed Pouch, and Forager's Pouch with their recipes, models, and translations. These tools consume resources from the player, use conservative area/range/count limits, and check protection/line-of-sight conditions where appropriate. NeoForge 1.21.1 and 26.1 additionally register the Farmer's Satchel, Hunter's Pouch, Fishing Helper, Field Repair Kit, Pantry Planner, Field Cook Kit, Field Kiln, and Portable Workbench. The remaining helpers are player-triggered and capped; tree felling requires crouch-right-click with an axe; ore gathering is capped; the Hunter's Pouch only collects player-kill drops; and the cook kit and kiln batch-process supported recipes using coal/charcoal or stored FE. Portable Workbench opens the vanilla crafting menu. Create milling/crushing recipe support is optional, disabled by default, and limited to single guaranteed outputs. Server-side growth and client-side combat helpers are independently configurable; block edits check permissions where applicable.

Both runnable NeoForge targets also register a craftable Uniqol Field Guide. It explains the automation tools, config limits, linked loot, batch cooking, portable crafting, repair previews, fishing cues, compatibility diagnostics, bone-meal-powered crouch growth, and optional G/H combat controls.

The eight active targets are `fabric/1.20.1`, `fabric/1.21.1`, `fabric/26.1`, `forge/1.20.1`, `forge/1.21.1`, `forge/26.1`, `neoforge/1.21.1`, and `neoforge/26.1`. Do not share Minecraft imports between loader/version adapters. Use Java 17 for 1.20.1, Java 21 for 1.21.1, and Java 25 for 26.1; keep 26.1 on its current API/build path.

Forge 1.20.1 uses the legacy Forge API and `mods.toml`; the NeoForge 1.20.1 profile is retained as historical metadata only. Forge 1.21.1 and 26.1 use ForgeGradle 7 with their own version-specific build profiles. NeoForge 1.21.1 and 26.1 use `neoforge.mods.toml` and their version-specific ModDevGradle profiles.

## Adapter responsibilities

- Register and persist per-feature configuration.
- Register server-authoritative crop growth, crop harvesting, and automation callbacks.
- Register client-only held-input combat helpers; do not load client classes on a dedicated server.
- Register the portable-station item and its station menus with safe server-side inventory handling.
- Use a compatibility adapter for changed registries, item settings, menus, and event signatures.
- Build and launch the exact target before publishing a jar.