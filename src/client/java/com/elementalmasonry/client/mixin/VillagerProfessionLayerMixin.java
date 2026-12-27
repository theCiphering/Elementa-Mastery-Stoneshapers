package com.elementalmasonry.client.mixin;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.registry.ModVillagers;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.VillagerHeadModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.layers.VillagerProfessionLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(VillagerProfessionLayer.class)
public abstract class VillagerProfessionLayerMixin<T extends LivingEntity & VillagerDataHolder, M extends EntityModel<T> & VillagerHeadModel>
		extends RenderLayer<T, M> {
	@Shadow
	@Final
	private String path;

	protected VillagerProfessionLayerMixin(RenderLayerParent<T, M> renderer) {
		super(renderer);
	}

	@Inject(
			method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;ILnet/minecraft/world/entity/LivingEntity;FFFFFF)V",
			at = @At("HEAD"),
			cancellable = true
	)
	private void elementalMasonry$renderBiomeShamanOutfit(
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			T livingEntity,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch,
			CallbackInfo ci
	) {
		if (livingEntity.isInvisible() || livingEntity.isBaby() || ModVillagers.SHAMAN == null) {
			return;
		}
		VillagerData data = livingEntity.getVillagerData();
		if (data.getProfession() != ModVillagers.SHAMAN) {
			return;
		}

		boolean spirit = ModVillagers.isSpiritVariant(data.getType());
		String variantFile = spirit ? "shaman_spirit" : "shaman_ivory";
		ResourceLocation texture = ElementalMasonry.id("textures/entity/" + this.path + "/profession/" + variantFile + ".png");

		M model = this.getParentModel();
		model.hatVisible(true);
		renderColoredCutoutModel(model, texture, poseStack, bufferSource, packedLight, livingEntity, -1);
		ci.cancel();
	}
}
