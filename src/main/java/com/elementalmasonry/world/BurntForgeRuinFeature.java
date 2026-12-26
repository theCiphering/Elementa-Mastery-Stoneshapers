package com.elementalmasonry.world;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.storage.loot.LootTable;

public class BurntForgeRuinFeature extends Feature<NoneFeatureConfiguration> {
	private static final ResourceKey<LootTable> LOOT_TABLE =
			ResourceKey.create(Registries.LOOT_TABLE, ElementalMasonry.id("chests/burnt_forge_ruin"));

	public BurntForgeRuinFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		BlockPos origin = context.origin();
		var rand = context.random();

		var below = level.getBlockState(origin.below());
		if (!below.is(Blocks.GRASS_BLOCK) && !below.is(Blocks.DIRT) && !below.is(Blocks.STONE)
				&& !below.is(Blocks.GRAVEL) && !below.is(Blocks.PODZOL) && !below.is(Blocks.COARSE_DIRT)) {
			return false;
		}
		if (!level.isEmptyBlock(origin) || !level.isEmptyBlock(origin.above(3))) {
			return false;
		}

		// 5x5 rundown scorched stone & ash workshop floor (patchy rubble)
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				var floor = (dx >= 1 && dz >= -1 && dz <= 1)
						? (rand.nextInt(3) == 0 ? Blocks.COAL_BLOCK.defaultBlockState() : Blocks.BASALT.defaultBlockState())
						: (rand.nextInt(4) == 0 ? Blocks.MOSSY_COBBLESTONE.defaultBlockState()
								: (rand.nextInt(3) == 0 ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.COBBLESTONE.defaultBlockState()));
				if (Math.abs(dx) == 2 && Math.abs(dz) == 2 && rand.nextInt(3) == 0) {
					floor = Blocks.COARSE_DIRT.defaultBlockState();
				}
				level.setBlock(origin.offset(dx, -1, dz), floor, 2);
				for (int dy = 0; dy <= 3; dy++) {
					level.setBlock(origin.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 2);
				}
			}
		}

		// Crumbling back wall with missing gaps, mossy/cracked stone bricks & stairs
		for (int dx = -2; dx <= 2; dx++) {
			int h = (dx == -2 || dx == 2) ? 2 + rand.nextInt(2) : rand.nextInt(3);
			for (int dy = 0; dy < h; dy++) {
				if (dy > 0 && rand.nextInt(4) == 0) continue;
				var wall = rand.nextBoolean() ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
				level.setBlock(origin.offset(dx, dy, -2), wall, 2);
			}
		}
		// West wall (decayed wooden workshop side with gaps & cobweb)
		for (int dz = -1; dz <= 1; dz++) {
			level.setBlock(origin.offset(-2, 0, dz), rand.nextBoolean() ? Blocks.COBBLESTONE.defaultBlockState() : Blocks.MOSSY_COBBLESTONE.defaultBlockState(), 2);
			if (dz != 0 || rand.nextBoolean()) {
				level.setBlock(origin.offset(-2, 1, dz), Blocks.OAK_PLANKS.defaultBlockState(), 2);
			}
		}
		level.setBlock(origin.offset(-2, 0, 2), Blocks.OAK_LOG.defaultBlockState(), 2);
		level.setBlock(origin.offset(-2, 1, 2), Blocks.OAK_LOG.defaultBlockState(), 2);
		level.setBlock(origin.offset(-1, 2, -2), Blocks.COBWEB.defaultBlockState(), 2);
		level.setBlock(origin.offset(-2, 2, -1), Blocks.OAK_SLAB.defaultBlockState(), 2);

		// East wall (scorched & burned open by the chimney exhaust!)
		level.setBlock(origin.offset(2, 0, -1), Blocks.COBBLESTONE.defaultBlockState(), 2);
		level.setBlock(origin.offset(2, 0, 1), Blocks.COAL_BLOCK.defaultBlockState(), 2);
		level.setBlock(origin.offset(2, 1, 1), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false), 2);
		level.setBlock(origin.offset(2, 0, 2), Blocks.BASALT.defaultBlockState(), 2);

		// Centerpiece: Stoneshaping Furnace Base + 2 Chimneys venting EAST toward the burned wall!
		level.setBlock(origin, ModBlocks.STONESHAPING_FURNACE_BASE.defaultBlockState()
				.setValue(StoneshapingFurnaceBaseBlock.FACING, Direction.SOUTH)
				.setValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE, false), 2);
		level.setBlock(origin.above(1), ModBlocks.STONESHAPING_CHIMNEY.defaultBlockState()
				.setValue(StoneshapingChimneyBlock.IN, Direction.DOWN)
				.setValue(StoneshapingChimneyBlock.OUT, Direction.UP)
				.setValue(StoneshapingChimneyBlock.END, false), 2);
		level.setBlock(origin.above(2), ModBlocks.STONESHAPING_CHIMNEY.defaultBlockState()
				.setValue(StoneshapingChimneyBlock.IN, Direction.DOWN)
				.setValue(StoneshapingChimneyBlock.OUT, Direction.EAST)
				.setValue(StoneshapingChimneyBlock.END, true), 2);

		// Starter loot barrel tucked on the unburned west side
		BlockPos barrelPos = origin.offset(-1, 0, -1);
		level.setBlock(barrelPos, Blocks.BARREL.defaultBlockState(), 2);
		BlockEntity be = level.getBlockEntity(barrelPos);
		if (be instanceof BarrelBlockEntity barrel) {
			barrel.setLootTable(LOOT_TABLE, rand.nextLong());
		}

		return true;
	}
}
