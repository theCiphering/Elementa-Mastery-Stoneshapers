package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.TaigastoneElementalModel;
import com.elementalmasonry.entity.TaigastoneElementalEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class TaigastoneElementalRenderer extends MobRenderer<TaigastoneElementalEntity, TaigastoneElementalModel> {
	private static final ResourceLocation TEXTURE = ElementalMasonry.id("textures/entity/taigastone_elemental.png");
	private static final ResourceLocation GLOW_TEXTURE = ElementalMasonry.id("textures/entity/taigastone_elemental_glow.png");

	public TaigastoneElementalRenderer(EntityRendererProvider.Context context) {
		super(context, new TaigastoneElementalModel(context.bakeLayer(ModModelLayers.TAIGASTONE_ELEMENTAL)), 1.15f);
		this.addLayer(new ElementalGlowLayer<>(this, GLOW_TEXTURE));
	}

	@Override
	protected void scale(TaigastoneElementalEntity entity, com.mojang.blaze3d.vertex.PoseStack poseStack, float partialTickTime) {
		poseStack.scale(1.45f, 1.45f, 1.45f);
	}

	@Override
	public ResourceLocation getTextureLocation(TaigastoneElementalEntity entity) {
		return TEXTURE;
	}
}
