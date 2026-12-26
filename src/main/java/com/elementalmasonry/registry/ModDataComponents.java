package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.infusion.ElementalFusion;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModDataComponents {
	public static final DataComponentType<ElementalFusion> ELEMENTAL_INFUSION = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			ElementalMasonry.id("elemental_infusion"),
			DataComponentType.<ElementalFusion>builder()
					.persistent(ElementalFusion.CODEC)
					.networkSynchronized(ElementalFusion.STREAM_CODEC)
					.build()
	);

	private ModDataComponents() {
	}

	public static void registerAll() {
	}
}
