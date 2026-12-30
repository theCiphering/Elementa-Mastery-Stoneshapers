package com.elementalmasonry.shaman;

import net.minecraft.core.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Duck interface implemented by Villager via VillagerMixin to store Shaman Camp ID and camp AI anchors.
 */
public interface ShamanHolder {
	@Nullable
	UUID elementalMasonry$getShamanCampId();

	void elementalMasonry$setShamanCampId(@Nullable UUID campId);

	@Nullable
	BlockPos elementalMasonry$getCampHomePos();

	void elementalMasonry$setCampHomePos(@Nullable BlockPos pos);

	@Nullable
	BlockPos elementalMasonry$getCampSecondaryPos();

	void elementalMasonry$setCampSecondaryPos(@Nullable BlockPos pos);

	@Nullable
	BlockPos elementalMasonry$getCampCenterPos();

	void elementalMasonry$setCampCenterPos(@Nullable BlockPos pos);
}
