package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.RagingRelicModel;
import com.elementalmasonry.entity.RagingRelicEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RagingRelicRenderer extends MobRenderer<RagingRelicEntity, RagingRelicModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(ElementalMasonry.MOD_ID, "raging_relic"), "main");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/raging_relic.png");

	public RagingRelicRenderer(EntityRendererProvider.Context context) {
		super(context, new RagingRelicModel(context.bakeLayer(LAYER)), 0.75f);
	}

	@Override
	public ResourceLocation getTextureLocation(RagingRelicEntity entity) {
		return TEXTURE;
	}
}
