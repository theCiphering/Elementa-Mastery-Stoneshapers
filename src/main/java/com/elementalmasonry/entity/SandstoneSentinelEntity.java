package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SandstoneSentinelEntity extends Monster implements RangedAttackMob, TotemBindable {
	private static final EntityDataAccessor<Integer> DATA_MISSING_RODS =
			SynchedEntityData.defineId(SandstoneSentinelEntity.class, EntityDataSerializers.INT);

	private static final int GUARD_RADIUS = 7;

	private int rematerializeTimer;
	@Nullable
	private BlockPos guardOrigin;
	private AttractToTotemGoal attractToTotemGoal;

	public SandstoneSentinelEntity(EntityType<? extends Monster> entityType, Level level) {
		super(entityType, level);
	}

	public void setGuardOrigin(BlockPos pos) {
		this.guardOrigin = pos.immutable();
		this.restrictTo(this.guardOrigin, GUARD_RADIUS);
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("MissingRods", getMissingRods());
		if (this.guardOrigin != null) {
			tag.putInt("GuardX", this.guardOrigin.getX());
			tag.putInt("GuardY", this.guardOrigin.getY());
			tag.putInt("GuardZ", this.guardOrigin.getZ());
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("MissingRods")) {
			setMissingRods(tag.getInt("MissingRods"));
		}
		if (tag.contains("GuardX") && tag.contains("GuardY") && tag.contains("GuardZ")) {
			setGuardOrigin(new BlockPos(tag.getInt("GuardX"), tag.getInt("GuardY"), tag.getInt("GuardZ")));
		}
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_MISSING_RODS, 0);
	}

	@Override
	protected void registerGoals() {
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.15);
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new RangedAttackGoal(this, 1.0, 40, 14.0f));
		this.goalSelector.addGoal(2, new MoveTowardsRestrictionGoal(this, 0.95));
		this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0f));
		this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
		this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	public boolean isDepleted() {
		return getMissingRods() >= 12;
	}

	@Override
	public boolean canAttack(LivingEntity target) {
		return !isDepleted() && !this.isPassenger() && super.canAttack(target);
	}

	@Override
	public boolean isPushable() {
		return !this.isPassenger() && super.isPushable();
	}

	@Override
	protected InteractionResult mobInteract(Player player, InteractionHand hand) {
		if (isDepleted() && !this.isPassenger() && player.getFirstPassenger() == null) {
			if (!this.level().isClientSide) {
				this.setTarget(null);
				this.getNavigation().stop();
				this.startRiding(player, true);
				this.playSound(SoundEvents.SAND_PLACE, 0.9f, 1.35f);
			}
			return InteractionResult.sidedSuccess(this.level().isClientSide);
		}
		return super.mobInteract(player, hand);
	}

	@Override
	public Vec3 getVehicleAttachmentPoint(Entity vehicle) {
		if (vehicle instanceof Player) {
			return new Vec3(0.0, -0.05, 0.0);
		}
		return super.getVehicleAttachmentPoint(vehicle);
	}

	public int getMissingRods() {
		return this.entityData.get(DATA_MISSING_RODS);
	}

	private void setMissingRods(int count) {
		this.entityData.set(DATA_MISSING_RODS, Math.max(0, Math.min(12, count)));
	}

	@Override
	public void performRangedAttack(LivingEntity target, float distanceFactor) {
		int missing = getMissingRods();
		if (missing >= 12) {
			return;
		}
		ThrownSandRodEntity rod = new ThrownSandRodEntity(this.level(), this);
		double dx = target.getX() - this.getX();
		double dy = target.getY(0.3333333333333333) - rod.getY();
		double dz = target.getZ() - this.getZ();
		double dist = Math.sqrt(dx * dx + dz * dz);
		rod.shoot(dx, dy + dist * 0.16, dz, 1.45f, 4.0f);

		this.playSound(SoundEvents.SAND_BREAK, 1.0f, 1.15f);
		this.level().addFreshEntity(rod);

		setMissingRods(missing + 1);
	}

	@Override
	public void tick() {
		super.tick();
		int missing = getMissingRods();
		if (!this.level().isClientSide) {
			if (missing >= 12) {
				this.getNavigation().stop();
				this.setTarget(null);
			} else if (this.guardOrigin != null && this.getTarget() != null
					&& this.getTarget().blockPosition().distSqr(this.guardOrigin) > 18 * 18) {
				this.setTarget(null);
			}
		} else if (this.random.nextInt(7) == 0) {
			double x = this.getX() + (this.random.nextDouble() - 0.5) * 0.45;
			double y = this.getY() + (missing >= 12 ? 0.35 : 1.25) + (this.random.nextDouble() - 0.5) * 0.25;
			double z = this.getZ() + (this.random.nextDouble() - 0.5) * 0.45;
			this.level().addParticle(
					new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState()),
					x, y, z, 0.0, -0.02, 0.0);
		}
	}

	@Override
	protected void dropCustomDeathLoot(net.minecraft.server.level.ServerLevel level, DamageSource damageSource, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, damageSource, recentlyHit);
		int remainingRods = Math.max(0, 12 - getMissingRods());
		if (remainingRods > 0) {
			this.spawnAtLocation(new net.minecraft.world.item.ItemStack(ModItems.SAND_ROD, remainingRods));
		}
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return SoundEvents.SAND_STEP;
	}

	@Override
	protected SoundEvent getHurtSound(DamageSource damageSource) {
		return SoundEvents.STONE_HIT;
	}

	@Override
	protected SoundEvent getDeathSound() {
		return SoundEvents.SAND_BREAK;
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.ATTACK_DAMAGE, 4.5)
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.35)
				.add(Attributes.FOLLOW_RANGE, 16.0);
	}
}
