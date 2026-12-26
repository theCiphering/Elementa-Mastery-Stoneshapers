package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.EmberstoneElementalEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class EmberstoneElementalModel extends HierarchicalModel<EmberstoneElementalEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftShoulder;
	private final ModelPart rightShoulder;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart waistRock;
	private final ModelPart pelvisRock;
	private final ModelPart leftFootRock;
	private final ModelPart rightFootRock;

	public EmberstoneElementalModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.leftShoulder = this.body.getChild("left_shoulder");
		this.rightShoulder = this.body.getChild("right_shoulder");
		this.leftArm = this.body.getChild("left_arm");
		this.rightArm = this.body.getChild("right_arm");
		this.waistRock = root.getChild("waist_rock");
		this.pelvisRock = root.getChild("pelvis_rock");
		this.leftFootRock = root.getChild("left_foot_rock");
		this.rightFootRock = root.getChild("right_foot_rock");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-9.0f, -6.0f, -6.0f, 18.0f, 10.0f, 12.0f)
						.texOffs(0, 22).addBox(-7.0f, 4.0f, -5.0f, 14.0f, 4.0f, 10.0f)
						.texOffs(60, 0).addBox(-6.0f, -4.0f, -7.5f, 12.0f, 6.0f, 2.0f),
				PartPose.offset(0.0f, 2.0f, 0.0f));

		body.addOrReplaceChild("left_shoulder",
				CubeListBuilder.create()
						.texOffs(60, 10).addBox(-2.0f, -4.0f, -4.0f, 7.0f, 6.0f, 8.0f),
				PartPose.offsetAndRotation(10.0f, -7.0f, 0.0f, 0.0f, 0.0f, 0.15f));

		body.addOrReplaceChild("right_shoulder",
				CubeListBuilder.create()
						.texOffs(90, 10).addBox(-5.0f, -4.0f, -4.0f, 7.0f, 6.0f, 8.0f),
				PartPose.offsetAndRotation(-10.0f, -7.0f, 0.0f, 0.0f, 0.0f, -0.15f));

		body.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 38).addBox(-3.0f, -3.0f, -3.0f, 6.0f, 5.0f, 6.0f),
				PartPose.offset(0.0f, -9.0f, -1.0f));

		body.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(0, 66).addBox(-2.0f, -4.0f, -3.5f, 7.0f, 6.0f, 7.0f)
						.texOffs(30, 66).addBox(-2.5f, 2.0f, -4.0f, 8.0f, 2.0f, 8.0f)
						.texOffs(64, 66).addBox(-2.0f, 4.0f, -3.5f, 7.0f, 2.0f, 7.0f)
						.texOffs(30, 78).addBox(-2.5f, 6.0f, -4.0f, 8.0f, 2.0f, 8.0f)
						.texOffs(0, 82).addBox(-2.0f, 8.0f, -4.0f, 7.0f, 6.0f, 8.0f)
						.texOffs(64, 78).addBox(1.0f, 14.0f, -4.0f, 4.0f, 4.0f, 6.0f)
						.texOffs(86, 78).addBox(-2.0f, 13.0f, -3.0f, 3.0f, 4.0f, 4.0f),
				PartPose.offset(14.0f, 1.0f, -1.0f));

		body.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(0, 98).addBox(-5.0f, -4.0f, -3.5f, 7.0f, 6.0f, 7.0f)
						.texOffs(30, 98).addBox(-5.5f, 2.0f, -4.0f, 8.0f, 2.0f, 8.0f)
						.texOffs(64, 98).addBox(-5.0f, 4.0f, -3.5f, 7.0f, 2.0f, 7.0f)
						.texOffs(30, 110).addBox(-5.5f, 6.0f, -4.0f, 8.0f, 2.0f, 8.0f)
						.texOffs(0, 112).addBox(-5.0f, 8.0f, -4.0f, 7.0f, 6.0f, 8.0f)
						.texOffs(64, 110).addBox(-5.0f, 14.0f, -4.0f, 4.0f, 4.0f, 6.0f)
						.texOffs(86, 110).addBox(-1.0f, 13.0f, -3.0f, 3.0f, 4.0f, 4.0f),
				PartPose.offset(-14.0f, 1.0f, -1.0f));

		root.addOrReplaceChild("waist_rock",
				CubeListBuilder.create()
						.texOffs(0, 52).addBox(-4.0f, -2.0f, -3.0f, 8.0f, 3.0f, 6.0f),
				PartPose.offset(0.0f, 12.0f, 0.0f));

		root.addOrReplaceChild("pelvis_rock",
				CubeListBuilder.create()
						.texOffs(30, 52).addBox(-3.0f, -1.0f, -2.5f, 6.0f, 3.0f, 5.0f),
				PartPose.offset(0.0f, 16.0f, 0.0f));

		root.addOrReplaceChild("left_foot_rock",
				CubeListBuilder.create()
						.texOffs(54, 52).addBox(-3.0f, -2.0f, -3.0f, 6.0f, 5.0f, 6.0f),
				PartPose.offset(4.5f, 20.5f, -1.0f));

		root.addOrReplaceChild("right_foot_rock",
				CubeListBuilder.create()
						.texOffs(80, 52).addBox(-3.5f, -2.0f, -3.0f, 7.0f, 4.0f, 6.0f),
				PartPose.offset(-4.5f, 21.0f, 1.5f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(EmberstoneElementalEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float bob = Mth.sin(ageInTicks * 0.1f) * 1.1f;
		this.body.y = 2.0f + bob;

		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6f;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.5f;
		this.head.y = -9.0f + Mth.sin(ageInTicks * 0.15f) * 0.4f;

		this.leftShoulder.y = -7.0f + Mth.sin(ageInTicks * 0.12f + 1.0f) * 0.5f;
		this.rightShoulder.y = -7.0f + Mth.sin(ageInTicks * 0.12f + 2.5f) * 0.5f;

		float armWalk = Mth.cos(limbSwing * 0.6662f) * 0.55f * limbSwingAmount;
		float armIdle = Mth.sin(ageInTicks * 0.08f) * 0.06f;
		int throwTicks = entity.getThrowAnimationTicks();
		if (throwTicks > 0) {
			float progress = (12.0f - throwTicks) / 12.0f;
			float swing = -2.1f * Mth.sin(progress * Mth.PI);
			this.leftArm.xRot = swing;
			this.rightArm.xRot = swing;
		} else {
			this.leftArm.xRot = -armWalk + armIdle;
			this.rightArm.xRot = armWalk - armIdle;
		}
		this.leftArm.zRot = -0.06f + Mth.cos(ageInTicks * 0.09f) * 0.04f;
		this.rightArm.zRot = 0.06f - Mth.cos(ageInTicks * 0.09f) * 0.04f;

		this.waistRock.y = 12.0f + Mth.sin(ageInTicks * 0.1f - 0.8f) * 0.8f;
		this.waistRock.yRot = Mth.sin(ageInTicks * 0.05f) * 0.15f;
		this.pelvisRock.y = 16.0f + Mth.sin(ageInTicks * 0.1f - 1.6f) * 0.7f;
		this.pelvisRock.yRot = -Mth.sin(ageInTicks * 0.05f) * 0.2f;

		this.leftFootRock.y = 20.5f + Mth.sin(ageInTicks * 0.11f) * 0.6f;
		this.rightFootRock.y = 21.0f + Mth.cos(ageInTicks * 0.11f) * 0.6f;
		this.leftFootRock.z = -1.0f + Mth.cos(limbSwing * 0.6662f) * 2.5f * limbSwingAmount;
		this.rightFootRock.z = 1.5f - Mth.cos(limbSwing * 0.6662f) * 2.5f * limbSwingAmount;
	}
}
