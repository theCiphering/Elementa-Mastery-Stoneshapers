package com.elementalmasonry.client.model;

import com.elementalmasonry.entity.CobblerEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

public class CobblerModel extends HierarchicalModel<CobblerEntity> {
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart upperShell;
	private final ModelPart lowerShell;
	private final ModelPart innerFace;
	private final ModelPart geodeCrystals;
	private final ModelPart leftArm;
	private final ModelPart rightArm;
	private final ModelPart collar;
	private final ModelPart leftLeg;
	private final ModelPart rightLeg;

	public CobblerModel(ModelPart root) {
		this.root = root;
		this.body = root.getChild("body");
		this.upperShell = this.body.getChild("upper_shell");
		this.lowerShell = this.body.getChild("lower_shell");
		this.innerFace = this.body.getChild("inner_face");
		this.geodeCrystals = this.body.getChild("geode_crystals");
		this.leftArm = this.body.getChild("left_arm");
		this.rightArm = this.body.getChild("right_arm");
		this.collar = this.upperShell.getChild("collar");
		this.leftLeg = root.getChild("left_leg");
		this.rightLeg = root.getChild("right_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		// Converted directly from models/cobbler.bbmodel (Blockbench 5.0)
		PartDefinition body = root.addOrReplaceChild("body",
				CubeListBuilder.create()
						// back_spine
						.texOffs(5, 3).addBox(-5.0f, -4.2f, 4.0f, 10.0f, 9.0f, 2.0f)
						// cheek_left
						.texOffs(14, 24).addBox(4.0f, -2.2f, -4.0f, 2.0f, 7.0f, 8.0f)
						// cheek_right
						.texOffs(13, 24).addBox(-6.0f, -2.2f, -4.0f, 2.0f, 7.0f, 8.0f),
				PartPose.offset(0.0f, 15.2f, 0.0f));

		PartDefinition geodeCrystals = body.addOrReplaceChild("geode_crystals",
				CubeListBuilder.create(),
				PartPose.offset(0.0f, 0.4f, -2.2f));

		PartDefinition crystalLeftTall = geodeCrystals.addOrReplaceChild("crystal_left_tall",
				CubeListBuilder.create(),
				PartPose.offsetAndRotation(2.4f, -0.4f, -1.0f, 0.22f, -0.18f, -0.42f));

		crystalLeftTall.addOrReplaceChild("crystal_left_tall_cube_r1",
				CubeListBuilder.create()
						.texOffs(0, 16).addBox(-1.2601f, 0.0681f, -1.1407f, 2.0f, 3.0f, 2.0f),
				PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.1238f, 0.3272f, -1.6812f));

		geodeCrystals.addOrReplaceChild("crystal_left_low",
				CubeListBuilder.create()
						.texOffs(10, 16).addBox(-0.0643f, 0.6352f, -2.3055f, 1.0f, 2.0f, 1.0f),
				PartPose.offsetAndRotation(1.6f, 1.1f, -1.3f, 0.35f, 0.25f, -0.68f));

		geodeCrystals.addOrReplaceChild("crystal_right_upper",
				CubeListBuilder.create()
						.texOffs(20, 16).addBox(0.7084f, 2.4176f, -1.4382f, 2.0f, 2.0f, 2.0f),
				PartPose.offsetAndRotation(-2.5f, -1.1f, -0.8f, 0.18f, 0.22f, 0.55f));

		geodeCrystals.addOrReplaceChild("crystal_right_low",
				CubeListBuilder.create()
						.texOffs(30, 16).addBox(-1.5115f, -0.8015f, 0.4029f, 1.0f, 2.0f, 1.0f),
				PartPose.offsetAndRotation(-2.2f, 0.9f, -1.2f, 0.30f, -0.20f, 0.38f));

		body.addOrReplaceChild("inner_face",
				CubeListBuilder.create()
						.texOffs(49, 15).addBox(-3.15f, -0.85f, -1.15f, 6.0f, 4.0f, 2.0f),
				PartPose.offset(0.15f, -0.35f, -2.85f));

		PartDefinition upperShell = body.addOrReplaceChild("upper_shell",
				CubeListBuilder.create()
						// upper_dome
						.texOffs(3, 26).addBox(-5.0f, -1.0f, -7.2f, 10.0f, 2.0f, 9.0f)
						// upper_crown
						.texOffs(50, 24).addBox(-5.0f, -3.0f, -6.2f, 10.0f, 2.0f, 8.0f)
						// brow_center
						.texOffs(58, 31).addBox(-4.0f, 0.0f, -8.2f, 8.0f, 2.0f, 2.0f),
				PartPose.offset(0.0f, -2.2f, 2.2f));

		// Cute dyeable bandana wrapped around the Cobbler's upper head with side tails
		upperShell.addOrReplaceChild("collar",
				CubeListBuilder.create()
						.texOffs(40, 82).addBox(-5.25f, -2.6f, -6.4f, 10.5f, 1.4f, 8.4f)
						.texOffs(80, 82).addBox(5.15f, -2.5f, -0.5f, 1.1f, 2.2f, 1.6f),
				PartPose.ZERO);

		body.addOrReplaceChild("lower_shell",
				CubeListBuilder.create()
						// lower_belly
						.texOffs(5, 29).addBox(-5.0f, 2.6f, -6.2f, 10.0f, 2.0f, 8.0f)
						// lower_lip
						.texOffs(82, 52).addBox(-4.0f, 0.6f, -8.2f, 9.0f, 2.0f, 2.0f),
				PartPose.offset(0.0f, 2.2f, 2.2f));

		body.addOrReplaceChild("left_arm",
				CubeListBuilder.create()
						.texOffs(0, 68).addBox(-1.4f, -0.8f, -1.6f, 3.0f, 6.0f, 4.0f),
				PartPose.offset(6.4f, 0.6f, -0.4f));

		body.addOrReplaceChild("right_arm",
				CubeListBuilder.create()
						.texOffs(0, 68).addBox(-0.7f, -1.1f, -1.8f, 3.0f, 6.0f, 4.0f),
				PartPose.offset(-6.3f, 0.9f, -0.2f));

		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create()
						.texOffs(0, 82).addBox(-1.7f, -0.5f, -1.0f, 3.0f, 5.0f, 3.0f),
				PartPose.offset(2.7f, 19.5f, 0.0f));

		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create()
						.texOffs(14, 82).addBox(-1.3f, -0.5f, -1.0f, 3.0f, 5.0f, 3.0f),
				PartPose.offset(-2.7f, 19.5f, 0.0f));

		return LayerDefinition.create(mesh, 128, 128);
	}

	@Override
	public ModelPart root() {
		return this.root;
	}

	@Override
	public void setupAnim(CobblerEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
		float curl = entity.getCurlProgress(0.0f);
		float active = 1.0f - curl;

		float walkStrength = Mth.clamp(limbSwingAmount * 1.9f, 0.0f, 1.0f) * active;
		float stride = Mth.cos(limbSwing * 0.95f);
		float lift = Mth.sin(limbSwing * 0.95f);
		float breathe = Mth.sin(ageInTicks * 0.09f) * 0.025f * active;

		// Defensive headbutt: brief wind-up followed by a snappy forward lunge
		float headbuttPitch = 0.0f;
		float headbuttZ = 0.0f;
		float headbuttArmBack = 0.0f;
		float headbuttShellClamp = 0.0f;
		int hbTicks = entity.getHeadbuttAnimationTicks();
		if (hbTicks > 0 && active > 0.2f) {
			float progress = (10.0f - hbTicks) / 10.0f;
			if (progress < 0.28f) {
				float wind = Mth.sin((progress / 0.28f) * Mth.HALF_PI);
				headbuttPitch = -0.18f * wind;
				headbuttZ = 0.8f * wind;
				headbuttArmBack = 0.25f * wind;
			} else {
				float lunge = Mth.sin(((progress - 0.28f) / 0.72f) * Mth.PI);
				headbuttPitch = 0.58f * lunge;
				headbuttZ = -3.0f * lunge;
				headbuttArmBack = 0.55f * lunge;
				headbuttShellClamp = 0.07f * lunge;
			}
		}

		// Body waddle bob + flush ground drop when curled into a boulder
		float waddleBob = Math.abs(stride) * 0.65f * walkStrength;
		this.body.y = Mth.lerp(curl, 15.2f + waddleBob, 18.0f);
		this.body.z = headbuttZ;
		this.body.xRot = headbuttPitch;
		this.body.zRot = lift * 0.09f * walkStrength;

		// Upper & lower clamshells breathe softly while active and clamp shut to seal the front window when curled
		this.upperShell.y = Mth.lerp(curl, -2.2f, -1.4f);
		this.upperShell.xRot = Mth.lerp(curl, -0.04f - breathe + headbuttShellClamp, 0.16f);

		this.lowerShell.y = Mth.lerp(curl, 2.2f, 1.4f);
		this.lowerShell.xRot = Mth.lerp(curl, 0.03f + breathe * 0.6f - headbuttShellClamp, -0.14f);

		// Inner face peeks & tracks look direction gently when active; retracts safely behind the closed shell when curled
		this.innerFace.z = Mth.lerp(curl, -2.85f, 0.9f);
		this.innerFace.yRot = Mth.clamp(netHeadYaw * Mth.DEG_TO_RAD * 0.28f, -0.35f, 0.35f) * active;
		this.innerFace.xRot = Mth.clamp(headPitch * Mth.DEG_TO_RAD * 0.20f, -0.22f, 0.22f) * active;
		this.geodeCrystals.z = Mth.lerp(curl, -2.2f, 1.6f);

		// Stone arms swing briskly opposite legs when walking and tuck flush against the cheeks when curled
		float idleSway = Mth.sin(ageInTicks * 0.07f) * 0.04f * active;
		this.leftArm.x = Mth.lerp(curl, 6.4f, 4.2f);
		this.rightArm.x = Mth.lerp(curl, -6.3f, -4.9f);
		this.leftArm.y = Mth.lerp(curl, 0.6f, 0.1f);
		this.rightArm.y = Mth.lerp(curl, 0.9f, 0.4f);
		this.leftArm.xRot = -stride * 0.62f * walkStrength + headbuttArmBack - curl * 0.28f;
		this.rightArm.xRot = stride * 0.62f * walkStrength + headbuttArmBack - curl * 0.28f;
		this.leftArm.zRot = -idleSway - 0.06f * walkStrength + curl * 0.22f;
		this.rightArm.zRot = idleSway + 0.06f * walkStrength - curl * 0.22f;

		// Short legs waddle with subtle step lift and fold completely up inside the lower shell when curled
		this.leftLeg.y = Mth.lerp(curl, 19.5f - Math.max(0.0f, lift) * 0.9f * walkStrength, 20.8f);
		this.rightLeg.y = Mth.lerp(curl, 19.5f - Math.max(0.0f, -lift) * 0.9f * walkStrength, 20.8f);
		this.leftLeg.z = Mth.lerp(curl, 0.0f, -1.2f);
		this.rightLeg.z = Mth.lerp(curl, 0.0f, -1.2f);
		this.leftLeg.xRot = stride * 0.68f * walkStrength + curl * 1.35f;
		this.rightLeg.xRot = -stride * 0.68f * walkStrength + curl * 1.35f;

		this.collar.visible = entity.isTame();
	}
}
