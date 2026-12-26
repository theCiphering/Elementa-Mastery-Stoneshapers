package com.elementalmasonry.client.render;

import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class StoneshapingFurnaceRenderer implements BlockEntityRenderer<StoneshapingFurnaceBlockEntity> {
	private final ItemRenderer itemRenderer;

	public StoneshapingFurnaceRenderer(BlockEntityRendererProvider.Context context) {
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(
			StoneshapingFurnaceBlockEntity entity,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			int packedOverlay
	) {
		ItemStack tool = entity.getDisplayedTool();
		if (tool.isEmpty()) {
			return;
		}

		poseStack.pushPose();
		Direction facing = entity.getBlockState().getValue(StoneshapingFurnaceBaseBlock.FACING);
		// Center inside the open firebox chamber above the purple ember bed
		poseStack.translate(0.5, 0.34, 0.5);
		poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
		poseStack.translate(0.0, 0.0, 0.06);
		poseStack.mulPose(Axis.XP.rotationDegrees(72.0f));
		poseStack.scale(0.55f, 0.55f, 0.55f);

		this.itemRenderer.renderStatic(
				tool,
				ItemDisplayContext.FIXED,
				packedLight,
				packedOverlay,
				poseStack,
				bufferSource,
				entity.getLevel(),
				0
		);
		poseStack.popPose();
	}
}
