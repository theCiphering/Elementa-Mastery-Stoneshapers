package com.elementalmasonry.item;

import com.elementalmasonry.world.GraniteVibrationHandler;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ResonantBellItem extends Item {
	public ResonantBellItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.3f, 0.95f);

		if (level instanceof ServerLevel serverLevel) {
			serverLevel.sendParticles(ParticleTypes.NOTE,
					player.getX(), player.getY() + 1.2, player.getZ(),
					8, 0.45, 0.3, 0.45, 0.2);
			GraniteVibrationHandler.triggerVibration(serverLevel, player.blockPosition(), 0.55f);
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
			player.getCooldowns().addCooldown(this, 20);
		}
		return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
	}
}
