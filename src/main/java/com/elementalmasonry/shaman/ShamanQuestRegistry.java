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

	public static final String TEST_QUEST_ID = "test_quest";

	private static final Map<String, ShamanQuest> QUESTS = new LinkedHashMap<>();

	static {
		register(new ShamanQuest(
				TEST_QUEST_ID,
				"First Steps",
				"Hello, wanderer. I am a shaman of this camp. Unfortunately, I am incapable of training you, as you do not seem attuned to the elements... but maybe you could be?",
				"Carve an Uncarved Totem with a Knife",
				"Unlocks the next Shamanism Initiate trial",
				Category.SHARED_INTRO,
				null,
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
