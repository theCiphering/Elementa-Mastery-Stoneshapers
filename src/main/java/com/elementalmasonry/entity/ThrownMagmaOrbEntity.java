package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class ThrownMagmaOrbEntity extends ThrowableItemProjectile {
	public ThrownMagmaOrbEntity(EntityType<? extends ThrownMagmaOrbEntity> entityType, Level level) {
		super(entityType, level);
	}

	public ThrownMagmaOrbEntity(Level level, LivingEntity shooter) {
		super(ModEntities.THROWN_MAGMA_ORB, shooter, level);
	}

	@Override
	protected Item getDefaultItem() {
		return Items.FIRE_CHARGE;
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide) {
			this.level().addParticle(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		super.onHitEntity(result);
		Entity hit = result.getEntity();
		hit.hurt(this.damageSources().thrown(this, this.getOwner()), 6.0f);
		hit.igniteForSeconds(3);
	}

	@Override
	protected void onHit(HitResult result) {
		super.onHit(result);
		if (!this.level().isClientSide) {
			this.level().explode(this, this.getX(), this.getY(), this.getZ(), 1.8f, true, Level.ExplosionInteraction.MOB);
			this.discard();
		}
	}
}
