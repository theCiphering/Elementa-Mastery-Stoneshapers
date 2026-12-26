package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.GranelingEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class GranelingModel extends HierarchicalModel<GranelingEntity> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart torso;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart vortexUpper;
	private final ModelPart vortexMid;
	private final ModelPart vortexBase;

	public GranelingModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.torso = root.getChild("torso");
		this.leftArm = root.getChild("left_arm");
		this.rightArm = root.getChild("right_arm");
		this.vortexUpper = root.getChild("vortex_upper");
		this.vortexMid = root.getChild("vortex_mid");
		this.vortexBase = root.getChild("vortex_base");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Every part has an explicit air gap (>= 0.5 px) so NO faces ever collide or Z-fight!
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3.5f, -3.5f, -3.0f, 7.0f, 4.5f, 6.0f),
				PartPose.offset(0.0f, 8.5f, 0.0f));

		head.addOrReplaceChild("crest_pebble",
				CubeListBuilder.create()
						.texOffs(26, 0).addBox(-2.0f, -4.8f, -1.5f, 4.0f, 0.8f, 3.0f),
				PartPose.ZERO);

		root.addOrReplaceChild("torso",
				CubeListBuilder.create()
						.texOffs(0, 12).addBox(-2.5f, -1.5f, -2.0f, 5.0f, 3.5f, 4.0f),
				PartPose.offset(0.0f, 13.0f, 0.0f));

		// Floating segmented stone arms (shoulder -> forearm -> claw, each separated by 0.6 px)
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(20, 12).addBox(0.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f)
						.texOffs(28, 12).addBox(2.6f, -0.6f, -0.75f, 1.6f, 1.5f, 1.5f)
						.texOffs(36, 12).addBox(4.8f, -0.4f, -0.75f, 1.4f, 1.2f, 1.5f),
				PartPose.offset(4.2f, 12.5f, 0.0f));

		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(20, 12).addBox(-2.0f, -1.0f, -1.0f, 2.0f, 2.0f, 2.0f)
						.texOffs(28, 12).addBox(-4.2f, -0.6f, -0.75f, 1.6f, 1.5f, 1.5f)
						.texOffs(36, 12).addBox(-6.2f, -0.4f, -0.75f, 1.4f, 1.2f, 1.5f),
				PartPose.offset(-4.2f, 12.5f, 0.0f));

		// Swirling dust/stone whirlwind rings underneath
		root.addOrReplaceChild("vortex_upper",
				CubeListBuilder.create()
						.texOffs(0, 22).addBox(-2.0f, -0.8f, -2.0f, 4.0f, 1.6f, 4.0f),
				PartPose.offset(0.0f, 16.5f, 0.0f));

		root.addOrReplaceChild("vortex_mid",
				CubeListBuilder.create()
						.texOffs(0, 30).addBox(-2.5f, -0.8f, -2.5f, 5.0f, 1.6f, 5.0f),
				PartPose.offset(0.0f, 18.8f, 0.0f));

		root.addOrReplaceChild("vortex_base",
				CubeListBuilder.create()
						.texOffs(0, 40).addBox(-3.5f, -1.0f, -3.5f, 7.0f, 2.0f, 7.0f),
				PartPose.offset(0.0f, 21.5f, 0.0f));

		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(GranelingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float bob = Mth.sin(ageInTicks * 0.14f) * 0.65f;

		this.head.y = 8.5f + bob;
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.65f;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.45f;

		this.torso.y = 13.0f + bob * 0.75f;
		this.torso.yRot = Mth.sin(ageInTicks * 0.08f) * 0.08f;

		float armSway = Mth.sin(ageInTicks * 0.12f) * 0.12f;
		float moveSwing = Mth.cos(limbSwing * 0.9f) * 0.35f * limbSwingAmount;
		this.leftArm.y = 12.5f + bob * 0.8f;
		this.rightArm.y = 12.5f + bob * 0.8f;
		this.leftArm.zRot = 0.22f + armSway;
		this.rightArm.zRot = -0.22f - armSway;
		this.leftArm.yRot = moveSwing;
		this.rightArm.yRot = moveSwing;

		this.vortexUpper.yRot = ageInTicks * 0.22f;
		this.vortexMid.yRot = -ageInTicks * 0.18f;
		this.vortexBase.yRot = ageInTicks * 0.14f;
	}
}
