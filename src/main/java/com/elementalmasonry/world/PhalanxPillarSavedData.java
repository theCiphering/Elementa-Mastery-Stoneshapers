package com.elementalmasonry.world;

import com.elementalmasonry.entity.LivingPhalanxEntity;
import com.elementalmasonry.registry.ModEntities;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Tracks disguised Living Phalanx cave pillars (real Stone, Cobblestone, and Mossy Cobblestone blocks).
 * Mining any block in a pillar shatters the column and pops out an angry Living Phalanx squad.
 */
public class PhalanxPillarSavedData extends SavedData {
	private static final String DATA_NAME = "elemental_masonry_phalanx_pillars";
	private final Set<Long> pillarBlocks = new HashSet<>();

	public PhalanxPillarSavedData() {
	}

	public static PhalanxPillarSavedData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(
				new Factory<>(PhalanxPillarSavedData::new, PhalanxPillarSavedData::load, null),
				DATA_NAME
		);
	}

	private static PhalanxPillarSavedData load(CompoundTag tag, HolderLookup.Provider registries) {
		PhalanxPillarSavedData data = new PhalanxPillarSavedData();
		ListTag list = tag.getList("Blocks", Tag.TAG_LONG);
		for (int i = 0; i < list.size(); i++) {
			data.pillarBlocks.add(((LongTag) list.get(i)).getAsLong());
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		ListTag list = new ListTag();
		for (long packed : this.pillarBlocks) {
			list.add(LongTag.valueOf(packed));
		}
		tag.put("Blocks", list);
		return tag;
	}

	public void addPillarBlock(BlockPos pos) {
		this.pillarBlocks.add(pos.asLong());
		setDirty();
	}

	public boolean isPillarBlock(BlockPos pos) {
		return this.pillarBlocks.contains(pos.asLong());
	}

	public void removePillarBlock(BlockPos pos) {
		if (this.pillarBlocks.remove(pos.asLong())) {
			setDirty();
		}
	}

	public static void registerBreakCallback() {
		PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> {
			if (!(level instanceof ServerLevel serverLevel)) {
				return true;
			}
			PhalanxPillarSavedData data = get(serverLevel);
			if (!data.isPillarBlock(pos)) {
				return true;
			}
			triggerAmbush(serverLevel, data, pos, player);
			return false; // We shatter the whole column cleanly without dropping normal stone prematurely
		});
	}

	private static void triggerAmbush(ServerLevel level, PhalanxPillarSavedData data, BlockPos hitPos, Player player) {
		List<BlockPos> column = new ArrayList<>();
		BlockPos cursor = hitPos;
		while (data.isPillarBlock(cursor)) {
			cursor = cursor.below();
		}
		cursor = cursor.above();
		while (data.isPillarBlock(cursor)) {
			column.add(cursor.immutable());
			cursor = cursor.above();
		}

		UUID leaderUuid = null;
		for (int i = 0; i < column.size(); i++) {
			BlockPos p = column.get(i);
			BlockState bs = level.getBlockState(p);
			data.removePillarBlock(p);
			level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);

			LivingPhalanxEntity unit = ModEntities.LIVING_PHALANX.create(level);
			if (unit != null) {
				unit.setVariant(LivingPhalanxEntity.Variant.fromBlock(bs.getBlock()));
				if (i == column.size() - 1 || i == 0 && column.size() == 1) {
					// Top or single unit becomes the Leader
				}
				if (i == 0) {
					unit.setLeader(true);
					leaderUuid = unit.getUUID();
				} else if (leaderUuid != null) {
					unit.setLeaderUuid(leaderUuid);
				}
				unit.moveTo(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, level.random.nextFloat() * 360.0f, 0.0f);
				if (!player.isCreative() && !player.isSpectator()) {
					unit.setTarget(player);
				}
				level.addFreshEntity(unit);
			}
		}
		level.playSound(null, hitPos, SoundEvents.STONE_BREAK, SoundSource.HOSTILE, 1.1f, 0.85f);
	}
}
