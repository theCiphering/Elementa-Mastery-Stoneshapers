package com.elementalmasonry.shaman;

import net.minecraft.core.BlockPos;

/**
 * Implemented by Living Elementals (Graneling, Living Cinder, Sandstone Sentinel) so a Filled Geode
 * can compel them to approach and unite with a player's placed Shaman Totem.
 */
public interface TotemBindable {
	void elementalMasonry$compelToTotem(BlockPos totemPos, TotemElement targetElement);
}
