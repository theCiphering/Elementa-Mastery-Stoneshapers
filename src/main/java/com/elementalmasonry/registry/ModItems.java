package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.entity.GranelingEntity;
import com.elementalmasonry.entity.LivingAerolithEntity;
import com.elementalmasonry.entity.LivingCinderEntity;
import com.elementalmasonry.entity.LivingDripstoneEntity;
import com.elementalmasonry.entity.LivingPhalanxEntity;
import com.elementalmasonry.entity.SandstoneSentinelEntity;
import com.elementalmasonry.item.FilledGeodeItem;
import com.elementalmasonry.item.ResonantBellItem;
import com.elementalmasonry.shaman.TotemElement;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public final class ModItems {
	public static final Item INFUSED_STONE = register("infused_stone", new Item(new Item.Properties()));
	public static final Item EMPTY_TOTEM = register("empty_totem", new Item(new Item.Properties()));
	public static final Item CARVING_KNIFE = register("carving_knife", new Item(new Item.Properties().durability(128)));
	public static final Item CRUDE_HOLLOW_GEODE = register("crude_hollow_geode", new Item(new Item.Properties()));
	public static final Item POLISHED_HOLLOW_GEODE = register("polished_hollow_geode", new Item(new Item.Properties()));
	public static final Item GILDED_HOLLOW_GEODE = register("gilded_hollow_geode", new Item(new Item.Properties()));
	public static final Item GRANITE_GEODE = register("granite_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), GranelingEntity.class, TotemElement.MELODIES, "Graneling"));
	public static final Item SAND_GEODE = register("sand_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), SandstoneSentinelEntity.class, TotemElement.EXHAUSTION, "Sandstone Sentinel"));
	public static final Item CINDER_GEODE = register("cinder_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), LivingCinderEntity.class, TotemElement.IGNITION, "Living Cinder"));
	public static final Item AEROLITH_GEODE = register("aerolith_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), LivingAerolithEntity.class, TotemElement.LEVITY, "Living Aerolith"));
	public static final Item DRIPSTONE_GEODE = register("dripstone_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), LivingDripstoneEntity.class, TotemElement.TREMORS, "Living Dripstone"));
	public static final Item PHALANX_GEODE = register("phalanx_geode",
			new FilledGeodeItem(new Item.Properties().stacksTo(16), LivingPhalanxEntity.class, TotemElement.BULWARK, "Living Stone"));
	public static final Item RESONANT_BELL = register("resonant_bell", new ResonantBellItem(new Item.Properties().durability(3)));
	public static final Item GRANITE_SHARD = register("granite_shard", new Item(new Item.Properties()));
	public static final Item SAND_ROD = register("sand_rod", new Item(new Item.Properties()));
	public static final Item CINDER_SHARD = register("cinder_shard", new Item(new Item.Properties()));
	public static final Item AEROLITH_SHARD = register("aerolith_shard", new Item(new Item.Properties()));
	public static final Item DRIPSTONE_SHARD = register("dripstone_shard", new Item(new Item.Properties()));
	public static final Item PHALANX_SHARD = register("phalanx_shard", new Item(new Item.Properties()));
	public static final Item LIVING_CINDER_SPAWN_EGG = register("living_cinder_spawn_egg",
			new SpawnEggItem(ModEntities.LIVING_CINDER, 0x3A1F18, 0xFF7B1C, new Item.Properties()));
	public static final Item LIVING_AEROLITH_SPAWN_EGG = register("living_aerolith_spawn_egg",
			new SpawnEggItem(ModEntities.LIVING_AEROLITH, 0xEAE6DC, 0x6CD4F8, new Item.Properties()));
	public static final Item LIVING_DRIPSTONE_SPAWN_EGG = register("living_dripstone_spawn_egg",
			new SpawnEggItem(ModEntities.LIVING_DRIPSTONE, 0x8E725C, 0xFFC440, new Item.Properties()));
	public static final Item LIVING_PHALANX_SPAWN_EGG = register("living_phalanx_spawn_egg",
			new SpawnEggItem(ModEntities.LIVING_PHALANX, 0x8A8C90, 0xB24238, new Item.Properties()));
	public static final Item RAGING_MAGMA_SPAWN_EGG = register("raging_magma_spawn_egg",
			new SpawnEggItem(ModEntities.RAGING_MAGMA, 0x24100C, 0xFF3300, new Item.Properties()));
	public static final Item RAGING_GARGOYLE_SPAWN_EGG = register("raging_gargoyle_spawn_egg",
			new SpawnEggItem(ModEntities.RAGING_GARGOYLE, 0x45484E, 0xFFE066, new Item.Properties()));
	public static final Item RAGING_WALL_SPAWN_EGG = register("raging_wall_spawn_egg",
			new SpawnEggItem(ModEntities.RAGING_WALL, 0x7A7A7A, 0x5A8F49, new Item.Properties()));
	public static final Item EMBER_SHARD = register("ember_shard", new Item(new Item.Properties()));
	public static final Item GLACIAL_SHARD = register("glacial_shard", new Item(new Item.Properties()));

	public static final Item GRANELING_SPAWN_EGG = register(
			"graneling_spawn_egg",
			new SpawnEggItem(ModEntities.GRANELING, 0x9E6B5A, 0xFFA233, new Item.Properties())
	);

	public static final Item SANDSTONE_SENTINEL_SPAWN_EGG = register(
			"sandstone_sentinel_spawn_egg",
			new SpawnEggItem(ModEntities.SANDSTONE_SENTINEL, 0xDAC696, 0xFFB82E, new Item.Properties())
	);

	public static final Item COBBLER_SPAWN_EGG = register(
			"cobbler_spawn_egg",
			new SpawnEggItem(ModEntities.COBBLER, 0x7A7A7A, 0x5E43B8, new Item.Properties())
	);

	public static final Item SNOBBLER_SPAWN_EGG = register(
			"snobbler_spawn_egg",
			new SpawnEggItem(ModEntities.SNOBBLER, 0xC6DCE8, 0x3CE6FF, new Item.Properties())
	);

	public static final Item EMBERSTONE_ELEMENTAL_SPAWN_EGG = register(
			"emberstone_elemental_spawn_egg",
			new SpawnEggItem(ModEntities.EMBERSTONE_ELEMENTAL, 0xA86B3E, 0xFF7B1C, new Item.Properties())
	);

	public static final Item TAIGASTONE_ELEMENTAL_SPAWN_EGG = register(
			"taigastone_elemental_spawn_egg",
			new SpawnEggItem(ModEntities.TAIGASTONE_ELEMENTAL, 0x5C4938, 0x2CE6FF, new Item.Properties())
	);

	public static final CreativeModeTab ELEMENTAL_MASONRY_TAB = Registry.register(
			BuiltInRegistries.CREATIVE_MODE_TAB,
			ElementalMasonry.id("elemental_masonry"),
			FabricItemGroup.builder()
					.title(Component.translatable("itemGroup.elemental_masonry"))
					.icon(() -> new ItemStack(INFUSED_STONE))
					.displayItems((params, output) -> {
						output.accept(ModBlocks.STONESHAPING_FURNACE_BASE);
						output.accept(ModBlocks.STONESHAPING_CHIMNEY);
						output.accept(ModBlocks.GEODE_FILLER);
						output.accept(ModBlocks.BONFIRE);
						output.accept(ModBlocks.UNCARVED_TOTEM);
						output.accept(ModBlocks.SHAMAN_TOTEM);
						output.accept(EMPTY_TOTEM);
						output.accept(CARVING_KNIFE);
						output.accept(CRUDE_HOLLOW_GEODE);
						output.accept(POLISHED_HOLLOW_GEODE);
						output.accept(GILDED_HOLLOW_GEODE);
						output.accept(GRANITE_GEODE);
						output.accept(SAND_GEODE);
						output.accept(CINDER_GEODE);
						output.accept(AEROLITH_GEODE);
						output.accept(DRIPSTONE_GEODE);
						output.accept(PHALANX_GEODE);
						output.accept(ModBlocks.EMBERSTONE);
						output.accept(ModBlocks.EMBERCOBBLESTONE);
						output.accept(ModBlocks.TAIGASTONE);
						output.accept(ModBlocks.TAIGACOBBLESTONE);
						output.accept(INFUSED_STONE);
						output.accept(RESONANT_BELL);
						output.accept(GRANITE_SHARD);
						output.accept(SAND_ROD);
						output.accept(CINDER_SHARD);
						output.accept(AEROLITH_SHARD);
						output.accept(DRIPSTONE_SHARD);
						output.accept(PHALANX_SHARD);
						output.accept(LIVING_CINDER_SPAWN_EGG);
						output.accept(LIVING_AEROLITH_SPAWN_EGG);
						output.accept(LIVING_DRIPSTONE_SPAWN_EGG);
						output.accept(LIVING_PHALANX_SPAWN_EGG);
						output.accept(RAGING_MAGMA_SPAWN_EGG);
						output.accept(RAGING_GARGOYLE_SPAWN_EGG);
						output.accept(RAGING_WALL_SPAWN_EGG);
						output.accept(EMBER_SHARD);
						output.accept(GLACIAL_SHARD);
						output.accept(GRANELING_SPAWN_EGG);
						output.accept(SANDSTONE_SENTINEL_SPAWN_EGG);
						output.accept(COBBLER_SPAWN_EGG);
						output.accept(SNOBBLER_SPAWN_EGG);
						output.accept(EMBERSTONE_ELEMENTAL_SPAWN_EGG);
						output.accept(TAIGASTONE_ELEMENTAL_SPAWN_EGG);
					})
					.build()
	);

	private ModItems() {
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, ElementalMasonry.id(name), item);
	}

	public static void registerAll() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS).register(entries -> {
			entries.accept(INFUSED_STONE);
			entries.accept(GRANITE_SHARD);
			entries.accept(SAND_ROD);
			entries.accept(CINDER_SHARD);
			entries.accept(EMBER_SHARD);
			entries.accept(GLACIAL_SHARD);
		});

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
			entries.accept(GRANELING_SPAWN_EGG);
			entries.accept(SANDSTONE_SENTINEL_SPAWN_EGG);
			entries.accept(COBBLER_SPAWN_EGG);
			entries.accept(SNOBBLER_SPAWN_EGG);
			entries.accept(EMBERSTONE_ELEMENTAL_SPAWN_EGG);
			entries.accept(TAIGASTONE_ELEMENTAL_SPAWN_EGG);
		});
	}
}
