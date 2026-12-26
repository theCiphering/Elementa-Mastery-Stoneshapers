package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.LivingCinderEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class LivingCinderModel extends HierarchicalModel<LivingCinderEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart orb0;
	private final ModelPart orb1;
	private final ModelPart orb2;

	public LivingCinderModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.orb0 = root.getChild("orb0");
		this.orb1 = root.getChild("orb1");
		this.orb2 = root.getChild("orb2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		root.addOrReplaceChild("body",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f),
				PartPose.offset(0.0f, 16.0f, 0.0f));

		for (int i = 0; i < 3; i++) {
			root.addOrReplaceChild("orb" + i,
					CubeListBuilder.create()
							.texOffs(0, 16).addBox(-1.5f, -1.5f, -1.5f, 3.0f, 3.0f, 3.0f),
					PartPose.offset(0.0f, 16.0f, 0.0f));
		}

		return LayerDefinition.create(mesh, 32, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(LivingCinderEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float bob = Mth.sin(ageInTicks * 0.14f) * 1.1f;
		this.body.y = 16.0f + bob;
		this.body.yRot = netHeadYaw * Mth.DEG_TO_RAD;
		this.body.xRot = headPitch * Mth.DEG_TO_RAD;

		boolean showOrbs = entity.getOrbCooldown() <= 0;
		this.orb0.visible = showOrbs;
		this.orb1.visible = showOrbs;
		this.orb2.visible = showOrbs;
		if (!showOrbs) {
			return;
		}

		float t = ageInTicks * 0.12f;
		this.orb0.setPos(Mth.cos(t) * 7.0f, 16.0f + bob + Mth.sin(t) * 3.5f, Mth.sin(t) * 7.0f);
		this.orb1.setPos(Mth.cos(t + 2.094f) * 7.0f, 16.0f + bob - Mth.sin(t + 2.094f) * 4.5f, Mth.sin(t + 2.094f) * 5.0f);
		this.orb2.setPos(Mth.sin(t + 4.188f) * 5.5f, 16.0f + bob + Mth.cos(t + 4.188f) * 5.5f, Mth.cos(t + 4.188f) * 6.5f);
	}
}
