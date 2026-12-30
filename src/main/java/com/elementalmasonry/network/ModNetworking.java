package com.elementalmasonry.network;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.menu.StoneshapingFurnaceMenu;
import com.elementalmasonry.shaman.ShamanProgressionState;
import com.elementalmasonry.shaman.ShamanQuestRegistry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ModNetworking {
	private ModNetworking() {
	}

	public static void register() {
		PayloadTypeRegistry.playC2S().register(DispelFusionPayload.TYPE, DispelFusionPayload.STREAM_CODEC);
		PayloadTypeRegistry.playC2S().register(ShamanQuestActionPayload.TYPE, ShamanQuestActionPayload.STREAM_CODEC);
		PayloadTypeRegistry.playS2C().register(OpenShamanTrialsPayload.TYPE, OpenShamanTrialsPayload.STREAM_CODEC);

		ServerPlayNetworking.registerGlobalReceiver(DispelFusionPayload.TYPE, (payload, context) ->
				context.server().execute(() -> {
					if (context.player().containerMenu instanceof StoneshapingFurnaceMenu menu) {
						menu.dispelFusion(context.player());
					}
				}));

		ServerPlayNetworking.registerGlobalReceiver(ShamanQuestActionPayload.TYPE, (payload, context) ->
				context.server().execute(() -> {
					ServerPlayer player = context.player();
					ShamanProgressionState state = ShamanProgressionState.get(context.server());
					UUID campId = parseUuidOrNull(payload.campId());
					switch (payload.action()) {
						case ShamanQuestActionPayload.ACTION_ACCEPT ->
								state.acceptQuest(player.getUUID(), payload.questId());
						case ShamanQuestActionPayload.ACTION_ABANDON ->
								state.abandonQuest(player.getUUID(), payload.questId());
						case ShamanQuestActionPayload.ACTION_COMPLETE ->
								state.completeQuest(player, payload.questId(), campId);
					}
					sendShamanTrials(player, campId);
				}));
	}

	public static void sendShamanTrials(ServerPlayer player, UUID campId) {
		ShamanProgressionState state = ShamanProgressionState.get(player.server);
		ShamanProgressionState.PlayerProgress prog = state.getOrCreate(player.getUUID());
		int campDailies = campId != null ? prog.getCampDailies(campId) : 0;
		int campRank = campId != null ? prog.getCampRank(campId) : 1;
		int campRankProgress = campId != null ? prog.getCampRankProgressPercent(campId) : 0;

		List<String> completed = new ArrayList<>(prog.completedSharedQuests);
		Map<String, Integer> progressMap = new HashMap<>();
		for (ShamanQuestRegistry.ShamanQuest q : ShamanQuestRegistry.all().values()) {
			progressMap.put(q.id(), state.getQuestProgress(player, q));
		}

		ServerPlayNetworking.send(player, new OpenShamanTrialsPayload(
				campId != null ? campId.toString() : "",
				campRank,
				campDailies,
				campRankProgress,
				prog.activeSharedQuestId != null ? prog.activeSharedQuestId : "",
				completed,
				progressMap
		));
	}

	private static UUID parseUuidOrNull(String raw) {
		if (raw == null || raw.isEmpty()) {
			return null;
		}
		try {
			return UUID.fromString(raw);
		} catch (IllegalArgumentException e) {
			return null;
		}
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

	public record OpenShamanTrialsPayload(
			String campId,
			int campRank,
			int campDailies,
			int campRankProgress,
			String activeSharedQuestId,
			List<String> completedSharedQuests,
			Map<String, Integer> questProgress
	) implements CustomPacketPayload {
		public static final Type<OpenShamanTrialsPayload> TYPE = new Type<>(ElementalMasonry.id("open_shaman_trials"));
		public static final StreamCodec<RegistryFriendlyByteBuf, OpenShamanTrialsPayload> STREAM_CODEC =
				StreamCodec.ofMember(OpenShamanTrialsPayload::write, OpenShamanTrialsPayload::read);

		private void write(RegistryFriendlyByteBuf buf) {
			buf.writeUtf(this.campId);
			buf.writeVarInt(this.campRank);
			buf.writeVarInt(this.campDailies);
			buf.writeVarInt(this.campRankProgress);
			buf.writeUtf(this.activeSharedQuestId);
			buf.writeCollection(this.completedSharedQuests, ByteBufCodecs.STRING_UTF8);
			buf.writeMap(this.questProgress, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT);
		}

		private static OpenShamanTrialsPayload read(RegistryFriendlyByteBuf buf) {
			String campId = buf.readUtf();
			int campRank = buf.readVarInt();
			int campDailies = buf.readVarInt();
			int campRankProgress = buf.readVarInt();
			String activeSharedQuestId = buf.readUtf();
			List<String> completedSharedQuests = buf.readCollection(ArrayList::new, ByteBufCodecs.STRING_UTF8);
			Map<String, Integer> questProgress = buf.readMap(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT);
			return new OpenShamanTrialsPayload(
					campId, campRank, campDailies, campRankProgress, activeSharedQuestId, completedSharedQuests, questProgress
			);
		}

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}

	public record ShamanQuestActionPayload(
			int action,
			String questId,
			String campId
	) implements CustomPacketPayload {
		public static final int ACTION_ACCEPT = 0;
		public static final int ACTION_ABANDON = 1;
		public static final int ACTION_COMPLETE = 2;

		public static final Type<ShamanQuestActionPayload> TYPE = new Type<>(ElementalMasonry.id("shaman_quest_action"));
		public static final StreamCodec<RegistryFriendlyByteBuf, ShamanQuestActionPayload> STREAM_CODEC =
				StreamCodec.composite(
						ByteBufCodecs.VAR_INT, ShamanQuestActionPayload::action,
						ByteBufCodecs.STRING_UTF8, ShamanQuestActionPayload::questId,
						ByteBufCodecs.STRING_UTF8, ShamanQuestActionPayload::campId,
						ShamanQuestActionPayload::new
				);

		@Override
		public Type<? extends CustomPacketPayload> type() {
			return TYPE;
		}
	}
}
