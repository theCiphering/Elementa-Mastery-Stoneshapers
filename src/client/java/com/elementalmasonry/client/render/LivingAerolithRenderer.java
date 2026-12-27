package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.LivingAerolithModel;
import com.elementalmasonry.entity.LivingAerolithEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LivingAerolithRenderer extends MobRenderer<LivingAerolithEntity, LivingAerolithModel> {
	private static final ResourceLocation TEXTURE =
			ElementalMasonry.id("textures/entity/living_aerolith.png");

	public LivingAerolithRenderer(EntityRendererProvider.Context context) {
		super(context, new LivingAerolithModel(context.bakeLayer(ModModelLayers.LIVING_AEROLITH)), 0.3f);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingAerolithEntity entity) {
		return TEXTURE;
	}
}
