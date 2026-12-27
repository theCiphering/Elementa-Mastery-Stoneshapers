package com.elementalmasonry.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;

/**
 * 3D attachments for both Shaman Villager variants:
 * - Ivory Variant (Plains/Desert/Savanna): Leather headband, gold brow clasp, 3-plume blue feather crest,
 *   and twisted ram-skull staff with curved horns and vine.
 * - Spirit Variant (Taiga/Snow/Swamp/Jungle): Woven headband with side feathers, flowing dark hair drapes,
 *   and dreamcatcher hoop staff with hanging feathers.
 */
public class ShamanAccessoriesModel extends Model {
	private final ModelPart ivoryHead;
	private final ModelPart ivoryStaff;
	private final ModelPart spiritHead;
	private final ModelPart spiritStaff;

	public ShamanAccessoriesModel(ModelPart root) {
		super(RenderType::entityCutoutNoCull);
		this.ivoryHead = root.getChild("ivory_head");
		this.ivoryStaff = root.getChild("ivory_staff");
		this.spiritHead = root.getChild("spirit_head");
		this.spiritStaff = root.getChild("spirit_staff");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// ------------------------------------------------------------------
		// IVORY VARIANT HEADPIECE (Ref 1: headband + gold clasp + 3 blue feathers)
		// ------------------------------------------------------------------
		PartDefinition ivoryHead = root.addOrReplaceChild("ivory_head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-4.0f, -9.0f, -4.0f, 8.0f, 2.0f, 8.0f, new CubeDeformation(0.55f))
				.texOffs(34, 0).addBox(-1.0f, -9.5f, -5.0f, 2.0f, 2.0f, 1.0f),
				PartPose.ZERO);

		ivoryHead.addOrReplaceChild("ivory_feather_center", CubeListBuilder.create()
				.texOffs(42, 0).addBox(-1.0f, -7.0f, -0.5f, 2.0f, 7.0f, 1.0f),
				PartPose.offsetAndRotation(0.0f, -9.2f, -4.3f, -0.18f, 0.0f, 0.0f));

		ivoryHead.addOrReplaceChild("ivory_feather_left", CubeListBuilder.create()
				.texOffs(50, 0).addBox(-1.0f, -6.0f, -0.5f, 2.0f, 6.0f, 1.0f),
				PartPose.offsetAndRotation(1.1f, -9.0f, -4.1f, -0.20f, 0.0f, 0.28f));

		ivoryHead.addOrReplaceChild("ivory_feather_right", CubeListBuilder.create()
				.texOffs(57, 0).addBox(-1.0f, -6.0f, -0.5f, 2.0f, 6.0f, 1.0f),
				PartPose.offsetAndRotation(-1.1f, -9.0f, -4.1f, -0.20f, 0.0f, -0.28f));

		// ------------------------------------------------------------------
		// IVORY VARIANT STAFF (Ref 1: twisted dark shaft + ram skull + curved horns + vine)
		// ------------------------------------------------------------------
		PartDefinition ivoryStaff = root.addOrReplaceChild("ivory_staff", CubeListBuilder.create()
				.texOffs(0, 14).addBox(-1.0f, -4.0f, -1.0f, 2.0f, 20.0f, 2.0f)
				.texOffs(0, 38).addBox(-1.0f, 16.0f, -1.0f, 2.0f, 3.0f, 2.0f, new CubeDeformation(-0.15f))
				.texOffs(10, 14).addBox(-2.0f, -9.0f, -2.5f, 4.0f, 5.0f, 4.0f)
				.texOffs(10, 24).addBox(-1.0f, -6.0f, -3.5f, 2.0f, 3.0f, 2.0f)
				.texOffs(48, 14).addBox(-2.0f, -8.0f, -2.5f, 4.0f, 2.0f, 4.0f, new CubeDeformation(0.08f))
				.texOffs(10, 32).addBox(-1.0f, -3.0f, -1.0f, 2.0f, 9.0f, 2.0f, new CubeDeformation(0.22f)),
				PartPose.offsetAndRotation(-6.2f, 4.5f, -2.4f, 0.08f, 0.12f, 0.06f));

		// Curved ram horns (left & right arcs)
		PartDefinition hornL = ivoryStaff.addOrReplaceChild("horn_base_l", CubeListBuilder.create()
				.texOffs(28, 14).addBox(0.0f, -1.0f, -1.0f, 4.0f, 2.0f, 2.0f),
				PartPose.offsetAndRotation(1.5f, -8.8f, -0.4f, 0.0f, 0.0f, -0.45f));
		PartDefinition hornL2 = hornL.addOrReplaceChild("horn_curve_l", CubeListBuilder.create()
				.texOffs(28, 20).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				PartPose.offsetAndRotation(3.5f, -0.2f, 0.2f, 0.15f, 0.0f, 0.42f));
		hornL2.addOrReplaceChild("horn_tip_l", CubeListBuilder.create()
				.texOffs(38, 20).addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(-0.2f, 3.5f, -0.4f, -0.35f, 0.0f, 0.75f));

		PartDefinition hornR = ivoryStaff.addOrReplaceChild("horn_base_r", CubeListBuilder.create()
				.texOffs(28, 14).mirror().addBox(-4.0f, -1.0f, -1.0f, 4.0f, 2.0f, 2.0f),
				PartPose.offsetAndRotation(-1.5f, -8.8f, -0.4f, 0.0f, 0.0f, 0.45f));
		PartDefinition hornR2 = hornR.addOrReplaceChild("horn_curve_r", CubeListBuilder.create()
				.texOffs(28, 20).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 4.0f, 2.0f),
				PartPose.offsetAndRotation(-3.5f, -0.2f, 0.2f, 0.15f, 0.0f, -0.42f));
		hornR2.addOrReplaceChild("horn_tip_r", CubeListBuilder.create()
				.texOffs(38, 20).mirror().addBox(-1.0f, 0.0f, -1.0f, 2.0f, 3.0f, 2.0f, new CubeDeformation(-0.25f)),
				PartPose.offsetAndRotation(0.2f, 3.5f, -0.4f, -0.35f, 0.0f, -0.75f));

