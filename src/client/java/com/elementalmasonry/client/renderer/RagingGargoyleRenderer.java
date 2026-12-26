package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.RagingGargoyleModel;
import com.elementalmasonry.entity.RagingGargoyleEntity;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class RagingGargoyleRenderer extends MobRenderer<RagingGargoyleEntity, RagingGargoyleModel> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(
			ResourceLocation.fromNamespaceAndPath(ElementalMasonry.MOD_ID, "raging_gargoyle"), "main");
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/raging_gargoyle.png");

	public RagingGargoyleRenderer(EntityRendererProvider.Context context) {
		super(context, new RagingGargoyleModel(context.bakeLayer(LAYER)), 0.6f);
	}

	@Override
	public ResourceLocation getTextureLocation(RagingGargoyleEntity entity) {
		return TEXTURE;
	}
}
