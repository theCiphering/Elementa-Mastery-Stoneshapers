package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.StoneshaperMerchantPackModel;
import com.elementalmasonry.registry.ModVillagers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HeadedModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.VillagerDataHolder;

public class StoneshaperMerchantPackLayer<T extends LivingEntity & VillagerDataHolder, M extends EntityModel<T> & HeadedModel>
		extends RenderLayer<T, M> {
	private static final ResourceLocation TEXTURE =
			ElementalMasonry.id("textures/entity/villager/stoneshaper_merchant_pack.png");
	private static final ResourceLocation GLOW_TEXTURE =
			ElementalMasonry.id("textures/entity/villager/stoneshaper_merchant_pack_glow.png");

	private final StoneshaperMerchantPackModel packModel;

	public StoneshaperMerchantPackLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
		super(parent);
		this.packModel = new StoneshaperMerchantPackModel(modelSet.bakeLayer(ModModelLayers.STONESHAPER_MERCHANT_PACK));
	}

	@Override
	public void render(
			PoseStack poseStack,
			MultiBufferSource bufferSource,
			int packedLight,
			T entity,
			float limbSwing,
			float limbSwingAmount,
			float partialTick,
			float ageInTicks,
			float netHeadYaw,
			float headPitch
	) {
		if (entity.isInvisible() || entity.isBaby()) {
			return;
		}
		if (ModVillagers.STONESHAPER_MERCHANT == null
				|| entity.getVillagerData().getProfession() != ModVillagers.STONESHAPER_MERCHANT) {
			return;
		}

		int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0f);
		VertexConsumer baseConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
		this.packModel.renderToBuffer(poseStack, baseConsumer, packedLight, overlay);

		VertexConsumer glowConsumer = bufferSource.getBuffer(RenderType.eyes(GLOW_TEXTURE));
		this.packModel.renderToBuffer(poseStack, glowConsumer, LightTexture.FULL_BRIGHT, overlay);
	}
}
