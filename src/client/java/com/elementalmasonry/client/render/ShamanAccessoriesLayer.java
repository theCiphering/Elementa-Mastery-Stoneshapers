package com.elementalmasonry.client.render;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.model.ShamanAccessoriesModel;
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
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerDataHolder;

public class ShamanAccessoriesLayer<T extends LivingEntity & VillagerDataHolder, M extends EntityModel<T> & HeadedModel>
		extends RenderLayer<T, M> {
	private static final ResourceLocation TEXTURE =
			ElementalMasonry.id("textures/entity/villager/shaman_accessories.png");
	private static final ResourceLocation GLOW_TEXTURE =
			ElementalMasonry.id("textures/entity/villager/shaman_accessories_glow.png");

	private final ShamanAccessoriesModel accessoriesModel;

	public ShamanAccessoriesLayer(RenderLayerParent<T, M> parent, EntityModelSet modelSet) {
		super(parent);
		this.accessoriesModel = new ShamanAccessoriesModel(modelSet.bakeLayer(ModModelLayers.SHAMAN_ACCESSORIES));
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
		VillagerData data = entity.getVillagerData();
		if (ModVillagers.SHAMAN == null || data.getProfession() != ModVillagers.SHAMAN) {
			return;
		}

		boolean spiritVariant = ModVillagers.isSpiritVariant(data.getType());
		this.accessoriesModel.configure(spiritVariant, this.getParentModel().getHead(), limbSwing, limbSwingAmount, ageInTicks);

		int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0.0f);
		VertexConsumer baseConsumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
		this.accessoriesModel.renderToBuffer(poseStack, baseConsumer, packedLight, overlay);

		VertexConsumer glowConsumer = bufferSource.getBuffer(RenderType.eyes(GLOW_TEXTURE));
		this.accessoriesModel.renderToBuffer(poseStack, glowConsumer, LightTexture.FULL_BRIGHT, overlay);
	}
}
