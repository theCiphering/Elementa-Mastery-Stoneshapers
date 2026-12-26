package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.CobblerModel;
import com.elementalmasonry.entity.CobblerEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public class CobblerCollarLayer extends RenderLayer<CobblerEntity, CobblerModel> {
	private static final ResourceLocation COLLAR_TEXTURE = ElementalMasonry.id("textures/entity/cobbler_collar.png");

	public CobblerCollarLayer(RenderLayerParent<CobblerEntity, CobblerModel> parent) {
		super(parent);
	}

	@Override
	public void render(
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			CobblerEntity entity,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch
	) {
		if (!entity.isTame() || entity.isInvisible()) {
			return;
		}
		int color = entity.getCollarColor().getTextureDiffuseColor();
		var consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(COLLAR_TEXTURE));
		this.getParentModel().renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY, color);
	}
}
