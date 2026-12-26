package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.RagingGargoyleEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class RagingGargoyleModel extends HierarchicalModel<RagingGargoyleEntity> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart legFL;
	private final ModelPart legFR;
	private final ModelPart legBL;
	private final ModelPart legBR;
	private final ModelPart wingL;
	private final ModelPart wingR;

	public RagingGargoyleModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		this.legFL = root.getChild("leg_fl");
		this.legFR = root.getChild("leg_fr");
		this.legBL = root.getChild("leg_bl");
		this.legBR = root.getChild("leg_br");
		this.wingL = root.getChild("wing_l");
		this.wingR = root.getChild("wing_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Longer, leaner gargoyle body (10x10x16 -> UV 52x26 at 0,0)
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0f, -5.0f, -8.0f, 10.0f, 10.0f, 16.0f),
				PartPose.offsetAndRotation(0.0f, 10.0f, 0.0f, 0.25f, 0.0f, 0.0f));

		// Extended head/snout pushed forward (8x7x9 -> UV 34x16 at 52,0)
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(52, 0).addBox(-4.0f, -7.0f, -8.0f, 8.0f, 7.0f, 9.0f),
				PartPose.offset(0.0f, 7.5f, -7.5f));
		head.addOrReplaceChild("horn_l",
				CubeListBuilder.create().texOffs(86, 0).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
				PartPose.offsetAndRotation(3.0f, -6.0f, -2.0f, -0.45f, 0.0f, 0.25f));
		head.addOrReplaceChild("horn_r",
				CubeListBuilder.create().texOffs(94, 0).addBox(-1.0f, -6.0f, -1.0f, 2.0f, 6.0f, 2.0f),
				PartPose.offsetAndRotation(-3.0f, -6.0f, -2.0f, -0.45f, 0.0f, -0.25f));

		// Longer legs (front 4x12x4 -> UV 16x16, back 4x10x5 -> UV 18x15)
		root.addOrReplaceChild("leg_fl",
				CubeListBuilder.create().texOffs(0, 28).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
				PartPose.offset(-5.0f, 12.0f, -6.0f));
		root.addOrReplaceChild("leg_fr",
				CubeListBuilder.create().texOffs(16, 28).addBox(-2.0f, 0.0f, -2.0f, 4.0f, 12.0f, 4.0f),
				PartPose.offset(5.0f, 12.0f, -6.0f));
		root.addOrReplaceChild("leg_bl",
				CubeListBuilder.create().texOffs(32, 28).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 10.0f, 5.0f),
				PartPose.offset(-4.5f, 14.0f, 6.5f));
		root.addOrReplaceChild("leg_br",
				CubeListBuilder.create().texOffs(50, 28).addBox(-2.0f, 0.0f, -2.5f, 4.0f, 10.0f, 5.0f),
				PartPose.offset(4.5f, 14.0f, 6.5f));

		// Wider swept wings (16x11x2 -> UV 36x13 each)
		root.addOrReplaceChild("wing_l",
				CubeListBuilder.create().texOffs(0, 46).addBox(0.0f, -9.0f, -1.0f, 16.0f, 11.0f, 2.0f),
				PartPose.offsetAndRotation(4.0f, 8.0f, 0.0f, 0.25f, -0.45f, -0.25f));
		root.addOrReplaceChild("wing_r",
				CubeListBuilder.create().texOffs(36, 46).addBox(-16.0f, -9.0f, -1.0f, 16.0f, 11.0f, 2.0f),
				PartPose.offsetAndRotation(-4.0f, 8.0f, 0.0f, 0.25f, 0.45f, 0.25f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(RagingGargoyleEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD;

		this.legFL.xRot = Mth.cos(limbSwing * 0.9f) * 0.9f * limbSwingAmount;
		this.legBR.xRot = Mth.cos(limbSwing * 0.9f) * 0.9f * limbSwingAmount;
		this.legFR.xRot = Mth.cos(limbSwing * 0.9f + Mth.PI) * 0.9f * limbSwingAmount;
		this.legBL.xRot = Mth.cos(limbSwing * 0.9f + Mth.PI) * 0.9f * limbSwingAmount;

		float flap = entity.onGround()
				? Mth.sin(ageInTicks * 0.06f) * 0.08f
				: Mth.sin(ageInTicks * 0.55f) * 0.55f;
		this.wingL.zRot = -0.25f + flap;
		this.wingR.zRot = 0.25f - flap;
	}
}
