package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.SandstoneSentinelEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class SandstoneSentinelModel extends HierarchicalModel<SandstoneSentinelEntity> {
	private final ModelPart root;
	private final ModelPart head;
	private final ModelPart[] pillars = new ModelPart[12];
	private final float[] baseY = new float[12];

	public SandstoneSentinelModel(ModelPart root) {
		this.root = root;
		this.head = root.getChild("head");
		for (int i = 0; i < 12; i++) {
			this.pillars[i] = root.getChild("pillar_" + i);
			this.baseY[i] = this.pillars[i].y;
		}
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Floating sandstone head (8x8x8, lowered slightly)
		root.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f),
				PartPose.offset(0.0f, 7.0f, 0.0f));

		// 12 larger detached sandstone pillars (3x15x3) arranged in 3 Blaze rings resting on the ground (y=9..24)
		float[] ringRadii = {4.8f, 7.5f, 10.2f};
		for (int i = 0; i < 12; i++) {
			int ring = i / 4;
			int idx = i % 4;
			float angle = (idx * Mth.HALF_PI) + (ring * 0.40f);
			float px = Mth.cos(angle) * ringRadii[ring];
			float pz = Mth.sin(angle) * ringRadii[ring];
			root.addOrReplaceChild("pillar_" + i,
					CubeListBuilder.create()
							.texOffs(0, 16).addBox(-1.5f, 0.0f, -1.5f, 3.0f, 15.0f, 3.0f),
					PartPose.offset(px, 9.0f, pz));
		}

		return LayerDefinition.create(mesh, 64, 32);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(SandstoneSentinelEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		int missing = entity.getMissingRods();
		if (missing >= 12) {
			this.head.y = 20.0f;
			this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD * 0.25f;
			this.head.xRot = 0.2f;
			this.head.zRot = 0.15f;
		} else {
			this.head.y = 7.0f + Mth.sin(ageInTicks * 0.1f) * 0.75f;
			this.head.yRot = netHeadYaw * Mth.DEG_TO_RAD;
			this.head.xRot = headPitch * Mth.DEG_TO_RAD;
			this.head.zRot = 0.0f;
		}

		float walkStrength = Mth.clamp(limbSwingAmount * 2.2f, 0.0f, 1.0f);

		for (int i = 0; i < 12; i++) {
			this.pillars[i].visible = (i >= missing);
			if (!this.pillars[i].visible) {
				continue;
			}
			float phase = (i % 2 == 0) ? 0.0f : Mth.PI;
			phase += (i / 4) * 0.85f;
			float stepCycle = Mth.sin(limbSwing * 0.95f + phase);
			float lift = Math.max(0.0f, stepCycle) * 3.2f * walkStrength;
			float idleBreath = Mth.sin(ageInTicks * 0.08f + i * 0.5f) * 0.25f * (1.0f - walkStrength);

			this.pillars[i].y = this.baseY[i] - lift + idleBreath;
			// Point the next ready rod forward when targeting
			if (i == missing && entity.isAggressive()) {
				this.pillars[i].xRot = -1.1f;
			} else {
				this.pillars[i].xRot = Mth.cos(limbSwing * 0.95f + phase) * 0.18f * walkStrength;
			}
		}
	}
}
