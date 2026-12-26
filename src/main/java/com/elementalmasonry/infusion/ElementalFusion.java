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
	NONE("none", "None", ChatFormatting.GRAY, "fusion_none"),
	GRANITE("granite", "Granite Infused", ChatFormatting.GOLD, "fusion_granite"),
	SAND("sand", "Sand Infused", ChatFormatting.YELLOW, "fusion_sand"),
	CINDER("cinder", "Cinder Infused", ChatFormatting.RED, "fusion_cinder"),
	EMBER("ember", "Ember Infused", ChatFormatting.GOLD, "fusion_ember"),
	GLACIAL("glacial", "Glacial Infused", ChatFormatting.AQUA, "fusion_glacial"),
	FROSTFIRE("frostfire", "Frostfire Infused", ChatFormatting.LIGHT_PURPLE, "fusion_frostfire");

	public static final Codec<ElementalFusion> CODEC = StringRepresentable.fromEnum(ElementalFusion::values);
	public static final StreamCodec<ByteBuf, ElementalFusion> STREAM_CODEC =
			ByteBufCodecs.idMapper(id -> values()[Math.max(0, Math.min(id, values().length - 1))], ElementalFusion::ordinal);

	private final String id;
	private final String displayName;
	private final ChatFormatting color;
	private final ResourceLocation iconTexture;

	ElementalFusion(String id, String displayName, ChatFormatting color, String iconName) {
		this.id = id;
		this.displayName = displayName;
		this.color = color;
		this.iconTexture = ElementalMasonry.id("textures/gui/" + iconName + ".png");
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
