package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.CobblerModel;
import com.elementalmasonry.entity.CobblerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CobblerRenderer extends MobRenderer<CobblerEntity, CobblerModel> {
	public static final ResourceLocation COBBLER_TEXTURE = ElementalMasonry.id("textures/entity/cobbler.png");
	public static final ResourceLocation COBBLER_GLOW = ElementalMasonry.id("textures/entity/cobbler_glow.png");
	public static final ResourceLocation SNOBBLER_TEXTURE = ElementalMasonry.id("textures/entity/snobbler.png");
	public static final ResourceLocation SNOBBLER_GLOW = ElementalMasonry.id("textures/entity/snobbler_glow.png");
	private static final float COMPACT_SCALE = 0.76f;

	private final ResourceLocation texture;

	public CobblerRenderer(EntityRendererProvider.Context context) {
		this(context, COBBLER_TEXTURE, COBBLER_GLOW);
	}

	public CobblerRenderer(EntityRendererProvider.Context context, ResourceLocation texture, ResourceLocation glowTexture) {
		super(context, new CobblerModel(context.bakeLayer(ModModelLayers.COBBLER)), 0.42f);
		this.texture = texture;
		this.addLayer(new ElementalGlowLayer<>(this, glowTexture));
		this.addLayer(new CobblerCollarLayer(this));
	}

	@Override
	protected void scale(CobblerEntity entity, PoseStack poseStack, float partialTick) {
		float scale = entity.isBaby() ? COMPACT_SCALE * 0.58f : COMPACT_SCALE;
		poseStack.scale(scale, scale, scale);
	}

	@Override
	public ResourceLocation getTextureLocation(CobblerEntity entity) {
		return this.texture;
	}
}
