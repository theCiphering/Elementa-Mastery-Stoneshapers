package com.elementalmasonry.effect;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class DeepFrostEffect extends MobEffect {
	public DeepFrostEffect() {
		super(MobEffectCategory.HARMFUL, 0x38F2FF, ParticleTypes.SNOWFLAKE);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return true;
	}

	@Override
	public boolean applyEffectTick(LivingEntity entity, int amplifier) {
		// Counteract vanilla out-of-snow thaw (-2/tick) and drive freeze deeper with each stack.
		int required = entity.getTicksRequiredToFreeze();
		int maxFreeze = required + (amplifier + 1) * 40;
		int gain = 4 + amplifier * 2;
		int nextFreeze = Math.min(maxFreeze, entity.getTicksFrozen() + gain);
		entity.setTicksFrozen(nextFreeze);

		// Worsen frostbite damage at deeper stacks once fully frozen.
		if (!entity.level().isClientSide && entity.isFullyFrozen() && amplifier >= 1) {
			int interval = Math.max(15, 35 - amplifier * 5);
			if (entity.tickCount % interval == 0) {
				entity.hurt(entity.damageSources().freeze(), 1.0f + amplifier * 0.5f);
			}
		}
		return true;
	}
}
