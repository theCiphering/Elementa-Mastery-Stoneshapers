package com.elementalmasonry.entity;

import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.shaman.TotemBindable;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;
import java.util.UUID;

/**
 * Living Phalanx: Falinks-inspired stone squad troopers that pop out of disguised cave pillars
 * when mined, with variants matching Stone, Cobblestone, and Mossy Cobblestone.
 */
public class LivingPhalanxEntity extends PathfinderMob implements TotemBindable {
	public enum Variant {
		STONE(0, Blocks.STONE),
		COBBLESTONE(1, Blocks.COBBLESTONE),
		MOSSY_COBBLESTONE(2, Blocks.MOSSY_COBBLESTONE);

		private final int id;
		private final Block block;

		Variant(int id, Block block) {
			this.id = id;
			this.block = block;
		}

		public int id() {
			return this.id;
		}

		public Block block() {
			return this.block;
		}

		public static Variant byId(int id) {
			for (Variant v : values()) {
				if (v.id == id) {
					return v;
				}
			}
			return STONE;
		}

		public static Variant fromBlock(Block block) {
			if (block == Blocks.COBBLESTONE) {
				return COBBLESTONE;
			}
			if (block == Blocks.MOSSY_COBBLESTONE) {
				return MOSSY_COBBLESTONE;
			}
			return STONE;
		}
	}

	private static final EntityDataAccessor<Integer> DATA_VARIANT =
			SynchedEntityData.defineId(LivingPhalanxEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> DATA_LEADER =
			SynchedEntityData.defineId(LivingPhalanxEntity.class, EntityDataSerializers.BOOLEAN);

	@Nullable
	private UUID leaderUuid;
	private AttractToTotemGoal attractToTotemGoal;

	public LivingPhalanxEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_VARIANT, Variant.STONE.id());
		builder.define(DATA_LEADER, false);
	}

	public Variant getVariant() {
		return Variant.byId(this.entityData.get(DATA_VARIANT));
	}

	public void setVariant(Variant variant) {
		this.entityData.set(DATA_VARIANT, variant.id());
	}

	public boolean isLeader() {
		return this.entityData.get(DATA_LEADER);
	}

	public void setLeader(boolean leader) {
		this.entityData.set(DATA_LEADER, leader);
		var hp = this.getAttribute(Attributes.MAX_HEALTH);
		if (hp != null) {
			hp.setBaseValue(leader ? 12.0 : 7.0);
			this.setHealth((float) hp.getBaseValue());
		}
	}

	public void setLeaderUuid(@Nullable UUID uuid) {
		this.leaderUuid = uuid;
	}

	@Nullable
	public UUID getLeaderUuid() {
		return this.leaderUuid;
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("Variant", getVariant().id());
		tag.putBoolean("Leader", isLeader());
		if (this.leaderUuid != null) {
			tag.putUUID("LeaderUuid", this.leaderUuid);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		setVariant(Variant.byId(tag.getInt("Variant")));
		setLeader(tag.getBoolean("Leader"));
		this.leaderUuid = tag.hasUUID("LeaderUuid") ? tag.getUUID("LeaderUuid") : null;
	}

	@Override
	protected void registerGoals() {
		this.attractToTotemGoal = new AttractToTotemGoal(this, 1.2);
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(0, this.attractToTotemGoal);
		this.goalSelector.addGoal(1, new LeapAtTargetGoal(this, 0.35f));
		this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.15, false));
		this.goalSelector.addGoal(3, new FollowLeaderGoal(this, 1.1));
		this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.9));
		this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 7.0f));
		this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));

		this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers(LivingPhalanxEntity.class));
	}

	@Override
	public void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement) {
		if (this.attractToTotemGoal != null) {
			this.attractToTotemGoal.compelTo(totemPos, targetElement);
		}
	}

	@Override
	protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
		super.dropCustomDeathLoot(level, source, recentlyHit);
		this.spawnAtLocation(new ItemStack(ModItems.PHALANX_SHARD, 1));
		this.spawnAtLocation(new ItemStack(getVariant().block(), 1));
		if (getVariant() == Variant.MOSSY_COBBLESTONE && this.random.nextFloat() < 0.45f) {
			this.spawnAtLocation(new ItemStack(Items.WHEAT_SEEDS, 1 + this.random.nextInt(2)));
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

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.MOVEMENT_SPEED, 0.28)
				.add(Attributes.ATTACK_DAMAGE, 3.0)
				.add(Attributes.ARMOR, 3.0)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.25);
	}

	private static class FollowLeaderGoal extends Goal {
		private final LivingPhalanxEntity trooper;
		private final double speedModifier;
		private LivingPhalanxEntity leader;

		FollowLeaderGoal(LivingPhalanxEntity trooper, double speedModifier) {
			this.trooper = trooper;
			this.speedModifier = speedModifier;
			this.setFlags(EnumSet.of(Flag.MOVE));
		}

		@Override
		public boolean canUse() {
			if (this.trooper.isLeader() || this.trooper.getLeaderUuid() == null
					|| !(this.trooper.level() instanceof ServerLevel serverLevel)) {
				return false;
			}
			Entity e = serverLevel.getEntity(this.trooper.getLeaderUuid());
			if (e instanceof LivingPhalanxEntity found && found.isAlive() && this.trooper.distanceToSqr(found) > 4.0) {
				this.leader = found;
				return true;
			}
			return false;
		}

		@Override
		public boolean canContinueToUse() {
			return this.leader != null && this.leader.isAlive() && this.trooper.distanceToSqr(this.leader) > 2.25;
		}

		@Override
		public void tick() {
			if (this.leader != null) {
				this.trooper.getNavigation().moveTo(this.leader, this.speedModifier);
			}
		}
	}
}
