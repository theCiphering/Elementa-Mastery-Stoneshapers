package com.elementalmasonry.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;

/**
 * 3D merchant backpack, rolled tarp, brass clasps, and belt-hung Hollow Geode + Amethyst crystal
 * worn by Stoneshaper Merchant Villagers.
 */
public class StoneshaperMerchantPackModel extends Model {
	private final ModelPart root;

	public StoneshaperMerchantPackModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.root = root;
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Main chunky leather backpack on the Villager's back (+Z)
		PartDefinition pack = root.addOrReplaceChild("backpack", CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.5f, 1.0f, 3.0f, 9.0f, 10.0f, 5.0f)
						.texOffs(0, 0).addBox(-3.5f, 2.5f, 7.6f, 7.0f, 5.0f, 1.2f)
						.texOffs(30, 0).addBox(-5.0f, -2.0f, 3.2f, 10.0f, 3.0f, 4.0f, new CubeDeformation(-0.15f))
						.texOffs(0, 24).addBox(-2.0f, 3.2f, 8.3f, 4.0f, 1.5f, 0.8f),
				PartPose.ZERO);

		// Hanging Hollow Geode & glowing Amethyst crystal on the belt sides
		pack.addOrReplaceChild("belt_geode", CubeListBuilder.create()
						.texOffs(20, 24).addBox(0.0f, 0.0f, -1.5f, 1.8f, 3.5f, 3.2f),
				PartPose.offsetAndRotation(4.0f, 9.5f, -0.5f, 0.08f, 0.0f, -0.14f));

		pack.addOrReplaceChild("belt_amethyst", CubeListBuilder.create()
						.texOffs(40, 24).addBox(-1.4f, 0.0f, -1.0f, 1.4f, 3.2f, 1.8f),
				PartPose.offsetAndRotation(-4.1f, 9.6f, -0.8f, -0.06f, 0.0f, 0.16f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay, int color) {
		this.root.render(poseStack, vertexConsumer, packedLight, packedOverlay, color);
	}
}
