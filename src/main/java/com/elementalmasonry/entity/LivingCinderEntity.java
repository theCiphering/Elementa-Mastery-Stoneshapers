package com.elementalmasonry.entity;

import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.EnumSet;
import java.util.List;

public class LivingCinderEntity extends PathfinderMob implements TotemBindable {
	private static final EntityDataAccessor<Integer> DATA_ORB_COOLDOWN =
			SynchedEntityData.defineId(LivingCinderEntity.class, EntityDataSerializers.INT);
	private AttractToTotemGoal attractToTotemGoal;

	public LivingCinderEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
		this.moveControl = new FlyingMoveControl(this, 20, true);
		this.setNoGravity(true);
		this.xpReward = 6;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_ORB_COOLDOWN, 0);
	}

	public int getOrbCooldown() {
		return this.entityData.get(DATA_ORB_COOLDOWN);
	}

	public void setOrbCooldown(int ticks) {
		this.entityData.set(DATA_ORB_COOLDOWN, Math.max(0, ticks));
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
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.15);
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new CinderFlameBurstGoal(this));
		this.goalSelector.addGoal(2, new CinderMagmaFusionGoal(this));
		this.goalSelector.addGoal(3, new net.minecraft.world.entity.ai.goal.TemptGoal(this, 0.85, stack -> stack.is(net.minecraft.world.item.Items.BLAZE_ROD), false));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomFlyingGoal(this, 0.70));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			int cd = getOrbCooldown();
			if (cd > 0) {
				setOrbCooldown(cd - 1);
			}
		} else if (this.random.nextInt(4) == 0) {
			this.level().addParticle(
					ParticleTypes.FLAME,
					this.getX() + (this.random.nextDouble() - 0.5) * 0.4,
					this.getY() + 0.35 + (this.random.nextDouble() - 0.5) * 0.3,
					this.getZ() + (this.random.nextDouble() - 0.5) * 0.4,
					0.0, 0.02, 0.0);
		}
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public boolean isInvulnerableTo(DamageSource source) {
		return source.is(net.minecraft.tags.DamageTypeTags.IS_EXPLOSION)
				|| source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)
				|| super.isInvulnerableTo(source);
	}

	@Override
	public boolean causeFallDamage(float fallDistance, float multiplier, DamageSource source) {
		return false;
	}

	@Override
	protected void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos) {
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.MAGMA_CUBE_SQUISH_SMALL;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.MAGMA_CUBE_HURT_SMALL;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.FIRE_EXTINGUISH;
	}

	@Override
	public float getVoicePitch() {
		return 1.55f + this.random.nextFloat() * 0.25f;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 16.0)
				.add(Attributes.FLYING_SPEED, 0.55)
				.add(Attributes.MOVEMENT_SPEED, 0.28)
				.add(Attributes.FOLLOW_RANGE, 16.0);
	}

	private static final java.util.Map<BlockPos, Integer> FIRE_BURN_TICKS = new java.util.HashMap<>();

	public static void registerFireSpawning() {
		net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(level -> {
			if (level.getGameTime() % 200 != 0 || level.players().isEmpty()) {
				return;
			}
			var player = level.players().get(level.random.nextInt(level.players().size()));
			BlockPos center = player.blockPosition();
			for (int i = 0; i < 4; i++) {
				BlockPos pos = center.offset(
						level.random.nextInt(49) - 24,
						level.random.nextInt(17) - 8,
						level.random.nextInt(49) - 24);
				BlockState state = level.getBlockState(pos);
				if (state.is(net.minecraft.world.level.block.Blocks.FIRE)
						|| state.is(net.minecraft.world.level.block.Blocks.SOUL_FIRE)) {
					int count = FIRE_BURN_TICKS.getOrDefault(pos, 0) + 1;
					if (count >= 18 && level.random.nextFloat() < 0.15f) {
						int nearby = level.getEntitiesOfClass(
								LivingCinderEntity.class,
								new net.minecraft.world.phys.AABB(pos).inflate(24.0)).size();
						if (nearby < 3) {
							LivingCinderEntity cinder = com.elementalmasonry.registry.ModEntities.LIVING_CINDER.create(level);
							if (cinder != null) {
								cinder.moveTo(pos.getX() + 0.5, pos.getY() + 0.6, pos.getZ() + 0.5, level.random.nextFloat() * 360.0f, 0.0f);
								level.addFreshEntity(cinder);
								FIRE_BURN_TICKS.remove(pos);
							}
						}
					} else {
						FIRE_BURN_TICKS.put(pos.immutable(), count);
					}
				} else {
					FIRE_BURN_TICKS.remove(pos);
				}
			}
		});
	}

	private static class CinderFlameBurstGoal extends Goal {
		private final LivingCinderEntity cinder;

		CinderFlameBurstGoal(LivingCinderEntity cinder) {
			this.cinder = cinder;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = this.cinder.getTarget();
			return target != null && target.isAlive();
		}

		@Override
		public void tick() {
			LivingEntity target = this.cinder.getTarget();
			if (target == null) {
				return;
			}
			this.cinder.getLookControl().setLookAt(target, 30.0f, 30.0f);
			this.cinder.getNavigation().moveTo(target, 1.85);

			double distSq = this.cinder.distanceToSqr(target);
			if (distSq <= 1.85 * 1.85 && this.cinder.getOrbCooldown() <= 0) {
				performFlameBurst();
			}
		}

		private void performFlameBurst() {
			Level level = this.cinder.level();
			level.playSound(null, this.cinder.blockPosition(), SoundEvents.FIRECHARGE_USE, this.cinder.getSoundSource(), 1.0f, 1.1f);
			level.explode(this.cinder, this.cinder.getX(), this.cinder.getY(0.5), this.cinder.getZ(), 1.4f, false, Level.ExplosionInteraction.NONE);

			List<LivingEntity> nearby = level.getEntitiesOfClass(
					LivingEntity.class,
					this.cinder.getBoundingBox().inflate(2.2),
					e -> !(e instanceof LivingCinderEntity) && e.isAlive());
			for (LivingEntity e : nearby) {
				e.hurt(this.cinder.damageSources().mobAttack(this.cinder), 4.5f);
				e.igniteForSeconds(2);
			}

			this.cinder.setOrbCooldown(80);
		}
	}

	private static class CinderMagmaFusionGoal extends Goal {
		private final LivingCinderEntity cinder;
		private BlockPos magmaBlockPos;
		private net.minecraft.world.entity.monster.MagmaCube magmaCube;
		private int fuseTicks;
		private int scanCooldown;

		CinderMagmaFusionGoal(LivingCinderEntity cinder) {
			this.cinder = cinder;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			if (this.cinder.getTarget() != null) return false;
			if (--this.scanCooldown > 0) return false;
			this.scanCooldown = 20;

			var cubes = this.cinder.level().getEntitiesOfClass(
					net.minecraft.world.entity.monster.MagmaCube.class,
					this.cinder.getBoundingBox().inflate(10.0),
					LivingEntity::isAlive);
			if (!cubes.isEmpty()) {
				this.magmaCube = cubes.get(0);
				this.magmaBlockPos = null;
				return true;
			}
			BlockPos origin = this.cinder.blockPosition();
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -4, -8), origin.offset(8, 4, 8))) {
				if (this.cinder.level().getBlockState(pos).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)) {
					this.magmaBlockPos = pos.immutable();
					this.magmaCube = null;
					return true;
				}
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			if (this.cinder.getTarget() != null) return false;
			if (this.magmaCube != null) return this.magmaCube.isAlive() && this.cinder.distanceToSqr(this.magmaCube) < 196.0;
			if (this.magmaBlockPos != null) {
				return this.cinder.level().getBlockState(this.magmaBlockPos).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK);
			}
			return false;
		}

		@Override
		public void stop() {
			this.magmaBlockPos = null;
			this.magmaCube = null;
			this.fuseTicks = 0;
		}

		@Override
		public void tick() {
			double tx, ty, tz;
			if (this.magmaCube != null) {
				tx = this.magmaCube.getX();
				ty = this.magmaCube.getY(0.5);
				tz = this.magmaCube.getZ();
			} else if (this.magmaBlockPos != null) {
				tx = this.magmaBlockPos.getX() + 0.5;
				ty = this.magmaBlockPos.getY() + 1.0;
				tz = this.magmaBlockPos.getZ() + 0.5;
			} else {
				return;
			}

			this.cinder.getLookControl().setLookAt(tx, ty, tz, 30.0f, 30.0f);
			this.cinder.getNavigation().moveTo(tx, ty, tz, 0.95);

			double distSq = this.cinder.distanceToSqr(tx, ty, tz);
			if (distSq <= 2.25 * 2.25) {
				this.fuseTicks++;
				if (this.fuseTicks % 10 == 0 && this.cinder.level() instanceof net.minecraft.server.level.ServerLevel sl) {
					sl.sendParticles(ParticleTypes.LAVA, tx, ty, tz, 4, 0.25, 0.25, 0.25, 0.02);
					this.cinder.playSound(SoundEvents.LAVA_POP, 0.8f, 0.8f + (this.fuseTicks / 80.0f) * 0.6f);
				}
				if (this.fuseTicks >= 80 && this.cinder.level() instanceof net.minecraft.server.level.ServerLevel sl) {
					if (this.magmaCube != null) {
						this.magmaCube.discard();
					} else if (this.magmaBlockPos != null) {
						sl.removeBlock(this.magmaBlockPos, false);
					}
					RagingMagmaEntity raging = com.elementalmasonry.registry.ModEntities.RAGING_MAGMA.create(sl);
					if (raging != null) {
						raging.moveTo(tx, ty, tz, this.cinder.getYRot(), 0.0f);
						sl.addFreshEntity(raging);
						sl.sendParticles(ParticleTypes.FLAME, tx, ty + 0.8, tz, 25, 0.5, 0.6, 0.5, 0.06);
						this.cinder.playSound(SoundEvents.GENERIC_EXPLODE.value(), 1.1f, 0.8f);
					}
					this.cinder.discard();
				}
			}
		}
	}
}
