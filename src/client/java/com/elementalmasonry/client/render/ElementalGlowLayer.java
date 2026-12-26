package com.elementalmasonry.client.render;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class ElementalGlowLayer<T extends Entity, M extends EntityModel<T>> extends EyesLayer<T, M> {
	private final RenderType renderType;

	public ElementalGlowLayer(RenderLayerParent<T, M> renderer, ResourceLocation glowTexture) {
		super(renderer);
		this.renderType = RenderType.eyes(glowTexture);
	}

	@Override
	public RenderType renderType() {
		return this.renderType;
	}
}
