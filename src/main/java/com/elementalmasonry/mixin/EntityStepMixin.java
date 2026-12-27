package com.elementalmasonry.mixin;

import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityStepMixin {
	@Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
	private void elementalMasonry$melodiesFootstepNote(BlockPos pos, BlockState state, CallbackInfo ci) {
		Entity self = (Entity) (Object) this;
		if (self.level().isClientSide || self.isSilent()) {
			return;
		}
		if (ShamanTotemBlockEntity.isNearMelodiesTotem(self.level(), self.blockPosition(), self)) {
			float pitch = (self instanceof Player)
					? 1.15f + (self.getId() % 5) * 0.08f
					: 0.75f + (Math.abs(self.getId()) % 6) * 0.07f;
			self.level().playSound(
					null, self.getX(), self.getY(), self.getZ(),
					SoundEvents.NOTE_BLOCK_CHIME.value(),
					SoundSource.NEUTRAL,
					0.85f,
					pitch
			);
			if (self.level() instanceof ServerLevel serverLevel) {
				serverLevel.sendParticles(
						ParticleTypes.NOTE,
						self.getX(), self.getY() + self.getBbHeight() + 0.25, self.getZ(),
						1, 0.1, 0.05, 0.1, 0.0
				);
			}
			ci.cancel();
		}
	}
}
