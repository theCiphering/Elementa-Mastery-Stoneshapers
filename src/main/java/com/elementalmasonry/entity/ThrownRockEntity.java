package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModEntities;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownRockEntity extends ThrowableItemProjectile {
	private static final float ROCK_DAMAGE = 6.0f;

	public ThrownRockEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
		super(entityType, level);
	}

	public ThrownRockEntity(Level level, LivingEntity shooter) {
		super(ModEntities.THROWN_ROCK, shooter, level);
	}

	@Override
	protected Item getDefaultItem() {
		return ModBlocks.EMBERCOBBLESTONE.asItem();
	}

	@Override
	protected double getDefaultGravity() {
		return 0.045;
	}

	@Override
	protected void onHitEntity(EntityHitResult hitResult) {
		super.onHitEntity(hitResult);
		Entity target = hitResult.getEntity();
		Entity owner = this.getOwner();
		if (target == owner) {
			return;
		}
		target.hurt(this.damageSources().thrown(this, owner), ROCK_DAMAGE);
		Vec3 knock = this.getDeltaMovement().multiply(1.0, 0.0, 1.0).normalize().scale(0.45);
		target.push(knock.x, 0.22, knock.z);
	}

	@Override
	protected void onHit(HitResult hitResult) {
		super.onHit(hitResult);
		if (!this.level().isClientSide) {
			if (this.level() instanceof ServerLevel serverLevel) {
				BlockParticleOption particle = new BlockParticleOption(
						ParticleTypes.BLOCK,
						ModBlocks.EMBERCOBBLESTONE.defaultBlockState()
				);
				serverLevel.sendParticles(particle, this.getX(), this.getY(), this.getZ(), 14, 0.25, 0.25, 0.25, 0.15);
			}
			this.playSound(SoundEvents.DEEPSLATE_BREAK, 1.0f, 0.75f + this.random.nextFloat() * 0.25f);
			this.discard();
		}
	}
}
