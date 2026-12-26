package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.RagingMagmaEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class RagingMagmaModel extends HierarchicalModel<RagingMagmaEntity> {
	private final ModelPart root;
	private final ModelPart chest;
	private final ModelPart head;
	private final ModelPart waist;
	private final ModelPart tail;
	private final ModelPart rightArm;
	private final ModelPart leftArm;
	private final ModelPart orb0;
	private final ModelPart orb1;
	private final ModelPart orb2;

	public RagingMagmaModel(ModelPart root) {
		this.root = root;
		this.chest = root.getChild("chest");
		this.head = root.getChild("head");
		this.waist = root.getChild("waist");
		this.tail = root.getChild("tail");
		this.rightArm = root.getChild("right_arm");
		this.leftArm = root.getChild("left_arm");
		this.orb0 = root.getChild("orb0");
		this.orb1 = root.getChild("orb1");
		this.orb2 = root.getChild("orb2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Voidwalker-inspired hunched broad upper chest/shoulders
		root.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(0, 0).addBox(-9.0f, -6.0f, -6.0f, 18.0f, 12.0f, 12.0f),
				PartPose.offset(0.0f, 2.0f, 0.0f));

		// Small sunken head nestled forward into the hunched shoulders
		root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(60, 0).addBox(-4.0f, -4.0f, -7.0f, 8.0f, 8.0f, 8.0f),
				PartPose.offset(0.0f, 0.0f, -3.0f));

		// Tapering Voidwalker waist & grounded magma-vortex tail
		root.addOrReplaceChild("waist",
				CubeListBuilder.create().texOffs(0, 24).addBox(-5.0f, 0.0f, -4.0f, 10.0f, 8.0f, 8.0f),
				PartPose.offset(0.0f, 8.0f, 0.0f));
		root.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(36, 24).addBox(-2.5f, 0.0f, -2.5f, 5.0f, 8.0f, 5.0f),
				PartPose.offset(0.0f, 16.0f, 0.0f));

		// Massive hunched arms with heavy magma bracer-fists hanging forward
		root.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(60, 16).addBox(-6.0f, -2.0f, -3.0f, 6.0f, 14.0f, 6.0f)
						.texOffs(84, 16).addBox(-6.5f, 6.0f, -3.5f, 7.0f, 5.0f, 7.0f),
				PartPose.offset(-9.5f, 1.0f, -1.0f));
		root.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(60, 16).mirror().addBox(0.0f, -2.0f, -3.0f, 6.0f, 14.0f, 6.0f)
						.texOffs(84, 16).mirror().addBox(-0.5f, 6.0f, -3.5f, 7.0f, 5.0f, 7.0f),
				PartPose.offset(9.5f, 1.0f, -1.0f));

		// 3 larger magma orbs (6x6x6) orbiting much further away
		for (int i = 0; i < 3; i++) {
			root.addOrReplaceChild("orb" + i,
					CubeListBuilder.create().texOffs(0, 44).addBox(-3.0f, -3.0f, -3.0f, 6.0f, 6.0f, 6.0f),
					PartPose.offset(0.0f, 2.0f, 0.0f));
		}

		return LayerDefinition.create(mesh, 128, 64);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(RagingMagmaEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float hover = Mth.sin(ageInTicks * 0.1f) * 0.9f;
		this.chest.y = 2.0f + hover;
		this.head.y = 0.0f + hover;
		this.waist.y = 8.0f + hover * 0.7f;
		this.tail.y = 16.0f + hover * 0.35f;
		this.tail.xRot = 0.18f + Mth.sin(ageInTicks * 0.12f) * 0.08f;

		this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.7f;
		this.head.xRot = headPitch * Mth.DEG_TO_RAD * 0.6f;

		this.rightArm.y = 1.0f + hover;
		this.leftArm.y = 1.0f + hover;
		this.rightArm.xRot = -0.35f + Mth.cos(limbSwing * 0.6662f + Mth.PI) * 0.65f * limbSwingAmount;
		this.leftArm.xRot = -0.35f + Mth.cos(limbSwing * 0.6662f) * 0.65f * limbSwingAmount;

		int orbs = entity.getOrbsRemaining();
		int recharge = entity.getRechargeTicks();
		ModelPart[] orbParts = {this.orb0, this.orb1, this.orb2};

		float t = ageInTicks * 0.10f;
		if (recharge > 0) {
			float riseProgress = Mth.clamp(1.0f - (recharge / 140.0f), 0.0f, 1.0f);
			float y = Mth.lerp(riseProgress, 32.0f, 2.0f);
			float radius = Mth.lerp(riseProgress, 24.0f, 20.0f);
			for (int i = 0; i < 3; i++) {
				orbParts[i].visible = (y <= 25.5f);
				float ang = t * (0.6f + riseProgress * 0.6f) + i * (Mth.TWO_PI / 3.0f);
				orbParts[i].setPos(Mth.cos(ang) * radius, y + Mth.sin(ageInTicks * 0.15f + i) * 1.2f, Mth.sin(ang) * radius);
			}
		} else {
			for (int i = 0; i < 3; i++) {
				orbParts[i].visible = (i < orbs);
				float ang = t + i * (Mth.TWO_PI / 3.0f);
				orbParts[i].setPos(Mth.cos(ang) * 20.0f, 2.0f + Mth.sin(t * 1.4f + i) * 3.0f, Mth.sin(ang) * 20.0f);
			}
		}
	}
}
