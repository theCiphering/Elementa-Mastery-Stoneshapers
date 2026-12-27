package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.LivingAerolithEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LivingAerolithModel extends HierarchicalModel<LivingAerolithEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart leftWing;
	private final ModelPart rightWing;
	private final ModelPart leftTail;
	private final ModelPart rightTail;
	private final ModelPart leftHeadFeather;
	private final ModelPart rightHeadFeather;
	private final ModelPart crestFeather;

	public LivingAerolithModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.head = this.body.getChild("head");
		this.leftWing = this.body.getChild("left_wing");
		this.rightWing = this.body.getChild("right_wing");
		this.leftTail = this.body.getChild("left_tail");
		this.rightTail = this.body.getChild("right_tail");
		this.leftHeadFeather = this.head.getChild("left_head_feather");
		this.rightHeadFeather = this.head.getChild("right_head_feather");
		this.crestFeather = this.head.getChild("crest_feather");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-2.0f, -1.5f, -4.0f, 4.0f, 3.0f, 8.0f),
				PartPose.offset(0.0f, 19.0f, 0.0f));

		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 11).addBox(-1.5f, -2.0f, -3.5f, 3.0f, 3.0f, 4.0f),
				PartPose.offset(0.0f, -0.5f, -3.5f));

		head.addOrReplaceChild("beak",
				CubeListBuilder.create()
						.texOffs(14, 11).addBox(-0.5f, -0.5f, -2.5f, 1.0f, 1.0f, 2.5f),
				PartPose.offset(0.0f, -0.2f, -3.2f));

		// Head feathers & crest from Blockbench model
		head.addOrReplaceChild("right_head_feather",
				CubeListBuilder.create()
						.texOffs(14, 15).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 5.0f),
				PartPose.offsetAndRotation(0.2f, -1.8f, -1.7f, 0.0506f, -0.2793f, 0.0f));

		head.addOrReplaceChild("left_head_feather",
				CubeListBuilder.create()
						.texOffs(14, 15).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 5.0f),
				PartPose.offsetAndRotation(-1.2f, -1.8f, -1.7f, 0.0506f, 0.2793f, 0.0f));

		head.addOrReplaceChild("crest_feather",
				CubeListBuilder.create()
						.texOffs(13, 15).addBox(0.0f, -0.5f, 0.0f, 2.0f, 1.0f, 5.0f),
				PartPose.offsetAndRotation(-1.1f, -2.0f, -4.0f, 0.2668f, -0.0178f, -0.0131f));

		// Sleek swept-back swallow wings
		body.addOrReplaceChild("left_wing",
				CubeListBuilder.create()
						.texOffs(16, 0).addBox(0.0f, -0.5f, -2.0f, 9.0f, 1.0f, 4.0f),
				PartPose.offsetAndRotation(2.0f, -0.8f, -1.0f, 0.0f, -0.22f, 0.0f));

		body.addOrReplaceChild("right_wing",
				CubeListBuilder.create()
						.texOffs(16, 5).addBox(-9.0f, -0.5f, -2.0f, 9.0f, 1.0f, 4.0f),
				PartPose.offsetAndRotation(-2.0f, -0.8f, -1.0f, 0.0f, 0.22f, 0.0f));

		// Forked swallow tail
		body.addOrReplaceChild("left_tail",
				CubeListBuilder.create()
						.texOffs(14, 15).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 5.0f),
				PartPose.offsetAndRotation(0.8f, -0.3f, 3.8f, 0.05f, 0.28f, 0.0f));

		body.addOrReplaceChild("right_tail",
				CubeListBuilder.create()
						.texOffs(14, 15).addBox(-1.0f, -0.5f, 0.0f, 2.0f, 1.0f, 5.0f),
				PartPose.offsetAndRotation(-0.8f, -0.3f, 3.8f, 0.05f, -0.28f, 0.0f));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(LivingAerolithEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.6f;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.6f;

		// Graceful falcon/swallow flap-and-glide cycle
		float flap = Mth.sin(ageInTicks * 0.42f) * 0.58f;
		this.leftWing.zRot = flap;
		this.rightWing.zRot = -flap;
		this.body.y = 19.0f + Mth.sin(ageInTicks * 0.42f + 1.0f) * 0.55f;
		this.body.xRot = Mth.sin(ageInTicks * 0.21f) * 0.06f;

		float tailWave = 0.05f + Mth.sin(ageInTicks * 0.25f) * 0.08f;
		this.leftTail.xRot = tailWave;
		this.rightTail.xRot = tailWave;

		// Subtle wind flutter on head feathers & crest
		float flutter = Mth.sin(ageInTicks * 0.35f) * 0.07f;
		this.leftHeadFeather.xRot = 0.0506f + flutter;
		this.rightHeadFeather.xRot = 0.0506f + flutter;
		this.crestFeather.xRot = 0.2668f + flutter * 1.2f;
	}
}
