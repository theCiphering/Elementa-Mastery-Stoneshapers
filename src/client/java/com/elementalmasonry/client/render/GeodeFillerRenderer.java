package com.elementalmasonry.client.render;

import com.elementalmasonry.block.entity.GeodeFillerBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Renders the bottom Geode resting inside the stone cradle and the top Elemental Shard
 * gently hovering & spinning above it during attunement.
 */
public class GeodeFillerRenderer implements BlockEntityRenderer<GeodeFillerBlockEntity> {
	private final ItemRenderer itemRenderer;

	public GeodeFillerRenderer(BlockEntityRendererProvider.Context context) {
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(
			GeodeFillerBlockEntity be,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		long gameTime = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
		float time = gameTime + partialTick;

		ItemStack bottom = be.getBottomGeode();
		if (!bottom.isEmpty()) {
			poseStack.pushPose();
			poseStack.translate(0.5, 0.43, 0.5);
			poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
			poseStack.scale(0.52f, 0.52f, 0.52f);
			this.itemRenderer.renderStatic(
					bottom, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, bufferSource, be.getLevel(), 0
			);
			poseStack.popPose();
		}

		ItemStack top = be.getTopShard();
		if (!top.isEmpty()) {
			float bob = be.isFilling() ? (float) Math.sin(time * 0.12f) * 0.035f : 0.0f;
			float spin = be.isFilling() ? time * 3.0f : 0.0f;
			poseStack.pushPose();
			poseStack.translate(0.5, 0.88 + bob, 0.5);
			poseStack.mulPose(Axis.YP.rotationDegrees(spin));
			poseStack.scale(0.45f, 0.45f, 0.45f);
			this.itemRenderer.renderStatic(
					top, ItemDisplayContext.FIXED, packedLight, packedOverlay, poseStack, bufferSource, be.getLevel(), 0
			);
			poseStack.popPose();
		}
	}
}
