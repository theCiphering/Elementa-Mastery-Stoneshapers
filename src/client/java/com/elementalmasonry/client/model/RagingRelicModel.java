package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.RagingRelicEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class RagingRelicModel extends HierarchicalModel<RagingRelicEntity> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart rightLeg;
	private final ModelPart leftLeg;
	private final ModelPart pillar0;
	private final ModelPart pillar1;

	public RagingRelicModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.rightLeg = root.getChild("right_leg");
		this.leftLeg = root.getChild("left_leg");
		this.pillar0 = root.getChild("pillar0");
		this.pillar1 = root.getChild("pillar1");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0f, 0.0f, -5.0f, 14.0f, 15.0f, 10.0f),
				PartPose.offset(0.0f, -3.0f, 0.0f));
		root.addOrReplaceChild("keystone",
				CubeListBuilder.create().texOffs(48, 0).addBox(-3.0f, 4.0f, -6.0f, 6.0f, 6.0f, 2.0f),
				PartPose.offset(0.0f, -3.0f, 0.0f));
		root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(64, 0).addBox(-4.0f, -7.0f, -4.0f, 8.0f, 7.0f, 8.0f),
				PartPose.offset(0.0f, -3.0f, 0.0f));

		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(0, 26).addBox(-6.0f, -2.0f, -3.0f, 6.0f, 16.0f, 6.0f),
				PartPose.offset(-7.5f, -1.0f, 0.0f));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(24, 26).addBox(0.0f, -2.0f, -3.0f, 6.0f, 16.0f, 6.0f),
				PartPose.offset(7.5f, -1.0f, 0.0f));

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(48, 26).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 12.0f, 6.0f),
				PartPose.offset(-3.8f, 12.0f, 0.0f));
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(72, 26).addBox(-3.0f, 0.0f, -3.0f, 6.0f, 12.0f, 6.0f),
				PartPose.offset(3.8f, 12.0f, 0.0f));

		root.addOrReplaceChild("pillar0",
				CubeListBuilder.create().texOffs(0, 50).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f),
				PartPose.offset(-14.0f, 2.0f, 4.0f));
		root.addOrReplaceChild("pillar1",
				CubeListBuilder.create().texOffs(16, 50).addBox(-2.0f, -7.0f, -2.0f, 4.0f, 14.0f, 4.0f),
				PartPose.offset(14.0f, 2.0f, 4.0f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(RagingRelicEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;

		this.rightLeg.xRot = Mth.cos(limbSwing * 0.6662f) * 1.1f * limbSwingAmount;
		this.leftLeg.xRot = Mth.cos(limbSwing * 0.6662f + Mth.PI) * 1.1f * limbSwingAmount;
		this.rightArm.xRot = Mth.cos(limbSwing * 0.6662f + Mth.PI) * 0.85f * limbSwingAmount;
		this.leftArm.xRot = Mth.cos(limbSwing * 0.6662f) * 0.85f * limbSwingAmount;

		float t = ageInTicks * 0.07f;
		this.pillar0.setPos(Mth.cos(t) * 14.0f, 2.0f + Mth.sin(ageInTicks * 0.12f) * 1.8f, Mth.sin(t) * 14.0f);
		this.pillar1.setPos(Mth.cos(t + Mth.PI) * 14.0f, 2.0f + Mth.cos(ageInTicks * 0.12f) * 1.8f, Mth.sin(t + Mth.PI) * 14.0f);
	}
}
