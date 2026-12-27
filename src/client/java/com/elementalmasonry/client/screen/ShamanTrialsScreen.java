package com.elementalmasonry.client.screen;

import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.registry.ModItems;
import com.elementalmasonry.shaman.ShamanQuestRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Camp Trials Quest UI opened when right-clicking a Shaman Elder.
 * Shows Shared Intro Chain quests (shared across all camps) and Camp Dailies (per-camp Rank).
 */
public class ShamanTrialsScreen extends Screen {
	private static final int GUI_WIDTH = 340;
	private static final int GUI_HEIGHT = 216;
	private static final int LEFT_LIST_WIDTH = 122;

	private ModNetworking.OpenShamanTrialsPayload payload;
	private String selectedQuestId;

	private Button actionButton;
	private Button abandonButton;
	private final List<Button> questButtons = new ArrayList<>();

	public ShamanTrialsScreen(ModNetworking.OpenShamanTrialsPayload payload) {
		super(Component.literal("Shaman Elder — Camp Trials"));
		this.payload = payload;
		this.selectedQuestId = pickInitialSelection(payload);
	}

	public void updateData(ModNetworking.OpenShamanTrialsPayload newPayload) {
		this.payload = newPayload;
		if (this.selectedQuestId == null || ShamanQuestRegistry.get(this.selectedQuestId) == null) {
			this.selectedQuestId = pickInitialSelection(newPayload);
		}
		rebuildWidgets();
	}

	private static String pickInitialSelection(ModNetworking.OpenShamanTrialsPayload data) {
		if (data.activeSharedQuestId() != null && !data.activeSharedQuestId().isEmpty()) {
			return data.activeSharedQuestId();
		}
		List<ShamanQuestRegistry.ShamanQuest> intro = ShamanQuestRegistry.getByCategory(ShamanQuestRegistry.Category.SHARED_INTRO);
		return intro.isEmpty() ? "" : intro.get(0).id();
	}

	@Override
	protected void init() {
		super.init();
		this.questButtons.clear();

		int left = (this.width - GUI_WIDTH) / 2;
		int top = (this.height - GUI_HEIGHT) / 2;

		int listX = left + 10;
		int listY = top + 46;
		List<ShamanQuestRegistry.ShamanQuest> sharedQuests =
				ShamanQuestRegistry.getByCategory(ShamanQuestRegistry.Category.SHARED_INTRO);
		for (int i = 0; i < sharedQuests.size(); i++) {
			ShamanQuestRegistry.ShamanQuest quest = sharedQuests.get(i);
			boolean completed = this.payload.completedSharedQuests().contains(quest.id());
			boolean active = quest.id().equals(this.payload.activeSharedQuestId());
			String prefix = completed ? "[Done] " : (active ? "* " : "");
			Button btn = Button.builder(Component.literal(prefix + quest.title()), b -> {
						this.selectedQuestId = quest.id();
						updateActionButtons();
					})
					.bounds(listX, listY + i * 22, LEFT_LIST_WIDTH, 20)
					.build();
			this.questButtons.add(btn);
			addRenderableWidget(btn);
		}

		int detailX = left + 144;
		int btnY = top + GUI_HEIGHT - 30;
		this.actionButton = addRenderableWidget(Button.builder(Component.literal("Accept Trial"), b -> onPrimaryAction())
				.bounds(detailX, btnY, 108, 20)
				.build());
		this.abandonButton = addRenderableWidget(Button.builder(Component.literal("Abandon"), b -> onAbandonAction())
				.bounds(detailX + 114, btnY, 72, 20)
				.build());

		updateActionButtons();
	}

