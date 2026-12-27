package com.elementalmasonry.shaman;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Persists per-player Shaman progression on the Overworld:
 * - Shared intro questline (shared across all Shaman camps)
 * - Per-camp daily completion counts & Camp Rank (1..3)
 */
public class ShamanProgressionState extends SavedData {
	private static final String DATA_NAME = "elemental_masonry_shaman_progression";

	public static final class PlayerProgress {
		public final Set<String> completedSharedQuests = new HashSet<>();
		@Nullable
		public String activeSharedQuestId;
		public int totemsCarved = 0;
		public final Map<UUID, Integer> campDailiesCompleted = new HashMap<>();

		public int getCampDailies(UUID campId) {
			return this.campDailiesCompleted.getOrDefault(campId, 0);
		}

		public int getCampRank(UUID campId) {
			int dailies = getCampDailies(campId);
			if (dailies >= 6) return 3;
			if (dailies >= 3) return 2;
			return 1;
		}
	}

	private final Map<UUID, PlayerProgress> players = new HashMap<>();

	public static ShamanProgressionState get(MinecraftServer server) {
		ServerLevel overworld = server.overworld();
		return overworld.getDataStorage().computeIfAbsent(
				new Factory<>(ShamanProgressionState::new, ShamanProgressionState::load, null),
				DATA_NAME
		);
	}

	public PlayerProgress getOrCreate(UUID playerUuid) {
		return this.players.computeIfAbsent(playerUuid, id -> new PlayerProgress());
	}

	public void recordTotemCarved(UUID playerUuid) {
		PlayerProgress progress = getOrCreate(playerUuid);
		progress.totemsCarved++;
		this.setDirty();
	}

	public int getQuestProgress(UUID playerUuid, ShamanQuestRegistry.ShamanQuest quest) {
		PlayerProgress progress = getOrCreate(playerUuid);
		if (ShamanQuestRegistry.TEST_QUEST_ID.equals(quest.id())) {
			return Math.min(quest.targetCount(), progress.totemsCarved);
		}
		return 0;
	}

	public boolean isQuestUnlocked(UUID playerUuid, ShamanQuestRegistry.ShamanQuest quest) {
		if (quest.prerequisiteId() == null) {
			return true;
		}
		return getOrCreate(playerUuid).completedSharedQuests.contains(quest.prerequisiteId());
	}

	public boolean acceptQuest(UUID playerUuid, String questId) {
		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(questId);
		if (quest == null) return false;
		PlayerProgress progress = getOrCreate(playerUuid);
		if (progress.completedSharedQuests.contains(questId) || !isQuestUnlocked(playerUuid, quest)) {
			return false;
		}
		progress.activeSharedQuestId = questId;
		this.setDirty();
		return true;
	}

	public boolean abandonQuest(UUID playerUuid, String questId) {
		PlayerProgress progress = getOrCreate(playerUuid);
		if (questId.equals(progress.activeSharedQuestId)) {
			progress.activeSharedQuestId = null;
			this.setDirty();
			return true;
		}
		return false;
	}

	public boolean completeQuest(UUID playerUuid, String questId, @Nullable UUID campId) {
		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(questId);
		if (quest == null) return false;
		PlayerProgress progress = getOrCreate(playerUuid);
		if (progress.completedSharedQuests.contains(questId)) {
			return false;
		}
		if (getQuestProgress(playerUuid, quest) < quest.targetCount()) {
			return false;
		}
		if (quest.category() == ShamanQuestRegistry.Category.SHARED_INTRO) {
			progress.completedSharedQuests.add(questId);
			if (questId.equals(progress.activeSharedQuestId)) {
				progress.activeSharedQuestId = null;
			}
		} else if (campId != null) {
			progress.campDailiesCompleted.merge(campId, 1, Integer::sum);
		}
		this.setDirty();
		return true;
	}

	public static ShamanProgressionState load(CompoundTag tag, HolderLookup.Provider registries) {
		ShamanProgressionState state = new ShamanProgressionState();
		CompoundTag playersTag = tag.getCompound("Players");
		for (String key : playersTag.getAllKeys()) {
			try {
				UUID uuid = UUID.fromString(key);
				CompoundTag pTag = playersTag.getCompound(key);
				PlayerProgress prog = new PlayerProgress();
				ListTag completed = pTag.getList("CompletedShared", Tag.TAG_STRING);
				for (int i = 0; i < completed.size(); i++) {
					prog.completedSharedQuests.add(completed.getString(i));
				}
				if (pTag.contains("ActiveShared", Tag.TAG_STRING)) {
					prog.activeSharedQuestId = pTag.getString("ActiveShared");
				}
				prog.totemsCarved = pTag.getInt("TotemsCarved");
				CompoundTag campsTag = pTag.getCompound("Camps");
				for (String campKey : campsTag.getAllKeys()) {
					try {
						prog.campDailiesCompleted.put(UUID.fromString(campKey), campsTag.getInt(campKey));
					} catch (IllegalArgumentException ignored) {
					}
				}
				state.players.put(uuid, prog);
			} catch (IllegalArgumentException ignored) {
			}
		}
		return state;
	}

	@Override
	public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
		CompoundTag playersTag = new CompoundTag();
		for (Map.Entry<UUID, PlayerProgress> entry : this.players.entrySet()) {
			CompoundTag pTag = new CompoundTag();
			PlayerProgress prog = entry.getValue();

			ListTag completed = new ListTag();
			for (String qid : prog.completedSharedQuests) {
				completed.add(StringTag.valueOf(qid));
			}
			pTag.put("CompletedShared", completed);

			if (prog.activeSharedQuestId != null) {
				pTag.putString("ActiveShared", prog.activeSharedQuestId);
			}
			pTag.putInt("TotemsCarved", prog.totemsCarved);

			CompoundTag campsTag = new CompoundTag();
			for (Map.Entry<UUID, Integer> cEntry : prog.campDailiesCompleted.entrySet()) {
				campsTag.putInt(cEntry.getKey().toString(), cEntry.getValue());
			}
			pTag.put("Camps", campsTag);

			playersTag.put(entry.getKey().toString(), pTag);
		}
		tag.put("Players", playersTag);
		return tag;
	}
}
