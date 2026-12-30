package com.elementalmasonry.client;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.CobblerModel;
import com.elementalmasonry.client.model.EmberstoneElementalModel;
import com.elementalmasonry.client.model.GranelingModel;
import com.elementalmasonry.client.model.LivingAerolithModel;
import com.elementalmasonry.client.model.LivingDripstoneModel;
import com.elementalmasonry.client.model.LivingPhalanxModel;
import com.elementalmasonry.client.render.LivingAerolithRenderer;
import com.elementalmasonry.client.render.LivingDripstoneRenderer;
import com.elementalmasonry.client.render.LivingPhalanxRenderer;
import com.elementalmasonry.client.model.SandstoneSentinelModel;
import com.elementalmasonry.client.model.ShamanAccessoriesModel;
import com.elementalmasonry.client.model.StoneshaperMerchantPackModel;
import com.elementalmasonry.client.model.TaigastoneElementalModel;
import com.elementalmasonry.client.render.BonfireRenderer;
import com.elementalmasonry.client.render.CobblerRenderer;
import com.elementalmasonry.client.render.EmberstoneElementalRenderer;
import com.elementalmasonry.client.render.GeodeFillerRenderer;
import com.elementalmasonry.client.render.GranelingRenderer;
import com.elementalmasonry.client.render.ModModelLayers;
import com.elementalmasonry.client.render.SandstoneSentinelRenderer;
import com.elementalmasonry.client.render.ShamanAccessoriesLayer;
import com.elementalmasonry.client.render.StoneshaperMerchantPackLayer;
import com.elementalmasonry.client.render.StoneshapingFurnaceRenderer;
import com.elementalmasonry.client.render.TaigastoneElementalRenderer;
import com.elementalmasonry.client.screen.StoneshapingFurnaceScreen;
import com.elementalmasonry.client.screen.ShamanTrialsScreen;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModBlockEntities;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModDataComponents;
import com.elementalmasonry.registry.ModEntities;
import com.elementalmasonry.registry.ModMenuTypes;
import com.elementalmasonry.shaman.TotemElement;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import com.elementalmasonry.client.renderer.ThrownSandRodRenderer;
import com.elementalmasonry.client.renderer.LivingCinderRenderer;
import com.elementalmasonry.client.model.LivingCinderModel;
import com.elementalmasonry.client.renderer.RagingMagmaRenderer;
import com.elementalmasonry.client.model.RagingMagmaModel;
import com.elementalmasonry.client.renderer.RagingGargoyleRenderer;
import com.elementalmasonry.client.model.RagingGargoyleModel;
import com.elementalmasonry.client.renderer.RagingWallRenderer;
import com.elementalmasonry.client.model.RagingWallModel;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.VillagerRenderer;
import net.minecraft.client.renderer.entity.ZombieVillagerRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ElementalMasonryClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.GRANELING, GranelingModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.SANDSTONE_SENTINEL, SandstoneSentinelModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.COBBLER, CobblerModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.EMBERSTONE_ELEMENTAL, EmberstoneElementalModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.TAIGASTONE_ELEMENTAL, TaigastoneElementalModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.SHAMAN_ACCESSORIES, ShamanAccessoriesModel::createBodyLayer);
		EntityModelLayerRegistry.registerModelLayer(ModModelLayers.STONESHAPER_MERCHANT_PACK, StoneshaperMerchantPackModel::createBodyLayer);

		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			if (entityRenderer instanceof VillagerRenderer villagerRenderer) {
				registrationHelper.register(new ShamanAccessoriesLayer<>(villagerRenderer, context.getModelSet()));
				registrationHelper.register(new StoneshaperMerchantPackLayer<>(villagerRenderer, context.getModelSet()));
			} else if (entityRenderer instanceof ZombieVillagerRenderer zombieVillagerRenderer) {
				registrationHelper.register(new ShamanAccessoriesLayer<>(zombieVillagerRenderer, context.getModelSet()));
				registrationHelper.register(new StoneshaperMerchantPackLayer<>(zombieVillagerRenderer, context.getModelSet()));
			}
		});

		EntityRendererRegistry.register(ModEntities.LIVING_AEROLITH, LivingAerolithRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				ModModelLayers.LIVING_AEROLITH, LivingAerolithModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.LIVING_DRIPSTONE, LivingDripstoneRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				ModModelLayers.LIVING_DRIPSTONE, LivingDripstoneModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.LIVING_PHALANX, LivingPhalanxRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				ModModelLayers.LIVING_PHALANX, LivingPhalanxModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.GRANELING, GranelingRenderer::new);
		EntityRendererRegistry.register(ModEntities.SANDSTONE_SENTINEL, SandstoneSentinelRenderer::new);
		EntityRendererRegistry.register(ModEntities.COBBLER, CobblerRenderer::new);
		EntityRendererRegistry.register(ModEntities.SNOBBLER,
				ctx -> new CobblerRenderer(ctx, CobblerRenderer.SNOBBLER_TEXTURE, CobblerRenderer.SNOBBLER_GLOW));
		EntityRendererRegistry.register(ModEntities.EMBERSTONE_ELEMENTAL, EmberstoneElementalRenderer::new);
		EntityRendererRegistry.register(ModEntities.TAIGASTONE_ELEMENTAL, TaigastoneElementalRenderer::new);
		EntityRendererRegistry.register(ModEntities.THROWN_ROCK, ctx -> new ThrownItemRenderer<>(ctx, 1.85f, false));
		EntityRendererRegistry.register(ModEntities.THROWN_SAND_ROD, ThrownSandRodRenderer::new);
		EntityRendererRegistry.register(ModEntities.LIVING_CINDER, LivingCinderRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				LivingCinderRenderer.LAYER, LivingCinderModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.RAGING_MAGMA, RagingMagmaRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				RagingMagmaRenderer.LAYER, RagingMagmaModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.RAGING_GARGOYLE, RagingGargoyleRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				RagingGargoyleRenderer.LAYER, RagingGargoyleModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.RAGING_WALL, RagingWallRenderer::new);
		net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry.registerModelLayer(
				RagingWallRenderer.LAYER, RagingWallModel::createBodyLayer);
		EntityRendererRegistry.register(ModEntities.THROWN_MAGMA_ORB, ctx -> new ThrownItemRenderer<>(ctx, 1.5f, true));

		BlockRenderLayerMap.INSTANCE.putBlocks(
				RenderType.cutout(),
				ModBlocks.STONESHAPING_FURNACE_BASE,
				ModBlocks.STONESHAPING_CHIMNEY
		);

		MenuScreens.register(ModMenuTypes.STONESHAPING_FURNACE, StoneshapingFurnaceScreen::new);
		BlockEntityRenderers.register(ModBlockEntities.STONESHAPING_FURNACE, StoneshapingFurnaceRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.GEODE_FILLER, GeodeFillerRenderer::new);
		BlockEntityRenderers.register(ModBlockEntities.BONFIRE, BonfireRenderer::new);

		ClientPlayNetworking.registerGlobalReceiver(ModNetworking.OpenShamanTrialsPayload.TYPE, (payload, context) ->
				context.client().execute(() -> {
					if (context.client().screen instanceof ShamanTrialsScreen screen) {
						screen.updateData(payload);
					} else {
						context.client().setScreen(new ShamanTrialsScreen(payload));
					}
				}));

		for (Item tool : new Item[]{
				Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE,
				Items.GOLDEN_SWORD, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE
		}) {
			ItemProperties.register(tool, ElementalMasonry.id("infusion"),
					(stack, level, entity, seed) -> ModToolEffects.getInfusion(stack).getModelPredicate());
		}

		ItemProperties.register(ModBlocks.SHAMAN_TOTEM.asItem(), ElementalMasonry.id("totem_element"),
				(stack, level, entity, seed) ->
						stack.getOrDefault(ModDataComponents.TOTEM_ELEMENT, TotemElement.NONE).ordinal() * 0.1f);

		ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipFlag, lines) -> {
			ElementalFusion fusion = ModToolEffects.getInfusion(stack);
			if (fusion != ElementalFusion.NONE) {
				lines.add(Component.literal("Infusion: ").withStyle(ChatFormatting.GRAY)
						.append(fusion.getBadgeComponent()));
			}
			TotemElement totemElement = stack.getOrDefault(ModDataComponents.TOTEM_ELEMENT, TotemElement.NONE);
			if (totemElement != TotemElement.NONE) {
				int ticks = stack.getOrDefault(ModDataComponents.TOTEM_TICKS, 0);
				lines.add(Component.literal("Attuned: ").withStyle(ChatFormatting.GRAY)
						.append(totemElement.formattedName()));
				if (ticks > 0) {
					lines.add(Component.literal("Duration: " + TotemElement.formatDuration(ticks))
							.withStyle(ChatFormatting.DARK_GRAY));
				}
			}
		});
	}
}