		// ------------------------------------------------------------------
		// SPIRIT VARIANT HEADPIECE (Ref 2: woven headband + side feathers + dark flowing hair)
		// ------------------------------------------------------------------
		PartDefinition spiritHead = root.addOrReplaceChild("spirit_head", CubeListBuilder.create()
				.texOffs(64, 0).addBox(-4.0f, -9.0f, -4.0f, 8.0f, 2.0f, 8.0f, new CubeDeformation(0.55f))
				.texOffs(64, 12).addBox(-4.0f, -7.0f, 4.0f, 8.0f, 11.0f, 1.0f)
				.texOffs(84, 12).addBox(4.0f, -7.0f, -1.0f, 1.0f, 9.0f, 5.0f)
				.texOffs(98, 12).addBox(-5.0f, -7.0f, -1.0f, 1.0f, 9.0f, 5.0f),
				PartPose.ZERO);

		spiritHead.addOrReplaceChild("spirit_feather_l", CubeListBuilder.create()
				.texOffs(98, 0).addBox(-0.5f, -5.0f, -1.0f, 1.0f, 5.0f, 2.0f),
				PartPose.offsetAndRotation(4.5f, -8.0f, -0.5f, -0.25f, 0.15f, 0.55f));

		spiritHead.addOrReplaceChild("spirit_feather_r", CubeListBuilder.create()
				.texOffs(106, 0).addBox(-0.5f, -5.0f, -1.0f, 1.0f, 5.0f, 2.0f),
				PartPose.offsetAndRotation(-4.5f, -8.0f, -0.5f, -0.25f, -0.15f, -0.55f));

		// ------------------------------------------------------------------
		// SPIRIT VARIANT STAFF (Ref 2: wooden staff + red grip + dreamcatcher hoop + feathers)
		// ------------------------------------------------------------------
		PartDefinition spiritStaff = root.addOrReplaceChild("spirit_staff", CubeListBuilder.create()
				.texOffs(64, 28).addBox(-1.0f, -4.0f, -1.0f, 2.0f, 23.0f, 2.0f)
				.texOffs(74, 28).addBox(-1.0f, -2.0f, -1.0f, 2.0f, 6.0f, 2.0f, new CubeDeformation(0.22f))
				.texOffs(84, 28).addBox(-3.0f, -11.0f, -0.5f, 6.0f, 1.0f, 1.0f)
				.texOffs(84, 28).addBox(-3.0f, -5.0f, -0.5f, 6.0f, 1.0f, 1.0f)
				.texOffs(84, 32).addBox(-3.5f, -10.5f, -0.5f, 1.0f, 6.0f, 1.0f)
				.texOffs(84, 32).addBox(2.5f, -10.5f, -0.5f, 1.0f, 6.0f, 1.0f)
				.texOffs(90, 32).addBox(-2.5f, -10.0f, -0.5f, 5.0f, 5.0f, 1.0f, new CubeDeformation(-0.35f)),
				PartPose.offsetAndRotation(6.2f, 4.5f, -2.4f, 0.08f, -0.12f, -0.06f));

		spiritStaff.addOrReplaceChild("dangling_feather_1", CubeListBuilder.create()
				.texOffs(104, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
				PartPose.offsetAndRotation(-2.2f, -4.2f, 0.0f, 0.1f, 0.0f, 0.18f));

		spiritStaff.addOrReplaceChild("dangling_feather_2", CubeListBuilder.create()
				.texOffs(104, 32).addBox(-0.5f, 0.0f, -0.5f, 1.0f, 4.0f, 1.0f),
				PartPose.offsetAndRotation(2.2f, -4.2f, 0.0f, 0.1f, 0.0f, -0.18f));

		return LayerDefinition.create(mesh, 128, 64);
	}

	public void configure(boolean spiritVariant, ModelPart parentHead, float limbSwing, float limbSwingAmount, float ageInTicks) {
		this.ivoryHead.visible = !spiritVariant;
		this.ivoryStaff.visible = !spiritVariant;
		this.spiritHead.visible = spiritVariant;
		this.spiritStaff.visible = spiritVariant;

		ModelPart activeHead = spiritVariant ? this.spiritHead : this.ivoryHead;
		activeHead.copyFrom(parentHead);

		float walkSway = Mth.cos(limbSwing * 0.6662f) * 0.12f * limbSwingAmount;
		float idleBob = Mth.sin(ageInTicks * 0.08f) * 0.025f;

		if (spiritVariant) {
			this.spiritStaff.xRot = 0.08f + walkSway;
			this.spiritStaff.zRot = -0.06f + idleBob;
		} else {
			this.ivoryStaff.xRot = 0.08f - walkSway;
			this.ivoryStaff.zRot = 0.06f - idleBob;
		}
	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
		if (this.ivoryHead.visible) {
			this.ivoryHead.render(poseStack, buffer, packedLight, packedOverlay, color);
		}
		if (this.ivoryStaff.visible) {
			this.ivoryStaff.render(poseStack, buffer, packedLight, packedOverlay, color);
		}
		if (this.spiritHead.visible) {
			this.spiritHead.render(poseStack, buffer, packedLight, packedOverlay, color);
		}
		if (this.spiritStaff.visible) {
			this.spiritStaff.render(poseStack, buffer, packedLight, packedOverlay, color);
		}
	}
}
