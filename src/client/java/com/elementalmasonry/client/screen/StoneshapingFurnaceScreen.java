package com.elementalmasonry.client.screen;

import com.elementalmasonry.ElementalMasonry;
import com.elementalmasonry.block.entity.StoneshapingFurnaceBlockEntity;
import com.elementalmasonry.infusion.ElementalFusion;
import com.elementalmasonry.infusion.ModToolEffects;
import com.elementalmasonry.menu.StoneshapingFurnaceMenu;
import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

public class StoneshapingFurnaceScreen extends AbstractContainerScreen<StoneshapingFurnaceMenu> {
	private static final ResourceLocation TEXTURE = ElementalMasonry.id("textures/gui/stoneshaping_furnace.png");
	private static final ItemStack[] GHOST_TOOLS = {
			new ItemStack(Items.IRON_PICKAXE),
			new ItemStack(Items.GOLDEN_SWORD),
			new ItemStack(Items.IRON_AXE),
			new ItemStack(Items.GOLDEN_PICKAXE),
			new ItemStack(Items.IRON_SHOVEL),
			new ItemStack(Items.GOLDEN_HOE)
	};
	private static final ItemStack[] GHOST_SHARDS = {
			new ItemStack(ModItems.GRANITE_SHARD)
	};
	private static final ItemStack GHOST_INFUSED_STONE = new ItemStack(ModItems.INFUSED_STONE);

	private Button dispelButton;

	public StoneshapingFurnaceScreen(StoneshapingFurnaceMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 184;
		this.imageHeight = 196;
		this.titleLabelY = 6;
		this.inventoryLabelX = 12;
		this.inventoryLabelY = 103;
	}

	@Override
	protected void init() {
		super.init();
		this.dispelButton = Button.builder(Component.literal("x"), btn -> {
					if (hasActiveElement()) {
						ClientPlayNetworking.send(new ModNetworking.DispelFusionPayload());
					}
				})
				.bounds(this.leftPos + 12, this.topPos + 84, 13, 13)
				.build();
		this.addRenderableWidget(this.dispelButton);
	}

