package com.elementalmasonry.world;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Rarely places 3-5 block disguised Living Phalanx pillars (Stone, Cobblestone, Mossy Cobblestone)
 * inside underground caves and tunnels.
 */
public class CavePhalanxPillarFeature extends Feature<NoneFeatureConfiguration> {
	public CavePhalanxPillarFeature(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
		WorldGenLevel level = context.level();
		RandomSource rand = context.random();
		BlockPos origin = context.origin();

		// Search downward for a cave floor under y=55
		BlockPos.MutableBlockPos pos = origin.mutable();
		int y = Math.min(52, pos.getY());
		pos.setY(y);
		while (pos.getY() > level.getMinBuildHeight() + 8) {
			if (level.getBlockState(pos).isAir()
					&& level.getBlockState(pos.below()).isSolidRender(level, pos.below())) {
				return placePillar(level, pos.immutable(), rand);
			}
			pos.move(0, -1, 0);
		}
		return false;
	}

	public static boolean placePillar(WorldGenLevel level, BlockPos base, RandomSource rand) {
		int height = 3 + rand.nextInt(3); // 3 to 5 blocks
		for (int dy = 0; dy < height; dy++) {
			if (!level.getBlockState(base.above(dy)).isAir()) {
				return false;
			}
		}
		ServerLevel serverLevel = level.getLevel();
		PhalanxPillarSavedData data = PhalanxPillarSavedData.get(serverLevel);
		for (int dy = 0; dy < height; dy++) {
			BlockPos p = base.above(dy);
			Block block = switch (rand.nextInt(3)) {
				case 1 -> Blocks.COBBLESTONE;
				case 2 -> Blocks.MOSSY_COBBLESTONE;
				default -> Blocks.STONE;
			};
			level.setBlock(p, block.defaultBlockState(), Block.UPDATE_ALL);
			data.addPillarBlock(p);
		}
		return true;
	}
}
