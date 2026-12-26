package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class CobblerEntity extends TamableAnimal {
	private static final EntityDataAccessor<Boolean> DATA_CURLED =
			SynchedEntityData.defineId(CobblerEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> DATA_COLLAR_COLOR =
			SynchedEntityData.defineId(CobblerEntity.class, EntityDataSerializers.INT);
	private static final byte HEADBUTT_EVENT = 4;

	private int curlTicks;
	private int headbuttCooldown;
	private int headbuttAnimationTicks;
	private int hopTimer = 60;
	private int climateConvertTicks;
	private float prevCurlProgress;
	private float curlProgress;

	public CobblerEntity(EntityType<? extends TamableAnimal> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_CURLED, false);
		builder.define(DATA_COLLAR_COLOR, DyeColor.RED.getId());
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new CurlInShellGoal(this));
		this.goalSelector.addGoal(2, new CobblerHeadbuttGoal(this));
		this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.05, 6.0f, 2.0f));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.85));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 6.0f));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putByte("CollarColor", (byte) getCollarColor().getId());
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("CollarColor", 99)) {
			setCollarColor(DyeColor.byId(tag.getByte("CollarColor")));
		}
	}

	public DyeColor getCollarColor() {
		return DyeColor.byId(this.entityData.get(DATA_COLLAR_COLOR));
	}

	public void setCollarColor(DyeColor color) {
		this.entityData.set(DATA_COLLAR_COLOR, color.getId());
	}

	public boolean isCurled() {
		return this.entityData.get(DATA_CURLED);
	}

	public void setCurled(boolean curled) {
		this.entityData.set(DATA_CURLED, curled);
	}

	public void recoilIntoShell(int ticks) {
		this.curlTicks = Math.max(this.curlTicks, ticks);
		this.setCurled(true);
		this.setTarget(null);
		this.getNavigation().stop();
		this.playSound(SoundEvents.STONE_PLACE, 0.9f, 0.8f + this.random.nextFloat() * 0.2f);
	}

	public float getCurlProgress(float partialTick) {
		return Mth.lerp(partialTick, this.prevCurlProgress, this.curlProgress);
	}

	public int getHeadbuttAnimationTicks() {
		return this.headbuttAnimationTicks;
	}

	@Override
	public boolean isFood(ItemStack stack) {
		return stack.is(Items.AMETHYST_SHARD);
	}

	@Nullable
	@Override
	public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob otherParent) {
		return null;
	}

	protected boolean isColdVariant() {
		return false;
	}

	@Override
	public InteractionResult mobInteract(Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.is(Items.NAME_TAG)) {
			return super.mobInteract(player, hand);
		}

		if (this.level().isClientSide) {
			boolean canInteract = (this.isTame() && this.isOwnedBy(player))
					|| (!this.isTame() && stack.is(Items.AMETHYST_SHARD));
			return canInteract ? InteractionResult.SUCCESS : super.mobInteract(player, hand);
		}

		if (this.isTame()) {
			if (stack.is(Items.AMETHYST_SHARD) && this.getHealth() < this.getMaxHealth()) {
				this.heal(4.0f);
				stack.consume(1, player);
				this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.7f, 1.2f);
				return InteractionResult.CONSUME;
			}
			if (stack.getItem() instanceof DyeItem dyeItem && this.isOwnedBy(player)) {
				DyeColor color = dyeItem.getDyeColor();
				if (color != getCollarColor()) {
					setCollarColor(color);
					stack.consume(1, player);
					this.playSound(SoundEvents.DYE_USE, 0.8f, 1.0f);
					return InteractionResult.CONSUME;
				}
			}
			if (this.isOwnedBy(player)) {
				boolean sleep = !this.isOrderedToSit();
				this.setOrderedToSit(sleep);
				this.setInSittingPose(sleep);
				this.setCurled(sleep);
				this.jumping = false;
				this.getNavigation().stop();
				this.setTarget(null);
				if (sleep) {
					this.playSound(SoundEvents.STONE_PLACE, 0.85f, 0.75f);
				} else {
					this.curlTicks = 0;
					this.jumpFromGround();
					this.playSound(SoundEvents.AMETHYST_BLOCK_STEP, 0.8f, 1.3f);
				}
				return InteractionResult.CONSUME;
			}
		} else if (stack.is(Items.AMETHYST_SHARD)) {
			stack.consume(1, player);
			if (this.random.nextInt(3) == 0) {
				this.tame(player);
				this.setOrderedToSit(false);
				this.setInSittingPose(false);
				this.setCurled(false);
				this.curlTicks = 0;
				this.setTarget(null);
				this.getNavigation().stop();
				this.level().broadcastEntityEvent(this, (byte) 7);
				this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0f, 1.15f);
			} else {
				this.level().broadcastEntityEvent(this, (byte) 6);
				this.playSound(SoundEvents.STONE_STEP, 0.7f, 1.2f);
			}
			return InteractionResult.CONSUME;
		}

		return super.mobInteract(player, hand);
	}

	private void checkTreasureOrGranite(ServerLevel level) {
		BlockPos origin = this.blockPosition();
		boolean found = false;
		if (!level.getEntitiesOfClass(SandstoneSentinelEntity.class, this.getBoundingBox().inflate(18.0)).isEmpty()) {
			found = true;
		} else {
			var colonyData = com.elementalmasonry.world.GraniteColonyData.get(level);
			for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-8, -4, -8), origin.offset(8, 4, 8))) {
				var state = level.getBlockState(pos);
				if ((state.is(Blocks.GRANITE) && colonyData.hasResidents(level, pos))
						|| state.is(Blocks.CHISELED_SANDSTONE)) {
					found = true;
					break;
				}
			}
		}
		if (found) {
			if (this.onGround()) {
				this.jumpFromGround();
			}
			this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.55f, 1.4f);
			level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
					this.getX(), this.getY() + 0.75, this.getZ(),
					3, 0.25, 0.2, 0.25, 0.02);
		}
	}

	@Override
	public void tick() {
		super.tick();
		if (!this.level().isClientSide) {
			if (this.headbuttCooldown > 0) {
				this.headbuttCooldown--;
			}

			if (this.isTame()) {
				if (this.isOrderedToSit()) {
					if (!this.isCurled()) {
						this.setCurled(true);
					}
					if (!this.isInSittingPose()) {
						this.setInSittingPose(true);
					}
				} else {
					if (this.isCurled()) {
						this.setCurled(false);
					}
					if (this.isInSittingPose()) {
						this.setInSittingPose(false);
					}
					// Friendly tamed Cobblers hop playfully from time to time instead of hiding!
					if (--this.hopTimer <= 0) {
						this.hopTimer = 45 + this.random.nextInt(55);
						if (this.onGround()) {
							this.jumpFromGround();
							this.playSound(SoundEvents.STONE_STEP, 0.55f, 1.35f);
						}
					}
					if (this.tickCount % 50 == 0 && this.level() instanceof ServerLevel serverLevel) {
						checkTreasureOrGranite(serverLevel);
					}
				}
				return;
			}

			// Undomesticated Cobbler on snow for a long time -> Snobbler, and vice versa!
			if (this.tickCount % 20 == 0 && this.level() instanceof ServerLevel serverLevel) {
				tickClimateConversion(serverLevel);
			}

			if (this.curlTicks > 0) {
				this.curlTicks--;
				if (this.curlTicks == 0) {
					this.setCurled(false);
					this.playSound(SoundEvents.STONE_STEP, 0.8f, 1.15f);
				}
			} else if (this.getTarget() == null) {
				Player nearby = this.level().getNearestPlayer(this, 4.5);
				if (nearby != null && !nearby.isCreative() && !nearby.isSpectator() && nearby.isSprinting()) {
					recoilIntoShell(70 + this.random.nextInt(40));
				} else if (this.random.nextInt(400) == 0 && this.onGround()) {
					recoilIntoShell(80 + this.random.nextInt(80));
				}
			}
		} else {
			this.prevCurlProgress = this.curlProgress;
			float target = isCurled() ? 1.0f : 0.0f;
			this.curlProgress += (target - this.curlProgress) * 0.28f;
			if (Math.abs(target - this.curlProgress) < 0.01f) {
				this.curlProgress = target;
			}
			if (this.headbuttAnimationTicks > 0) {
				this.headbuttAnimationTicks--;
			}
		}
	}

	private void tickClimateConversion(ServerLevel level) {
		BlockPos pos = this.blockPosition();
		BlockState at = level.getBlockState(pos);
		BlockState below = level.getBlockState(pos.below());
		boolean onSnow = at.is(Blocks.SNOW) || at.is(Blocks.POWDER_SNOW)
				|| below.is(Blocks.SNOW_BLOCK) || below.is(Blocks.PACKED_ICE) || below.is(Blocks.ICE);
		boolean coldBiome = level.getBiome(pos).value().coldEnoughToSnow(pos);

		boolean shouldConvert = isColdVariant() ? (!onSnow && !coldBiome) : (onSnow || (coldBiome && at.isAir()));
		if (shouldConvert) {
			this.climateConvertTicks += 20;
			if (this.climateConvertTicks >= 3600) {
				EntityType<? extends CobblerEntity> targetType = isColdVariant() ? ModEntities.COBBLER : ModEntities.SNOBBLER;
				CobblerEntity converted = targetType.create(level);
				if (converted != null) {
					converted.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
					converted.setHealth(this.getHealth());
					if (this.hasCustomName()) {
						converted.setCustomName(this.getCustomName());
						converted.setCustomNameVisible(this.isCustomNameVisible());
					}
					level.sendParticles(isColdVariant() ? ParticleTypes.CLOUD : ParticleTypes.SNOWFLAKE,
							this.getX(), this.getY() + 0.4, this.getZ(), 18, 0.3, 0.3, 0.3, 0.04);
					level.addFreshEntity(converted);
					this.discard();
				}
			}
		} else {
			this.climateConvertTicks = Math.max(0, this.climateConvertTicks - 20);
		}
	}

	@Override
	public void handleEntityEvent(byte id) {
		if (id == HEADBUTT_EVENT) {
			this.headbuttAnimationTicks = 10;
		} else {
			super.handleEntityEvent(id);
		}
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		float actualDamage = isCurled() ? amount * 0.4f : amount;
		boolean damaged = super.hurt(source, actualDamage);
		if (damaged && !this.level().isClientSide && !this.isTame()) {
			if (isCurled()) {
				this.playSound(SoundEvents.STONE_HIT, 1.0f, 0.7f + this.random.nextFloat() * 0.15f);
				this.curlTicks = Math.max(this.curlTicks, 55);
			} else if (source.getEntity() instanceof LivingEntity attacker) {
				if (this.headbuttCooldown == 0 && this.random.nextFloat() < 0.35f) {
					this.setTarget(attacker);
				} else {
					recoilIntoShell(80 + this.random.nextInt(50));
				}
			} else {
				recoilIntoShell(70 + this.random.nextInt(40));
			}
		}
		return damaged;
	}

	@Override
	public boolean doHurtTarget(Entity target) {
		this.level().broadcastEntityEvent(this, HEADBUTT_EVENT);
		boolean hit = super.doHurtTarget(target);
		if (hit) {
			Vec3 push = target.position().subtract(this.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.65);
			target.push(push.x, 0.25, push.z);
			this.playSound(SoundEvents.GOAT_RAM_IMPACT, 0.75f, 1.25f);
			if (!this.isTame()) {
				this.headbuttCooldown = 90;
				recoilIntoShell(75 + this.random.nextInt(40));
			}
		}
		return hit;
	}

	public static boolean checkCobblerSpawnRules(
			EntityType<CobblerEntity> type,
			ServerLevelAccessor level,
			MobSpawnType spawnType,
			BlockPos pos,
			RandomSource random
	) {
		if (spawnType == MobSpawnType.SPAWNER || spawnType == MobSpawnType.SPAWN_EGG) {
			return true;
		}
		boolean sky = level.canSeeSky(pos);
		boolean upperCave = !sky && pos.getY() >= 10 && pos.getY() <= 55 && random.nextInt(5) == 0;
		if (!sky && !upperCave) {
			return false;
		}
		BlockState below = level.getBlockState(pos.below());
		return below.is(BlockTags.BASE_STONE_OVERWORLD)
				|| below.is(Blocks.COBBLESTONE)
				|| below.is(Blocks.CALCITE)
				|| below.is(Blocks.GRAVEL);
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 12.0)
				.add(Attributes.ATTACK_DAMAGE, 3.5)
				.add(Attributes.MOVEMENT_SPEED, 0.24)
				.add(Attributes.ARMOR, 6.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.5)
				.add(Attributes.FOLLOW_RANGE, 12.0);
	}

	private static class CurlInShellGoal extends Goal {
		private final CobblerEntity cobbler;

		CurlInShellGoal(CobblerEntity cobbler) {
			this.cobbler = cobbler;
			this.setFlags(EnumSet.of(Flag.MOVE, Flag.JUMP, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return this.cobbler.isOrderedToSit() || (!this.cobbler.isTame() && this.cobbler.isCurled());
		}

		@Override
		public boolean canContinueToUse() {
			return this.cobbler.isOrderedToSit() || (!this.cobbler.isTame() && this.cobbler.isCurled());
		}

		@Override
		public void start() {
			this.cobbler.getNavigation().stop();
		}
	}

	private static class CobblerHeadbuttGoal extends MeleeAttackGoal {
		private final CobblerEntity cobbler;

		CobblerHeadbuttGoal(CobblerEntity cobbler) {
			super(cobbler, 1.3, false);
			this.cobbler = cobbler;
		}

		@Override
		public boolean canUse() {
			return !this.cobbler.isTame() && !this.cobbler.isCurled() && super.canUse();
		}

		@Override
		public boolean canContinueToUse() {
			return !this.cobbler.isTame() && !this.cobbler.isCurled() && super.canContinueToUse();
		}
	}
}