	private boolean hasActiveElement() {
		return this.menu.getActiveFusion() != ElementalFusion.NONE
				|| this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_GEODE).hasItem();
	}

	@Override
	protected void containerTick() {
		super.containerTick();
		if (this.dispelButton != null) {
			boolean hasFusion = hasActiveElement();
			this.dispelButton.active = hasFusion;
			this.dispelButton.visible = hasFusion;
		}
	}

	@Override
	protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
		int titleX = (this.imageWidth - this.font.width(this.title)) / 2;
		guiGraphics.drawString(this.font, this.title, titleX, this.titleLabelY, 0x404040, false);
		guiGraphics.drawString(this.font, Component.literal("Pressure"), 16, 18, 0x404040, false);
		guiGraphics.drawString(this.font, Component.literal("Infuse"), 74, 18, 0x404040, false);
		guiGraphics.drawString(this.font, Component.literal("Heat"), 135, 18, 0x404040, false);
		guiGraphics.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0x404040, false);
	}

	@Override
	protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
		int x = this.leftPos;
		int y = this.topPos;
		guiGraphics.blit(TEXTURE, x, y, 0, 0, this.imageWidth, this.imageHeight);

		// Bigger Pressure down-arrow progress
		int pProg = this.menu.getPressureProgress();
		if (pProg > 0) {
			int h = Math.max(1, (pProg * 12) / this.menu.getPressureMax());
			guiGraphics.blit(TEXTURE, x + 31, y + 66, 184, 0, 14, h);
		}

		// Bigger Infuse up-arrow progress (fills bottom-to-top)
		int iProg = this.menu.getInfuseProgress();
		if (iProg > 0) {
			int h = Math.max(1, (iProg * 26) / this.menu.getInfuseMax());
			guiGraphics.blit(TEXTURE, x + 81, y + 50 + (26 - h), 184, 16 + (26 - h), 14, h);
		}

		// Vertical Purple Heat Bar (dashed line at y+63 marks 2-coal cap = 25%)
		int heat = this.menu.getHeat();
		if (heat > 0) {
			int h = Math.max(1, (heat * 46) / this.menu.getMaxHeat());
			guiGraphics.blit(TEXTURE, x + 139, y + 29 + (46 - h), 204, 46 - h, 14, h);
		}
		for (int dx = 0; dx < 14; dx += 3) {
			guiGraphics.fill(x + 139 + dx, y + 63, x + 141 + dx, y + 64, 0xCCFFFFFF);
		}

		// Non-interactive Elemental Fusion icon (only shown when pressured fusion is active and no Geode item occupies the slot)
		ElementalFusion fusion = this.menu.getActiveFusion();
		if (!this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_GEODE).hasItem()) {
			guiGraphics.blit(fusion.getIconTexture(), x + 30, y + 82, 0, 0, 16, 16, 16, 16);
		}

		// Faded ghost hints inside empty Pressure shard slots, Tool input, and Infused Stone catalyst slot
		long cycle = System.currentTimeMillis() / 1400L;
		for (int i = 0; i < 4; i++) {
			if (!this.menu.getSlot(i).hasItem()) {
				ItemStack ghostShard = GHOST_SHARDS[(int) (cycle % GHOST_SHARDS.length)];
				renderGhostItem(guiGraphics, ghostShard, x + 20 + (i % 2) * 18, y + 29 + (i / 2) * 18);
			}
		}
		if (!this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_TOOL_IN).hasItem()) {
			ItemStack ghostTool = GHOST_TOOLS[(int) (cycle % GHOST_TOOLS.length)];
			renderGhostItem(guiGraphics, ghostTool, x + 80, y + 82);
		}
		if (!this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_INFUSED_STONE).hasItem()) {
			renderGhostItem(guiGraphics, GHOST_INFUSED_STONE, x + 148, y + 82);
		}

		// Show a crisp red 'X' on the Pressure arrow if mixed/incompatible shards are inserted
		if (hasInvalidShardMix()) {
			drawRedX(guiGraphics, x + 33, y + 67);
		}

		// Show a crisp red 'X' on the Infuse arrow if an unsupported tool tier is inserted
		ItemStack toolIn = this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_TOOL_IN).getItem();
		if (!toolIn.isEmpty() && !ModToolEffects.isInfusableTool(toolIn)) {
			drawRedX(guiGraphics, x + 83, y + 58);
		}
	}

	private boolean hasInvalidShardMix() {
		int granite = 0;
		int sand = 0;
		int cinder = 0;
		int ember = 0;
		int glacial = 0;
		int other = 0;
		for (int i = 0; i < 4; i++) {
			ItemStack s = this.menu.getSlot(i).getItem();
			if (s.is(ModItems.GRANITE_SHARD)) granite++;
			else if (s.is(ModItems.SAND_ROD)) sand++;
			else if (s.is(ModItems.CINDER_SHARD)) cinder++;
			else if (s.is(ModItems.EMBER_SHARD)) ember++;
			else if (s.is(ModItems.GLACIAL_SHARD)) glacial++;
			else if (!s.isEmpty()) other++;
		}
		int tier1Kinds = (granite > 0 ? 1 : 0) + (sand > 0 ? 1 : 0) + (cinder > 0 ? 1 : 0);
		int tier2Count = ember + glacial;
		if (other > 0) return true;
		if (tier1Kinds > 0 && (tier1Kinds > 1 || tier2Count > 0)) return true;
		if (tier2Count == 4 && !(ember == 4 || glacial == 4 || (ember == 2 && glacial == 2))) return true;
		return false;
	}

	private static void drawRedX(GuiGraphics guiGraphics, int x, int y) {
		int c = 0xFFD92626;
		int shadow = 0xFF6B0F0F;
		for (int i = 0; i < 9; i++) {
			guiGraphics.fill(x + i + 1, y + i + 1, x + i + 3, y + i + 2, shadow);
			guiGraphics.fill(x + (8 - i) + 1, y + i + 1, x + (8 - i) + 3, y + i + 2, shadow);
		}
		for (int i = 0; i < 9; i++) {
			guiGraphics.fill(x + i, y + i, x + i + 2, y + i + 1, c);
			guiGraphics.fill(x + (8 - i), y + i, x + (8 - i) + 2, y + i + 1, c);
		}
	}

	private static void renderGhostItem(GuiGraphics guiGraphics, ItemStack stack, int x, int y) {
		RenderSystem.enableBlend();
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 0.30f);
		guiGraphics.renderItem(stack, x, y);
		RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
		RenderSystem.disableBlend();
		guiGraphics.fill(x, y, x + 16, y + 16, 0x448B8B8B);
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
		super.render(guiGraphics, mouseX, mouseY, partialTick);
		this.renderTooltip(guiGraphics, mouseX, mouseY);

		if (isHovering(138, 28, 16, 48, mouseX, mouseY)) {
			guiGraphics.renderComponentTooltip(this.font, List.of(
					Component.literal("Heat: " + this.menu.getHeat() + " / " + this.menu.getMaxHeat())
			), mouseX, mouseY);
		}

		boolean hasGeode = this.menu.getSlot(StoneshapingFurnaceBlockEntity.SLOT_GEODE).hasItem();
		if (!hasGeode && isHovering(28, 80, 20, 20, mouseX, mouseY)) {
			ElementalFusion fusion = this.menu.getActiveFusion();
			guiGraphics.renderComponentTooltip(this.font, List.of(
					Component.literal("Elemental Fusion: ").append(fusion.getBadgeComponent())
			), mouseX, mouseY);
		}

		if (this.dispelButton != null && this.dispelButton.visible && this.dispelButton.isHovered()) {
			guiGraphics.renderComponentTooltip(this.font, List.of(
					Component.literal(hasGeode ? "Eject Geode" : "Dispel Fusion")
			), mouseX, mouseY);
		}
	}
}
