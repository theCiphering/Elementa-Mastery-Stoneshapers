# Elemental Mastery: Stone (`elemental_masonry`) — Mod Overview

> **Last updated:** 2026-12-28 (commit `c786f99`)  
> **Target:** Minecraft `1.21.1` | Fabric Loader `>=0.20.1` (`0.20.1`) | Java `21` | Official Mojang Mappings

This document summarizes the current implementation of **Elemental Mastery: Stone** (`elemental_masonry`) for future code reviews, feature planning, and onboarding.

---

## 1. Tech Stack & Dependencies

- **Mod ID:** `elemental_masonry`
- **Package:** `com.elementalmasonry`
- **Build:** Fabric Loom (`net.fabricmc.fabric-loom-remap:1.20-SNAPSHOT`) with `splitEnvironmentSourceSets()` (`main` and `client`).
- **Dependencies (`build.gradle` / `gradle.properties`):**
  - Minecraft `1.21.1`, Fabric Loader `0.20.1`, Fabric API `0.116.19+1.21.1`
  - **REI** (`me.shedaniel:RoughlyEnoughItems-fabric:16.0.783`)
  - **Jade** (`maven.modrinth:jade:15.11.1+fabric`)
- **Entrypoints (`fabric.mod.json`):**
  - `main`: `com.elementalmasonry.ElementalMasonry`
  - `client`: `com.elementalmasonry.client.ElementalMasonryClient`
  - `jade`: `com.elementalmasonry.compat.ElementalMasonryJadePlugin`
  - `rei_client`: `com.elementalmasonry.compat.rei.ElementalMasonryReiClientPlugin`

---

## 2. Core Gameplay Systems

### 2.1 Stoneshaping Furnace & Elemental Tool Infusion
- **Blocks & Block Entities:**
  - `stoneshaping_furnace_base` (`StoneshapingFurnaceBaseBlock` / `StoneshapingFurnaceBlockEntity`)
  - `stoneshaping_chimney` (`StoneshapingChimneyBlock`) — provides exhaust venting (`findChimneyExit`)
  - Menu/Screen: `StoneshapingFurnaceMenu` / `StoneshapingFurnaceScreen`
  - Renderer: `StoneshapingFurnaceRenderer`
- **Infusion System (`ElementalFusion`, `ModToolEffects`, `ModDataComponents.ELEMENTAL_INFUSION`):**
  - Supports unenchanted, uninfused **Iron**, **Gold**, and **Copper** (`SwordItem` / `DiggerItem` + `TieredItem`).
  - Furnace tracks `Heat` (`MAX_HEAT = 1000`, `COAL_HEAT_CAP = 250`), `pressureProgress` (`125`), and `infuseProgress` (`250`).
  - **Fusion types (`ElementalFusion`):**
    - `GRANITE` — Resonance sound/particles + triggers `GraniteVibrationHandler` + +25% max durability (min +25)
    - `SAND` — Applies Slowness + Hunger + sand particles
    - `CINDER` — Registered fusion type
    - `EMBER` — Ignites target for 5s + flame particles
    - `GLACIAL` — Applies `ModEffects.DEEP_FROST` (amplifier 1, 100 ticks) + freezes target
    - `FROSTFIRE` — High-heat fusion (`requiredHeat = 550`); ignites 4s, applies `DEEP_FROST` (amp 2, 120 ticks), deals 2.5 magic damage
    - `AEROLITH` — Adds `+0.8` `ATTACK_SPEED` attribute modifier in mainhand
    - `DRIPSTONE` — Deals 1.5 bonus magic damage + dripstone particles
    - `PHALANX` — Knockback (`0.65`) + shield sound + +25% max durability (min +15)
  - Players can dispel an active fusion via `DispelFusionPayload` (C2S packet).

### 2.2 Shamanism, Totems & Geodes
- **Totem Elements (`TotemElement`, `ModDataComponents.TOTEM_ELEMENT`, `ModDataComponents.TOTEM_TICKS`):**
  - Awakened totems last **5 hours** (`360,000` ticks) while placed in the world and do not drain in inventory.
  - **Elements:** `MELODIES` (radius 24), `IGNITION` (10), `EXHAUSTION` (10), `LEVITY` (16), `TREMORS` (10), `BULWARK` (12).
- **Totem Blocks:**
  - `uncarved_totem` (`UncarvedTotemBlock`) — carved with `carving_knife` into `shaman_totem`.
  - `shaman_totem` (`ShamanTotemBlock` / `ShamanTotemBlockEntity`) — tracks owner UUID/name, active `TotemElement`, and remaining ticks; also serves as the Shaman Villager POI (`ModVillagers.SHAMAN_POI`).
