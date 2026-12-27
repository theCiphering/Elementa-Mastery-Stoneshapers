package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.google.common.collect.ImmutableSet;
import net.fabricmc.fabric.api.object.builder.v1.world.poi.PointOfInterestHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome;

public final class ModVillagers {
	public static final ResourceLocation SHAMAN_ID = ElementalMasonry.id("shaman");
	public static final ResourceLocation STONESHAPER_MERCHANT_ID = ElementalMasonry.id("stoneshaper_merchant");
	public static final ResourceLocation GEODE_TENDER_ID = ElementalMasonry.id("geode_tender");

	public static final ResourceKey<PoiType> SHAMAN_POI_KEY =
			ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, SHAMAN_ID);

	public static PoiType SHAMAN_POI;
	public static VillagerProfession SHAMAN;
	public static VillagerProfession STONESHAPER_MERCHANT;
	public static VillagerProfession GEODE_TENDER;

	private ModVillagers() {
	}

	public static void registerAll() {
		SHAMAN_POI = PointOfInterestHelper.register(
				SHAMAN_ID,
				1,
				1,
				ModBlocks.SHAMAN_TOTEM
		);

		SHAMAN = Registry.register(
				BuiltInRegistries.VILLAGER_PROFESSION,
				SHAMAN_ID,
				new VillagerProfession(
						SHAMAN_ID.toString(),
						holder -> holder.is(SHAMAN_POI_KEY),
						holder -> holder.is(SHAMAN_POI_KEY),
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.AMETHYST_BLOCK_CHIME
				)
		);

		STONESHAPER_MERCHANT = Registry.register(
				BuiltInRegistries.VILLAGER_PROFESSION,
				STONESHAPER_MERCHANT_ID,
				new VillagerProfession(
						STONESHAPER_MERCHANT_ID.toString(),
						holder -> false,
						holder -> false,
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.VILLAGER_WORK_MASON
				)
		);

		GEODE_TENDER = Registry.register(
				BuiltInRegistries.VILLAGER_PROFESSION,
				GEODE_TENDER_ID,
				new VillagerProfession(
						GEODE_TENDER_ID.toString(),
						holder -> false,
						holder -> false,
						ImmutableSet.of(),
						ImmutableSet.of(),
						SoundEvents.AMETHYST_CLUSTER_STEP
				)
		);
	}

	public static boolean isCustomCommunityProfession(VillagerProfession profession) {
		return profession != null && (profession == SHAMAN || profession == STONESHAPER_MERCHANT || profession == GEODE_TENDER);
	}

	/**
	 * Determines which Shaman visual variant a Villager uses:
	 * - Spirit Variant (deep pine-teal robes, dreamcatcher staff, cyan spirit wisps): Colder / high-altitude (TAIGA, SNOW)
	 * - Material Variant (cream robes, amber sash, blue feather crest, ram-skull staff): Lower-ground / temperate & warm biomes
	 */
	public static boolean isSpiritVariant(VillagerType type) {
		return type == VillagerType.TAIGA || type == VillagerType.SNOW;
	}

	/**
	 * Picks the Shaman Elder's VillagerType using altitude and temperature:
	 * - Cold biomes (coldEnoughToSnow or baseTemperature <= 0.35) or high altitude (Y >= 100) -> Spirit
	 * - Lower ground / warmer biomes -> Material
	 */
	public static VillagerType resolveShamanVariantType(LevelReader level, BlockPos pos) {
		Holder<Biome> biome = level.getBiome(pos);
		VillagerType biomeType = VillagerType.byBiome(biome);
		boolean coldOrHigh = pos.getY() >= 100
				|| biome.value().coldEnoughToSnow(pos)
				|| biome.value().getBaseTemperature() <= 0.35f;
		if (coldOrHigh) {
			return biomeType == VillagerType.SNOW ? VillagerType.SNOW : VillagerType.TAIGA;
		}
		return isSpiritVariant(biomeType) ? VillagerType.PLAINS : biomeType;
	}
}
