package com.elementalmasonry.entity;

import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Living Aerolith: a small calcite-based swallow/falcon earth elemental that soars high in the sky
 * and rarely descends. Very fragile (1 heart), meant to be shot down with ranged weapons.
 */
public class LivingAerolithEntity extends PathfinderMob implements TotemBindable {
	private AttractToTotemGoal attractToTotemGoal;

	public LivingAerolithEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.setNoGravity(true);
	}

	@Override
	protected PathNavigation createNavigation(Level level) {
		FlyingPathNavigation nav = new FlyingPathNavigation(this, level);
		nav.setCanOpenDoors(false);
		nav.setCanFloat(true);
		nav.setCanPassDoors(true);
		return nav;
	}

	@Override
	protected void registerGoals() {
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.35);
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new HighAltitudeSoarGoal(this));
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide && this.random.nextInt(10) == 0) {
			this.level().addParticle(
					new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.CALCITE.defaultBlockState()),
					this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
					this.getY() + 0.1,
					this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
					0.0, -0.02, 0.0
			);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.PARROT_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.CALCITE_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.CALCITE_BREAK;
	}

	@Override
	protected float getSoundVolume() {
		return 0.65f;
	}

	@Override
	public float getVoicePitch() {
		return 1.35f + (this.random.nextFloat() - 0.5f) * 0.2f;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 2.0) // 1 heart
				.add(Attributes.FLYING_SPEED, 0.72)
				.add(Attributes.MOVEMENT_SPEED, 0.32)
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	private static class HighAltitudeSoarGoal extends Goal {
		private final LivingAerolithEntity bird;
		private Vec3 targetPos;
		private int retargetTicks;
		private float orbitAngle;

		HighAltitudeSoarGoal(LivingAerolithEntity bird) {
			this.bird = bird;
			this.orbitAngle = bird.getRandom().nextFloat() * Mth.TWO_PI;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			return !this.bird.isPassenger();
		}

		@Override
		public void start() {
			pickNewTarget();
		}

		@Override
		public void tick() {
			this.retargetTicks--;
			if (this.targetPos == null || this.retargetTicks <= 0
					|| this.bird.position().distanceToSqr(this.targetPos) < 9.0) {
				pickNewTarget();
			}
			this.bird.getMoveControl().setWantedPosition(
					this.targetPos.x, this.targetPos.y, this.targetPos.z, 1.15);
		}

		private void pickNewTarget() {
			this.orbitAngle += 0.7f + this.bird.getRandom().nextFloat() * 0.6f;
			double radius = 10.0 + this.bird.getRandom().nextDouble() * 14.0;
			double tx = this.bird.getX() + Math.cos(this.orbitAngle) * radius;
			double tz = this.bird.getZ() + Math.sin(this.orbitAngle) * radius;
			int surfaceY = this.bird.level().getHeight(
					Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(tx), Mth.floor(tz));
			double minAlt = surfaceY + 18.0;
			double maxAlt = surfaceY + 32.0;
			double ty = Mth.clamp(
					minAlt + this.bird.getRandom().nextDouble() * (maxAlt - minAlt),
					this.bird.level().getMinBuildHeight() + 20.0,
					this.bird.level().getMaxBuildHeight() - 12.0
			);
			this.targetPos = new Vec3(tx, ty, tz);
			this.retargetTicks = 50 + this.bird.getRandom().nextInt(50);
		}
	}
}
