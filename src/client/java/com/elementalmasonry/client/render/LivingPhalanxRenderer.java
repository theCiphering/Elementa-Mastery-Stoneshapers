package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.LivingPhalanxModel;
import com.elementalmasonry.entity.LivingPhalanxEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LivingPhalanxRenderer extends MobRenderer<LivingPhalanxEntity, LivingPhalanxModel> {
	private static final ResourceLocation TEX_STONE =
			ElementalMasonry.id("textures/entity/living_phalanx_stone.png");
	private static final ResourceLocation TEX_COBBLE =
			ElementalMasonry.id("textures/entity/living_phalanx_cobblestone.png");
	private static final ResourceLocation TEX_MOSSY =
			ElementalMasonry.id("textures/entity/living_phalanx_mossy.png");

	public LivingPhalanxRenderer(EntityRendererProvider.Context context) {
		super(context, new LivingPhalanxModel(context.bakeLayer(ModModelLayers.LIVING_PHALANX)), 0.35f);
	}

	@Override
	protected void scale(LivingPhalanxEntity entity, PoseStack poseStack, float partialTickTime) {
		float s = entity.isLeader() ? 1.18f : 0.85f;
		poseStack.scale(s, s, s);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingPhalanxEntity entity) {
		return switch (entity.getVariant()) {
			case COBBLESTONE -> TEX_COBBLE;
			case MOSSY_COBBLESTONE -> TEX_MOSSY;
			default -> TEX_STONE;
		};
	}
}
