package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.EmberstoneElementalModel;
import com.elementalmasonry.entity.EmberstoneElementalEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class EmberstoneElementalRenderer extends MobRenderer<EmberstoneElementalEntity, EmberstoneElementalModel> {
	private static final ResourceLocation TEXTURE = ElementalMasonry.id("textures/entity/emberstone_elemental.png");
	private static final ResourceLocation GLOW_TEXTURE = ElementalMasonry.id("textures/entity/emberstone_elemental_glow.png");

	public EmberstoneElementalRenderer(EntityRendererProvider.Context context) {
		super(context, new EmberstoneElementalModel(context.bakeLayer(ModModelLayers.EMBERSTONE_ELEMENTAL)), 1.2f);
		this.addLayer(new ElementalGlowLayer<>(this, GLOW_TEXTURE));
	}

	@Override
	protected void scale(EmberstoneElementalEntity entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTickTime) {
		poseStack.scale(1.45f, 1.45f, 1.45f);
	}

	@Override
	public ResourceLocation getTextureLocation(EmberstoneElementalEntity entity) {
		return TEXTURE;
	}
}
