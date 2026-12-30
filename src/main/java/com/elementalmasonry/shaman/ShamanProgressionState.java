package com.elementalmasonry.shaman;

import com.elementalmasonry.item.FilledGeodeItem;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.registry.ModVillagers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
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
		public int totemsFused = 0;
		public boolean completedBasicGeodeTrial = false;
		public final Map<UUID, Integer> campDailiesCompleted = new HashMap<>();
		public final Map<UUID, Integer> campStandingPoints = new HashMap<>();

		public int getCampDailies(UUID campId) {
			return this.campDailiesCompleted.getOrDefault(campId, 0);
		}

		public int getCampStanding(UUID campId) {
			return this.campStandingPoints.getOrDefault(campId, this.getCampDailies(campId));
		}

		public int getCampRank(UUID campId) {
			int pts = getCampStanding(campId);
			if (pts >= 16) return 3;
			if (pts >= 8) return 2;
			return 1;
		}

		/**
		 * Returns 0..100 progress toward the next Camp Rank.
		 * Rank I -> II requires 8 points (Intro = 4 pts = 50%, plus 4 Rank I dailies = 100%).
		 * Rank II -> III requires 8 more points (8..16).
		 */
		public int getCampRankProgressPercent(UUID campId) {
			int pts = getCampStanding(campId);
			if (pts >= 16) return 100;
			int intoTier = pts % 8;
			return (intoTier * 100) / 8;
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

	public boolean hasCompletedIntro(UUID playerUuid) {
		return getOrCreate(playerUuid).completedSharedQuests.contains(ShamanQuestRegistry.INTRO_FUSE_TOTEM);
	}

	public void recordTotemCarved(UUID playerUuid) {
		PlayerProgress progress = getOrCreate(playerUuid);
		progress.totemsCarved++;
		this.setDirty();
	}

	public void recordTotemFused(UUID playerUuid) {
		PlayerProgress progress = getOrCreate(playerUuid);
		progress.totemsFused++;
		this.setDirty();
	}

	public int getQuestProgress(ServerPlayer player, ShamanQuestRegistry.ShamanQuest quest) {
		PlayerProgress progress = getOrCreate(player.getUUID());
		return switch (quest.id()) {
			case ShamanQuestRegistry.INTRO_CRAFT_TOTEM ->
					hasItem(player, ModItems.EMPTY_TOTEM) ? 1 : 0;
			case ShamanQuestRegistry.INTRO_CARVE_TOTEM ->
					Math.min(quest.targetCount(), progress.totemsCarved);
			case ShamanQuestRegistry.INTRO_PRESENT_TOTEM ->
					hasUnpoweredShamanTotem(player) ? 1 : 0;
			case ShamanQuestRegistry.INTRO_FILLED_GEODE ->
					getHeldBasicFilledGeode(player) != null ? 1 : 0;
			case ShamanQuestRegistry.INTRO_FUSE_TOTEM ->
					(progress.completedBasicGeodeTrial && progress.totemsFused >= 1) ? 1 : 0;
			default -> 0;
		};
	}

	private static boolean hasItem(ServerPlayer player, Item item) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			if (player.getInventory().getItem(i).is(item)) {
				return true;
			}
		}
		return false;
	}

	private static boolean hasUnpoweredShamanTotem(ServerPlayer player) {
		Item totemItem = ModBlocks.SHAMAN_TOTEM.asItem();
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(totemItem)
					&& stack.getOrDefault(ModDataComponents.TOTEM_ELEMENT, TotemElement.NONE) == TotemElement.NONE) {
				return true;
			}
		}
		return false;
	}

	@Nullable
	private static ItemStack getHeldBasicFilledGeode(ServerPlayer player) {
		ItemStack main = player.getMainHandItem();
		if (isBasicFilledGeode(main)) {
			return main;
		}
		ItemStack off = player.getOffhandItem();
		if (isBasicFilledGeode(off)) {
			return off;
		}
		return null;
	}

	private static boolean isBasicFilledGeode(ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof FilledGeodeItem;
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

	public boolean completeQuest(ServerPlayer player, String questId, @Nullable UUID campId) {
		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(questId);
		if (quest == null) return false;
		UUID playerUuid = player.getUUID();
		PlayerProgress progress = getOrCreate(playerUuid);
		if (progress.completedSharedQuests.contains(questId) || !isQuestUnlocked(playerUuid, quest)) {
			return false;
		}
		if (getQuestProgress(player, quest) < quest.targetCount()) {
			return false;
		}
		if (quest.category() == ShamanQuestRegistry.Category.SHARED_INTRO) {
			if (!grantIntroCompletionReward(player, questId, progress)) {
				return false;
			}
			progress.completedSharedQuests.add(questId);
			if (questId.equals(progress.activeSharedQuestId)) {
				progress.activeSharedQuestId = null;
			}
			if (ShamanQuestRegistry.INTRO_FUSE_TOTEM.equals(questId) && campId != null) {
				// Completing the initiate chain grants 50% (4/8 points) toward Camp Rank II in this camp
				progress.campStandingPoints.merge(campId, 4, Integer::sum);
			}
		} else if (campId != null) {
			progress.campDailiesCompleted.merge(campId, 1, Integer::sum);
			progress.campStandingPoints.merge(campId, 1, Integer::sum);
		}
		this.setDirty();
		return true;
	}

	private static boolean grantIntroCompletionReward(ServerPlayer player, String questId, PlayerProgress progress) {
		switch (questId) {
			case ShamanQuestRegistry.INTRO_CRAFT_TOTEM -> giveOrDrop(player, new ItemStack(ModItems.CARVING_KNIFE, 1));
			case ShamanQuestRegistry.INTRO_PRESENT_TOTEM -> giveOrDrop(player, new ItemStack(ModItems.CRUDE_HOLLOW_GEODE, 5));
			case ShamanQuestRegistry.INTRO_FILLED_GEODE -> {
				ItemStack heldGeode = getHeldBasicFilledGeode(player);
				if (heldGeode == null) {
					return false;
				}
				progress.completedBasicGeodeTrial = true;
				spawnCinematicElemental(player, heldGeode);
			}
			case ShamanQuestRegistry.INTRO_FUSE_TOTEM -> {
				player.sendSystemMessage(
						Component.literal("[Shaman Elder] You are now an official Shaman of the Stone! Camp Dailies and Camp Vendors are now open to you.")
								.withStyle(ChatFormatting.AQUA)
				);
				if (player.level() instanceof ServerLevel serverLevel) {
					serverLevel.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 0.9f, 1.0f);
				}
			}
			default -> {
			}
		}
		return true;
	}

	private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.drop(stack, false);
		}
	}

	private static void spawnCinematicElemental(ServerPlayer player, ItemStack heldGeode) {
		if (!(player.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		EntityType<? extends Mob> entityType = resolveElementalType(heldGeode);
		if (entityType == null) {
			return;
		}

		// Find the nearest Shaman Elder to anchor the cinematic summon
		AABB searchBox = player.getBoundingBox().inflate(12.0);
		List<Villager> shamans = serverLevel.getEntitiesOfClass(
				Villager.class,
				searchBox,
				v -> v.getVillagerData().getProfession() == ModVillagers.SHAMAN
		);
		Villager elder = shamans.stream()
				.min(Comparator.comparingDouble(v -> v.distanceToSqr(player)))
				.orElse(null);

		Vec3 spawnPos;
		if (elder != null) {
			Vec3 mid = elder.position().lerp(player.position(), 0.5);
			spawnPos = new Vec3(mid.x, Math.max(elder.getY(), player.getY()) + 0.25, mid.z);
		} else {
			Vec3 forward = player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
			spawnPos = player.position().add(forward.scale(2.0)).add(0, 0.25, 0);
		}

		BlockPos blockPos = BlockPos.containing(spawnPos);
		Mob spawned = entityType.create(serverLevel, null, blockPos, MobSpawnType.TRIGGERED, true, false);
		if (spawned == null) {
			return;
		}
		spawned.moveTo(spawnPos.x, spawnPos.y, spawnPos.z, player.getYRot() + 180.0f, 0.0f);
		spawned.setPersistenceRequired();
		serverLevel.addFreshEntity(spawned);

		serverLevel.sendParticles(ParticleTypes.END_ROD, spawnPos.x, spawnPos.y + 0.7, spawnPos.z, 28, 0.45, 0.55, 0.45, 0.06);
		serverLevel.sendParticles(ParticleTypes.ENCHANT, spawnPos.x, spawnPos.y + 0.8, spawnPos.z, 35, 0.5, 0.6, 0.5, 0.4);
		serverLevel.sendParticles(ParticleTypes.CLOUD, spawnPos.x, spawnPos.y + 0.2, spawnPos.z, 12, 0.4, 0.15, 0.4, 0.03);
		serverLevel.playSound(null, blockPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.2f, 0.85f);
		serverLevel.playSound(null, blockPos, SoundEvents.EVOKER_CAST_SPELL, SoundSource.NEUTRAL, 0.8f, 1.15f);

		player.sendSystemMessage(
				Component.literal("[Shaman Elder] Behold the spirit within your geode! Place your Shaman Totem and bind this Living Elemental to it.")
						.withStyle(ChatFormatting.GOLD)
		);
	}

	@Nullable
	private static EntityType<? extends Mob> resolveElementalType(ItemStack geode) {
		if (geode.is(ModItems.GRANITE_GEODE)) return ModEntities.GRANELING;
		if (geode.is(ModItems.SAND_GEODE)) return ModEntities.SANDSTONE_SENTINEL;
		if (geode.is(ModItems.CINDER_GEODE)) return ModEntities.LIVING_CINDER;
		if (geode.is(ModItems.AEROLITH_GEODE)) return ModEntities.LIVING_AEROLITH;
		if (geode.is(ModItems.DRIPSTONE_GEODE)) return ModEntities.LIVING_DRIPSTONE;
		if (geode.is(ModItems.PHALANX_GEODE)) return ModEntities.LIVING_PHALANX;
		return null;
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
				prog.totemsFused = pTag.getInt("TotemsFused");
				prog.completedBasicGeodeTrial = pTag.getBoolean("CompletedBasicGeodeTrial");
				CompoundTag campsTag = pTag.getCompound("Camps");
				for (String campKey : campsTag.getAllKeys()) {
					try {
						prog.campDailiesCompleted.put(UUID.fromString(campKey), campsTag.getInt(campKey));
					} catch (IllegalArgumentException ignored) {
					}
				}
				CompoundTag standingTag = pTag.getCompound("CampStanding");
				for (String campKey : standingTag.getAllKeys()) {
					try {
						prog.campStandingPoints.put(UUID.fromString(campKey), standingTag.getInt(campKey));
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
			pTag.putInt("TotemsFused", prog.totemsFused);
			pTag.putBoolean("CompletedBasicGeodeTrial", prog.completedBasicGeodeTrial);

			CompoundTag campsTag = new CompoundTag();
			for (Map.Entry<UUID, Integer> cEntry : prog.campDailiesCompleted.entrySet()) {
				campsTag.putInt(cEntry.getKey().toString(), cEntry.getValue());
			}
			pTag.put("Camps", campsTag);

			CompoundTag standingTag = new CompoundTag();
			for (Map.Entry<UUID, Integer> sEntry : prog.campStandingPoints.entrySet()) {
				standingTag.putInt(sEntry.getKey().toString(), sEntry.getValue());
			}
			pTag.put("CampStanding", standingTag);

			playersTag.put(entry.getKey().toString(), pTag);
		}
		tag.put("Players", playersTag);
		return tag;
	}
}
