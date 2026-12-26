package com.elementalmasonry.compat.rei;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.client.screen.StoneshapingFurnaceScreen;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.registry.ModBlocks;
import com.elementalmasonry.registry.ModItems;
import me.shedaniel.math.Point;
import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.gui.Renderer;
import me.shedaniel.rei.api.client.gui.widgets.Widget;
import me.shedaniel.rei.api.client.gui.widgets.Widgets;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayCategory;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.screen.ScreenRegistry;
import me.shedaniel.rei.api.common.category.CategoryIdentifier;
import me.shedaniel.rei.api.common.display.basic.BasicDisplay;
import me.shedaniel.rei.api.common.entry.EntryIngredient;
import me.shedaniel.rei.api.common.util.EntryIngredients;
import me.shedaniel.rei.api.common.util.EntryStacks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ElementalMasonryReiClientPlugin implements REIClientPlugin {
	public static final CategoryIdentifier<BasicStoneshapingDisplay> BASIC_STONESHAPING =
			CategoryIdentifier.of(ElementalMasonry.id("basic_stoneshaping"));

	@Override
	public void registerCategories(CategoryRegistry registry) {
		registry.add(new BasicStoneshapingCategory());
		registry.addWorkstations(BASIC_STONESHAPING, EntryStacks.of(ModBlocks.STONESHAPING_FURNACE_BASE));
	}

	@Override
	public void registerDisplays(DisplayRegistry registry) {
		Item[] supportedTools = {
				Items.IRON_SWORD, Items.IRON_PICKAXE, Items.IRON_AXE, Items.IRON_SHOVEL, Items.IRON_HOE,
				Items.GOLDEN_SWORD, Items.GOLDEN_PICKAXE, Items.GOLDEN_AXE, Items.GOLDEN_SHOVEL, Items.GOLDEN_HOE
		};
		for (Item tool : supportedTools) {
			ItemStack inputTool = new ItemStack(tool);
			registry.add(new BasicStoneshapingDisplay(
					new ItemStack(ModItems.GRANITE_SHARD, 4),
					inputTool,
					ModToolEffects.applyInfusion(inputTool, ElementalFusion.GRANITE)));
			registry.add(new BasicStoneshapingDisplay(
					new ItemStack(ModItems.SAND_ROD, 4),
					inputTool,
					ModToolEffects.applyInfusion(inputTool, ElementalFusion.SAND)));
			registry.add(new BasicStoneshapingDisplay(
					new ItemStack(ModItems.CINDER_SHARD, 4),
					inputTool,
					ModToolEffects.applyInfusion(inputTool, ElementalFusion.CINDER)));
		}
	}

	@Override
	public void registerScreens(ScreenRegistry registry) {
		registry.registerContainerClickArea(
				new Rectangle(76, 48, 24, 30),
				StoneshapingFurnaceScreen.class,
				BASIC_STONESHAPING
		);
	}

	public static class BasicStoneshapingDisplay extends BasicDisplay {
		public BasicStoneshapingDisplay(ItemStack shardIn, ItemStack toolIn, ItemStack toolOut) {
			super(
					List.of(
							EntryIngredients.of(shardIn),
							EntryIngredients.of(toolIn),
							EntryIngredients.of(ModItems.INFUSED_STONE)
					),
					Collections.singletonList(EntryIngredients.of(toolOut))
			);
		}

		@Override
		public CategoryIdentifier<?> getCategoryIdentifier() {
			return BASIC_STONESHAPING;
		}
	}

	private static class BasicStoneshapingCategory implements DisplayCategory<BasicStoneshapingDisplay> {
		@Override
		public CategoryIdentifier<? extends BasicStoneshapingDisplay> getCategoryIdentifier() {
			return BASIC_STONESHAPING;
		}

		@Override
		public Component getTitle() {
			return Component.translatable("block.elemental_masonry.stoneshaping_furnace_base");
		}

		@Override
		public Renderer getIcon() {
			return EntryStacks.of(ModBlocks.STONESHAPING_FURNACE_BASE);
		}

		@Override
		public int getDisplayHeight() {
			return 54;
		}

		@Override
		public List<Widget> setupDisplay(BasicStoneshapingDisplay display, Rectangle bounds) {
			Point startPoint = new Point(bounds.getCenterX() - 62, bounds.getCenterY() - 18);
			List<Widget> widgets = new ArrayList<>();
			widgets.add(Widgets.createRecipeBase(bounds));

			List<EntryIngredient> inputs = display.getInputEntries();
			widgets.add(Widgets.createSlot(new Point(startPoint.x, startPoint.y + 9))
					.entries(inputs.get(0)).markInput());
			widgets.add(Widgets.createLabel(new Point(startPoint.x + 22, startPoint.y + 13), Component.literal("+"))
					.noShadow().color(0xFF404040));
			widgets.add(Widgets.createSlot(new Point(startPoint.x + 30, startPoint.y + 9))
					.entries(inputs.get(1)).markInput());
			widgets.add(Widgets.createArrow(new Point(startPoint.x + 54, startPoint.y + 9)));
			widgets.add(Widgets.createResultSlotBackground(new Point(startPoint.x + 88, startPoint.y + 9)));
			widgets.add(Widgets.createSlot(new Point(startPoint.x + 88, startPoint.y + 9))
					.entries(display.getOutputEntries().get(0)).disableBackground().markOutput());

			// Catalyst reminder slot at far right
			widgets.add(Widgets.createSlot(new Point(startPoint.x + 112, startPoint.y + 9))
					.entries(inputs.get(2)).markInput());
			return widgets;
		}
	}
}
