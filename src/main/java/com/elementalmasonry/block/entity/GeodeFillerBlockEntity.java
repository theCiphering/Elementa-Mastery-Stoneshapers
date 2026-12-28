package com.elementalmasonry.block.entity;

import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * In-world shamanic Geode Filler pedestal.
 * Holds an empty Tier 1 Crude Hollow Geode in the lower stone cradle and a Tier 1 Living Elemental Shard
 * suspended above it, channeling essence downward over 60 seconds (1200 ticks).
 */
public class GeodeFillerBlockEntity extends BlockEntity {
	public static final int FILL_TIME_TICKS = 1200; // 60 seconds

	private static final DustParticleOptions GRANITE_MOTE = new DustParticleOptions(new Vector3f(0.85f, 0.50f, 0.28f), 0.75f);
	private static final DustParticleOptions SAND_MOTE = new DustParticleOptions(new Vector3f(0.92f, 0.84f, 0.52f), 0.75f);
	private static final DustParticleOptions CINDER_MOTE = new DustParticleOptions(new Vector3f(1.0f, 0.38f, 0.12f), 0.80f);

	private ItemStack bottomGeode = ItemStack.EMPTY;
	private ItemStack topShard = ItemStack.EMPTY;
	private int fillProgress = 0;

	public GeodeFillerBlockEntity(BlockPos pos, BlockState state) {
		super(ModBlockEntities.GEODE_FILLER, pos, state);
	}

	public ItemStack getBottomGeode() {
		return this.bottomGeode;
	}

	public ItemStack getTopShard() {
		return this.topShard;
	}

	public int getFillProgress() {
		return this.fillProgress;
	}

	public boolean isFilling() {
		return this.bottomGeode.is(ModItems.CRUDE_HOLLOW_GEODE) && getOutputForTier1Shard(this.topShard) != null;
	}

	public static boolean isTier1EmptyGeode(ItemStack stack) {
		return stack.is(ModItems.CRUDE_HOLLOW_GEODE);
	}

	public static boolean isTier1LivingShard(ItemStack stack) {
		return getOutputForTier1Shard(stack) != null;
	}

	@Nullable
	public static Item getOutputForTier1Shard(ItemStack shard) {
		if (shard.is(ModItems.GRANITE_SHARD)) {
			return ModItems.GRANITE_GEODE;
		}
		if (shard.is(ModItems.SAND_ROD)) {
			return ModItems.SAND_GEODE;
		}
		if (shard.is(ModItems.CINDER_SHARD)) {
			return ModItems.CINDER_GEODE;
		}
		if (shard.is(ModItems.AEROLITH_SHARD)) {
			return ModItems.AEROLITH_GEODE;
		}
		if (shard.is(ModItems.DRIPSTONE_SHARD)) {
			return ModItems.DRIPSTONE_GEODE;
		}
		if (shard.is(ModItems.PHALANX_SHARD)) {
			return ModItems.PHALANX_GEODE;
		}
		return null;
	}

	public void setBottomGeode(ItemStack stack) {
		this.bottomGeode = stack;
		this.fillProgress = 0;
		syncToClients();
	}

	public void setTopShard(ItemStack stack) {
		this.topShard = stack;
		this.fillProgress = 0;
		syncToClients();
	}

	public ItemStack removeTopOrBottom() {
		ItemStack removed;
		if (!this.topShard.isEmpty()) {
			removed = this.topShard;
			this.topShard = ItemStack.EMPTY;
		} else if (!this.bottomGeode.isEmpty()) {
			removed = this.bottomGeode;
			this.bottomGeode = ItemStack.EMPTY;
		} else {
			return ItemStack.EMPTY;
		}
		this.fillProgress = 0;
		syncToClients();
		return removed;
	}

	public void dropContents(Level level, BlockPos pos) {
		if (!this.bottomGeode.isEmpty()) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.bottomGeode);
		}
		if (!this.topShard.isEmpty()) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.topShard);
		}
	}

	public static void serverTick(Level level, BlockPos pos, BlockState state, GeodeFillerBlockEntity be) {
		if (!(level instanceof ServerLevel serverLevel)) {
			return;
		}
		if (!be.isFilling()) {
			if (be.fillProgress != 0) {
				be.fillProgress = 0;
				be.setChanged();
			}
			return;
		}

		be.fillProgress++;
		if (be.fillProgress % 6 == 0) {
			DustParticleOptions mote = be.topShard.is(ModItems.CINDER_SHARD) ? CINDER_MOTE
					: (be.topShard.is(ModItems.SAND_ROD) ? SAND_MOTE : GRANITE_MOTE);
			double px = pos.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.16;
			double py = pos.getY() + 0.82 - (level.random.nextDouble() * 0.25);
			double pz = pos.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.16;
			serverLevel.sendParticles(mote, px, py, pz, 1, 0.0, -0.04, 0.0, 0.01);
		}

		if (be.fillProgress >= FILL_TIME_TICKS) {
			Item output = getOutputForTier1Shard(be.topShard);
			if (output != null) {
				be.bottomGeode = new ItemStack(output, 1);
				be.topShard = ItemStack.EMPTY;
				be.fillProgress = 0;
				serverLevel.sendParticles(
						ParticleTypes.END_ROD,
						pos.getX() + 0.5, pos.getY() + 0.55, pos.getZ() + 0.5,
						14, 0.18, 0.18, 0.18, 0.03
				);
				serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f, 1.1f);
				be.syncToClients();
			}
		} else if (be.fillProgress % 20 == 0) {
			be.setChanged();
		}
	}

	private void syncToClients() {
		this.setChanged();
		if (this.level != null && !this.level.isClientSide) {
			this.level.sendBlockUpdated(this.worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
		}
	}

	@Override
	protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.saveAdditional(tag, registries);
		if (!this.bottomGeode.isEmpty()) {
			tag.put("BottomGeode", this.bottomGeode.save(registries));
		}
		if (!this.topShard.isEmpty()) {
			tag.put("TopShard", this.topShard.save(registries));
		}
		tag.putInt("FillProgress", this.fillProgress);
	}

	@Override
	protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
		super.loadAdditional(tag, registries);
		this.bottomGeode = tag.contains("BottomGeode")
				? ItemStack.parseOptional(registries, tag.getCompound("BottomGeode"))
				: ItemStack.EMPTY;
		this.topShard = tag.contains("TopShard")
				? ItemStack.parseOptional(registries, tag.getCompound("TopShard"))
				: ItemStack.EMPTY;
		this.fillProgress = tag.getInt("FillProgress");
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}
}
