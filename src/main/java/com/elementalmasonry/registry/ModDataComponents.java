package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.shaman.TotemElement;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;

public final class ModDataComponents {
	public static final DataComponentType<ElementalFusion> ELEMENTAL_INFUSION = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			ElementalMasonry.id("elemental_infusion"),
			DataComponentType.<ElementalFusion>builder()
					.persistent(ElementalFusion.CODEC)
					.networkSynchronized(ElementalFusion.STREAM_CODEC)
					.build()
	);

	public static final DataComponentType<TotemElement> TOTEM_ELEMENT = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			ElementalMasonry.id("totem_element"),
			DataComponentType.<TotemElement>builder()
					.persistent(TotemElement.CODEC)
					.networkSynchronized(TotemElement.STREAM_CODEC)
					.build()
	);

	public static final DataComponentType<Integer> TOTEM_TICKS = Registry.register(
			BuiltInRegistries.DATA_COMPONENT_TYPE,
			ElementalMasonry.id("totem_ticks"),
			DataComponentType.<Integer>builder()
					.persistent(Codec.INT)
					.networkSynchronized(ByteBufCodecs.VAR_INT)
					.build()
	);

	private ModDataComponents() {
	}

	public static void registerAll() {
	}
}
