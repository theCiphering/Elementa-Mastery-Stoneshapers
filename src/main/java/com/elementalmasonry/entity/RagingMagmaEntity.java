package com.elementalmasonry.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;

public class RagingMagmaEntity extends Monster {
	private static final EntityDataAccessor<Integer> DATA_ORBS_REMAINING =
			SynchedEntityData.defineId(RagingMagmaEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> DATA_RECHARGE_TICKS =
			SynchedEntityData.defineId(RagingMagmaEntity.class, EntityDataSerializers.INT);

	private int proximityAggroTicks;

	public RagingMagmaEntity(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
		this.xpReward = 20;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ORBS_REMAINING, 3);
		builder.define(DATA_RECHARGE_TICKS, 0);
	}

	public int getOrbsRemaining() {
		return this.entityData.get(DATA_ORBS_REMAINING);
	}

	public void setOrbsRemaining(int count) {
		this.entityData.set(DATA_ORBS_REMAINING, Math.max(0, Math.min(3, count)));
	}

	public int getRechargeTicks() {
		return this.entityData.get(DATA_RECHARGE_TICKS);
	}

	public void setRechargeTicks(int ticks) {
		this.entityData.set(DATA_RECHARGE_TICKS, Math.max(0, ticks));
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new RagingMagmaAttackGoal(this));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			if (this.tickCount % 6 == 0) {
				BlockPos firePos = this.blockPosition();
				var fireState = net.minecraft.world.level.block.Blocks.FIRE.defaultBlockState();
				if (this.level().getBlockState(firePos).isAir() && fireState.canSurvive(this.level(), firePos)) {
					this.level().setBlockAndUpdate(firePos, fireState);
				}
			}
			// Hostile after being near a player for long enough (~3 seconds within 10 blocks)
			if (this.getTarget() == null) {
				Player nearest = this.level().getNearestPlayer(this, 10.0);
				if (nearest != null && !nearest.isCreative() && !nearest.isSpectator() && this.hasLineOfSight(nearest)) {
					this.proximityAggroTicks++;
					if (this.proximityAggroTicks >= 60) {
						this.setTarget(nearest);
						this.playSound(SoundEvents.BLAZE_AMBIENT, 1.2f, 0.65f);
						this.proximityAggroTicks = 0;
					}
				} else {
					this.proximityAggroTicks = Math.max(0, this.proximityAggroTicks - 2);
				}
			}

			int recharge = getRechargeTicks();
			if (recharge > 0) {
				this.getNavigation().stop();
				int next = recharge - 1;
				setRechargeTicks(next);
				if (next == 0) {
					// Burst small explosion on itself as the 3 orbs finish rising!
					this.level().explode(this, this.getX(), this.getY(0.5), this.getZ(), 2.0f, false, Level.ExplosionInteraction.NONE);
					List<LivingEntity> nearby = this.level().getEntitiesOfClass(
							LivingEntity.class,
							this.getBoundingBox().inflate(3.0),
							e -> e != this && !(e instanceof RagingMagmaEntity) && e.isAlive());
					for (LivingEntity e : nearby) {
						e.hurt(this.damageSources().mobAttack(this), 6.0f);
						e.igniteForSeconds(3);
					}
					setOrbsRemaining(3);
					this.playSound(SoundEvents.BLAZE_SHOOT, 1.1f, 0.7f);
				}
			}
		} else {
			if (this.random.nextInt(4) == 0) {
				this.level().addParticle(
						ParticleTypes.LAVA,
						this.getX() + (this.random.nextDouble() - 0.5) * 0.9,
						this.getY() + 0.8 + this.random.nextDouble() * 1.1,
						this.getZ() + (this.random.nextDouble() - 0.5) * 0.9,
						0.0, 0.03, 0.0);
			}
			int orbs = getOrbsRemaining();
			if (orbs > 0 && this.tickCount % 3 == 0) {
				double t = this.tickCount * 0.10;
				for (int i = 0; i < orbs; i++) {
					double ang = t + i * (Math.PI * 2.0 / 3.0);
					double ox = this.getX() + Math.cos(ang) * 1.25;
					double oy = this.getY() + 1.35 + Math.sin(t * 1.4 + i) * 0.2;
					double oz = this.getZ() + Math.sin(ang) * 1.25;
					this.level().addParticle(ParticleTypes.FLAME, ox, oy, oz, 0.0, 0.02, 0.0);
				}
			}
		}
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		return source.is(DamageTypeTags.IS_EXPLOSION)
				|| source.is(DamageTypeTags.IS_FIRE)
				|| super.isInvulnerableTo(source);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.BLAZE_AMBIENT;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.NETHER_BRICKS_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.GENERIC_EXPLODE.value();
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.BASALT_STEP, 0.65f, 0.7f);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 52.0)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.7)
				.add(Attributes.FOLLOW_RANGE, 22.0);
	}

	private static class RagingMagmaAttackGoal extends Goal {
		private final RagingMagmaEntity magma;
		private int fireCooldown;

		RagingMagmaAttackGoal(RagingMagmaEntity magma) {
			this.magma = magma;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = this.magma.getTarget();
			return target != null && target.isAlive();
		}

		@Override
		public void tick() {
			LivingEntity target = this.magma.getTarget();
			if (target == null) return;

			this.magma.getLookControl().setLookAt(target, 30.0f, 30.0f);
			if (this.magma.getRechargeTicks() > 0) {
				this.magma.getNavigation().stop();
				return;
			}

			double distSq = this.magma.distanceToSqr(target);
			if (distSq > 144.0) {
				this.magma.getNavigation().moveTo(target, 1.05);
			} else {
				this.magma.getNavigation().stop();
			}

			if (this.fireCooldown > 0) {
				this.fireCooldown--;
				return;
			}

			int orbs = this.magma.getOrbsRemaining();
			if (orbs > 0 && this.magma.hasLineOfSight(target)) {
				ThrownMagmaOrbEntity orb = new ThrownMagmaOrbEntity(this.magma.level(), this.magma);
				double dx = target.getX() - this.magma.getX();
				double dy = target.getY(0.45) - orb.getY();
				double dz = target.getZ() - this.magma.getZ();
				double dist = Math.sqrt(dx * dx + dz * dz);
				orb.shoot(dx, dy + dist * 0.12, dz, 1.35f, 3.0f);
				this.magma.level().addFreshEntity(orb);
				this.magma.playSound(SoundEvents.BLAZE_SHOOT, 1.0f, 0.85f);

				int remaining = orbs - 1;
				this.magma.setOrbsRemaining(remaining);
				if (remaining <= 0) {
					this.magma.setRechargeTicks(140);
					this.fireCooldown = 14;
				} else {
					this.fireCooldown = 12;
				}
			}
		}
	}
}
