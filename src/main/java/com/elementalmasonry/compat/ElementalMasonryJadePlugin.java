package com.elementalmasonry.compat;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.elementalmasonry.entity.CobblerEntity;
import com.elementalmasonry.entity.GranelingEntity;
import com.elementalmasonry.infusion.ElementalFusion;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(FurnaceProvider.INSTANCE, StoneshapingFurnaceBlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(FurnaceProvider.INSTANCE, StoneshapingFurnaceBaseBlock.class);
		registration.registerEntityComponent(CobblerProvider.INSTANCE, CobblerEntity.class);
		registration.registerEntityComponent(GranelingProvider.INSTANCE, GranelingEntity.class);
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
}
