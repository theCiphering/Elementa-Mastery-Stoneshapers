package com.elementalmasonry.entity;

import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import com.elementalmasonry.world.GraniteColonyData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class GranelingEntity extends PathfinderMob implements TotemBindable {
	private static final EntityDataAccessor<Integer> DATA_VARIANT =
			SynchedEntityData.defineId(GranelingEntity.class, EntityDataSerializers.INT);

	private boolean fromGranite;
	private int curiousTicks;
	@Nullable
	private BlockPos homeGranitePos;
	private AttractToTotemGoal attractToTotemGoal;

	public GranelingEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, 0);
	}

	@Override
	protected void registerGoals() {
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.15);
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new GranelingLeapGoal(this));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.95));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 7.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	public int getVariant() {
		return this.entityData.get(DATA_VARIANT);
	}

	public void setVariant(int variant) {
		this.entityData.set(DATA_VARIANT, Math.floorMod(variant, 3));
	}

	public void setHomeGranite(BlockPos granitePos, int ticks) {
		this.fromGranite = true;
		this.homeGranitePos = granitePos.immutable();
		this.curiousTicks = ticks;
	}

	@Nullable
	@Override
	public SpawnGroupData finalizeSpawn(
			ServerLevelAccessor level,
			DifficultyInstance difficulty,
			MobSpawnType spawnType,
			@Nullable SpawnGroupData spawnGroupData
	) {
		setVariant(this.random.nextInt(3));
		return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Variant", getVariant());
		tag.putBoolean("FromGranite", this.fromGranite);
		tag.putInt("CuriousTicks", this.curiousTicks);
		if (this.homeGranitePos != null) {
			tag.putLong("HomeGranitePos", this.homeGranitePos.asLong());
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setVariant(tag.getInt("Variant"));
		this.fromGranite = tag.getBoolean("FromGranite");
		this.curiousTicks = tag.getInt("CuriousTicks");
		if (tag.contains("HomeGranitePos")) {
			this.homeGranitePos = BlockPos.of(tag.getLong("HomeGranitePos"));
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide && this.fromGranite && this.getTarget() == null) {
			if (this.curiousTicks > 0) {
				this.curiousTicks--;
			} else if (this.level() instanceof ServerLevel serverLevel) {
				// Return back into home Granite (or nearest Granite) once curiosity ends
				BlockPos targetGranite = (this.homeGranitePos != null && serverLevel.getBlockState(this.homeGranitePos).is(Blocks.GRANITE))
						? this.homeGranitePos
						: findNearestGranite(serverLevel, this.blockPosition(), 6);
				if (targetGranite != null) {
					double distSq = this.distanceToSqr(Vec3.atCenterOf(targetGranite));
					if (distSq <= 4.0) {
						serverLevel.sendParticles(
								new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRANITE.defaultBlockState()),
								this.getX(), this.getY() + 0.35, this.getZ(), 14, 0.2, 0.2, 0.2, 0.05);
						this.playSound(SoundEvents.STONE_PLACE, 0.8f, 1.15f);
						if (this.homeGranitePos != null) {
							GraniteColonyData.get(serverLevel).onReturned(this.homeGranitePos);
						}
						this.discard();
						return;
					}
					this.getNavigation().moveTo(
							targetGranite.getX() + 0.5,
							targetGranite.getY() + 1.0,
							targetGranite.getZ() + 0.5,
							1.05
					);
				} else if (this.curiousTicks < -120) {
					serverLevel.sendParticles(
							new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GRANITE.defaultBlockState()),
							this.getX(), this.getY() + 0.35, this.getZ(), 10, 0.2, 0.2, 0.2, 0.04);
					if (this.homeGranitePos != null) {
						GraniteColonyData.get(serverLevel).onReturned(this.homeGranitePos);
					}
					this.discard();
				} else {
					this.curiousTicks--;
				}
			}
		}
	}

	@Override
	public void die(DamageSource damageSource) {
		super.die(damageSource);
		if (!this.level().isClientSide && this.fromGranite && this.homeGranitePos != null
				&& this.level() instanceof ServerLevel serverLevel) {
			GraniteColonyData.get(serverLevel).onKilled(this.homeGranitePos);
		}
	}

	@Nullable
	private static BlockPos findNearestGranite(Level level, BlockPos origin, int radius) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;
		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -2, -radius), origin.offset(radius, 2, radius))) {
			if (level.getBlockState(pos).is(Blocks.GRANITE)) {
				double d = pos.distSqr(origin);
				if (d < bestDist) {
					bestDist = d;
					best = pos.immutable();
				}
			}
		}
		return best;
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		boolean hit = super.doHurtTarget(target);
		if (hit) {
			this.playSound(SoundEvents.STONE_HIT, 0.85f, 1.35f);
		}
		return hit;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 14.0)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.MOVEMENT_SPEED, 0.26)
				.add(Attributes.ARMOR, 2.0)
				.add(Attributes.FOLLOW_RANGE, 14.0);
	}

	/**
	 * Spider-like leap: hops forward to headbutt the attacker, then hops back out of reach.
	 */
	private static class GranelingLeapGoal extends Goal {
		private final GranelingEntity mob;
		private int leapCooldown;
		private boolean lunging;

		GranelingLeapGoal(GranelingEntity mob) {
			this.mob = mob;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			LivingEntity target = this.mob.getTarget();
			return target != null && target.isAlive();
		}

		@Override
		public void tick() {
			LivingEntity target = this.mob.getTarget();
			if (target == null) {
				return;
			}
			this.mob.getLookControl().setLookAt(target, 30.0f, 30.0f);
			double distSq = this.mob.distanceToSqr(target);

			if (this.leapCooldown > 0) {
				this.leapCooldown--;
			}

			if (this.lunging) {
				if (distSq <= 2.3) {
					this.mob.doHurtTarget(target);
					// Hop back after headbutting!
					Vec3 away = this.mob.position().subtract(target.position()).multiply(1.0, 0.0, 1.0);
					if (away.lengthSqr() > 1e-4) {
						away = away.normalize().scale(0.45);
						this.mob.setDeltaMovement(away.x, 0.26, away.z);
					}
					this.lunging = false;
					this.leapCooldown = 22;
				} else if (this.mob.onGround() && this.leapCooldown <= 10) {
					this.lunging = false;
				}
				return;
			}

			if (distSq > 16.0) {
				this.mob.getNavigation().moveTo(target, 1.15);
			} else if (this.leapCooldown == 0 && this.mob.onGround()) {
				Vec3 toward = target.position().subtract(this.mob.position()).multiply(1.0, 0.0, 1.0);
				if (toward.lengthSqr() > 1e-4) {
					toward = toward.normalize().scale(0.58);
					this.mob.setDeltaMovement(toward.x, 0.38, toward.z);
					this.mob.playSound(SoundEvents.SPIDER_STEP, 0.7f, 1.4f);
					this.lunging = true;
					this.leapCooldown = 24;
				}
			}
		}
	}
}