	private void updateActionButtons() {
		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(this.selectedQuestId);
		if (quest == null) {
			this.actionButton.active = false;
			this.abandonButton.active = false;
			return;
		}
		boolean completed = this.payload.completedSharedQuests().contains(quest.id());
		boolean active = quest.id().equals(this.payload.activeSharedQuestId());
		int prog = this.payload.questProgress().getOrDefault(quest.id(), 0);

		if (completed) {
			this.actionButton.setMessage(Component.literal("Completed"));
			this.actionButton.active = false;
			this.abandonButton.active = false;
		} else if (active) {
			if (prog >= quest.targetCount()) {
				this.actionButton.setMessage(Component.literal("Complete Trial"));
				this.actionButton.active = true;
			} else {
				this.actionButton.setMessage(Component.literal("In Progress (" + prog + "/" + quest.targetCount() + ")"));
				this.actionButton.active = false;
			}
			this.abandonButton.active = true;
		} else {
			this.actionButton.setMessage(Component.literal("Accept Trial"));
			this.actionButton.active = true;
			this.abandonButton.active = false;
		}
	}

	private void onPrimaryAction() {
		if (this.selectedQuestId == null || this.selectedQuestId.isEmpty()) return;
		boolean active = this.selectedQuestId.equals(this.payload.activeSharedQuestId());
		int action = active
				? ModNetworking.ShamanQuestActionPayload.ACTION_COMPLETE
				: ModNetworking.ShamanQuestActionPayload.ACTION_ACCEPT;
		ClientPlayNetworking.send(new ModNetworking.ShamanQuestActionPayload(
				action, this.selectedQuestId, this.payload.campId()
		));
	}

