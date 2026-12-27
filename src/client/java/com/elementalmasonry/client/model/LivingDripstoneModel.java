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
	private final ModelPart legFL;
	private final ModelPart legFR;
	private final ModelPart legBL;
	private final ModelPart legBR;

	public LivingDripstoneModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.legFL = this.body.getChild("leg_fl");
		this.legFR = this.body.getChild("leg_fr");
		this.legBL = this.body.getChild("leg_bl");
		this.legBR = this.body.getChild("leg_br");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						// Base dripstone chunk
						.texOffs(0, 0).addBox(-3.5f, -5.0f, -3.5f, 7.0f, 5.0f, 7.0f)
						// Middle tapered spire
						.texOffs(0, 12).addBox(-2.5f, -10.0f, -2.5f, 5.0f, 5.0f, 5.0f)
						// Sharp tip
						.texOffs(20, 12).addBox(-1.5f, -14.0f, -1.5f, 3.0f, 4.0f, 3.0f),
				PartPose.offset(0.0f, 21.0f, 0.0f));

		// 4 cute stubby dripstone legs
		body.addOrReplaceChild("leg_fl",
				CubeListBuilder.create().texOffs(28, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
				PartPose.offset(-2.5f, 0.0f, -2.5f));
		body.addOrReplaceChild("leg_fr",
				CubeListBuilder.create().texOffs(28, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
				PartPose.offset(2.5f, 0.0f, -2.5f));
		body.addOrReplaceChild("leg_bl",
				CubeListBuilder.create().texOffs(28, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
				PartPose.offset(-2.5f, 0.0f, 2.5f));
		body.addOrReplaceChild("leg_br",
				CubeListBuilder.create().texOffs(28, 0).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f),
				PartPose.offset(2.5f, 0.0f, 2.5f));

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(LivingDripstoneEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		if (entity.isHanging()) {
			// Flip upside down to disguise as a ceiling stalactite
			this.body.xRot = Mth.PI;
			this.body.y = 7.0f;
			this.legFL.visible = false;
			this.legFR.visible = false;
			this.legBL.visible = false;
			this.legBR.visible = false;
		} else {
			this.body.xRot = 0.0f;
			this.body.y = 21.0f;
			this.legFL.visible = true;
			this.legFR.visible = true;
			this.legBL.visible = true;
			this.legBR.visible = true;
			float walk = Mth.cos(limbSwing * 0.9f) * 1.1f * limbSwingAmount;
			this.legFL.xRot = walk;
			this.legBR.xRot = walk;
			this.legFR.xRot = -walk;
			this.legBL.xRot = -walk;
		}
	}
}
