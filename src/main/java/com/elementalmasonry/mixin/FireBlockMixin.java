package com.elementalmasonry.mixin;

import com.elementalmasonry.entity.LivingCinderEntity;
import com.elementalmasonry.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin {
	@Redirect(
			method = "checkBurnOut",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"
			)
	)
	private boolean elementalMasonry$onBurnOutRemove(Level level, BlockPos pos, boolean isMoving) {
		boolean removed = level.removeBlock(pos, isMoving);
		if (removed) {
			trySpawnCinder(level, pos, level.random);
		}
		return removed;
	}

	@Redirect(
			method = "checkBurnOut",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
			)
	)
	private boolean elementalMasonry$onBurnOutReplace(Level level, BlockPos pos, BlockState state, int flags) {
		boolean replaced = level.setBlock(pos, state, flags);
		if (replaced) {
			trySpawnCinder(level, pos, level.random);
		}
		return replaced;
	}

	private static void trySpawnCinder(Level level, BlockPos pos, RandomSource random) {
		if (level.isClientSide || random.nextFloat() >= 0.01f) {
			return;
		}
		int nearby = level.getEntitiesOfClass(LivingCinderEntity.class, new AABB(pos).inflate(24.0)).size();
		if (nearby >= 5) {
			return;
		}
		LivingCinderEntity cinder = ModEntities.LIVING_CINDER.create(level);
		if (cinder != null) {
			cinder.moveTo(pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, random.nextFloat() * 360.0f, 0.0f);
			level.addFreshEntity(cinder);
		}
	}
}
