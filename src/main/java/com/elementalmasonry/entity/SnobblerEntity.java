package com.elementalmasonry.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class SnobblerEntity extends CobblerEntity {
	public SnobblerEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected boolean isColdVariant() {
		return true;
	}

	public static boolean checkSnobblerSpawnRules(
			EntityType<SnobblerEntity> type,
			ServerLevelAccessor level,
			MobSpawnType spawnType,
			BlockPos pos,
			RandomSource random
	) {
		if (spawnType == MobSpawnType.SPAWNER || spawnType == MobSpawnType.SPAWN_EGG) {
			return true;
		}
		if (!level.canSeeSky(pos)) {
			return false;
		}
		BlockState at = level.getBlockState(pos);
		BlockState below = level.getBlockState(pos.below());
		return at.is(Blocks.SNOW)
				|| below.is(Blocks.SNOW_BLOCK)
				|| below.is(Blocks.POWDER_SNOW)
				|| below.is(Blocks.PACKED_ICE)
				|| below.is(BlockTags.BASE_STONE_OVERWORLD)
				|| below.is(Blocks.COBBLESTONE);
	}
}
