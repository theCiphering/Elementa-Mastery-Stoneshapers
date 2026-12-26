package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.RagingWallModel;
import com.elementalmasonry.entity.RagingWallEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RagingWallRenderer extends MobRenderer<RagingWallEntity, RagingWallModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(ElementalMasonry.MOD_ID, "raging_wall"), "main");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/raging_wall.png");

	public RagingWallRenderer(EntityRendererProvider.Context context) {
		super(context, new RagingWallModel(context.bakeLayer(LAYER)), 0.9f);
	}

	@Override
	public ResourceLocation getTextureLocation(RagingWallEntity entity) {
		return TEXTURE;
	}
}
