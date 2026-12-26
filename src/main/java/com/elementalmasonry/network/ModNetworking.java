package com.elementalmasonry.network;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.menu.StoneshapingFurnaceMenu;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(DispelFusionPayload.TYPE, DispelFusionPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DispelFusionPayload.TYPE, (payload, context) ->
				context.server().execute(() -> {
					if (context.player().containerMenu instanceof StoneshapingFurnaceMenu menu) {
						menu.dispelFusion();
					}
				}));
	}

	public record DispelFusionPayload() implements CustomPacketPayload {
		public static final Type<DispelFusionPayload> TYPE = new Type<>(ElementalMasonry.id("dispel_fusion"));
		public static final StreamCodec<RegistryFriendlyByteBuf, DispelFusionPayload> STREAM_CODEC =
				StreamCodec.unit(new DispelFusionPayload());

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