- **Geode Filling (`GeodeFillerBlock` / `GeodeFillerBlockEntity`):**
  - In-world pedestal that pairs a Tier 1 `crude_hollow_geode` with a Tier 1 elemental shard (`granite_shard`, `sand_rod`, `cinder_shard`, `aerolith_shard`, `dripstone_shard`, `phalanx_shard`) over `1200` ticks (60 seconds) to produce filled geodes (`granite_geode`, `sand_geode`, `cinder_geode`, `aerolith_geode`, `dripstone_geode`, `phalanx_geode`).
  - Higher-tier empty geodes (`polished_hollow_geode`, `gilded_hollow_geode`) exist as items and merchant unlocks.

### 2.3 Villagers, Quests & Trading
- **Custom Professions (`ModVillagers`):**
  - `SHAMAN` — Uses `SHAMAN_TOTEM` POI. Has Spirit (Taiga/Snow/high-altitude) and Material (temperate/warm) visual variants rendered via `ShamanAccessoriesLayer`.
  - `STONESHAPER_MERCHANT` — Rendered with `StoneshaperMerchantPackLayer`.
  - `GEODE_TENDER` — Trades amethyst, moss carpet, leads, name tags, and calcite (`ShamanMerchantOffers.buildGeodeTenderOffers()`).
- **Quest & Camp Standing System:**
  - `ShamanQuestRegistry` — Central quest registry (currently contains `test_quest` / `"First Steps"` in `SHARED_INTRO`: carve an Uncarved Totem with a Knife).
  - `ShamanProgressionState` — Server saved state tracking per-player quest progress, completed quests, and per-camp rank/dailies.
  - `ShamanTrialsScreen` + `OpenShamanTrialsPayload` (S2C) / `ShamanQuestActionPayload` (C2S) for accepting, abandoning, and completing trials.
  - `ShamanMerchantOffers.buildOffers(campRank)` — Unlocks `polished_hollow_geode` at Camp Rank II+ and `gilded_hollow_geode` at Camp Rank III.

---

## 3. Content Inventory

### 3.1 Blocks (`ModBlocks`)
- **Building Stone:** `emberstone`, `embercobblestone`, `taigastone`, `taigacobblestone`
- **Functional Blocks:** `stoneshaping_furnace_base`, `stoneshaping_chimney`, `geode_filler`, `uncarved_totem`, `shaman_totem`

### 3.2 Items (`ModItems`)
- **Tools & Utility:** `carving_knife` (128 durability), `resonant_bell` (`ResonantBellItem`, 3 durability)
- **Materials & Shards:** `infused_stone`, `empty_totem`, `granite_shard`, `sand_rod`, `cinder_shard`, `aerolith_shard`, `dripstone_shard`, `phalanx_shard`, `ember_shard`, `glacial_shard`
- **Hollow & Filled Geodes:** `crude_hollow_geode`, `polished_hollow_geode`, `gilded_hollow_geode`, `granite_geode`, `sand_geode`, `cinder_geode`, `aerolith_geode`, `dripstone_geode`, `phalanx_geode`
- **Spawn Eggs:** 13 spawn eggs corresponding to all living stone/elemental mobs below.

### 3.3 Entities (`ModEntities`)
- **Passive / Friendly / Utility Elementals:**
  - `graneling` (`GranelingEntity`) — 3 variants (Rose Granite, Quartz-Speckled Granite, Deep Basalt-Granite)
  - `cobbler` (`CobblerEntity`) — Tameable, can curl into shell / sleep / follow
  - `snobbler` (`SnobblerEntity`) — Cold-biome variant of Cobbler
  - `living_aerolith` (`LivingAerolithEntity`) — Aerial creature
  - `living_cinder` (`LivingCinderEntity`) — Fire-spawned creature
  - `emberstone_elemental` (`EmberstoneElementalEntity`) — Large elemental (`1.95 x 3.2`)
  - `taigastone_elemental` (`TaigastoneElementalEntity`) — Large elemental (`1.85 x 3.2`)
