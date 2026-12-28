package com.elementalmasonry.entity;

import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Living Dripstone: disguises itself hanging upside-down from cave ceilings
 * like a bat,
 * drops down when startled, and scuttles on four stubby dripstone legs.
 */
public class LivingDripstoneEntity extends PathfinderMob implements TotemBindable {
	private static final EntityDataAccessor<Boolean> DATA_HANGING = SynchedEntityData
			.defineId(LivingDripstoneEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> DATA_AMBUSHING = SynchedEntityData
			.defineId(LivingDripstoneEntity.class, EntityDataSerializers.BOOLEAN);

	private AttractToTotemGoal attractToTotemGoal;
	private int awakeTicks;
	private boolean droppingToAmbush;
	private boolean returningToCeiling;
	private int returnHopTicks;

	public LivingDripstoneEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_HANGING, false);
		builder.define(DATA_AMBUSHING, false);
	}

	public boolean isHanging() {
		return this.entityData.get(DATA_HANGING);
	}

	public boolean isUpsideDown() {
		return isHanging() || this.entityData.get(DATA_AMBUSHING);
	}

	public void setHanging(boolean hanging) {
		this.entityData.set(DATA_HANGING, hanging);
		this.setNoGravity(hanging);
		if (hanging) {
			this.awakeTicks = 0;
			this.droppingToAmbush = false;
			this.returningToCeiling = false;
			this.entityData.set(DATA_AMBUSHING, false);
			this.setDeltaMovement(0.0, 0.0, 0.0);
			this.getNavigation().stop();
		}
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean("Hanging", isHanging());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setHanging(tag.getBoolean("Hanging"));
	}

	@Override
	protected void registerGoals() {
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.15);
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, false));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (isHanging()) {
			setHanging(false);
		}
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			if (isHanging()) {
				this.setDeltaMovement(0.0, 0.0, 0.0);
				BlockPos above = this.blockPosition().above();
				BlockState aboveState = this.level().getBlockState(above);
				Player nearest = this.level().getNearestPlayer(this, 16.0);
				boolean playerRightUnder = nearest != null
						&& !nearest.isCreative()
						&& !nearest.isSpectator()
						&& nearest.getY() < this.getY()
						&& Math.abs(nearest.getX() - this.getX()) <= 1.3
						&& Math.abs(nearest.getZ() - this.getZ()) <= 1.3;
				if (!aboveState.isSolidRender(this.level(), above) || playerRightUnder) {
					setHanging(false);
					this.droppingToAmbush = playerRightUnder;
					this.entityData.set(DATA_AMBUSHING, playerRightUnder);
					this.playSound(SoundEvents.POINTED_DRIPSTONE_BREAK, 0.9f, 1.1f);
				}
			} else {
				if (this.returningToCeiling) {
					this.returnHopTicks++;
					BlockPos above = this.blockPosition().above();
					if (this.level().getBlockState(above).isSolidRender(this.level(), above)) {
						setHanging(true);
						this.playSound(SoundEvents.DRIPSTONE_BLOCK_PLACE, 0.6f, 1.2f);
						return;
					}
					if (this.returnHopTicks > 25 || (this.returnHopTicks > 4 && this.onGround())) {
						this.returningToCeiling = false;
					}
				}
				if (this.droppingToAmbush && this.onGround()) {
					this.droppingToAmbush = false;
					this.entityData.set(DATA_AMBUSHING, false);
					this.playSound(SoundEvents.POINTED_DRIPSTONE_LAND, 1.0f, 1.0f);
					Player victim = this.level().getNearestPlayer(this, 1.5);
					if (victim != null && !victim.isCreative() && !victim.isSpectator()) {
						victim.hurt(this.damageSources().fallingStalactite(this), 4.0f);
					}
				}
				this.awakeTicks++;
				if (!this.returningToCeiling && this.awakeTicks >= 240 && this.getTarget() == null && this.tickCount % 20 == 0) {
					Player nearest = this.level().getNearestPlayer(this, 8.0);
					if (nearest == null || nearest.isCreative() || nearest.isSpectator()) {
						tryReturnToCeiling();
					}
				}
			}
		}
	}

	private void tryReturnToCeiling() {
		BlockPos origin = this.blockPosition();
		for (int dy = 2; dy <= 7; dy++) {
			BlockPos candidate = origin.above(dy);
			BlockPos ceiling = candidate.above();
			if (this.level().getBlockState(candidate).isAir()
					&& this.level().getBlockState(ceiling).isSolidRender(this.level(), ceiling)) {
				double hopVy = Math.min(0.95, 0.42 + dy * 0.085);
				this.setDeltaMovement(0.0, hopVy, 0.0);
				this.hasImpulse = true;
				this.returningToCeiling = true;
				this.returnHopTicks = 0;
				this.playSound(SoundEvents.DRIPSTONE_BLOCK_STEP, 0.8f, 1.3f);
				return;
			}
		}
	}

	public static boolean checkDripstoneSpawnRules(
			EntityType<LivingDripstoneEntity> type,
			ServerLevelAccessor level,
			MobSpawnType spawnType,
			BlockPos pos,
			RandomSource random) {
		for (int dy = 1; dy <= 20; dy++) {
			BlockState state = level.getBlockState(pos.above(dy));
			if (state.is(Blocks.DRIPSTONE_BLOCK) || state.is(Blocks.POINTED_DRIPSTONE)) {
				return Mob.checkMobSpawnRules(type, level, spawnType, pos, random);
			}
		}
		return false;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (!this.level().isClientSide && isHanging()) {
			setHanging(false);
		}
		return super.hurt(source, amount);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isHanging() ? null : SoundEvents.DRIPSTONE_BLOCK_STEP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.DRIPSTONE_BLOCK_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.POINTED_DRIPSTONE_BREAK;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.MOVEMENT_SPEED, 0.25)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.ARMOR, 2.0);
	}
}
