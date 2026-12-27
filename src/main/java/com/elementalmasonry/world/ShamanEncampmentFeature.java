package com.elementalmasonry.world;

import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModVillagers;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

import java.util.UUID;

/**
 * Wild Shaman Encampment: a community of 2 or 3 Bone-Dome Shaman Huts arranged around
 * a central ceremonial Bonfire plaza, plus an enclosed Cobbler/Snobbler raising pen.
 * Keeps all placements within +/-13 blocks of origin so it stays strictly inside
 * Minecraft's 3x3 chunk decoration write region.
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
		int[][] probes = {{0, -9}, {-9, 0}, {9, 0}, {0, 8}};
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
		// Always 3 huts & 3 villagers per camp (1 Shaman Elder, 1 Stoneshaper Merchant, 1 Geode Tender)
		int clampedHuts = 3;
		Rotation rot = ShamanHutFeature.rotationFromSouth(orientation);
		VillagerType biomeType = ModVillagers.resolveShamanVariantType(level, center);
		boolean spirit = ModVillagers.isSpiritVariant(biomeType);
		boolean coldBiome = biomeType == VillagerType.SNOW || level.getBiome(center).value().coldEnoughToSnow(center);

		// 1. Build Central Ceremonial Bonfire Plaza
		buildBonfirePlaza(level, center, rot, spirit, rand);

		// 2. Place 2 or 3 Shaman Huts facing INWARD toward the central bonfire, sharing one Camp ID:
		//    Hut 1 (North): Shaman (Elder — Camp Trials quest giver)
		//    Hut 2 (West):  Stoneshaper Merchant (Backpack + Geodes — consistent rank-gated shop)
		//    Hut 3 (East, when hutCount == 3): Geode Tender (takes care of geodes & Cobblers)
		UUID campId = UUID.randomUUID();
		placeTerracedHut(level, center, 0, -9, rot.rotate(Direction.SOUTH), rot, rand, ModVillagers.SHAMAN, campId);
		placeTerracedHut(level, center, -9, 0, rot.rotate(Direction.EAST), rot, rand, ModVillagers.STONESHAPER_MERCHANT, campId);
		if (clampedHuts >= 3) {
			placeTerracedHut(level, center, 9, 0, rot.rotate(Direction.WEST), rot, rand, ModVillagers.GEODE_TENDER, campId);
		}

		// 3. Build Enclosed Cobbler / Snobbler Raising & Breeding Pen on the South side
		BlockPos penCenter = terracedPos(level, center, 0, 8, rot);
		buildCobblerPen(level, penCenter, rot, spirit, coldBiome, rand);

		// 4. Connect pathways between Bonfire Plaza, hut doorways, and Cobbler pen gate (stopping at +/-4 so doorways/gates at +/-5 are never overwritten!)
		layPath(level, center, 0, -4, 0, -4, rot, rand);
		layPath(level, center, -4, 0, -4, 0, rot, rand);
		if (clampedHuts >= 3) {
			layPath(level, center, 4, 0, 4, 0, rot, rand);
		}
		layPath(level, center, 0, 4, 0, 4, rot, rand);
	}

	private static BlockPos terracedPos(WorldGenLevel level, BlockPos center, int localDx, int localDz, Rotation rot) {
		BlockPos flat = ShamanHutFeature.transformPos(center, localDx, 0, localDz, rot);
		int surfaceY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, flat.getX(), flat.getZ());
		// Clamp within +/-2 of center Y so the encampment feels grounded yet cohesive
		int y = Mth.clamp(surfaceY, center.getY() - 2, center.getY() + 2);
		return new BlockPos(flat.getX(), y, flat.getZ());
	}

	private static void placeTerracedHut(
			WorldGenLevel level,
			BlockPos center,
			int localDx,
			int localDz,
			Direction hutFacing,
			Rotation rot,
			RandomSource rand,
			VillagerProfession profession,
			UUID campId
	) {
		BlockPos hutOrigin = terracedPos(level, center, localDx, localDz, rot);
		ShamanHutFeature.placeHut(level, hutOrigin, hutFacing, rand, true, profession, campId);
	}

	private static void buildBonfirePlaza(
			WorldGenLevel level,
			BlockPos center,
			Rotation rot,
			boolean spirit,
			RandomSource rand
	) {
		// Clear rounded plaza & pave rustic stone/coarse-dirt clearing (r^2 <= 16)
		for (int dx = -4; dx <= 4; dx++) {
			for (int dz = -4; dz <= 4; dz++) {
				int r2 = dx * dx + dz * dz;
				if (r2 > 16) continue;

				for (int dy = 0; dy <= 5; dy++) {
					level.setBlock(ShamanHutFeature.transformPos(center, dx, dy, dz, rot), Blocks.AIR.defaultBlockState(), 2);
				}

				BlockState floor;
				if (r2 <= 2) {
					floor = (dx == 0 && dz == 0)
							? Blocks.HAY_BLOCK.defaultBlockState() // buried hay block creates tall bonfire signal smoke!
							: (rand.nextBoolean() ? Blocks.COAL_BLOCK.defaultBlockState() : Blocks.COBBLED_DEEPSLATE.defaultBlockState());
				} else if (r2 <= 8) {
					int roll = rand.nextInt(4);
					floor = roll == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
							: (roll == 1 ? Blocks.COBBLED_DEEPSLATE.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState());
				} else {
					floor = rand.nextBoolean() ? Blocks.COARSE_DIRT.defaultBlockState() : Blocks.DIRT_PATH.defaultBlockState();
				}
				level.setBlock(ShamanHutFeature.transformPos(center, dx, -1, dz, rot), floor, 2);

				// Foundation fill downward on slopes
				for (int dy = -2; dy >= -6; dy--) {
					BlockPos p = ShamanHutFeature.transformPos(center, dx, dy, dz, rot);
					BlockState existing = level.getBlockState(p);
					if (!existing.isAir() && !existing.canBeReplaced()) {
						break;
					}
					level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 2);
				}
			}
		}

		// Blazing central Bonfire (lit signal campfire surrounded by hearth slabs & embers)
		BlockState bonfire = (spirit ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState()
				.setValue(CampfireBlock.LIT, true)
				.setValue(CampfireBlock.SIGNAL_FIRE, true);
		level.setBlock(center, bonfire, 2);

		// Stone firepit ring around the bonfire
		BlockState curb = Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState();
		int[][] ring = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
		for (int[] r : ring) {
			level.setBlock(ShamanHutFeature.transformPos(center, r[0], 0, r[1], rot), curb, 2);
		}
		// Diagonal firepit boulders / bone accents
		level.setBlock(ShamanHutFeature.transformPos(center, 1, 0, 1, rot), Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState(), 2);
		level.setBlock(ShamanHutFeature.transformPos(center, -1, 0, -1, rot), Blocks.COBBLED_DEEPSLATE_WALL.defaultBlockState(), 2);
		level.setBlock(ShamanHutFeature.transformPos(center, 1, 0, -1, rot), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 2);
		level.setBlock(ShamanHutFeature.transformPos(center, -1, 0, 1, rot), Blocks.MOSSY_COBBLESTONE_SLAB.defaultBlockState(), 2);

		// Rustic log sitting benches around the bonfire
		BlockState logX = (spirit ? Blocks.SPRUCE_LOG : Blocks.DARK_OAK_LOG).defaultBlockState()
				.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X).rotate(rot);
		BlockState logZ = (spirit ? Blocks.SPRUCE_LOG : Blocks.DARK_OAK_LOG).defaultBlockState()
				.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z).rotate(rot);

		// North-East & South-West & North-West log seats
		level.setBlock(ShamanHutFeature.transformPos(center, -2, 0, -2, rot), logX, 2);
		level.setBlock(ShamanHutFeature.transformPos(center, -1, 0, -3, rot), logX, 2);
		level.setBlock(ShamanHutFeature.transformPos(center, 2, 0, 2, rot), logX, 2);
		level.setBlock(ShamanHutFeature.transformPos(center, 3, 0, 1, rot), logZ, 2);
		level.setBlock(ShamanHutFeature.transformPos(center, -3, 0, 1, rot), logZ, 2);

		// Two ceremonial lantern totem posts framing the bonfire
		BlockState lantern = (spirit ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState()
				.setValue(LanternBlock.HANGING, false);
		level.setBlock(ShamanHutFeature.transformPos(center, 2, 0, -2, rot),
				ModBlocks.SHAMAN_TOTEM.defaultBlockState().setValue(ShamanTotemBlock.FACING, Direction.SOUTH).rotate(rot), 2);
		level.setBlock(ShamanHutFeature.transformPos(center, 2, 1, -2, rot), lantern, 2);

		level.setBlock(ShamanHutFeature.transformPos(center, -2, 0, 2, rot),
				ModBlocks.SHAMAN_TOTEM.defaultBlockState().setValue(ShamanTotemBlock.FACING, Direction.NORTH).rotate(rot), 2);
		level.setBlock(ShamanHutFeature.transformPos(center, -2, 1, 2, rot), lantern, 2);
	}

	private static void buildCobblerPen(
			WorldGenLevel level,
			BlockPos penOrigin,
			Rotation rot,
			boolean spirit,
			boolean coldBiome,
			RandomSource rand
	) {
		// 7x7 enclosed sanctuary (dx = -3..3, dz = -3..3), gate on local NORTH face (dz = -3) facing the bonfire!
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = 0; dy <= 4; dy++) {
					level.setBlock(ShamanHutFeature.transformPos(penOrigin, dx, dy, dz, rot), Blocks.AIR.defaultBlockState(), 2);
				}

				boolean isEdge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				BlockState floor;
				if (isEdge) {
					floor = Blocks.COBBLESTONE.defaultBlockState();
				} else if (coldBiome) {
					int r = rand.nextInt(4);
					floor = r == 0 ? Blocks.SNOW_BLOCK.defaultBlockState()
							: (r == 1 ? Blocks.PACKED_ICE.defaultBlockState() : Blocks.STONE.defaultBlockState());
				} else {
					int r = rand.nextInt(4);
					floor = r == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
							: (r == 1 ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.STONE.defaultBlockState());
				}
				level.setBlock(ShamanHutFeature.transformPos(penOrigin, dx, -1, dz, rot), floor, 2);

				// Extend foundation downward so the pen never floats on hills
				for (int dy = -2; dy >= -6; dy--) {
					BlockPos p = ShamanHutFeature.transformPos(penOrigin, dx, dy, dz, rot);
					BlockState existing = level.getBlockState(p);
					if (!existing.isAir() && !existing.canBeReplaced()) {
						break;
					}
					level.setBlock(p, Blocks.COBBLESTONE.defaultBlockState(), 2);
				}
			}
		}

		// Perimeter enclosure: solid 2-tall log corner posts + explicitly connected fences (zero gaps!)
		BlockState cornerLog = (spirit ? Blocks.SPRUCE_LOG : Blocks.DARK_OAK_LOG).defaultBlockState();
		BlockState fenceEW = (spirit ? Blocks.SPRUCE_FENCE : Blocks.DARK_OAK_FENCE).defaultBlockState()
				.setValue(FenceBlock.EAST, true)
				.setValue(FenceBlock.WEST, true)
				.rotate(rot);
		BlockState fenceNS = (spirit ? Blocks.SPRUCE_FENCE : Blocks.DARK_OAK_FENCE).defaultBlockState()
				.setValue(FenceBlock.NORTH, true)
				.setValue(FenceBlock.SOUTH, true)
				.rotate(rot);
		BlockState gate = (spirit ? Blocks.SPRUCE_FENCE_GATE : Blocks.DARK_OAK_FENCE_GATE).defaultBlockState()
				.setValue(FenceGateBlock.FACING, Direction.NORTH)
				.rotate(rot);

		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				boolean isEdge = Math.abs(dx) == 3 || Math.abs(dz) == 3;
				if (!isEdge) continue;

				BlockPos wallPos = ShamanHutFeature.transformPos(penOrigin, dx, 0, dz, rot);
				boolean isCorner = Math.abs(dx) == 3 && Math.abs(dz) == 3;
				if (isCorner) {
					level.setBlock(wallPos, cornerLog, Block.UPDATE_ALL);
					level.setBlock(wallPos.above(), cornerLog, Block.UPDATE_ALL);
				} else if (dz == -3 && dx == 0) {
					level.setBlock(wallPos, gate, Block.UPDATE_ALL);
				} else if (Math.abs(dz) == 3) {
					level.setBlock(wallPos, fenceEW, Block.UPDATE_ALL);
				} else {
					level.setBlock(wallPos, fenceNS, Block.UPDATE_ALL);
				}
			}
		}

		// Corner lanterns atop the front 2-tall log posts
		BlockState lantern = (spirit ? Blocks.SOUL_LANTERN : Blocks.LANTERN).defaultBlockState()
				.setValue(LanternBlock.HANGING, false);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, -3, 2, -3, rot), lantern, Block.UPDATE_ALL);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, 3, 2, -3, rot), lantern, Block.UPDATE_ALL);

		// Interior Cobbler Raising / Breeding Props (kept away from the fence so Cobblers can't hop out!):
		// 1. Amethyst crystal feeding mound centered toward the back (2 blocks inside the fence)
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, -1, 0, 1, rot), Blocks.CALCITE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, 0, 0, 1, rot), Blocks.AMETHYST_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, 0, 1, 1, rot), Blocks.AMETHYST_CLUSTER.defaultBlockState(), Block.UPDATE_ALL);

		// 2. Mineral / moss nesting blocks inside the pen (zero vanilla job-site blocks!)
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, 1, 0, 1, rot), Blocks.CALCITE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, -1, 0, 0, rot), Blocks.MOSS_CARPET.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(ShamanHutFeature.transformPos(penOrigin, 1, 0, 0, rot), Blocks.MOSS_CARPET.defaultBlockState(), Block.UPDATE_ALL);

		// 3. Feed supply chest placed OUTSIDE the pen beside the front-right post (Chest gives no profession!)
		BlockPos chestPos = ShamanHutFeature.transformPos(penOrigin, 4, 0, -2, rot);
		level.setBlock(chestPos.below(), Blocks.COBBLESTONE.defaultBlockState(), Block.UPDATE_ALL);
		level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST).rotate(rot), Block.UPDATE_ALL);
		BlockEntity be = level.getBlockEntity(chestPos);
		if (be instanceof ChestBlockEntity chest) {
			chest.setLootTable(ShamanHutFeature.LOOT_TABLE, rand.nextLong());
		}

		// 4. Spawn a small group of 3-5 Cobblers (or Snobblers in cold biomes), including 1-2 babies, safely in the center!
		int totalCritters = 3 + rand.nextInt(3); // 3..5
		int babyCount = 1 + rand.nextInt(2);     // 1..2 babies
		EntityType<? extends CobblerEntity> critterType = coldBiome ? ModEntities.SNOBBLER : ModEntities.COBBLER;
		for (int i = 0; i < totalCritters; i++) {
			CobblerEntity critter = critterType.create(level.getLevel());
			if (critter != null) {
				double ox = (rand.nextDouble() - 0.5) * 2.0;
				double oz = (rand.nextDouble() - 0.5) * 1.6;
				BlockPos p = ShamanHutFeature.transformPos(penOrigin, 0, 0, -1, rot);
				critter.moveTo(p.getX() + 0.5 + ox, p.getY() + 0.05, p.getZ() + 0.5 + oz, rand.nextFloat() * 360.0f, 0.0f);
				if (i < babyCount) {
					critter.setAge(-24000);
				}
				critter.setPersistenceRequired();
				level.addFreshEntity(critter);
			}
		}
	}

	private static void layPath(
			WorldGenLevel level,
			BlockPos center,
			int x1,
			int z1,
			int x2,
			int z2,
			Rotation rot,
			RandomSource rand
	) {
		int minX = Math.min(x1, x2);
		int maxX = Math.max(x1, x2);
		int minZ = Math.min(z1, z2);
		int maxZ = Math.max(z1, z2);
		for (int dx = minX; dx <= maxX; dx++) {
			for (int dz = minZ; dz <= maxZ; dz++) {
				BlockPos p = ShamanHutFeature.transformPos(center, dx, 0, dz, rot);
				BlockState pathBlock = rand.nextBoolean()
						? Blocks.COARSE_DIRT.defaultBlockState()
						: Blocks.COBBLED_DEEPSLATE.defaultBlockState();
				level.setBlock(p.below(), pathBlock, Block.UPDATE_ALL);
				level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
				level.setBlock(p.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
			}
		}
	}
}
