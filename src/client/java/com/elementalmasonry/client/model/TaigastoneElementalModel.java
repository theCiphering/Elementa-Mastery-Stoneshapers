package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.TaigastoneElementalEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class TaigastoneElementalModel extends HierarchicalModel<TaigastoneElementalEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart pebbles;

	public TaigastoneElementalModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.leftArm = this.body.getChild("left_arm");
		this.rightArm = this.body.getChild("right_arm");
		this.pebbles = root.getChild("pebbles");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-6.5f, -6.0f, -5.0f, 13.0f, 12.0f, 10.0f)
						.texOffs(48, 0).addBox(-4.5f, 6.0f, -4.0f, 9.0f, 4.0f, 8.0f)
						.texOffs(84, 0).addBox(2.5f, 5.0f, -4.5f, 3.0f, 3.0f, 3.0f)
						.texOffs(98, 0).addBox(-5.5f, 5.0f, -4.5f, 3.0f, 3.0f, 3.0f)
						.texOffs(60, 24).addBox(6.5f, -7.0f, -5.0f, 6.0f, 7.0f, 10.0f)
						.texOffs(94, 24).addBox(-12.5f, -7.0f, -5.0f, 6.0f, 7.0f, 10.0f),
				PartPose.offset(0.0f, 2.0f, 0.0f));

		body.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 24).addBox(-4.0f, -5.0f, -4.0f, 8.0f, 7.0f, 8.0f)
						.texOffs(34, 24).addBox(-3.0f, -7.0f, -2.0f, 6.0f, 2.0f, 6.0f),
				PartPose.offset(0.0f, -6.5f, -3.0f));

		body.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(0, 42).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 6.0f, 5.0f)
						.texOffs(20, 42).addBox(1.5f, 1.0f, -1.5f, 2.0f, 3.0f, 3.0f)
						.texOffs(32, 42).addBox(-3.0f, 5.0f, -3.5f, 7.0f, 4.0f, 7.0f)
						.texOffs(0, 56).addBox(-3.5f, 9.0f, -4.0f, 8.0f, 8.0f, 8.0f)
						.texOffs(34, 56).addBox(-2.5f, 7.0f, -4.5f, 2.0f, 3.0f, 2.0f)
						.texOffs(44, 56).addBox(2.0f, 16.0f, -3.0f, 3.0f, 5.0f, 3.0f)
						.texOffs(58, 56).addBox(-3.5f, 16.0f, -2.5f, 3.0f, 5.0f, 3.0f),
				PartPose.offset(10.5f, 0.0f, 0.0f));

		body.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(64, 42).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 6.0f, 5.0f)
						.texOffs(84, 42).addBox(-3.5f, 1.0f, -1.5f, 2.0f, 3.0f, 3.0f)
						.texOffs(96, 42).addBox(-4.0f, 5.0f, -3.5f, 7.0f, 4.0f, 7.0f)
						.texOffs(0, 76).addBox(-4.5f, 9.0f, -4.0f, 8.0f, 8.0f, 8.0f)
						.texOffs(34, 76).addBox(0.5f, 7.0f, -4.5f, 2.0f, 3.0f, 2.0f)
						.texOffs(44, 76).addBox(-5.0f, 16.0f, -3.0f, 3.0f, 5.0f, 3.0f)
						.texOffs(58, 76).addBox(0.5f, 16.0f, -2.5f, 3.0f, 5.0f, 3.0f),
				PartPose.offset(-10.5f, 0.0f, 0.0f));

		root.addOrReplaceChild("pebbles",
				CubeListBuilder.create()
						.texOffs(0, 96).addBox(-4.0f, -2.0f, -2.0f, 3.0f, 4.0f, 3.0f)
						.texOffs(14, 96).addBox(1.5f, -1.0f, 0.0f, 3.0f, 4.0f, 3.0f)
						.texOffs(28, 96).addBox(-1.5f, 2.0f, -3.0f, 3.0f, 3.0f, 3.0f)
						.texOffs(42, 96).addBox(3.0f, 1.0f, -2.0f, 2.0f, 2.0f, 2.0f),
				PartPose.offset(0.0f, 17.0f, 0.0f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(TaigastoneElementalEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.body.y = 2.0f + Mth.sin(ageInTicks * 0.11f) * 1.2f;

		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.5f;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.4f;

		float armWalk = Mth.cos(limbSwing * 0.6662f) * 0.55f * limbSwingAmount;
		float armIdle = Mth.sin(ageInTicks * 0.09f) * 0.06f;
		int attackTicks = entity.getAttackAnimationTicks();
		if (attackTicks > 0) {
			float progress = (10.0f - attackTicks) / 10.0f;
			float slam = -1.9f * Mth.sin(progress * Mth.PI);
			this.leftArm.xRot = slam;
			this.rightArm.xRot = slam;
		} else {
			this.leftArm.xRot = -armWalk + armIdle;
			this.rightArm.xRot = armWalk - armIdle;
		}
		this.leftArm.zRot = -0.05f + Mth.sin(ageInTicks * 0.1f) * 0.04f;
		this.rightArm.zRot = 0.05f - Mth.sin(ageInTicks * 0.1f) * 0.04f;

		this.pebbles.y = 17.0f + Mth.sin(ageInTicks * 0.13f + 1.2f) * 0.9f;
		this.pebbles.yRot = ageInTicks * 0.04f;
	}
}
