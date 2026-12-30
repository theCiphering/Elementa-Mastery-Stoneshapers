package com.elementalmasonry.client.render;

import com.elementalmasonry.block.entity.BonfireBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class BonfireRenderer implements BlockEntityRenderer<BonfireBlockEntity> {
	private final ItemRenderer itemRenderer;

	public BonfireRenderer(BlockEntityRendererProvider.Context context) {
		this.itemRenderer = context.getItemRenderer();
	}

	@Override
	public void render(
			BonfireBlockEntity be,
			float partialTick,
			PoseStack poseStack,
			MultiBufferSource buffer,
			int packedLight,
			int packedOverlay
	) {
		// 1. Render tall roaring flame in the center
		TextureAtlasSprite fireSprite = ModelBakery.FIRE_0.sprite();
		VertexConsumer vc = buffer.getBuffer(RenderType.cutout());
		long time = be.getLevel() != null ? be.getLevel().getGameTime() : 0L;
		float flicker = 1.0f + 0.08f * (float) Math.sin((time + partialTick) * 0.45f);

		renderCrossedFlame(poseStack, vc, fireSprite, 1.75f, 3.2f * flicker, 0.40f);
		renderCrossedFlame(poseStack, vc, fireSprite, 1.05f, 4.0f * flicker, 0.65f);

		// 2. Render cooking food items flat on top of the logs
		NonNullList<ItemStack> items = be.getItems();
		int seed = (int) be.getBlockPos().asLong();
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			if (stack.isEmpty()) {
				continue;
			}
			float[] p = BonfireBlockEntity.SLOT_POSITIONS[i];
			poseStack.pushPose();
			poseStack.translate(p[0], p[1], p[2]);
			poseStack.mulPose(Axis.YP.rotationDegrees(p[3]));
			poseStack.mulPose(Axis.XP.rotationDegrees(90.0f));
			poseStack.scale(0.375f, 0.375f, 0.375f);
			this.itemRenderer.renderStatic(
					stack,
					ItemDisplayContext.FIXED,
					packedLight,
					packedOverlay,
					poseStack,
					buffer,
					be.getLevel(),
					seed + i
			);
			poseStack.popPose();
		}
	}

	private static void renderCrossedFlame(
			PoseStack poseStack,
			VertexConsumer vc,
			TextureAtlasSprite sprite,
			float width,
			float height,
			float yOffset
	) {
		float half = width * 0.5f;
		float u0 = sprite.getU0();
		float u1 = sprite.getU1();
		float v0 = sprite.getV0();
		float v1 = sprite.getV1();

		for (int rot = 0; rot < 2; rot++) {
			poseStack.pushPose();
			poseStack.translate(0.5, yOffset, 0.5);
			poseStack.mulPose(Axis.YP.rotationDegrees(45.0f + rot * 90.0f));
			Matrix4f mat = poseStack.last().pose();

			vc.addVertex(mat, -half, 0.0f, 0.0f).setColor(255, 255, 255, 255).setUv(u0, v1)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
			vc.addVertex(mat, half, 0.0f, 0.0f).setColor(255, 255, 255, 255).setUv(u1, v1)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
			vc.addVertex(mat, half, height, 0.0f).setColor(255, 255, 255, 255).setUv(u1, v0)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);
			vc.addVertex(mat, -half, height, 0.0f).setColor(255, 255, 255, 255).setUv(u0, v0)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, 1);

			vc.addVertex(mat, -half, height, 0.0f).setColor(255, 255, 255, 255).setUv(u0, v0)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, -1);
			vc.addVertex(mat, half, height, 0.0f).setColor(255, 255, 255, 255).setUv(u1, v0)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, -1);
			vc.addVertex(mat, half, 0.0f, 0.0f).setColor(255, 255, 255, 255).setUv(u1, v1)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, -1);
			vc.addVertex(mat, -half, 0.0f, 0.0f).setColor(255, 255, 255, 255).setUv(u0, v1)
					.setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(0, 0, -1);

			poseStack.popPose();
		}
	}

	@Override
	public boolean shouldRenderOffScreen(BonfireBlockEntity be) {
		return true;
	}
}
