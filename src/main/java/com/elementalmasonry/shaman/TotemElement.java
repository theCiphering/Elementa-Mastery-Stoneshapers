package com.elementalmasonry.shaman;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/**
 * Elemental attunement bound to a player's Shaman Totem.
 * Awakened totems last 5 hours (360,000 ticks) while placed in the world and do not drain in inventory.
 */
public enum TotemElement implements StringRepresentable {
	NONE("none", "Shaman Totem", ChatFormatting.WHITE),
	MELODIES("melodies", "Totem of Melodies", ChatFormatting.GOLD),
	IGNITION("ignition", "Totem of Ignition", ChatFormatting.RED),
	EXHAUSTION("exhaustion", "Totem of Exhaustion", ChatFormatting.YELLOW),
	LEVITY("levity", "Totem of Levity", ChatFormatting.AQUA),
	TREMORS("tremors", "Totem of Tremors", ChatFormatting.GOLD),
	BULWARK("bulwark", "Totem of Bulwark", ChatFormatting.GRAY);

	public static final int MAX_DURATION_TICKS = 5 * 60 * 60 * 20; // 5 hours = 360,000 ticks

	public static final Codec<TotemElement> CODEC = StringRepresentable.fromEnum(TotemElement::values);
	public static final StreamCodec<ByteBuf, TotemElement> STREAM_CODEC =
			ByteBufCodecs.idMapper(i -> values()[Math.max(0, Math.min(values().length - 1, i))], Enum::ordinal);

	private final String id;
	private final String displayName;
	private final ChatFormatting color;

	TotemElement(String id, String displayName, ChatFormatting color) {
		this.id = id;
		this.displayName = displayName;
		this.color = color;
	}

	@Override
	public String getSerializedName() {
		return this.id;
	}

	public String displayName() {
		return this.displayName;
	}

	public ChatFormatting color() {
		return this.color;
	}

	public Component formattedName() {
		return Component.literal(this.displayName).withStyle(this.color);
	}

	public static TotemElement fromId(String id) {
		for (TotemElement value : values()) {
			if (value.id.equals(id)) {
				return value;
			}
		}
		return NONE;
	}

	public static String formatDuration(int ticks) {
		int totalSeconds = Math.max(0, ticks / 20);
		int hours = totalSeconds / 3600;
		int minutes = (totalSeconds % 3600) / 60;
		int seconds = totalSeconds % 60;
		if (hours > 0) {
			return hours + "h " + minutes + "m";
		}
		if (minutes > 0) {
			return minutes + "m " + seconds + "s";
		}
		return seconds + "s";
	}
}
