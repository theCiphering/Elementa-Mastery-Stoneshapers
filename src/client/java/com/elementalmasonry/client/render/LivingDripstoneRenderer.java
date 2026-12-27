package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.LivingDripstoneModel;
import com.elementalmasonry.entity.LivingDripstoneEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LivingDripstoneRenderer extends MobRenderer<LivingDripstoneEntity, LivingDripstoneModel> {
	private static final ResourceLocation TEXTURE =
			ElementalMasonry.id("textures/entity/living_dripstone.png");

	public LivingDripstoneRenderer(EntityRendererProvider.Context context) {
		super(context, new LivingDripstoneModel(context.bakeLayer(ModModelLayers.LIVING_DRIPSTONE)), 0.35f);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingDripstoneEntity entity) {
		return TEXTURE;
	}
}
