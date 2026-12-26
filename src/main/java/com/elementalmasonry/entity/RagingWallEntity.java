package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RagingWallEntity extends Monster {
	private static final EntityDataAccessor<Boolean> DATA_HIDING =
			SynchedEntityData.defineId(RagingWallEntity.class, EntityDataSerializers.BOOLEAN);
	private int calmTicks;

	public RagingWallEntity(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
		this.xpReward = 18;
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_HIDING, true);
	}

	public boolean isHiding() {
		return this.entityData.get(DATA_HIDING);
	}

	public void setHiding(boolean hiding) {
		this.entityData.set(DATA_HIDING, hiding);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, false) {
			@Override
			public boolean canUse() {
				return !RagingWallEntity.this.isHiding() && super.canUse();
			}
		});
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.75) {
			@Override
			public boolean canUse() {
				return !RagingWallEntity.this.isHiding() && super.canUse();
			}
		});
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0f) {
			@Override
			public boolean canUse() {
				return !RagingWallEntity.this.isHiding() && super.canUse();
			}
		});
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this) {
			@Override
			public boolean canUse() {
				return !RagingWallEntity.this.isHiding() && super.canUse();
			}
		});

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			if (isHiding()) {
				this.getNavigation().stop();
				this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
				Player near = this.level().getNearestPlayer(this, 5.5);
				if (near != null && !near.isCreative() && !near.isSpectator()) {
					setHiding(false);
					this.setTarget(near);
					this.playSound(SoundEvents.STONE_BREAK, 1.1f, 0.7f);
					this.calmTicks = 0;
				}
			} else {
				LivingEntity target = this.getTarget();
				if (target == null || !target.isAlive() || this.distanceToSqr(target) > 20.0 * 20.0) {
					if (++this.calmTicks >= 100) {
						setHiding(true);
						this.setTarget(null);
						this.calmTicks = 0;
					}
				} else {
					this.calmTicks = 0;
				}
			}
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		if (!this.level().isClientSide && isHiding()) {
			setHiding(false);
			this.playSound(SoundEvents.STONE_BREAK, 1.1f, 0.7f);
		}
		if (source.getEntity() instanceof LivingEntity attacker) {
			ItemStack weapon = attacker.getMainHandItem();
			if (weapon.getItem() instanceof PickaxeItem || weapon.is(ModItems.MASONS_MAUL)) {
				amount *= 1.55f;
				this.playSound(SoundEvents.STONE_BREAK, 0.8f, 1.1f);
			} else {
				amount *= 0.70f;
			}
		}
		return super.hurt(source, amount);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return isHiding() ? null : SoundEvents.STONE_STEP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource source) {
		return SoundEvents.STONE_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.STONE_BREAK;
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState state) {
		this.playSound(SoundEvents.STONE_STEP, 0.85f, 0.6f);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 28.0)
				.add(Attributes.ATTACK_DAMAGE, 4.5)
				.add(Attributes.MOVEMENT_SPEED, 0.19)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9)
				.add(Attributes.FOLLOW_RANGE, 18.0);
	}
}