- **Hostile / Monster Elementals:**
  - `living_dripstone` (`LivingDripstoneEntity`)
  - `living_phalanx` (`LivingPhalanxEntity`) — Known in-game as Living Stone
  - `sandstone_sentinel` (`SandstoneSentinelEntity`) — Can also ride players (dismount via shift+right-click empty hand in `ElementalMasonry`)
  - `raging_magma` (`RagingMagmaEntity`)
  - `raging_gargoyle` (`RagingGargoyleEntity`)
  - `raging_wall` (`RagingWallEntity`)
  - *(Note: `RagingRelicEntity` / `RagingRelicModel` / `RagingRelicRenderer` also exist in the codebase, though not currently registered in `ModEntities`.)*
- **Projectiles:** `thrown_rock` (`ThrownRockEntity`), `thrown_sand_rod` (`ThrownSandRodEntity`), `thrown_magma_orb` (`ThrownMagmaOrbEntity`)

### 3.4 Effects (`ModEffects`)
- `deep_frost` (`DeepFrostEffect`)

---

## 4. World Generation & Structures (`ModWorldGen` & `world/`)

- **Entity Spawns:**
  - `cobbler` — Stony surface biomes (`STONY_PEAKS`, `STONY_SHORE`, `WINDSWEPT_GRAVELLY_HILLS`, `WINDSWEPT_HILLS`) and rare Overworld caves.
  - `snobbler` — Snowy mountain/taiga biomes (`SNOWY_SLOPES`, `JAGGED_PEAKS`, `FROZEN_PEAKS`, `GROVE`, `SNOWY_TAIGA`).
  - `living_aerolith` — High peaks & open skies (`STONY_PEAKS`, `JAGGED_PEAKS`, `FROZEN_PEAKS`, `MEADOW`, `WINDSWEPT_HILLS`, `PLAINS`).
  - `living_dripstone` — `DRIPSTONE_CAVES`.
- **World Features:**
  - `desert_altar` (`DesertAltarFeature`) — Desert surface structure
  - `burnt_forge_ruin` (`BurntForgeRuinFeature`) — Temperate/hill surface structure
  - `fortress_ruin` (`FortressRuinFeature`) — Temperate/jungle/peak surface structure
  - `shaman_encampment` (`ShamanEncampmentFeature`) & `shaman_hut` (`ShamanHutFeature`) — Multi-hut camps with central bonfire and Cobbler pen in high-elemental biomes
  - `cave_phalanx_pillar` (`CavePhalanxPillarFeature` + `PhalanxPillarSavedData`) — Underground Overworld feature
- **Village Injection (`VillagePoolInjector`):**
  - Injects `elemental_masonry:village/shaman_hut` into vanilla Plains, Taiga, Snowy, Desert, and Savanna village house pools at server start.
- **Dev/Testing Utility (`TestingRoomBuilder`):**
  - Registers a testing room command/builder for showcasing blocks, entities, and mechanics.

---

## 5. Mixins & Mod Integrations

- **Common Mixins (`elemental_masonry.mixins.json`):**
  - `ItemStackMixin`, `AnvilMenuMixin`, `FireBlockMixin`, `VillagerMixin`, `EntityStepMixin`, `StructureTemplatePoolAccessor`
- **Client Mixins (`elemental_masonry.client.mixins.json`):**
  - `VillagerProfessionLayerMixin`
- **Jade (`ElementalMasonryJadePlugin`):**
  - Displays heat, active fusion, pressure/infusion %, and chimney exhaust status on `StoneshapingFurnaceBaseBlock`.
  - Displays base/catalyst/progress on `GeodeFillerBlock`.
  - Displays element, remaining duration, and owner on `ShamanTotemBlock`, plus carving hint on `UncarvedTotemBlock`.
  - Displays status on `CobblerEntity`, granite variant on `GranelingEntity`, and Camp Rank on custom villager professions.
- **REI (`ElementalMasonryReiClientPlugin`):**
  - Adds `basic_stoneshaping` recipe category for Iron and Gold tools with Granite, Sand, and Cinder shards.
  - *(Note: Copper tools, Ember/Glacial/Frostfire/Aerolith/Dripstone/Phalanx fusions are not yet listed in the REI plugin's `registerDisplays`.)*

---

## 6. Assets & Data (`src/main/resources/` & `models/`)

- **Blockbench Models (`models/` & root):** `.bbmodel` files for `cobbler`, `living_aerolith`, `living_cinder`, `living_dripstone`, `living_phalanx`, `raging_magma`, `raging_gargoyle`, `raging_relic`, `raging_wall`, `shaman_accessories`, `stoneshaper_merchant_pack`, `stoneshaping_furnace_base`.
- **Resources:** 9 blockstates, 121 item/block models, 152 textures, 13 recipes, 24 loot tables, 12 worldgen JSONs, 1 structure NBT, and `en_us` lang file.
