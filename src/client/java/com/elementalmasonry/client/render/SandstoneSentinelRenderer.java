package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.SandstoneSentinelModel;
import com.elementalmasonry.entity.SandstoneSentinelEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class SandstoneSentinelRenderer extends MobRenderer<SandstoneSentinelEntity, SandstoneSentinelModel> {
	private static final ResourceLocation TEXTURE = ElementalMasonry.id("textures/entity/sandstone_sentinel.png");
	private static final ResourceLocation GLOW_TEXTURE = ElementalMasonry.id("textures/entity/sandstone_sentinel_glow.png");

	public SandstoneSentinelRenderer(EntityRendererProvider.Context context) {
		super(context, new SandstoneSentinelModel(context.bakeLayer(ModModelLayers.SANDSTONE_SENTINEL)), 0.5f);
		this.addLayer(new ElementalGlowLayer<>(this, GLOW_TEXTURE));
	}

	@Override
	public ResourceLocation getTextureLocation(SandstoneSentinelEntity entity) {
		return TEXTURE;
	}
}
