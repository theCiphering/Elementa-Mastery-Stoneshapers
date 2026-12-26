package com.elementalmasonry.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class RagingRelicEntity extends Monster {
	private int slamCooldown = 60;

	public RagingRelicEntity(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
		this.xpReward = 18;
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, false));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 10.0f));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide && this.getTarget() != null) {
			if (--this.slamCooldown <= 0) {
				if (this.distanceToSqr(this.getTarget()) <= 3.5 * 3.5 && this.onGround()) {
					performStoneShockwave();
					this.slamCooldown = 90;
				} else {
					this.slamCooldown = 15;
				}
			}
		}
	}

	private void performStoneShockwave() {
		this.playSound(SoundEvents.STONE_BREAK, 1.3f, 0.65f);
		if (this.level() instanceof ServerLevel sl) {
			sl.sendParticles(
					new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE_BRICKS.defaultBlockState()),
					this.getX(), this.getY() + 0.2, this.getZ(),
					28, 1.6, 0.2, 1.6, 0.12);
		}
		for (LivingEntity e : this.level().getEntitiesOfClass(
				LivingEntity.class, this.getBoundingBox().inflate(3.2, 1.2, 3.2),
				ent -> ent != this && !(ent instanceof RagingRelicEntity) && ent.isAlive())) {
			e.hurt(this.damageSources().mobAttack(this), 6.0f);
			double dx = e.getX() - this.getX();
			double dz = e.getZ() - this.getZ();
			double len = Math.max(0.1, Math.hypot(dx, dz));
			e.push((dx / len) * 0.85, 0.35, (dz / len) * 0.85);
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.STONE_STEP;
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
		this.playSound(SoundEvents.STONE_STEP, 0.7f, 0.65f);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 56.0)
				.add(Attributes.ATTACK_DAMAGE, 7.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.ARMOR, 8.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.65)
				.add(Attributes.FOLLOW_RANGE, 20.0);
	}
}
