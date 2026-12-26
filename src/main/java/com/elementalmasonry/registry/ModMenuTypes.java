package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.menu.StoneshapingFurnaceMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class ModMenuTypes {
	public static final MenuType<StoneshapingFurnaceMenu> STONESHAPING_FURNACE = Registry.register(
			BuiltInRegistries.MENU,
			ElementalMasonry.id("stoneshaping_furnace"),
			new MenuType<>(StoneshapingFurnaceMenu::new, FeatureFlags.VANILLA_SET)
	);

	private ModMenuTypes() {
	}

	public static void registerAll() {
	}
}
