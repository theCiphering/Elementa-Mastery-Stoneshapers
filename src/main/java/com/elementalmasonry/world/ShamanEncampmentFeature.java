package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/**
 * Wild Shaman Encampment: places the preset shaman_encampment structure template
 * centered on the ceremonial Bonfire, populates terrain foundation underneath,
 * and spawns the Elder Shaman, Stoneshaper Merchant, Geode Tender, and pen Cobblers.
 */
public class ShamanEncampmentFeature extends Feature<NoneFeatureConfiguration> {
	public ShamanEncampmentFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();
		RandomSource rand = context.random();

		if (!ShamanHutFeature.isValidGround(level.getBlockState(origin.below()))) {
			return false;
		}
		if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above(5))) {
			return false;
		}

		// Verify surrounding terrain isn't a sheer cliff or over water
		int minY = origin.getY();
		int maxY = origin.getY();
		int[][] probes = {{0, -14}, {-14, 0}, {14, 0}, {0, 8}};
		for (int[] p : probes) {
			int sx = origin.getX() + p[0];
			int sz = origin.getZ() + p[1];
			int sy = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, sx, sz);
			BlockPos probePos = new BlockPos(sx, sy, sz);
			if (!ShamanHutFeature.isValidGround(level.getBlockState(probePos.below()))) {
				return false;
			}
			minY = Math.min(minY, sy);
			maxY = Math.max(maxY, sy);
		}
		if (maxY - minY > 5) {
			return false;
		}

		Direction orientation = Direction.Plane.HORIZONTAL.getRandomDirection(rand);
		placeEncampment(level, origin, orientation, 3, rand);
		return true;
	}

	public static void placeEncampment(
			WorldGenLevel level,
			BlockPos center,
			Direction orientation,
			int hutCount,
			RandomSource rand
	) {
		Rotation rot = ShamanHutFeature.rotationFromSouth(orientation);
		StructureTemplate template = level.getLevel().getStructureManager()
				.get(ElementalMasonry.id("shaman_encampment"))
				.orElse(null);
		if (template == null) {
			ElementalMasonry.LOGGER.warn("Missing structure template elemental_masonry:shaman_encampment");
			return;
		}

		// Template origin (84, 64, -29) -> Bonfire center (104, 65, 1) => local offset (-20, -1, -30)
		BlockPos start = ShamanHutFeature.transformPos(center, -20, -1, -30, rot);
		StructurePlaceSettings settings = new StructurePlaceSettings()
				.setRotation(rot)
				.setIgnoreEntities(true);
		template.placeInWorld(level, start, start, settings, rand, Block.UPDATE_ALL);

		// Fill dirt/cobblestone foundation downward beneath the 42x40 footprint so slopes never leave floating edges
		for (int dx = -20; dx <= 21; dx++) {
			for (int dz = -30; dz <= 9; dz++) {
				BlockPos floorPos = ShamanHutFeature.transformPos(center, dx, -1, dz, rot);
				if (level.getBlockState(floorPos).isAir()) {
					continue;
				}
				for (int dy = -2; dy >= -6; dy--) {
					BlockPos fillPos = ShamanHutFeature.transformPos(center, dx, dy, dz, rot);
					BlockState existing = level.getBlockState(fillPos);
					if (!existing.isAir() && !existing.canBeReplaced()) {
						break;
					}
					level.setBlock(fillPos, dy == -2 ? Blocks.DIRT.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
				}
			}
		}

		UUID campId = UUID.randomUUID();
		VillagerType biomeType = ModVillagers.resolveShamanVariantType(level, center);
		boolean coldBiome = biomeType == VillagerType.SNOW || level.getBiome(center).value().coldEnoughToSnow(center);

		// 1. Elder Shaman (Big Tent at (0, 0, -18) -> Bonfire side (0, 0, -3))
		spawnCampNpc(level, center, rot, 0, 0, -18, 0, 0, -3, ModVillagers.SHAMAN, biomeType, campId);

		// 2. Stoneshaper Merchant (Left Shop at (-17, 0, 1) behind counter -> rare stroll (-10, 0, 0))
		spawnCampNpc(level, center, rot, -17, 0, 1, -10, 0, 0, ModVillagers.STONESHAPER_MERCHANT, biomeType, campId);

		// 3. Geode Tender (Right House at (16, 0, -2) -> Geode Pen gate (11, 0, 0))
		spawnCampNpc(level, center, rot, 16, 0, -2, 11, 0, 0, ModVillagers.GEODE_TENDER, biomeType, campId);

		// 4. Pen Cobblers / Snobblers living inside the Geode Pen next to the Caretaker's home ((9, 0, 3))
		EntityType<? extends CobblerEntity> critterType = coldBiome ? ModEntities.SNOBBLER : ModEntities.COBBLER;
		for (int i = 0; i < 4; i++) {
			CobblerEntity critter = critterType.create(level.getLevel());
			if (critter != null) {
				BlockPos penPos = ShamanHutFeature.transformPos(center, 8 + (i % 2) * 2, 0, 3 + (i / 2), rot);
				critter.moveTo(penPos.getX() + 0.5, penPos.getY() + 0.05, penPos.getZ() + 0.5, rand.nextFloat() * 360.0f, 0.0f);
				if (i == 0) {
					critter.setAge(-24000);
				}
				critter.setPersistenceRequired();
				level.addFreshEntity(critter);
			}
		}
	}

	private static void spawnCampNpc(
			WorldGenLevel level,
			BlockPos center,
			Rotation rot,
			int homeDx, int homeDy, int homeDz,
			int secDx, int secDy, int secDz,
			VillagerProfession profession,
			VillagerType type,
			UUID campId
	) {
		if (profession == null) {
			return;
		}
		AABB campBox = new AABB(center).inflate(26.0);
		List<Villager> existing = level.getLevel().getEntitiesOfClass(
				Villager.class,
				campBox,
				v -> ModVillagers.isCustomCommunityProfession(v.getVillagerData().getProfession())
		);
		if (existing.size() >= 3 || existing.stream().anyMatch(v -> v.getVillagerData().getProfession() == profession)) {
			return;
		}

		Villager npc = EntityType.VILLAGER.create(level.getLevel());
		if (npc == null) {
			return;
		}
		BlockPos homePos = ShamanHutFeature.transformPos(center, homeDx, homeDy, homeDz, rot);
		BlockPos secondaryPos = ShamanHutFeature.transformPos(center, secDx, secDy, secDz, rot);
		npc.moveTo(homePos.getX() + 0.5, homePos.getY(), homePos.getZ() + 0.5, 0.0f, 0.0f);
		npc.setVillagerData(npc.getVillagerData().setType(type).setProfession(profession).setLevel(1));
		npc.setVillagerXp(1);
		npc.refreshBrain(level.getLevel());
		npc.setPersistenceRequired();
		if (npc instanceof ShamanHolder holder) {
			holder.elementalMasonry$setShamanCampId(campId);
			holder.elementalMasonry$setCampHomePos(homePos);
			holder.elementalMasonry$setCampSecondaryPos(secondaryPos);
			holder.elementalMasonry$setCampCenterPos(center);
		}
		level.addFreshEntity(npc);
	}
}
