package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.RagingMagmaModel;
import com.elementalmasonry.entity.RagingMagmaEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RagingMagmaRenderer extends MobRenderer<RagingMagmaEntity, RagingMagmaModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(ElementalMasonry.MOD_ID, "raging_magma"), "main");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/raging_magma.png");

	public RagingMagmaRenderer(EntityRendererProvider.Context context) {
		super(context, new RagingMagmaModel(context.bakeLayer(LAYER)), 0.7f);
	}

	@Override
	public ResourceLocation getTextureLocation(RagingMagmaEntity entity) {
		return TEXTURE;
	}
}
