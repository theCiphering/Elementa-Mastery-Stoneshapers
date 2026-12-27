package com.elementalmasonry.world;

import com.elementalmasonry.entity.SandstoneSentinelEntity;
import com.elementalmasonry.registry.ModEntities;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;

public class DesertAltarFeature extends Feature<NoneFeatureConfiguration> {
	public DesertAltarFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();

		// Must sit on solid sand/sandstone with open air above
		if (!level.getBlockState(origin.below()).is(Blocks.SAND)
				&& !level.getBlockState(origin.below()).is(Blocks.SANDSTONE)) {
			return false;
		}
		if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above(3))) {
			return false;
		}

		// Base 5x5 sandstone platform & stepped pyramid walls
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				// Solid floor foundation
				level.setBlock(origin.offset(dx, -1, dz), Blocks.SANDSTONE.defaultBlockState(), 2);

				boolean isOuter = Math.abs(dx) == 2 || Math.abs(dz) == 2;
				boolean isDoor = dx == 0 && dz >= 1;
				if (isOuter && !isDoor) {
					level.setBlock(origin.offset(dx, 0, dz), Blocks.SANDSTONE.defaultBlockState(), 2);
				} else if (!isOuter) {
					level.setBlock(origin.offset(dx, 0, dz), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}

		// Upper stepped ring (3x3) with south doorway
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				boolean isInnerWall = Math.abs(dx) == 1 || Math.abs(dz) == 1;
				boolean isDoorTop = dx == 0 && dz == 1;
				if (isInnerWall && !isDoorTop) {
					level.setBlock(origin.offset(dx, 1, dz), Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 2);
				} else {
					level.setBlock(origin.offset(dx, 1, dz), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}

		// Pyramid peak & carved sandstone capstone
		level.setBlock(origin.offset(0, 2, 0), Blocks.CHISELED_SANDSTONE.defaultBlockState(), 2);
		level.setBlock(origin.offset(0, 3, 0), Blocks.SANDSTONE.defaultBlockState(), 2);

		// Overworld treasure chest inside the altar
		BlockPos chestPos = origin;
		level.setBlock(chestPos, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.SOUTH), 2);
		BlockEntity be = level.getBlockEntity(chestPos);
		if (be instanceof ChestBlockEntity chest) {
			chest.setLootTable(BuiltInLootTables.DESERT_PYRAMID, context.random().nextLong());
		}

		// One persistent Sandstone Sentinel guarding the altar
		SandstoneSentinelEntity sentinel = ModEntities.SANDSTONE_SENTINEL.create(level.getLevel());
		if (sentinel != null) {
			sentinel.moveTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 180.0f, 0.0f);
			sentinel.setGuardOrigin(origin);
			sentinel.setPersistenceRequired();
			level.addFreshEntity(sentinel);
		}
		return true;
	}
}
