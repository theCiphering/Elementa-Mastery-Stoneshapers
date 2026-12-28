package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.LivingDripstoneEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LivingDripstoneModel extends HierarchicalModel<LivingDripstoneEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart limbFL;
	private final ModelPart limbFR;
	private final ModelPart limbBL;
	private final ModelPart limbBR;

	public LivingDripstoneModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.limbFL = this.body.getChild("limb_fl");
		this.limbFR = this.body.getChild("limb_fr");
		this.limbBL = this.body.getChild("limb_bl");
		this.limbBR = this.body.getChild("limb_br");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3.5f, -5.0f, -3.5f, 7.0f, 5.0f, 7.0f)
						.texOffs(0, 12).addBox(-2.5f, -10.0f, -2.5f, 5.0f, 5.0f, 5.0f)
						.texOffs(20, 12).addBox(-1.5f, -14.0f, -1.5f, 3.0f, 4.0f, 3.0f),
				PartPose.offset(0.0f, 21.0f, 0.0f));

		addCrabLimb(body, "limb_fl", -3.5f, -2.5f, -2.0f, -2.0f, 6.0f, -3.0f, -2.3562f);
		addCrabLimb(body, "limb_fr", 3.5f, -2.5f, 2.0f, -2.0f, 6.0f, -3.0f, 2.3562f);
		addCrabLimb(body, "limb_bl", -3.5f, 2.5f, -2.0f, 2.0f, 5.0f, -2.0f, -0.7854f);
		addCrabLimb(body, "limb_br", 3.5f, 2.5f, 2.0f, 2.0f, 5.0f, -2.0f, 0.7854f);

		return LayerDefinition.create(mesh, 64, 32);
	}

	private static void addCrabLimb(
			PartDefinition body,
			String name,
			float hipX,
			float hipZ,
			float footRelX,
			float footRelZ,
			float footHeight,
			float footTopY,
			float legYaw
	) {
		PartDefinition limb = body.addOrReplaceChild(name,
				CubeListBuilder.create(),
				PartPose.offset(hipX, 0.0f, hipZ));

		// Angled upper leg connecting hip on body side (0, -1.5, 0) outward into the vertical foot
		limb.addOrReplaceChild("leg",
				CubeListBuilder.create().texOffs(29, 1).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 3.2f, 1.0f),
				PartPose.offsetAndRotation(0.0f, -1.5f, 0.0f, 1.23f, legYaw, 0.0f));

		// Vertical outer foot touching the ground
		limb.addOrReplaceChild("foot",
				CubeListBuilder.create().texOffs(28, 0).addBox(-1.0f, footTopY, -1.0f, 2.0f, footHeight, 2.0f),
				PartPose.offset(footRelX, 0.0f, footRelZ));
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(LivingDripstoneEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		boolean upsideDown = entity.isUpsideDown();
		this.limbFL.visible = !upsideDown;
		this.limbFR.visible = !upsideDown;
		this.limbBL.visible = !upsideDown;
		this.limbBR.visible = !upsideDown;

		if (upsideDown) {
			this.body.xRot = Mth.PI;
			this.body.zRot = 0.0f;
			this.body.y = 7.0f;
			return;
		}

		this.body.xRot = 0.0f;
		float walkStrength = Mth.clamp(limbSwingAmount * 2.0f, 0.0f, 1.0f);
		float idleBob = Mth.sin(ageInTicks * 0.08f) * 0.025f * (1.0f - walkStrength);
		this.body.y = 21.0f - Math.abs(Mth.sin(limbSwing * 0.9f)) * 0.45f * walkStrength;
		this.body.zRot = Mth.sin(limbSwing * 0.9f) * 0.06f * walkStrength + idleBob;

		float sweep = Mth.cos(limbSwing * 0.9f) * 0.35f * walkStrength;
		float liftA = Math.max(0.0f, Mth.sin(limbSwing * 0.9f)) * 0.9f * walkStrength;
		float liftB = Math.max(0.0f, -Mth.sin(limbSwing * 0.9f)) * 0.9f * walkStrength;

		// Crab-like diagonal scuttle: limbs lift and sweep horizontally from the hip
		this.limbFL.yRot = sweep;
		this.limbBR.yRot = -sweep;
		this.limbFL.y = -liftA;
		this.limbBR.y = -liftA;
		this.limbFL.zRot = liftA * 0.18f;
		this.limbBR.zRot = -liftA * 0.18f;

		this.limbFR.yRot = sweep;
		this.limbBL.yRot = -sweep;
		this.limbFR.y = -liftB;
		this.limbBL.y = -liftB;
		this.limbFR.zRot = -liftB * 0.18f;
		this.limbBL.zRot = liftB * 0.18f;
	}
}
