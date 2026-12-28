package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.entity.LivingDripstoneEntity;
import com.elementalmasonry.entity.SnobblerEntity;
import com.elementalmasonry.registry.ModEntities;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public final class ModWorldGen {
	private ModWorldGen() {
	}

	public static void registerSpawns() {
		SpawnPlacements.register(
				ModEntities.COBBLER,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				CobblerEntity::checkCobblerSpawnRules
		);

		// Small rare clusters (2-3) on exposed stony surface biomes
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(
						Biomes.STONY_PEAKS,
						Biomes.STONY_SHORE,
						Biomes.WINDSWEPT_GRAVELLY_HILLS,
						Biomes.WINDSWEPT_HILLS
				),
				MobCategory.CREATURE,
				ModEntities.COBBLER,
				6,
				2,
				3
		);

		// Rare upper-cave Cobblers (y=10..55) across the Overworld
		BiomeModifications.addSpawn(
				BiomeSelectors.foundInOverworld(),
				MobCategory.CREATURE,
				ModEntities.COBBLER,
				2,
				1,
				2
		);

		// Living Aeroliths soaring over high peaks & open skies
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(
						Biomes.STONY_PEAKS,
						Biomes.JAGGED_PEAKS,
						Biomes.FROZEN_PEAKS,
						Biomes.MEADOW,
						Biomes.WINDSWEPT_HILLS,
						Biomes.PLAINS
				),
				MobCategory.CREATURE,
				ModEntities.LIVING_AEROLITH,
				5,
				1,
				2
		);

		// Living Dripstones in social clusters under dripstone ceilings
		SpawnPlacements.register(
				ModEntities.LIVING_DRIPSTONE,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				LivingDripstoneEntity::checkDripstoneSpawnRules
		);
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(Biomes.DRIPSTONE_CAVES),
				MobCategory.MONSTER,
				ModEntities.LIVING_DRIPSTONE,
				10,
				3,
				5
		);

		SpawnPlacements.register(
				ModEntities.SNOBBLER,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				SnobblerEntity::checkSnobblerSpawnRules
		);

		// Small rare clusters (2-3) in snow-covered stone & mountain biomes
		BiomeModifications.addSpawn(
				BiomeSelectors.includeByKey(
						Biomes.SNOWY_SLOPES,
						Biomes.JAGGED_PEAKS,
						Biomes.FROZEN_PEAKS,
						Biomes.GROVE,
						Biomes.SNOWY_TAIGA
				),
				MobCategory.CREATURE,
				ModEntities.SNOBBLER,
				6,
				2,
				3
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("desert_altar"),
				new DesertAltarFeature(NoneFeatureConfiguration.CODEC)
		);

		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(Biomes.DESERT),
				GenerationStep.Decoration.SURFACE_STRUCTURES,
				ResourceKey.create(Registries.PLACED_FEATURE, ElementalMasonry.id("desert_altar"))
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("burnt_forge_ruin"),
				new BurntForgeRuinFeature(NoneFeatureConfiguration.CODEC)
		);

		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(
						Biomes.PLAINS,
						Biomes.FOREST,
						Biomes.BIRCH_FOREST,
						Biomes.TAIGA,
						Biomes.WINDSWEPT_HILLS,
						Biomes.STONY_PEAKS,
						Biomes.MEADOW
				),
				GenerationStep.Decoration.SURFACE_STRUCTURES,
				ResourceKey.create(Registries.PLACED_FEATURE, ElementalMasonry.id("burnt_forge_ruin"))
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("fortress_ruin"),
				new FortressRuinFeature(NoneFeatureConfiguration.CODEC)
		);

		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(
						Biomes.PLAINS,
						Biomes.FOREST,
						Biomes.TAIGA,
						Biomes.WINDSWEPT_HILLS,
						Biomes.STONY_PEAKS,
						Biomes.JUNGLE
				),
				GenerationStep.Decoration.SURFACE_STRUCTURES,
				ResourceKey.create(Registries.PLACED_FEATURE, ElementalMasonry.id("fortress_ruin"))
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("shaman_hut"),
				new ShamanHutFeature(NoneFeatureConfiguration.CODEC)
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("shaman_encampment"),
				new ShamanEncampmentFeature(NoneFeatureConfiguration.CODEC)
		);

		Registry.register(
				BuiltInRegistries.FEATURE,
				ElementalMasonry.id("cave_phalanx_pillar"),
				new CavePhalanxPillarFeature(NoneFeatureConfiguration.CODEC)
		);
		BiomeModifications.addFeature(
				BiomeSelectors.foundInOverworld(),
				GenerationStep.Decoration.UNDERGROUND_DECORATION,
				ResourceKey.create(Registries.PLACED_FEATURE, ElementalMasonry.id("cave_phalanx_pillar"))
		);

		// Wild Elemental Shaman Encampments (2-3 huts, central bonfire, Cobbler pen) in high-elemental biomes
		BiomeModifications.addFeature(
				BiomeSelectors.includeByKey(
						Biomes.STONY_PEAKS,
						Biomes.WINDSWEPT_HILLS,
						Biomes.WINDSWEPT_GRAVELLY_HILLS,
						Biomes.DESERT,
						Biomes.BADLANDS,
						Biomes.SAVANNA_PLATEAU,
						Biomes.SNOWY_SLOPES,
						Biomes.SNOWY_TAIGA,
						Biomes.GROVE,
						Biomes.TAIGA,
						Biomes.OLD_GROWTH_PINE_TAIGA,
						Biomes.OLD_GROWTH_SPRUCE_TAIGA,
						Biomes.SWAMP,
						Biomes.MANGROVE_SWAMP
				),
				GenerationStep.Decoration.SURFACE_STRUCTURES,
				ResourceKey.create(Registries.PLACED_FEATURE, ElementalMasonry.id("shaman_encampment"))
		);
	}
}
