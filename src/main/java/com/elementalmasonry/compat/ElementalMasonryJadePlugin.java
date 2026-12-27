package com.elementalmasonry.compat;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.GeodeFillerBlock;
import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.block.UncarvedTotemBlock;
import com.elementalmasonry.block.entity.GeodeFillerBlockEntity;
import com.elementalmasonry.block.entity.ShamanTotemBlockEntity;
import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.entity.GranelingEntity;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.registry.ModVillagers;
import com.elementalmasonry.shaman.ShamanHolder;
import com.elementalmasonry.shaman.ShamanProgressionState;
import com.elementalmasonry.shaman.TotemElement;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.Villager;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.EntityAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IEntityComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class ElementalMasonryJadePlugin implements IWailaPlugin {
	private static final ResourceLocation FURNACE_UID = ElementalMasonry.id("basic_stoneshaping");
	private static final ResourceLocation COBBLER_UID = ElementalMasonry.id("cobbler_status");
	private static final ResourceLocation GRANELING_UID = ElementalMasonry.id("living_granite_variant");
	private static final ResourceLocation SHAMAN_UID = ElementalMasonry.id("shaman_variant");
	private static final ResourceLocation SHAMAN_TOTEM_UID = ElementalMasonry.id("shaman_totem_owner");
	private static final ResourceLocation UNCARVED_TOTEM_UID = ElementalMasonry.id("uncarved_totem");
	private static final ResourceLocation GEODE_FILLER_UID = ElementalMasonry.id("geode_filler");

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(FurnaceProvider.INSTANCE, StoneshapingFurnaceBlockEntity.class);
		registration.registerBlockDataProvider(ShamanTotemProvider.INSTANCE, ShamanTotemBlockEntity.class);
		registration.registerBlockDataProvider(GeodeFillerProvider.INSTANCE, GeodeFillerBlockEntity.class);
		registration.registerEntityDataProvider(ShamanProvider.INSTANCE, Villager.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(FurnaceProvider.INSTANCE, StoneshapingFurnaceBaseBlock.class);
		registration.registerBlockComponent(ShamanTotemProvider.INSTANCE, ShamanTotemBlock.class);
		registration.registerBlockComponent(UncarvedTotemProvider.INSTANCE, UncarvedTotemBlock.class);
		registration.registerBlockComponent(GeodeFillerProvider.INSTANCE, GeodeFillerBlock.class);
		registration.registerEntityComponent(CobblerProvider.INSTANCE, CobblerEntity.class);
		registration.registerEntityComponent(GranelingProvider.INSTANCE, GranelingEntity.class);
		registration.registerEntityComponent(ShamanProvider.INSTANCE, Villager.class);
	}

	private enum FurnaceProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return FURNACE_UID;
		}

		@Override
		public void appendServerData(CompoundTag data, BlockAccessor accessor) {
			if (accessor.getBlockEntity() instanceof StoneshapingFurnaceBlockEntity furnace) {
				CompoundTag saved = furnace.saveWithoutMetadata(accessor.getLevel().registryAccess());
				data.putInt("Heat", saved.getInt("Heat"));
				data.putInt("PressureProgress", saved.getInt("PressureProgress"));
				data.putInt("InfuseProgress", saved.getInt("InfuseProgress"));
				data.putString("ActiveFusion", saved.getString("ActiveFusion"));
				boolean vented = StoneshapingChimneyBlock.findChimneyExit(accessor.getLevel(), accessor.getPosition()).isPresent();
				data.putBoolean("Vented", vented);
			}
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			CompoundTag data = accessor.getServerData();
			if (!data.contains("Heat")) {
				return;
			}
			int heat = data.getInt("Heat");
			tooltip.add(Component.literal("Heat: " + heat + " / " + StoneshapingFurnaceBlockEntity.MAX_HEAT)
					.withStyle(ChatFormatting.LIGHT_PURPLE));

			String fusionId = data.getString("ActiveFusion");
			for (ElementalFusion f : ElementalFusion.values()) {
				if (f.getSerializedName().equals(fusionId) && f != ElementalFusion.NONE) {
					tooltip.add(Component.literal("Fusion: ").withStyle(ChatFormatting.GRAY)
							.append(f.getBadgeComponent()));
					break;
				}
			}

			int pProg = data.getInt("PressureProgress");
			if (pProg > 0) {
				int pct = Math.min(100, (pProg * 100) / StoneshapingFurnaceBlockEntity.PRESSURE_TIME);
				tooltip.add(Component.literal("Pressuring: " + pct + "%").withStyle(ChatFormatting.GOLD));
			}

			int iProg = data.getInt("InfuseProgress");
			if (iProg > 0) {
				int pct = Math.min(100, (iProg * 100) / StoneshapingFurnaceBlockEntity.INFUSE_TIME);
				tooltip.add(Component.literal("Infusing: " + pct + "%").withStyle(ChatFormatting.AQUA));
			}

			boolean vented = data.getBoolean("Vented");
			tooltip.add(Component.literal(vented ? "Exhaust: Vented" : "Exhaust: Unvented")
					.withStyle(vented ? ChatFormatting.GREEN : ChatFormatting.RED));
		}
	}

	private enum CobblerProvider implements IEntityComponentProvider {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return COBBLER_UID;
		}

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			if (accessor.getEntity() instanceof CobblerEntity cobbler) {
				if (cobbler.isTame()) {
					tooltip.add(Component.literal(cobbler.isOrderedToSit() ? "Status: Sleeping" : "Status: Following")
							.withStyle(cobbler.isOrderedToSit() ? ChatFormatting.BLUE : ChatFormatting.GREEN));
				} else if (cobbler.isCurled()) {
					tooltip.add(Component.literal("Status: Curled in Shell").withStyle(ChatFormatting.GRAY));
				}
			}
		}
	}

	private enum GranelingProvider implements IEntityComponentProvider {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return GRANELING_UID;
		}

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			if (accessor.getEntity() instanceof GranelingEntity graneling) {
				String variantName = switch (graneling.getVariant()) {
					case 1 -> "Quartz-Speckled Granite";
					case 2 -> "Deep Basalt-Granite";
					default -> "Rose Granite";
				};
				tooltip.add(Component.literal("Variant: " + variantName).withStyle(ChatFormatting.GOLD));
			}
		}
	}

	private enum ShamanProvider implements IEntityComponentProvider, IServerDataProvider<EntityAccessor> {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return SHAMAN_UID;
		}

		@Override
		public void appendServerData(CompoundTag data, EntityAccessor accessor) {
			if (accessor.getEntity() instanceof Villager villager
					&& ModVillagers.isCustomCommunityProfession(villager.getVillagerData().getProfession())
					&& villager instanceof ShamanHolder holder
					&& holder.elementalMasonry$getShamanCampId() != null
					&& villager.getServer() != null
					&& accessor.getPlayer() != null) {
				int rank = ShamanProgressionState.get(villager.getServer())
						.getOrCreate(accessor.getPlayer().getUUID())
						.getCampRank(holder.elementalMasonry$getShamanCampId());
				data.putInt("CampRank", rank);
			}
		}

		@Override
		public void appendTooltip(ITooltip tooltip, EntityAccessor accessor, IPluginConfig config) {
			if (accessor.getEntity() instanceof Villager villager) {
				var prof = villager.getVillagerData().getProfession();
				if (!ModVillagers.isCustomCommunityProfession(prof)) {
					return;
				}
				CompoundTag data = accessor.getServerData();
				if (data.contains("CampRank")) {
					tooltip.add(Component.literal("Camp Standing: Rank " + Math.max(1, data.getInt("CampRank")))
							.withStyle(ChatFormatting.AQUA));
				}
			}
		}
	}

	private enum UncarvedTotemProvider implements IBlockComponentProvider {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return UNCARVED_TOTEM_UID;
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			tooltip.add(Component.literal("Use a Knife to carve into a Shaman Totem")
					.withStyle(ChatFormatting.YELLOW));
		}
	}

	private enum GeodeFillerProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return GEODE_FILLER_UID;
		}

		@Override
		public void appendServerData(CompoundTag data, BlockAccessor accessor) {
			if (accessor.getBlockEntity() instanceof GeodeFillerBlockEntity filler) {
				data.putString("Bottom", filler.getBottomGeode().isEmpty() ? "" : filler.getBottomGeode().getHoverName().getString());
				data.putString("Top", filler.getTopShard().isEmpty() ? "" : filler.getTopShard().getHoverName().getString());
				data.putInt("Progress", filler.getFillProgress());
				data.putBoolean("Filling", filler.isFilling());
			}
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			CompoundTag data = accessor.getServerData();
			if (!data.contains("Bottom")) {
				return;
			}
			String bottom = data.getString("Bottom");
			String top = data.getString("Top");
			tooltip.add(Component.literal("Base: " + (bottom.isEmpty() ? "Empty" : bottom))
					.withStyle(bottom.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.AQUA));
			tooltip.add(Component.literal("Catalyst: " + (top.isEmpty() ? "Empty" : top))
					.withStyle(top.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.GOLD));
			if (data.getBoolean("Filling")) {
				int pct = Math.min(100, (data.getInt("Progress") * 100) / GeodeFillerBlockEntity.FILL_TIME_TICKS);
				tooltip.add(Component.literal("Attuning: " + pct + "%").withStyle(ChatFormatting.LIGHT_PURPLE));
			}
		}
	}

	private enum ShamanTotemProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {
		INSTANCE;

		@Override
		public ResourceLocation getUid() {
			return SHAMAN_TOTEM_UID;
		}

		@Override
		public void appendServerData(CompoundTag data, BlockAccessor accessor) {
			if (accessor.getBlockEntity() instanceof ShamanTotemBlockEntity totem) {
				data.putBoolean("HasOwner", totem.hasOwner());
				if (totem.getOwnerUuid() != null) {
					data.putUUID("OwnerUuid", totem.getOwnerUuid());
				}
				if (totem.getOwnerName() != null) {
					data.putString("OwnerName", totem.getOwnerName());
				}
				data.putString("TotemElement", totem.getElement().getSerializedName());
				data.putInt("RemainingTicks", totem.getRemainingTicks());
			}
		}

		@Override
		public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
			CompoundTag data = accessor.getServerData();
			if (!data.contains("HasOwner")) {
				return;
			}
			TotemElement element = TotemElement.fromId(data.getString("TotemElement"));
			if (element != TotemElement.NONE) {
				int remainingTicks = data.getInt("RemainingTicks");
				tooltip.add(element.formattedName());
				tooltip.add(Component.literal("Remaining: " + TotemElement.formatDuration(remainingTicks))
						.withStyle(ChatFormatting.GRAY));
			}
			if (!data.getBoolean("HasOwner")) {
				tooltip.add(Component.literal("Sacred Totem (Wild)").withStyle(ChatFormatting.AQUA));
				tooltip.add(Component.literal("Cannot be reclaimed").withStyle(ChatFormatting.GRAY));
				return;
			}
			boolean isViewerOwner = data.hasUUID("OwnerUuid")
					&& accessor.getPlayer() != null
					&& data.getUUID("OwnerUuid").equals(accessor.getPlayer().getUUID());
			String ownerName = data.contains("OwnerName") && !data.getString("OwnerName").isEmpty()
					? data.getString("OwnerName")
					: "Unknown";
			if (isViewerOwner) {
				tooltip.add(Component.literal("Owner: " + ownerName + " (You)").withStyle(ChatFormatting.GREEN));
			} else {
				tooltip.add(Component.literal("Owner: " + ownerName).withStyle(ChatFormatting.GOLD));
				tooltip.add(Component.literal("Cannot be reclaimed").withStyle(ChatFormatting.GRAY));
			}
		}
	}
}
