package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.LivingCinderModel;
import com.elementalmasonry.entity.LivingCinderEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class LivingCinderRenderer extends MobRenderer<LivingCinderEntity, LivingCinderModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(ElementalMasonry.MOD_ID, "living_cinder"), "main");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/living_cinder.png");

	public LivingCinderRenderer(EntityRendererProvider.Context context) {
		super(context, new LivingCinderModel(context.bakeLayer(LAYER)), 0.35f);
	}

	@Override
	public ResourceLocation getTextureLocation(LivingCinderEntity entity) {
		return TEXTURE;
	}
}
