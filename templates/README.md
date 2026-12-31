# Target template contract

Each target profile corresponds to one entry in `dev.uniqol.compat.SupportMatrix`. Profiles that contain only `template.properties` are compatibility metadata, not standalone build projects yet. Runnable target projects compile shared core sources from `src/main/java` against that game's mappings and loader API; keep callbacks at the loader boundary and delegate eligibility/cooldown decisions to `dev.uniqol.core.FeaturePolicy`.

Runnable adapters include `fabric/1.21.1`, `forge/1.20.1`, `forge/1.21.1`, `forge/26.1`, `neoforge/1.21.1`, and `neoforge/26.1`. Each has an independent Gradle build and implements server-authoritative crop harvesting. All runnable targets include the Seed Sower, Livestock Feed Pouch, Forager's Pouch, Farmer's Satchel, conservative tree felling, bounded ore gathering, and paged Field Guide. Forge shares its version-compatibility adapters under `forge/common`; Fabric uses Yarn-specific adapters. Forge 1.20.1 has its own Gradle 8.14.4 wrapper because ForgeGradle 6 does not support Gradle 9. The other Fabric profiles and NeoForge 1.20.1 still contain compatibility metadata only.

All six runnable adapters register shared tools with their recipes, models, and translations. Area harvest is a fixed 3×3; tree felling requires a connected natural trunk/canopy and is capped at 32 logs; ore gathering is capped at 16 connected blocks and requires a suitable tool. Each affected block is checked for protection and loaded-chunk status. The Field Guide navigates one page per use and resets its page on disconnect. NeoForge 1.21.1 and 26.1 additionally register the Hunter's Pouch, Fishing Helper, Field Repair Kit, Pantry Planner, Field Cook Kit, Field Kiln, Portable Workbench, Ore Miner, and configuration screen. The Hunter's Pouch only collects player-kill drops; processing uses loaded recipes and fuel/energy costs; Create milling/crushing support is optional and limited to single guaranteed outputs. Server-side growth and client-side combat helpers remain NeoForge-specific.

All six runnable targets register a craftable Uniqol Field Guide with step-by-step instructions for that target's features. The two NeoForge targets additionally explain config limits, linked loot, batch cooking, portable crafting, repair previews, fishing cues, compatibility diagnostics, bone-meal-powered crouch growth, and optional G/H combat controls.

The eight active targets are `fabric/1.20.1`, `fabric/1.21.1`, `fabric/26.1`, `forge/1.20.1`, `forge/1.21.1`, `forge/26.1`, `neoforge/1.21.1`, and `neoforge/26.1`. Do not share Minecraft imports between loader/version adapters. Use Java 17 for 1.20.1, Java 21 for 1.21.1, and Java 25 for 26.1; keep 26.1 on its current API/build path.

Forge 1.20.1 uses the legacy Forge API and `mods.toml`; the NeoForge 1.20.1 profile is retained as historical metadata only. Forge 1.21.1 and 26.1 use ForgeGradle 7 with their own version-specific build profiles. NeoForge 1.21.1 and 26.1 use `neoforge.mods.toml` and their version-specific ModDevGradle profiles.

## Adapter responsibilities

- Register and persist per-feature configuration.
- Register server-authoritative crop growth, crop harvesting, and automation callbacks.
- Register client-only held-input combat helpers; do not load client classes on a dedicated server.
- Register the portable-station item and its station menus with safe server-side inventory handling.
- Use a compatibility adapter for changed registries, item settings, menus, and event signatures.
- Build and launch the exact target before publishing a jar.