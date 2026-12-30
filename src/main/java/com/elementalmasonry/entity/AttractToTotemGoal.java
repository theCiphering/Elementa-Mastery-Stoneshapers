package com.elementalmasonry.entity;

import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.shaman.ShamanProgressionState;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

/**
 * Shared AI goal that compels a Living Elemental to walk/fly to a player's placed Shaman Totem
 * and unite with it when summoned by a Filled Geode.
 */
public class AttractToTotemGoal extends Goal {
	private final Mob mob;
	private final double speedModifier;
	@Nullable
	private BlockPos targetTotemPos;
	private TotemElement targetElement = TotemElement.NONE;
	private int timeoutTicks;

	public AttractToTotemGoal(Mob mob, double speedModifier) {
		this.mob = mob;
		this.speedModifier = speedModifier;
		this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
	}

	public void compelTo(BlockPos totemPos, TotemElement element) {
		this.targetTotemPos = totemPos.immutable();
		this.targetElement = element;
		this.timeoutTicks = 400; // 20 seconds max travel window
		this.mob.setTarget(null);
	}

	private boolean isTotemValid() {
		if (this.targetTotemPos == null || this.targetElement == TotemElement.NONE) {
			return false;
		}
		if (!(this.mob.level().getBlockState(this.targetTotemPos).getBlock() instanceof ShamanTotemBlock)) {
			return false;
		}
		return this.mob.level().getBlockEntity(this.targetTotemPos) instanceof ShamanTotemBlockEntity be
				&& be.getElement() == TotemElement.NONE;
	}

	@Override
	public boolean canUse() {
		return this.timeoutTicks > 0 && isTotemValid();
	}

	@Override
	public boolean canContinueToUse() {
		return this.timeoutTicks > 0 && isTotemValid();
	}

	@Override
	public void start() {
		moveToTotem();
	}

	@Override
	public void tick() {
		if (this.targetTotemPos == null) return;
		this.timeoutTicks--;
		this.mob.setTarget(null);
		this.mob.getLookControl().setLookAt(
				this.targetTotemPos.getX() + 0.5,
				this.targetTotemPos.getY() + 0.6,
				this.targetTotemPos.getZ() + 0.5
		);

		if (this.mob.tickCount % 8 == 0) {
			moveToTotem();
		}

		double distSq = this.mob.distanceToSqr(
				this.targetTotemPos.getX() + 0.5,
				this.targetTotemPos.getY() + 0.5,
				this.targetTotemPos.getZ() + 0.5
		);
		if (distSq <= 2.1 * 2.1) {
			if (this.mob.level().getBlockEntity(this.targetTotemPos) instanceof ShamanTotemBlockEntity totemBe) {
				totemBe.attuneTo(this.targetElement);
				if (this.mob.level() instanceof ServerLevel serverLevel) {
					if (totemBe.getOwnerUuid() != null && isLivingRankElemental(this.mob)) {
						ShamanProgressionState.get(serverLevel.getServer()).recordTotemFused(totemBe.getOwnerUuid());
					}
					serverLevel.sendParticles(
							ParticleTypes.END_ROD,
							this.targetTotemPos.getX() + 0.5,
							this.targetTotemPos.getY() + 0.8,
							this.targetTotemPos.getZ() + 0.5,
							24, 0.3, 0.4, 0.3, 0.05
					);
					serverLevel.playSound(
							null, this.targetTotemPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.2f, 1.0f
					);
				}
				this.mob.discard();
			}
			clear();
		}
	}

	@Override
	public void stop() {
		clear();
	}

	private void clear() {
		this.targetTotemPos = null;
		this.targetElement = TotemElement.NONE;
		this.timeoutTicks = 0;
	}

	private static boolean isLivingRankElemental(Mob mob) {
		return mob instanceof GranelingEntity
				|| mob instanceof SandstoneSentinelEntity
				|| mob instanceof LivingCinderEntity
				|| mob instanceof LivingAerolithEntity
				|| mob instanceof LivingDripstoneEntity
				|| mob instanceof LivingPhalanxEntity;
	}

	private void moveToTotem() {
		if (this.targetTotemPos != null) {
			this.mob.getNavigation().moveTo(
					this.targetTotemPos.getX() + 0.5,
					this.targetTotemPos.getY() + 0.5,
					this.targetTotemPos.getZ() + 0.5,
					this.speedModifier
			);
		}
	}
}
