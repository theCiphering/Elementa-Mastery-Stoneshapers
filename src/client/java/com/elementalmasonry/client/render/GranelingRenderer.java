package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.GranelingModel;
import com.elementalmasonry.entity.GranelingEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class GranelingRenderer extends MobRenderer<GranelingEntity, GranelingModel> {
	private static final ResourceLocation[] TEXTURES = {
			ElementalMasonry.id("textures/entity/graneling_0.png"),
			ElementalMasonry.id("textures/entity/graneling_1.png"),
			ElementalMasonry.id("textures/entity/graneling_2.png")
	};
	private static final ResourceLocation GLOW_TEXTURE = ElementalMasonry.id("textures/entity/graneling_glow.png");
	private static final float CHICKEN_SCALE = 0.72f;

	public GranelingRenderer(EntityRendererProvider.Context context) {
		super(context, new GranelingModel(context.bakeLayer(ModModelLayers.GRANELING)), 0.34f);
		this.addLayer(new ElementalGlowLayer<>(this, GLOW_TEXTURE));
	}

	@Override
	protected void scale(GranelingEntity entity, PoseStack poseStack, float partialTick) {
		poseStack.scale(CHICKEN_SCALE, CHICKEN_SCALE, CHICKEN_SCALE);
	}

	@Override
	public ResourceLocation getTextureLocation(GranelingEntity entity) {
		return TEXTURES[Math.floorMod(entity.getVariant(), TEXTURES.length)];
	}
}
