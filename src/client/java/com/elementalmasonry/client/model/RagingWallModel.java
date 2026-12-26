package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.RagingWallEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class RagingWallModel extends HierarchicalModel<RagingWallEntity> {
	private final ModelPart root;
	private final ModelPart wallSlab;
	private final ModelPart armL;
	private final ModelPart armR;
	private final ModelPart footL;
	private final ModelPart footR;

	public RagingWallModel(ModelPart root) {
		this.root = root;
		this.wallSlab = root.getChild("wall_slab");
		this.armL = root.getChild("arm_l");
		this.armR = root.getChild("arm_r");
		this.footL = root.getChild("foot_l");
		this.footR = root.getChild("foot_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("wall_slab",
				CubeListBuilder.create().texOffs(0, 0).addBox(-12.0f, -26.0f, -4.0f, 24.0f, 26.0f, 8.0f),
				PartPose.offset(0.0f, 19.0f, 0.0f));
		root.addOrReplaceChild("crest",
				CubeListBuilder.create().texOffs(0, 36).addBox(-13.0f, -31.0f, -5.0f, 26.0f, 5.0f, 10.0f),
				PartPose.offset(0.0f, 19.0f, 0.0f));

		root.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(0, 52).addBox(0.0f, -2.0f, -3.0f, 5.0f, 12.0f, 6.0f),
				PartPose.offset(12.0f, 4.0f, 0.0f));
		root.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(22, 52).addBox(-5.0f, -2.0f, -3.0f, 5.0f, 12.0f, 6.0f),
				PartPose.offset(-12.0f, 4.0f, 0.0f));

		root.addOrReplaceChild("foot_l",
				CubeListBuilder.create().texOffs(44, 52).addBox(-4.0f, 0.0f, -5.0f, 8.0f, 5.0f, 10.0f),
				PartPose.offset(6.0f, 19.0f, 0.0f));
		root.addOrReplaceChild("foot_r",
				CubeListBuilder.create().texOffs(80, 52).addBox(-4.0f, 0.0f, -5.0f, 8.0f, 5.0f, 10.0f),
				PartPose.offset(-6.0f, 19.0f, 0.0f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(RagingWallEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		boolean hiding = entity.isHiding();
		this.armL.visible = !hiding;
		this.armR.visible = !hiding;
		this.footL.visible = !hiding;
		this.footR.visible = !hiding;
		this.wallSlab.y = hiding ? 24.0f : 19.0f;
		if (hiding) {
			this.wallSlab.zRot = 0.0f;
			return;
		}
		this.wallSlab.zRot = Mth.sin(limbSwing * 0.7f) * 0.06f * limbSwingAmount;
		this.footL.xRot = Mth.cos(limbSwing * 0.7f) * 0.75f * limbSwingAmount;
		this.footR.xRot = Mth.cos(limbSwing * 0.7f + Mth.PI) * 0.75f * limbSwingAmount;
		this.armL.xRot = -0.2f + Mth.cos(limbSwing * 0.7f + Mth.PI) * 0.65f * limbSwingAmount;
		this.armR.xRot = -0.2f + Mth.cos(limbSwing * 0.7f) * 0.65f * limbSwingAmount;
	}
}
