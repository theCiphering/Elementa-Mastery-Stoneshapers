package com.elementalmasonry.shaman;

import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Duck interface implemented by Villager via VillagerMixin to store the Shaman Camp ID.
 */
public interface ShamanHolder {
	@Nullable
	UUID elementalMasonry$getShamanCampId();

	void elementalMasonry$setShamanCampId(@Nullable UUID campId);
}
