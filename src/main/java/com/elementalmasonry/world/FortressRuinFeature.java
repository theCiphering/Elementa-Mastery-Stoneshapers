package com.elementalmasonry.world;

import com.elementalmasonry.entity.RagingGargoyleEntity;
import com.elementalmasonry.entity.RagingWallEntity;
import com.elementalmasonry.registry.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class FortressRuinFeature extends Feature<NoneFeatureConfiguration> {
	public FortressRuinFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	private static BlockState pickBrick(RandomSource rand) {
		int r = rand.nextInt(12);
		if (r < 2) return Blocks.CRACKED_STONE_BRICKS.defaultBlockState();
		if (r < 4) return Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
		return Blocks.STONE_BRICKS.defaultBlockState();
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();
		RandomSource rand = context.random();

		var below = level.getBlockState(origin.below());
		if (!below.is(Blocks.GRASS_BLOCK) && !below.is(Blocks.DIRT) && !below.is(Blocks.STONE) && !below.is(Blocks.GRAVEL)) {
			return false;
		}
		if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above(12))) {
			return false;
		}

		// Clear 19x22x19 volume & lay solid stone-brick courtyard
		for (int dx = -9; dx <= 9; dx++) {
			for (int dz = -9; dz <= 9; dz++) {
				for (int dy = -2; dy <= -1; dy++) {
					if (Math.abs(dx) <= 8 && Math.abs(dz) <= 8) {
						level.setBlock(origin.offset(dx, dy, dz), pickBrick(rand), 2);
					}
				}
				for (int dy = 0; dy <= 21; dy++) {
					level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}

		// South cobble/brick approach path
		for (int dz = 7; dz <= 10; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				level.setBlock(origin.offset(dx, -1, dz), pickBrick(rand), 2);
			}
		}

		// 1. Curtain walls (perimeter at |x|=7 or |z|=7, height 6 + overhanging crenellated parapet)
		for (int dx = -7; dx <= 7; dx++) {
			for (int dz = -7; dz <= 7; dz++) {
				boolean onWall = (Math.abs(dx) == 7 || Math.abs(dz) == 7) && !(Math.abs(dx) >= 4 && Math.abs(dz) >= 4);
				if (!onWall) continue;
				boolean gate = (dz == 7 && Math.abs(dx) <= 1);
				if (gate) {
					// Arched gatehouse lintel at y=3..5
					level.setBlock(origin.offset(dx, 3, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
					level.setBlock(origin.offset(dx, 4, dz), pickBrick(rand), 2);
					level.setBlock(origin.offset(dx, 5, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
					if (Math.abs(dx) % 2 == 0) {
						level.setBlock(origin.offset(dx, 6, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
					}
				} else {
					for (int dy = 0; dy < 6; dy++) {
						level.setBlock(origin.offset(dx, dy, dz), pickBrick(rand), 2);
					}
					if ((dx + dz) % 2 == 0) {
						level.setBlock(origin.offset(dx, 6, dz), pickBrick(rand), 2);
					}
				}
			}
		}

		// 2. Four 5x5 corner towers (centered at (+/-6, +/-6), height 9, overhanging parapet at y=9..10)
		int[][] corners = {{-6, -6}, {6, -6}, {-6, 6}, {6, 6}};
		for (int[] c : corners) {
			buildTower(level, origin.offset(c[0], 0, c[1]), 2, 9, true, rand);
		}

		// 3. Tall central keep spire (7x7 at dx=-3..3, dz=-5..1, height 14, overhanging parapet + red banner)
		buildTower(level, origin.offset(0, 0, -2), 3, 14, false, rand);
		// Keep doorway on south face (dx=0, dz=1)
		for (int dy = 0; dy <= 2; dy++) {
			level.setBlock(origin.offset(0, dy, 1), Blocks.AIR.defaultBlockState(), 2);
		}
		// Red flag on top of central keep
		for (int dy = 15; dy <= 19; dy++) {
			level.setBlock(origin.offset(0, dy, -2), Blocks.OAK_FENCE.defaultBlockState(), 2);
		}
		for (int fx = 1; fx <= 4; fx++) {
			level.setBlock(origin.offset(fx, 18, -2), Blocks.RED_WOOL.defaultBlockState(), 2);
			level.setBlock(origin.offset(fx, 19, -2), Blocks.RED_WOOL.defaultBlockState(), 2);
		}

		// 4. Two loot chests inside the central keep
		placeChest(level, origin.offset(-1, 0, -3), BuiltInLootTables.STRONGHOLD_CORRIDOR, rand);
		placeChest(level, origin.offset(1, 0, -3), BuiltInLootTables.STRONGHOLD_CROSSING, rand);

		// 5. Hiding Raging Walls in the east & west curtain walls + perched Gargoyles on front towers
		spawnHidingWall(level, origin.offset(-6, 0, 0), 90.0f);
		spawnHidingWall(level, origin.offset(6, 0, 0), -90.0f);
		spawnGargoyle(level, origin.offset(-6, 10, 6), 180.0f);
		spawnGargoyle(level, origin.offset(6, 10, 6), 180.0f);

		return true;
	}

	private static void buildTower(WorldGenLevel level, BlockPos center, int r, int height, boolean lanterns, RandomSource rand) {
		for (int dx = -r; dx <= r; dx++) {
			for (int dz = -r; dz <= r; dz++) {
				boolean wall = Math.abs(dx) == r || Math.abs(dz) == r;
				if (wall) {
					for (int dy = 0; dy < height; dy++) {
						boolean window = (dy == 3 || dy == height - 3) && (dx == 0 || dz == 0);
						level.setBlock(center.offset(dx, dy, dz),
								window ? Blocks.IRON_BARS.defaultBlockState() : pickBrick(rand), 2);
					}
				} else {
					// Solid roof deck at y = height - 1
					level.setBlock(center.offset(dx, height - 1, dz), Blocks.STONE_BRICKS.defaultBlockState(), 2);
				}
			}
		}
		// Overhanging crenellated parapet (radius r+1 at y=height-1..height)
		int pr = r + 1;
		for (int dx = -pr; dx <= pr; dx++) {
			for (int dz = -pr; dz <= pr; dz++) {
				if (Math.abs(dx) == pr || Math.abs(dz) == pr) {
					level.setBlock(center.offset(dx, height - 1, dz), pickBrick(rand), 2);
					if ((dx + dz) % 2 == 0) {
						level.setBlock(center.offset(dx, height, dz), pickBrick(rand), 2);
					}
				}
			}
		}
		if (lanterns) {
			level.setBlock(center.offset(pr, height - 2, pr),
					Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
			level.setBlock(center.offset(-pr, height - 2, pr),
					Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true), 2);
		}
	}

	private static void placeChest(WorldGenLevel level, BlockPos pos, net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> loot, RandomSource rand) {
		level.setBlock(pos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
		BlockEntity be = level.getBlockEntity(pos);
		if (be instanceof ChestBlockEntity chest) {
			chest.setLootTable(loot, rand.nextLong());
		}
	}

	private static void spawnHidingWall(WorldGenLevel level, BlockPos pos, float yaw) {
		RagingWallEntity wall = ModEntities.RAGING_WALL.create(level.getLevel());
		if (wall != null) {
			wall.moveTo(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, yaw, 0.0f);
			wall.setHiding(true);
			wall.setPersistenceRequired();
			level.addFreshEntity(wall);
		}
	}

	private static void spawnGargoyle(WorldGenLevel level, BlockPos pos, float yaw) {
		RagingGargoyleEntity gargoyle = ModEntities.RAGING_GARGOYLE.create(level.getLevel());
		if (gargoyle != null) {
			gargoyle.moveTo(pos.getX() + 0.5, pos.getY() + 0.05, pos.getZ() + 0.5, yaw, 0.0f);
			gargoyle.setPersistenceRequired();
			level.addFreshEntity(gargoyle);
		}
	}
}
