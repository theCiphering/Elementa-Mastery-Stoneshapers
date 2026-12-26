package com.elementalmasonry.client.renderer;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.entity.ThrownSandRodEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class ThrownSandRodRenderer extends EntityRenderer<ThrownSandRodEntity> {
	private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
			ElementalMasonry.MOD_ID, "textures/entity/sandstone_sentinel.png");
	private final ModelPart rod;

	public ThrownSandRodRenderer(EntityRendererProvider.Context context) {
		super(context);
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("rod",
				CubeListBuilder.create()
						.texOffs(0, 16).addBox(-1.5f, -7.5f, -1.5f, 3.0f, 15.0f, 3.0f),
				PartPose.ZERO);
		this.rod = LayerDefinition.create(mesh, 64, 32).bakeRoot().getChild("rod");
	}

	@Override
	public void render(ThrownSandRodEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		float yRot = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
		float xRot = Mth.lerp(partialTick, entity.xRotO, entity.getXRot());
		poseStack.mulPose(Axis.YP.rotationDegrees(yRot - 90.0f));
		poseStack.mulPose(Axis.ZP.rotationDegrees(90.0f + xRot));
		VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
		this.rod.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
		poseStack.popPose();
		super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(ThrownSandRodEntity entity) {
		return TEXTURE;
	}
}
