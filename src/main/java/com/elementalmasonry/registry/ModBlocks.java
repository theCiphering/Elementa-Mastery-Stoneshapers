package com.elementalmasonry.registry;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.BonfireBlock;
import com.elementalmasonry.block.BonfirePartBlock;
import com.elementalmasonry.block.GeodeFillerBlock;
import com.elementalmasonry.block.ShamanTotemBlock;
import com.elementalmasonry.block.StoneshapingChimneyBlock;
import com.elementalmasonry.block.StoneshapingFurnaceBaseBlock;
import com.elementalmasonry.block.UncarvedTotemBlock;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
	public static final Block EMBERSTONE = registerBlock(
			"emberstone",
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.TERRACOTTA_ORANGE)),
			new Item.Properties()
	);
	public static final Block EMBERCOBBLESTONE = registerBlock(
			"embercobblestone",
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).mapColor(MapColor.TERRACOTTA_ORANGE)),
			new Item.Properties()
	);

	public static final Block TAIGASTONE = registerBlock(
			"taigastone",
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE).mapColor(MapColor.TERRACOTTA_BROWN)),
			new Item.Properties()
	);
	public static final Block TAIGACOBBLESTONE = registerBlock(
			"taigacobblestone",
			new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLESTONE).mapColor(MapColor.TERRACOTTA_BROWN)),
			new Item.Properties()
	);

	public static final Block STONESHAPING_FURNACE_BASE = registerFurnaceBase("stoneshaping_furnace_base");
	public static final Block STONESHAPING_CHIMNEY = registerBlock(
			"stoneshaping_chimney",
			new StoneshapingChimneyBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
							.mapColor(MapColor.STONE)
							.strength(3.0f, 6.0f)
							.noOcclusion()
			),
			new Item.Properties()
	);

	public static final Block SHAMAN_TOTEM = registerBlock(
			"shaman_totem",
			new ShamanTotemBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
							.mapColor(MapColor.WOOD)
							.strength(2.5f, 4.0f)
							.pushReaction(PushReaction.BLOCK)
							.noOcclusion()
			),
			new Item.Properties().rarity(Rarity.UNCOMMON)
	);

	public static final Block UNCARVED_TOTEM = registerBlock(
			"uncarved_totem",
			new UncarvedTotemBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)
							.mapColor(MapColor.WOOD)
							.strength(2.0f, 3.0f)
							.noOcclusion()
			),
			new Item.Properties()
	);

	public static final Block GEODE_FILLER = registerBlock(
			"geode_filler",
			new GeodeFillerBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.COBBLED_DEEPSLATE)
							.mapColor(MapColor.DEEPSLATE)
							.strength(2.5f, 5.0f)
							.noOcclusion()
			),
			new Item.Properties()
	);

	public static final Block BONFIRE = registerBlock(
			"bonfire",
			new BonfireBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.CAMPFIRE)
							.mapColor(MapColor.WOOD)
							.strength(2.5f, 4.0f)
							.lightLevel(state -> 15)
							.noOcclusion()
			),
			new Item.Properties()
	);

	public static final Block BONFIRE_PART = Registry.register(
			BuiltInRegistries.BLOCK,
			ElementalMasonry.id("bonfire_part"),
			new BonfirePartBlock(
					BlockBehaviour.Properties.ofFullCopy(Blocks.CAMPFIRE)
							.mapColor(MapColor.WOOD)
							.strength(2.5f, 4.0f)
							.lightLevel(state -> 15)
							.noLootTable()
							.noOcclusion()
			)
	);

	private ModBlocks() {
	}

	private static Block registerFurnaceBase(String name) {
		return registerBlock(
				name,
				new StoneshapingFurnaceBaseBlock(
						BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)
								.mapColor(MapColor.STONE)
								.strength(3.5f, 6.0f)
								.noOcclusion()
								.lightLevel(state -> state.getValue(StoneshapingFurnaceBaseBlock.HEAT_ACTIVE) ? 10 : 0)
				),
				new Item.Properties().rarity(Rarity.UNCOMMON)
		);
	}

	private static Block registerBlock(String name, Block block, Item.Properties itemProperties) {
		Block registered = Registry.register(BuiltInRegistries.BLOCK, ElementalMasonry.id(name), block);
		Registry.register(BuiltInRegistries.ITEM, ElementalMasonry.id(name), new BlockItem(registered, itemProperties));
		return registered;
	}

	public static void registerAll() {
		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.BUILDING_BLOCKS).register(entries -> {
			entries.accept(EMBERSTONE);
			entries.accept(EMBERCOBBLESTONE);
			entries.accept(TAIGASTONE);
			entries.accept(TAIGACOBBLESTONE);
		});

		ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(entries -> {
			entries.accept(STONESHAPING_FURNACE_BASE);
			entries.accept(STONESHAPING_CHIMNEY);
			entries.accept(GEODE_FILLER);
			entries.accept(BONFIRE);
			entries.accept(UNCARVED_TOTEM);
			entries.accept(SHAMAN_TOTEM);
		});
	}
}
