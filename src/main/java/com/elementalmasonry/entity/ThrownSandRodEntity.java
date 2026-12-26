package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModItems;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownSandRodEntity extends ThrowableItemProjectile {
	public ThrownSandRodEntity(EntityType<? extends ThrownSandRodEntity> entityType, Level level) {
		super(entityType, level);
	}

	public ThrownSandRodEntity(Level level, LivingEntity shooter) {
		super(ModEntities.THROWN_SAND_ROD, shooter, level);
	}

	@Override
	protected Item getDefaultItem() {
		return ModItems.SAND_ROD;
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity hit = result.getEntity();
		hit.hurt(this.damageSources().thrown(this, this.getOwner()), 4.5f);
		if (hit instanceof LivingEntity living) {
			living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0));
		}
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide) {
			this.playSound(SoundEvents.SAND_BREAK, 0.8f, 1.1f);
			this.spawnAtLocation(ModItems.SAND_ROD);
			this.level().broadcastEntityEvent(this, (byte) 3);
			this.discard();
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == 3) {
			for (int i = 0; i < 8; i++) {
				this.level().addParticle(
						new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
						this.getX(), this.getY(), this.getZ(),
						(this.random.nextDouble() - 0.5) * 0.2,
						this.random.nextDouble() * 0.15,
						(this.random.nextDouble() - 0.5) * 0.2);
			}
		}
	}
}
