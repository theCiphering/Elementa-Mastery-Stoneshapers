package com.elementalmasonry.entity;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EmberstoneElementalEntity extends BaseElementalEntity implements RangedAttackMob {
	private static final byte THROW_EVENT = 4;
	private int throwAnimationTicks;

	public EmberstoneElementalEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();
		this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 35, 50, 15.0f));
		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void aiStep() {
		super.aiStep();
		if (this.throwAnimationTicks > 0) {
			this.throwAnimationTicks--;
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == THROW_EVENT) {
			this.throwAnimationTicks = 12;
		} else {
			super.handleEntityEvent(id);
		}
	}

	public int getThrowAnimationTicks() {
		return this.throwAnimationTicks;
	}

	@Override
	public void performRangedAttack(LivingEntity target, float velocity) {
		ThrownRockEntity rock = new ThrownRockEntity(this.level(), this);
		rock.setPos(this.getX(), this.getY() + 1.45, this.getZ());

		double dx = target.getX() - this.getX();
		double dy = target.getY(0.45) - rock.getY();
		double dz = target.getZ() - this.getZ();
		double horizDist = Math.sqrt(dx * dx + dz * dz);

		rock.shoot(dx, dy + horizDist * 0.22, dz, 1.35f, 4.0f);
		this.level().addFreshEntity(rock);
		this.playSound(SoundEvents.IRON_GOLEM_ATTACK, 1.0f, 0.55f + this.random.nextFloat() * 0.15f);
		this.level().broadcastEntityEvent(this, THROW_EVENT);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return createBaseAttributes()
				.add(Attributes.MAX_HEALTH, 80.0)
				.add(Attributes.MOVEMENT_SPEED, 0.21)
				.add(Attributes.ARMOR, 4.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.6);
	}
}
