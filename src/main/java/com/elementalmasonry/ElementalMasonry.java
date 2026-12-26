package com.elementalmasonry;

import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModEffects;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.registry.ModMenuTypes;
import com.elementalmasonry.world.GraniteVibrationHandler;
import com.elementalmasonry.world.ModWorldGen;
import com.elementalmasonry.world.TestingRoomBuilder;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ElementalMasonry implements ModInitializer {
	public static final String MOD_ID = "elemental_masonry";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ModDataComponents.registerAll();
		ModEffects.registerAll();
		ModEntities.registerAll();
		ModBlocks.registerAll();
		ModBlockEntities.registerAll();
		ModMenuTypes.registerAll();
		ModItems.registerAll();
		ModNetworking.register();
		ModToolEffects.registerCallbacks();
		GraniteVibrationHandler.register();
		ModWorldGen.registerSpawns();
		TestingRoomBuilder.register();
		LOGGER.info("Initializing Elemental Masonry!");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
