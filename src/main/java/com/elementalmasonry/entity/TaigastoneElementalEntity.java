package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModEffects;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class TaigastoneElementalEntity extends BaseElementalEntity {
	private static final byte SLAM_EVENT = 4;
	private static final int MAX_FROST_AMPLIFIER = 4;
	private int attackAnimationTicks;

	public TaigastoneElementalEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, false));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.attackAnimationTicks > 0) {
			this.attackAnimationTicks--;
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == SLAM_EVENT) {
			this.attackAnimationTicks = 10;
		} else {
			super.handleEntityEvent(id);
		}
	}

	public int getAttackAnimationTicks() {
		return this.attackAnimationTicks;
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		this.level().broadcastEntityEvent(this, SLAM_EVENT);
		boolean hit = super.doHurtTarget(target);
		if (hit && target instanceof LivingEntity living) {
			MobEffectInstance existing = living.getEffect(ModEffects.DEEP_FROST);
			int nextAmplifier = existing == null ? 0 : Math.min(MAX_FROST_AMPLIFIER, existing.getAmplifier() + 1);
			int duration = 140 + nextAmplifier * 20;
			living.addEffect(new MobEffectInstance(ModEffects.DEEP_FROST, duration, nextAmplifier), this);

			int maxFreeze = living.getTicksRequiredToFreeze() + (nextAmplifier + 1) * 40;
			int freezeBurst = 55 + nextAmplifier * 18;
			living.setTicksFrozen(Math.min(maxFreeze, living.getTicksFrozen() + freezeBurst));

			living.playSound(SoundEvents.PLAYER_HURT_FREEZE, 0.9f, 0.85f + this.random.nextFloat() * 0.25f);
			if (this.level() instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(
						ParticleTypes.SNOWFLAKE,
						living.getX(),
						living.getY() + living.getBbHeight() * 0.5,
						living.getZ(),
						14 + nextAmplifier * 4,
						0.45,
						0.5,
						0.45,
						0.05
				);
			}
		}
		return hit;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createBaseAttributes()
				.add(Attributes.MAX_HEALTH, 90.0)
				.add(Attributes.ATTACK_DAMAGE, 5.0)
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.65);
	}
}
