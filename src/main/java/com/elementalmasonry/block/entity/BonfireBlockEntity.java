package com.elementalmasonry.block.entity;

import com.elementalmasonry.entity.LivingCinderEntity;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class BonfireBlockEntity extends BlockEntity {
	public static final int SLOT_COUNT = 20;

	/**
	 * World-space offsets relative to the center BonfireBlock's (0, 0, 0) corner:
	 * 3 tightly-spaced slots on each of the 4 lower outer logs + 2 slots on each of the 4 upper inner logs = 20 slots:
	 * [x, y, z, rotYDegrees].
	 */
	public static final float[][] SLOT_POSITIONS = {
			// North outer log (y top = 0.375, z = -0.72) — 3 close slots
			{0.08f, 0.39f, -0.72f, 0.0f},
			{0.50f, 0.39f, -0.72f, 0.0f},
			{0.92f, 0.39f, -0.72f, 0.0f},
			// South outer log (y top = 0.375, z = 1.72) — 3 close slots
			{0.08f, 0.39f, 1.72f, 180.0f},
			{0.50f, 0.39f, 1.72f, 180.0f},
			{0.92f, 0.39f, 1.72f, 180.0f},
			// East outer log (y top = 0.6875, x = 1.44) — 3 close slots
			{1.44f, 0.70f, 0.08f, 90.0f},
			{1.44f, 0.70f, 0.50f, 90.0f},
			{1.44f, 0.70f, 0.92f, 90.0f},
			// West outer log (y top = 0.6875, x = -0.44) — 3 close slots
			{-0.44f, 0.70f, 0.08f, 270.0f},
			{-0.44f, 0.70f, 0.50f, 270.0f},
			{-0.44f, 0.70f, 0.92f, 270.0f},
			// North inner log (y top = 1.0, z = -0.47) — 2 slots
			{0.25f, 1.02f, -0.47f, 0.0f},
			{0.75f, 1.02f, -0.47f, 0.0f},
			// South inner log (y top = 1.0, z = 1.47) — 2 slots
			{0.25f, 1.02f, 1.47f, 180.0f},
			{0.75f, 1.02f, 1.47f, 180.0f},
			// East inner log (y top = 1.375, x = 1.25) — 2 slots
			{1.25f, 1.39f, 0.25f, 90.0f},
			{1.25f, 1.39f, 0.75f, 90.0f},
			// West inner log (y top = 1.3125, x = -0.13) — 2 slots
			{-0.13f, 1.33f, 0.25f, 270.0f},
			{-0.13f, 1.33f, 0.75f, 270.0f}
	};

	private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
	private final int[] cookingProgress = new int[SLOT_COUNT];
	private final int[] cookingTime = new int[SLOT_COUNT];
	private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> quickCheck =
			RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);

	private int cinderCooldown = 2400;

	public BonfireBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.BONFIRE, pos, state);
	}

	public NonNullList<ItemStack> getItems() {
		return this.items;
	}

	public Optional<RecipeHolder<CampfireCookingRecipe>> getCookableRecipe(ItemStack stack) {
		if (this.level == null || stack.isEmpty()) {
			return Optional.empty();
		}
		return this.quickCheck.getRecipeFor(new SingleRecipeInput(stack), this.level);
	}

	public boolean placeFood(ItemStack stack, int cookTime, @Nullable Vec3 hitLocation) {
		int bestSlot = -1;
		double bestDist = Double.MAX_VALUE;
		for (int i = 0; i < SLOT_COUNT; i++) {
			if (!this.items.get(i).isEmpty()) {
				continue;
			}
			if (hitLocation == null) {
				bestSlot = i;
				break;
			}
			float[] p = SLOT_POSITIONS[i];
			double wx = this.worldPosition.getX() + p[0];
			double wy = this.worldPosition.getY() + p[1];
			double wz = this.worldPosition.getZ() + p[2];
			double d = hitLocation.distanceToSqr(wx, wy, wz);
			if (d < bestDist) {
				bestDist = d;
				bestSlot = i;
			}
		}
		if (bestSlot < 0) {
			return false;
		}
		this.cookingTime[bestSlot] = cookTime;
		this.cookingProgress[bestSlot] = 0;
		this.items.set(bestSlot, stack.split(1));
		markUpdated();
		return true;
	}

	private void markUpdated() {
		this.setChanged();
		if (this.level != null) {
			BlockState state = this.getBlockState();
			this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_ALL);
		}
	}

	public static void tick(Level level, BlockPos pos, BlockState state, BonfireBlockEntity be) {
		if (level.isClientSide) {
			if (level.random.nextInt(2) == 0) {
				double px = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 1.1;
				double py = pos.getY() + 0.6 + level.random.nextDouble() * 2.2;
				double pz = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 1.1;
				level.addParticle(ParticleTypes.FLAME, px, py, pz, 0.0, 0.05 + level.random.nextDouble() * 0.04, 0.0);
			}
			if (level.random.nextInt(4) == 0) {
				double px = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
				double py = pos.getY() + 2.6 + level.random.nextDouble() * 0.8;
				double pz = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.8;
				level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, px, py, pz, 0.0, 0.07, 0.0);
			}
			if (level.random.nextInt(10) == 0) {
				level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 0.0, 0.0, 0.0);
			}
			if (level.random.nextInt(32) == 0) {
				level.playLocalSound(
						pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5,
						SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 1.0f, 0.8f, false
				);
			}
			for (int i = 0; i < SLOT_COUNT; i++) {
				if (!be.items.get(i).isEmpty() && level.random.nextFloat() < 0.08f) {
					float[] p = SLOT_POSITIONS[i];
					level.addParticle(
							ParticleTypes.SMOKE,
							pos.getX() + p[0], pos.getY() + p[1] + 0.08, pos.getZ() + p[2],
							0.0, 0.03, 0.0
					);
				}
			}
			return;
		}

		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}

		boolean changed = false;
		for (int i = 0; i < SLOT_COUNT; i++) {
			ItemStack item = be.items.get(i);
			if (item.isEmpty()) {
				continue;
			}
			changed = true;
			be.cookingProgress[i]++;
			if (be.cookingProgress[i] >= be.cookingTime[i]) {
				SingleRecipeInput input = new SingleRecipeInput(item);
				ItemStack result = be.quickCheck.getRecipeFor(input, level)
						.map(holder -> holder.value().assemble(input, level.registryAccess()))
						.orElse(item);
				if (result.isItemEnabled(level.enabledFeatures())) {
					float[] p = SLOT_POSITIONS[i];
					Containers.dropItemStack(level, pos.getX() + p[0], pos.getY() + p[1] + 0.15, pos.getZ() + p[2], result);
					be.items.set(i, ItemStack.EMPTY);
					be.cookingProgress[i] = 0;
					be.cookingTime[i] = 0;
					level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
				}
			}
		}
		if (changed) {
			be.setChanged();
		}

		be.cinderCooldown--;
		if (be.cinderCooldown <= 0) {
			be.cinderCooldown = 2400 + level.random.nextInt(2400);
			int nearbyCinders = level.getEntitiesOfClass(
					LivingCinderEntity.class,
					new AABB(pos).inflate(12.0),
					LivingCinderEntity::isAlive
			).size();
			if (nearbyCinders < 1 && level.random.nextFloat() < 0.15f) {
				LivingCinderEntity cinder = ModEntities.LIVING_CINDER.create(
						serverLevel, null, pos.above(), MobSpawnType.SPAWNER, true, false
				);
				if (cinder != null) {
					double angle = level.random.nextDouble() * Math.PI * 2.0;
					cinder.moveTo(
							pos.getX() + 0.5 + Math.cos(angle) * 1.4,
							pos.getY() + 0.5,
							pos.getZ() + 0.5 + Math.sin(angle) * 1.4,
							level.random.nextFloat() * 360.0f,
							0.0f
					);
					serverLevel.addFreshEntity(cinder);
					serverLevel.sendParticles(
							ParticleTypes.FLAME,
							cinder.getX(), cinder.getY() + 0.4, cinder.getZ(),
							16, 0.25, 0.25, 0.25, 0.05
					);
				}
			}
		}
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.items.clear();
		ContainerHelper.loadAllItems(tag, this.items, registries);
		if (tag.contains("CookingTimes", 11)) {
			int[] arr = tag.getIntArray("CookingTimes");
			System.arraycopy(arr, 0, this.cookingProgress, 0, Math.min(arr.length, SLOT_COUNT));
		}
		if (tag.contains("CookingTotalTimes", 11)) {
			int[] arr = tag.getIntArray("CookingTotalTimes");
			System.arraycopy(arr, 0, this.cookingTime, 0, Math.min(arr.length, SLOT_COUNT));
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		ContainerHelper.saveAllItems(tag, this.items, registries);
		tag.putIntArray("CookingTimes", this.cookingProgress);
		tag.putIntArray("CookingTotalTimes", this.cookingTime);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		CompoundTag tag = new CompoundTag();
		ContainerHelper.saveAllItems(tag, this.items, true, registries);
		return tag;
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
