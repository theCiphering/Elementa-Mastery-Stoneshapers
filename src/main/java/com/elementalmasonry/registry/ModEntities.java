package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.entity.LivingAerolithEntity;
import com.elementalmasonry.entity.LivingCinderEntity;
import com.elementalmasonry.entity.LivingDripstoneEntity;
import com.elementalmasonry.entity.LivingPhalanxEntity;
import com.elementalmasonry.entity.RagingMagmaEntity;
import com.elementalmasonry.entity.RagingGargoyleEntity;
import com.elementalmasonry.entity.RagingWallEntity;
import com.elementalmasonry.entity.ThrownMagmaOrbEntity;
import com.elementalmasonry.entity.EmberstoneElementalEntity;
import com.elementalmasonry.entity.GranelingEntity;
import com.elementalmasonry.entity.SandstoneSentinelEntity;
import com.elementalmasonry.entity.SnobblerEntity;
import com.elementalmasonry.entity.TaigastoneElementalEntity;
import com.elementalmasonry.entity.ThrownRockEntity;
import com.elementalmasonry.entity.ThrownSandRodEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
	public static final EntityType<LivingAerolithEntity> LIVING_AEROLITH = register(
			"living_aerolith",
			EntityType.Builder.of(LivingAerolithEntity::new, MobCategory.CREATURE)
					.sized(0.55f, 0.45f)
	);

	public static final EntityType<LivingDripstoneEntity> LIVING_DRIPSTONE = register(
			"living_dripstone",
			EntityType.Builder.of(LivingDripstoneEntity::new, MobCategory.MONSTER)
					.sized(0.65f, 1.05f)
	);

	public static final EntityType<LivingPhalanxEntity> LIVING_PHALANX = register(
			"living_phalanx",
			EntityType.Builder.of(LivingPhalanxEntity::new, MobCategory.MONSTER)
					.sized(0.65f, 0.70f)
	);

	public static final EntityType<LivingCinderEntity> LIVING_CINDER = register(
			"living_cinder",
			EntityType.Builder.of(LivingCinderEntity::new, MobCategory.CREATURE)
					.sized(0.65f, 0.75f)
	);

	public static final EntityType<RagingMagmaEntity> RAGING_MAGMA = register(
			"raging_magma",
			EntityType.Builder.of(RagingMagmaEntity::new, MobCategory.MONSTER)
					.sized(1.4f, 2.2f)
	);

	public static final EntityType<RagingGargoyleEntity> RAGING_GARGOYLE = register(
			"raging_gargoyle",
			EntityType.Builder.of(RagingGargoyleEntity::new, MobCategory.MONSTER)
					.sized(1.25f, 1.75f)
	);

	public static final EntityType<RagingWallEntity> RAGING_WALL = register(
			"raging_wall",
			EntityType.Builder.of(RagingWallEntity::new, MobCategory.MONSTER)
					.sized(1.6f, 2.2f)
	);

	public static final EntityType<SandstoneSentinelEntity> SANDSTONE_SENTINEL = register(
			"sandstone_sentinel",
			EntityType.Builder.of(SandstoneSentinelEntity::new, MobCategory.MONSTER)
					.sized(0.95f, 1.85f)
	);

	public static final EntityType<GranelingEntity> GRANELING = register(
			"graneling",
			EntityType.Builder.of(GranelingEntity::new, MobCategory.CREATURE)
					.sized(0.50f, 0.72f)
	);

	public static final EntityType<CobblerEntity> COBBLER = register(
			"cobbler",
			EntityType.Builder.of(CobblerEntity::new, MobCategory.CREATURE)
					.sized(0.72f, 0.82f)
	);

	public static final EntityType<SnobblerEntity> SNOBBLER = register(
			"snobbler",
			EntityType.Builder.of(SnobblerEntity::new, MobCategory.CREATURE)
					.sized(0.72f, 0.82f)
	);

	public static final EntityType<EmberstoneElementalEntity> EMBERSTONE_ELEMENTAL = register(
			"emberstone_elemental",
			EntityType.Builder.of(EmberstoneElementalEntity::new, MobCategory.CREATURE)
					.sized(1.95f, 3.2f)
	);

	public static final EntityType<TaigastoneElementalEntity> TAIGASTONE_ELEMENTAL = register(
			"taigastone_elemental",
			EntityType.Builder.of(TaigastoneElementalEntity::new, MobCategory.CREATURE)
					.sized(1.85f, 3.2f)
	);

	public static final EntityType<ThrownRockEntity> THROWN_ROCK = register(
			"thrown_rock",
			EntityType.Builder.<ThrownRockEntity>of(ThrownRockEntity::new, MobCategory.MISC)
					.sized(0.55f, 0.55f)
					.clientTrackingRange(4)
					.updateInterval(10)
	);

	public static final EntityType<ThrownSandRodEntity> THROWN_SAND_ROD = register(
			"thrown_sand_rod",
			EntityType.Builder.<ThrownSandRodEntity>of(ThrownSandRodEntity::new, MobCategory.MISC)
					.sized(0.45f, 0.45f)
					.clientTrackingRange(4)
					.updateInterval(10)
	);

	public static final EntityType<ThrownMagmaOrbEntity> THROWN_MAGMA_ORB = register(
			"thrown_magma_orb",
			EntityType.Builder.<ThrownMagmaOrbEntity>of(ThrownMagmaOrbEntity::new, MobCategory.MISC)
					.sized(0.55f, 0.55f)
					.clientTrackingRange(4)
					.updateInterval(10)
	);

	private ModEntities() {
	}

	private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, ElementalMasonry.id(name), builder.build());
	}

	public static void registerAll() {
		FabricDefaultAttributeRegistry.register(LIVING_AEROLITH, LivingAerolithEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LIVING_DRIPSTONE, LivingDripstoneEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LIVING_PHALANX, LivingPhalanxEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(LIVING_CINDER, LivingCinderEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(RAGING_MAGMA, RagingMagmaEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(RAGING_GARGOYLE, RagingGargoyleEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(RAGING_WALL, RagingWallEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SANDSTONE_SENTINEL, SandstoneSentinelEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(GRANELING, GranelingEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(COBBLER, CobblerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(SNOBBLER, CobblerEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(EMBERSTONE_ELEMENTAL, EmberstoneElementalEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(TAIGASTONE_ELEMENTAL, TaigastoneElementalEntity.createAttributes());
	}
}
