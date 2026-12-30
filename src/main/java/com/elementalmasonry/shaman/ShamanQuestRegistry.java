package com.elementalmasonry.shaman;

import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Central registry for Shaman Elder quests.
 * Easy to extend: add entries to SHARED_INTRO or CAMP_DAILIES without touching UI/networking code.
 */
public final class ShamanQuestRegistry {
	public enum Category {
		SHARED_INTRO,
		CAMP_DAILY
	}

	public record ShamanQuest(
			String id,
			String title,
			String lore,
			String objectiveText,
			String rewardText,
			Category category,
			@Nullable String prerequisiteId,
			int targetCount
	) {
	}

	public static final String INTRO_CRAFT_TOTEM = "intro_craft_totem";
	public static final String INTRO_CARVE_TOTEM = "intro_carve_totem";
	public static final String INTRO_PRESENT_TOTEM = "intro_present_totem";
	public static final String INTRO_FILLED_GEODE = "intro_filled_geode";
	public static final String INTRO_FUSE_TOTEM = "intro_fuse_totem";

	private static final Map<String, ShamanQuest> QUESTS = new LinkedHashMap<>();

	static {
		register(new ShamanQuest(
				INTRO_CRAFT_TOTEM,
				"Empty Vessel",
				"Hello, wanderer. Before you can channel the earth, you must shape a vessel for it. Craft an Empty Totem and keep it on you.",
				"Craft an Empty Totem (have in inventory)",
				"Carving Knife",
				Category.SHARED_INTRO,
				null,
				1
		));
		register(new ShamanQuest(
				INTRO_CARVE_TOTEM,
				"Shaping the Totem",
				"Now craft an Uncarved Totem, place it in the world, and use your Carving Knife to awaken its form as an unpowered Shaman Totem.",
				"Place and carve an Uncarved Totem with a Knife",
				"Unlocks the next Initiate trial",
				Category.SHARED_INTRO,
				INTRO_CRAFT_TOTEM,
				1
		));
		register(new ShamanQuest(
				INTRO_PRESENT_TOTEM,
				"Return with Totem",
				"A fine carving. Pick up your unpowered Shaman Totem and bring it back to me so we may prepare the next step.",
				"Have an unpowered Shaman Totem in your inventory",
				"5x Crude Hollow Geode",
				Category.SHARED_INTRO,
				INTRO_CARVE_TOTEM,
				1
		));
		register(new ShamanQuest(
				INTRO_FILLED_GEODE,
				"Living Resonance",
				"Use a Geode Filler to imbue one of those Crude Hollow Geodes with a Living Elemental shard. Return here holding the filled geode in your hand.",
				"Hold any basic Filled Geode in your hand",
				"Elder summons a matching Living Elemental",
				Category.SHARED_INTRO,
				INTRO_PRESENT_TOTEM,
				1
		));
		register(new ShamanQuest(
				INTRO_FUSE_TOTEM,
				"The First Bond",
				"Place your Shaman Totem nearby and use your Filled Geode to compel the summoned Living-rank Elemental into it. Unite them to become an official Shaman.",
				"Fuse a Shaman Totem with a Living-rank Elemental",
				"Unlocks Camp Dailies & Camp Vendors",
				Category.SHARED_INTRO,
				INTRO_FILLED_GEODE,
				1
		));
	}

	private ShamanQuestRegistry() {
	}

	private static void register(ShamanQuest quest) {
		QUESTS.put(quest.id(), quest);
	}

	@Nullable
	public static ShamanQuest get(String id) {
		return QUESTS.get(id);
	}

	public static List<ShamanQuest> getByCategory(Category category) {
		return QUESTS.values().stream()
				.filter(q -> q.category() == category)
				.toList();
	}

	public static Map<String, ShamanQuest> all() {
		return Collections.unmodifiableMap(QUESTS);
	}
}
