package com.elementalmasonry.world;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

public class GraniteColonyData extends SavedData {
	private static final String DATA_NAME = "elemental_masonry_granite_colonies";
	private final Map<Long, ColonyState> colonies = new HashMap<>();

	public static GraniteColonyData get(ServerLevel level) {
		return level.getDataStorage().computeIfAbsent(
				new Factory<>(GraniteColonyData::new, GraniteColonyData::load, DataFixTypes.SAVED_DATA_MAP_DATA),
				DATA_NAME
		);
	}

	private static GraniteColonyData load(CompoundTag tag, HolderLookup.Provider registries) {
		GraniteColonyData data = new GraniteColonyData();
		ListTag list = tag.getList("Colonies", Tag.TAG_COMPOUND);
		for (int i = 0; i < list.size(); i++) {
			CompoundTag entry = list.getCompound(i);
			long posKey = entry.getLong("Pos");
			int total = entry.getInt("Total");
			int outside = entry.getInt("Outside");
			data.colonies.put(posKey, new ColonyState(total, outside));
		}
		return data;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		ListTag list = new ListTag();
		for (var entry : this.colonies.entrySet()) {
			CompoundTag c = new CompoundTag();
			c.putLong("Pos", entry.getKey());
			c.putInt("Total", entry.getValue().totalResidents);
			c.putInt("Outside", entry.getValue().outsideCount);
			list.add(c);
		}
		tag.put("Colonies", list);
		return tag;
	}

	public boolean hasResidents(ServerLevel level, BlockPos pos) {
		return getOrInit(level, pos).totalResidents > 0;
	}

	private ColonyState getOrInit(ServerLevel level, BlockPos pos) {
		long key = pos.asLong();
		ColonyState existing = this.colonies.get(key);
		if (existing != null) {
			return existing;
		}
		// Deterministic per-block roll: ~14% of Granite blocks host 1-3 Living Granite; the rest never have any
		long h = level.getSeed() ^ (pos.getX() * 341873128712L) ^ (pos.getY() * 132897987541L) ^ (pos.getZ() * 4987234987L);
		h = (h ^ (h >>> 30)) * 0xbf58476d1ce4e5b9L;
		h = (h ^ (h >>> 27)) * 0x94d049bb133111ebL;
		h = h ^ (h >>> 31);
		int roll = (int) Math.floorMod(h, 100);

		int total = 0;
		if (roll < 9) {
			total = 1;
		} else if (roll < 13) {
			total = 2;
		} else if (roll == 13) {
			total = 3;
		}
		ColonyState created = new ColonyState(total, 0);
		this.colonies.put(key, created);
		setDirty();
		return created;
	}

	/**
	 * Attempts to emerge Living Granite from a Granite block.
	 * Blocks with 0 residents never spawn any, and blocks with residents currently outside cannot spawn more until they return.
	 */
	public int tryEmerge(ServerLevel level, BlockPos pos) {
		ColonyState state = getOrInit(level, pos);
		if (state.totalResidents <= 0 || state.outsideCount > 0) {
			return 0;
		}
		int count = state.totalResidents > 1 && level.random.nextFloat() < 0.45f
				? Math.min(state.totalResidents, 1 + level.random.nextInt(state.totalResidents))
				: 1;
		state.outsideCount = count;
		setDirty();
		return count;
	}

	public void onReturned(BlockPos pos) {
		ColonyState state = this.colonies.get(pos.asLong());
		if (state != null && state.outsideCount > 0) {
			state.outsideCount--;
			setDirty();
		}
	}

	public void onKilled(BlockPos pos) {
		ColonyState state = this.colonies.get(pos.asLong());
		if (state != null) {
			state.outsideCount = Math.max(0, state.outsideCount - 1);
			state.totalResidents = Math.max(0, state.totalResidents - 1);
			setDirty();
		}
	}

	public void removeColony(BlockPos pos) {
		if (this.colonies.remove(pos.asLong()) != null) {
			setDirty();
		}
	}

	private static class ColonyState {
		int totalResidents;
		int outsideCount;

		ColonyState(int totalResidents, int outsideCount) {
			this.totalResidents = totalResidents;
			this.outsideCount = outsideCount;
		}
	}
}
