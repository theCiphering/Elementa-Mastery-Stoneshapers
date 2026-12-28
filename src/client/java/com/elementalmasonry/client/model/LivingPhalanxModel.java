package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.LivingPhalanxEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LivingPhalanxModel extends HierarchicalModel<LivingPhalanxEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart crest;
	private final ModelPart leftShield;
	private final ModelPart rightShield;
	private final ModelPart leftFoot;
	private final ModelPart rightFoot;

	public LivingPhalanxModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.crest = this.body.getChild("crest");
		this.leftShield = this.body.getChild("left_shield");
		this.rightShield = this.body.getChild("right_shield");
		this.leftFoot = this.body.getChild("left_foot");
		this.rightFoot = this.body.getChild("right_foot");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						// Main stone body + helmet rim around a 1px recessed face
						.texOffs(0, 0).addBox(-4.0f, -7.0f, -3.0f, 8.0f, 7.0f, 7.0f)
						.texOffs(0, 0).addBox(-4.0f, -7.0f, -4.0f, 8.0f, 1.5f, 1.0f)
						.texOffs(0, 0).addBox(3.0f, -5.5f, -4.0f, 1.0f, 5.5f, 1.0f)
						.texOffs(0, 0).addBox(-4.0f, -5.5f, -4.0f, 1.0f, 5.5f, 1.0f)
						// Recessed black inner face visor
						.texOffs(32, 8).addBox(-3.0f, -5.5f, -3.4f, 6.0f, 5.0f, 1.0f)
						// Separate eye blocks popping forward
						.texOffs(48, 0).addBox(1.0f, -4.5f, -4.1f, 1.5f, 2.0f, 1.0f)
						.texOffs(48, 0).addBox(-2.5f, -4.5f, -4.1f, 1.5f, 2.0f, 1.0f),
				PartPose.offset(0.0f, 22.0f, 0.0f));

		body.addOrReplaceChild("crest",
				CubeListBuilder.create()
						.texOffs(0, 15).addBox(-1.0f, -3.5f, -3.0f, 2.0f, 4.0f, 6.0f),
				PartPose.offset(0.0f, -7.0f, 0.0f));

		body.addOrReplaceChild("left_shield",
				CubeListBuilder.create()
						.texOffs(16, 15).addBox(0.0f, -3.0f, -3.0f, 1.5f, 6.0f, 6.0f),
				PartPose.offset(4.0f, -3.5f, 0.0f));

		body.addOrReplaceChild("right_shield",
				CubeListBuilder.create()
						.texOffs(16, 15).addBox(-1.5f, -3.0f, -3.0f, 1.5f, 6.0f, 6.0f),
				PartPose.offset(-4.0f, -3.5f, 0.0f));

		body.addOrReplaceChild("left_foot",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 2.0f, 3.0f),
				PartPose.offset(2.0f, 0.0f, 0.0f));

		body.addOrReplaceChild("right_foot",
				CubeListBuilder.create()
						.texOffs(32, 0).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 2.0f, 3.0f),
				PartPose.offset(-2.0f, 0.0f, 0.0f));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(LivingPhalanxEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.crest.yScale = entity.isLeader() ? 1.55f : 0.85f;
		float walk = Mth.cos(limbSwing * 0.9f) * 1.15f * limbSwingAmount;
		this.leftFoot.xRot = walk;
		this.rightFoot.xRot = -walk;
		this.body.y = 22.0f - Math.abs(Mth.sin(limbSwing * 0.9f)) * 0.6f * limbSwingAmount;
		this.leftShield.zRot = -0.08f + Mth.sin(ageInTicks * 0.12f) * 0.05f;
		this.rightShield.zRot = 0.08f - Mth.sin(ageInTicks * 0.12f) * 0.05f;
	}
}
