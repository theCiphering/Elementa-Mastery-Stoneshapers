package com.elementalmasonry.infusion;

import com.elementalmasonry.ElementalMasonry;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;

public enum ElementalFusion implements StringRepresentable {
	NONE("none", "None", ChatFormatting.GRAY, "fusion_none", 0.0f),
	GRANITE("granite", "Granite Infused", ChatFormatting.GOLD, "fusion_granite", 0.1f),
	SAND("sand", "Sand Infused", ChatFormatting.YELLOW, "fusion_sand", 0.2f),
	CINDER("cinder", "Cinder Infused", ChatFormatting.RED, "fusion_cinder", 0.3f),
	EMBER("ember", "Ember Infused", ChatFormatting.GOLD, "fusion_ember", 0.4f),
	GLACIAL("glacial", "Glacial Infused", ChatFormatting.AQUA, "fusion_glacial", 0.5f),
	FROSTFIRE("frostfire", "Frostfire Infused", ChatFormatting.LIGHT_PURPLE, "fusion_frostfire", 0.6f),
	AEROLITH("aerolith", "Aerolith Infused", ChatFormatting.AQUA, "fusion_aerolith", 0.7f),
	DRIPSTONE("dripstone", "Dripstone Infused", ChatFormatting.GOLD, "fusion_dripstone", 0.8f),
	PHALANX("phalanx", "Phalanx Infused", ChatFormatting.GRAY, "fusion_phalanx", 0.9f);

	public static final Codec<ElementalFusion> CODEC = StringRepresentable.fromEnum(ElementalFusion::values);
	public static final StreamCodec<ByteBuf, ElementalFusion> STREAM_CODEC =
			ByteBufCodecs.idMapper(id -> values()[Math.max(0, Math.min(id, values().length - 1))], ElementalFusion::ordinal);

	private final String id;
	private final String displayName;
	private final ChatFormatting color;
	private final ResourceLocation iconTexture;
	private final float modelPredicate;

	ElementalFusion(String id, String displayName, ChatFormatting color, String iconName, float modelPredicate) {
		this.id = id;
		this.displayName = displayName;
		this.color = color;
		this.iconTexture = ElementalMasonry.id("textures/gui/" + iconName + ".png");
		this.modelPredicate = modelPredicate;
	}

	public float getModelPredicate() {
		return this.modelPredicate;
	}

	@Override
	public String getSerializedName() {
		return this.id;
	}

	public String getDisplayName() {
		return this.displayName;
	}

	public ChatFormatting getColor() {
		return this.color;
	}

	public Component getBadgeComponent() {
		return Component.literal(this.displayName).withStyle(this.color);
	}

	public ResourceLocation getIconTexture() {
		return this.iconTexture;
	}

	public int getRequiredHeat() {
		return this == FROSTFIRE ? 550 : 125;
	}

	public static ElementalFusion fromShards(int graniteCount, int emberCount, int glacialCount) {
		if (graniteCount == 4 && emberCount == 0 && glacialCount == 0) {
			return GRANITE;
		}
		if (emberCount == 4 && graniteCount == 0 && glacialCount == 0) {
			return EMBER;
		}
		if (glacialCount == 4 && graniteCount == 0 && emberCount == 0) {
			return GLACIAL;
		}
		return NONE;
	}
}
