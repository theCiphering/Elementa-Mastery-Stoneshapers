package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.effect.DeepFrostEffect;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
	public static final Holder<MobEffect> DEEP_FROST = Registry.registerForHolder(
			BuiltInRegistries.MOB_EFFECT,
			ElementalMasonry.id("deep_frost"),
			new DeepFrostEffect()
	);

	private ModEffects() {
	}

	public static void registerAll() {
		// Forces static class initialization and registration.
	}
}