	private void onAbandonAction() {
		if (this.selectedQuestId == null || this.selectedQuestId.isEmpty()) return;
		ClientPlayNetworking.send(new ModNetworking.ShamanQuestActionPayload(
				ModNetworking.ShamanQuestActionPayload.ACTION_ABANDON,
				this.selectedQuestId,
				this.payload.campId()
		));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Override Screen's 1.21.1 blur pass so super.render() never blurs our custom quest panel/text!
		this.renderTransparentBackground(g);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		int left = (this.width - GUI_WIDTH) / 2;
		int top = (this.height - GUI_HEIGHT) / 2;

		super.render(g, mouseX, mouseY, partialTick);

		// Outer carved stone / wood-trimmed frame
		g.fill(left - 2, top - 2, left + GUI_WIDTH + 2, top + GUI_HEIGHT + 2, 0xFF1B1C20);
		g.fill(left, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF3A3C42);
		g.fill(left + 3, top + 3, left + GUI_WIDTH - 3, top + GUI_HEIGHT - 3, 0xFF282A30);
		// Subtle turquoise corner rivets
		g.fill(left + 1, top + 1, left + 4, top + 4, 0xFF2FA89C);
		g.fill(left + GUI_WIDTH - 4, top + 1, left + GUI_WIDTH - 1, top + 4, 0xFF2FA89C);
		g.fill(left + 1, top + GUI_HEIGHT - 4, left + 4, top + GUI_HEIGHT - 1, 0xFF2FA89C);
		g.fill(left + GUI_WIDTH - 4, top + GUI_HEIGHT - 4, left + GUI_WIDTH - 1, top + GUI_HEIGHT - 1, 0xFF2FA89C);

		// Header Bar + Camp Standing
		g.drawString(this.font, "Shaman Elder — Camp Trials", left + 10, top + 10, 0xFFE6C875, true);
		String rankLabel = "Camp Rank " + romanRank(this.payload.campRank()) + " (" + this.payload.campDailies() + " Dailies)";
		int rankW = this.font.width(rankLabel);
		g.drawString(this.font, rankLabel, left + GUI_WIDTH - rankW - 58, top + 10, 0xFF5CE1D6, true);

		// Geode Tier Unlock Icons (Rank I / II / III)
		renderGeodeBadge(g, left + GUI_WIDTH - 52, top + 6, new ItemStack(ModItems.CRUDE_HOLLOW_GEODE), this.payload.campRank() >= 1);
		renderGeodeBadge(g, left + GUI_WIDTH - 35, top + 6, new ItemStack(ModItems.POLISHED_HOLLOW_GEODE), this.payload.campRank() >= 2);
		renderGeodeBadge(g, left + GUI_WIDTH - 18, top + 6, new ItemStack(ModItems.GILDED_HOLLOW_GEODE), this.payload.campRank() >= 3);

		// Divider line
		g.fill(left + 6, top + 26, left + GUI_WIDTH - 6, top + 27, 0xFF50545E);

		// Left Panel background + Section Titles
		g.fill(left + 8, top + 31, left + 134, top + GUI_HEIGHT - 8, 0xFF1E2025);
		g.drawString(this.font, "Initiate Chain (Shared)", left + 10, top + 35, 0xFFB8C0CC, false);

		int dailiesTop = top + 110;
		g.fill(left + 10, dailiesTop - 4, left + 132, dailiesTop - 3, 0xFF3E424C);
		g.drawString(this.font, "Camp Dailies", left + 10, dailiesTop, 0xFF5CE1D6, false);
		g.drawString(this.font, "No daily trials yet.", left + 12, dailiesTop + 14, 0xFF7D8490, false);

		// Right Details Panel
		int detailX = left + 140;
		int detailW = GUI_WIDTH - 148;
		g.fill(detailX, top + 31, detailX + detailW, top + GUI_HEIGHT - 8, 0xFF1E2025);

		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(this.selectedQuestId);
		if (quest != null) {
			boolean completed = this.payload.completedSharedQuests().contains(quest.id());
			int prog = this.payload.questProgress().getOrDefault(quest.id(), 0);

			g.drawString(this.font, quest.title(), detailX + 8, top + 38, 0xFFFFD86B, true);

			int textY = top + 54;
			List<FormattedCharSequence> wrapped = this.font.split(Component.literal(quest.lore()).withStyle(ChatFormatting.ITALIC), detailW - 16);
			for (FormattedCharSequence line : wrapped) {
				g.drawString(this.font, line, detailX + 8, textY, 0xFFC4CAD4, false);
				textY += 10;
			}

			textY += 6;
			g.drawString(this.font, "OBJECTIVE", detailX + 8, textY, 0xFFE6C875, false);
			textY += 12;
			String objLine = (completed || prog >= quest.targetCount() ? "[Done] " : "- ")
					+ quest.objectiveText() + " (" + prog + "/" + quest.targetCount() + ")";
			int objColor = (completed || prog >= quest.targetCount()) ? 0xFF66E07A : 0xFFE0E4EC;
			for (FormattedCharSequence line : this.font.split(Component.literal(objLine), detailW - 16)) {
				g.drawString(this.font, line, detailX + 8, textY, objColor, false);
				textY += 10;
			}

			textY += 6;
			g.drawString(this.font, "REWARD", detailX + 8, textY, 0xFFE6C875, false);
			textY += 12;
			for (FormattedCharSequence line : this.font.split(Component.literal(quest.rewardText()), detailW - 16)) {
				g.drawString(this.font, line, detailX + 8, textY, 0xFF9DE3DA, false);
				textY += 10;
			}
		}

		for (Button btn : this.questButtons) {
			btn.render(g, mouseX, mouseY, partialTick);
		}
		this.actionButton.render(g, mouseX, mouseY, partialTick);
		this.abandonButton.render(g, mouseX, mouseY, partialTick);
	}

	private static void renderGeodeBadge(GuiGraphics g, int x, int y, ItemStack stack, boolean unlocked) {
		g.fill(x, y, x + 15, y + 15, unlocked ? 0xFF2FA89C : 0xFF3E424C);
		g.fill(x + 1, y + 1, x + 14, y + 14, 0xFF1A1C20);
		g.renderItem(stack, x - 1, y - 1);
		if (!unlocked) {
			g.fill(x + 1, y + 1, x + 14, y + 14, 0x99101216);
		}
	}

	private static String romanRank(int rank) {
		return switch (rank) {
			case 3 -> "III";
			case 2 -> "II";
			default -> "I";
		};
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
