package com.elementalmasonry;

import com.elementalmasonry.entity.SandstoneSentinelEntity;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModEffects;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.registry.ModMenuTypes;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.world.GraniteVibrationHandler;
import com.elementalmasonry.world.ModWorldGen;
import com.elementalmasonry.world.PhalanxPillarSavedData;
import com.elementalmasonry.world.TestingRoomBuilder;
import com.elementalmasonry.world.VillagePoolInjector;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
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
		ModVillagers.registerAll();
		ModBlockEntities.registerAll();
		ModMenuTypes.registerAll();
		ModItems.registerAll();
		ModNetworking.register();
		ModToolEffects.registerCallbacks();
		GraniteVibrationHandler.register();
		PhalanxPillarSavedData.registerBreakCallback();
		ModWorldGen.registerSpawns();
		VillagePoolInjector.register();
		TestingRoomBuilder.register();
		UseItemCallback.EVENT.register((player, level, hand) -> {
			ItemStack held = player.getItemInHand(hand);
			if (player.isShiftKeyDown() && held.isEmpty()
					&& player.getFirstPassenger() instanceof SandstoneSentinelEntity sentinel) {
				if (!level.isClientSide) {
					sentinel.stopRiding();
					sentinel.moveTo(player.getX(), player.getY() + 0.1, player.getZ(), player.getYRot(), 0.0f);
					sentinel.playSound(SoundEvents.SAND_PLACE, 0.8f, 0.9f);
				}
				return InteractionResultHolder.sidedSuccess(held, level.isClientSide);
			}
			return InteractionResultHolder.pass(held);
		});
		LOGGER.info("Initializing Elemental Mastery: Stone!");
	}

	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
