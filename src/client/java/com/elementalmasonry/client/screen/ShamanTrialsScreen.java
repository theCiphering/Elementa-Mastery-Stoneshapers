package com.elementalmasonry.client.screen;

import com.elementalmasonry.network.ModNetworking;
import com.elementalmasonry.shaman.ShamanQuestRegistry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom Camp Trials Quest UI opened when right-clicking a Shaman Elder.
 * Styled after classic Minecraft parchment/map UIs, with scrollable quest details.
 */
public class ShamanTrialsScreen extends Screen {
	private static final int GUI_WIDTH = 340;
	private static final int GUI_HEIGHT = 246;
	private static final int LEFT_LIST_WIDTH = 122;

	private ModNetworking.OpenShamanTrialsPayload payload;
	private String selectedQuestId;
	private int detailScrollOffset = 0;
	private int maxDetailScroll = 0;

	private Button actionButton;
	private Button abandonButton;
	private final List<Button> questButtons = new ArrayList<>();

	public ShamanTrialsScreen(ModNetworking.OpenShamanTrialsPayload payload) {
		super(Component.literal("Shaman Elder — Camp Trials"));
		this.payload = payload;
		this.selectedQuestId = pickInitialSelection(payload);
	}

	public void updateData(ModNetworking.OpenShamanTrialsPayload newPayload) {
		String previous = this.selectedQuestId;
		this.payload = newPayload;
		if (this.selectedQuestId == null || ShamanQuestRegistry.get(this.selectedQuestId) == null) {
			this.selectedQuestId = pickInitialSelection(newPayload);
		}
		if (!this.selectedQuestId.equals(previous)) {
			this.detailScrollOffset = 0;
		}
		rebuildWidgets();
	}

	private static String pickInitialSelection(ModNetworking.OpenShamanTrialsPayload data) {
		if (data.activeSharedQuestId() != null && !data.activeSharedQuestId().isEmpty()) {
			return data.activeSharedQuestId();
		}
		List<ShamanQuestRegistry.ShamanQuest> intro = ShamanQuestRegistry.getByCategory(ShamanQuestRegistry.Category.SHARED_INTRO);
		for (ShamanQuestRegistry.ShamanQuest q : intro) {
			if (!data.completedSharedQuests().contains(q.id())) {
				return q.id();
			}
		}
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
			boolean locked = quest.prerequisiteId() != null
					&& !this.payload.completedSharedQuests().contains(quest.prerequisiteId());
			String label = completed ? "[Done] " + quest.title()
					: (active ? "* " + quest.title()
					: (locked ? "Locked" : quest.title()));
			Button btn = Button.builder(Component.literal(label), b -> {
						if (!quest.id().equals(this.selectedQuestId)) {
							this.selectedQuestId = quest.id();
							this.detailScrollOffset = 0;
						}
						updateActionButtons();
					})
					.bounds(listX, listY + i * 20, LEFT_LIST_WIDTH, 18)
					.build();
			btn.active = !locked;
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
		boolean locked = quest.prerequisiteId() != null
				&& !this.payload.completedSharedQuests().contains(quest.prerequisiteId());
		int prog = this.payload.questProgress().getOrDefault(quest.id(), 0);

		if (completed) {
			this.actionButton.setMessage(Component.literal("Completed"));
			this.actionButton.active = false;
			this.abandonButton.active = false;
		} else if (locked) {
			this.actionButton.setMessage(Component.literal("Locked"));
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
		if (active && ShamanQuestRegistry.INTRO_FILLED_GEODE.equals(this.selectedQuestId)) {
			this.onClose();
		}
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
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		int left = (this.width - GUI_WIDTH) / 2;
		int top = (this.height - GUI_HEIGHT) / 2;
		int detailX = left + 140;
		int detailW = GUI_WIDTH - 148;
		int scrollTop = top + 31;
		int scrollBottom = top + GUI_HEIGHT - 34;

		if (mouseX >= detailX && mouseX <= detailX + detailW
				&& mouseY >= scrollTop && mouseY <= scrollBottom
				&& this.maxDetailScroll > 0) {
			this.detailScrollOffset = Mth.clamp(
					this.detailScrollOffset - (int) Math.round(scrollY * 12.0),
					0,
					this.maxDetailScroll
			);
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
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

		this.renderBackground(g, mouseX, mouseY, partialTick);

		// Classic Minecraft Map / Parchment frame with dark wood bevel
		g.fill(left - 2, top - 2, left + GUI_WIDTH + 2, top + GUI_HEIGHT + 2, 0xFF2B1E13);
		g.fill(left, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF6B4C30);
		// Bevel highlights on frame
		g.fill(left, top, left + GUI_WIDTH, top + 1, 0xFF8C6643);
		g.fill(left, top, left + 1, top + GUI_HEIGHT, 0xFF8C6643);
		g.fill(left, top + GUI_HEIGHT - 1, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF47311E);
		g.fill(left + GUI_WIDTH - 1, top, left + GUI_WIDTH, top + GUI_HEIGHT, 0xFF47311E);
		// Inner parchment sheet
		g.fill(left + 3, top + 3, left + GUI_WIDTH - 3, top + GUI_HEIGHT - 3, 0xFFCBB583);
		g.fill(left + 4, top + 4, left + GUI_WIDTH - 4, top + GUI_HEIGHT - 4, 0xFFE4D3A8);

		// Header Bar + XP-style Camp Standing Bar + Camp Rank
		g.drawString(this.font, "Shaman Elder — Camp Trials", left + 10, top + 10, 0xFF3F2B18, false);
		String rankLabel = "Camp Rank " + romanRank(this.payload.campRank())
				+ (this.payload.campDailies() > 0 ? " (" + this.payload.campDailies() + " Dailies)" : "");
		int rankW = this.font.width(rankLabel);
		int rankX = left + GUI_WIDTH - rankW - 10;
		g.drawString(this.font, rankLabel, rankX, top + 10, 0xFF5A3D1E, false);

		int barW = 54;
		int barH = 6;
		int barX = rankX - barW - 6;
		int barY = top + 11;
		g.fill(barX - 1, barY - 1, barX + barW + 1, barY + barH + 1, 0xFF2B1E13);
		g.fill(barX, barY, barX + barW, barY + barH, 0xFF3B3429);
		int fillW = Math.round((Mth.clamp(this.payload.campRankProgress(), 0, 100) / 100.0f) * barW);
		if (fillW > 0) {
			g.fill(barX, barY, barX + fillW, barY + barH, 0xFF4EB83E);
			g.fill(barX, barY, barX + fillW, barY + 2, 0xFF84E86E);
		}

		// Ink divider line
		g.fill(left + 8, top + 25, left + GUI_WIDTH - 8, top + 26, 0xFF9F875B);

		// Left Panel parchment inset
		drawRecessedParchment(g, left + 8, top + 31, left + 134, top + GUI_HEIGHT - 8);
		g.drawString(this.font, "Initiate Chain (Shared)", left + 11, top + 35, 0xFF4A3219, false);

		int dailiesTop = top + 158;
		g.fill(left + 11, dailiesTop - 4, left + 131, dailiesTop - 3, 0xFFA89060);
		g.drawString(this.font, "Camp Dailies", left + 11, dailiesTop, 0xFF4A3219, false);
		boolean introDone = this.payload.completedSharedQuests().contains(ShamanQuestRegistry.INTRO_FUSE_TOTEM);
		String dailyStatus = introDone ? "Daily trials unlocked!" : "Complete Initiate Chain";
		g.drawString(this.font, dailyStatus, left + 12, dailiesTop + 14, introDone ? 0xFF226B2E : 0xFF6E5A3E, false);

		// Right Details Panel parchment inset
		int detailX = left + 140;
		int detailW = GUI_WIDTH - 148;
		drawRecessedParchment(g, detailX, top + 31, detailX + detailW, top + GUI_HEIGHT - 8);

		int scrollTop = top + 33;
		int scrollBottom = top + GUI_HEIGHT - 34;
		int scrollHeight = scrollBottom - scrollTop;

		ShamanQuestRegistry.ShamanQuest quest = ShamanQuestRegistry.get(this.selectedQuestId);
		if (quest != null) {
			boolean completed = this.payload.completedSharedQuests().contains(quest.id());
			int prog = this.payload.questProgress().getOrDefault(quest.id(), 0);
			int textWrapWidth = detailW - 22;

			List<FormattedCharSequence> loreLines = this.font.split(
					Component.literal(quest.lore()).withStyle(ChatFormatting.ITALIC), textWrapWidth);
			String objLine = (completed || prog >= quest.targetCount() ? "[Done] " : "- ")
					+ quest.objectiveText() + " (" + prog + "/" + quest.targetCount() + ")";
			List<FormattedCharSequence> objLines = this.font.split(Component.literal(objLine), textWrapWidth);
			List<FormattedCharSequence> rewardLines = this.font.split(Component.literal(quest.rewardText()), textWrapWidth);

			int totalContentHeight = 4
					+ 16 // title
					+ loreLines.size() * 10 + 6
					+ 12 // OBJECTIVE header
					+ objLines.size() * 10 + 6
					+ 12 // REWARD header
					+ rewardLines.size() * 10 + 6;
			this.maxDetailScroll = Math.max(0, totalContentHeight - scrollHeight);
			this.detailScrollOffset = Mth.clamp(this.detailScrollOffset, 0, this.maxDetailScroll);

			g.enableScissor(detailX + 2, scrollTop, detailX + detailW - 2, scrollBottom);
			int textY = scrollTop + 4 - this.detailScrollOffset;

			g.drawString(this.font, quest.title(), detailX + 8, textY, 0xFF3F2610, false);
			textY += 16;

			for (FormattedCharSequence line : loreLines) {
				g.drawString(this.font, line, detailX + 8, textY, 0xFF4E3B28, false);
				textY += 10;
			}

			textY += 6;
			g.drawString(this.font, "OBJECTIVE", detailX + 8, textY, 0xFF6B3F19, false);
			textY += 12;
			int objColor = (completed || prog >= quest.targetCount()) ? 0xFF226B2E : 0xFF3A2A1A;
			for (FormattedCharSequence line : objLines) {
				g.drawString(this.font, line, detailX + 8, textY, objColor, false);
				textY += 10;
			}

			textY += 6;
			g.drawString(this.font, "REWARD", detailX + 8, textY, 0xFF6B3F19, false);
			textY += 12;
			for (FormattedCharSequence line : rewardLines) {
				g.drawString(this.font, line, detailX + 8, textY, 0xFF2A5B54, false);
				textY += 10;
			}
			g.disableScissor();

			if (this.maxDetailScroll > 0) {
				int scrollBarX = detailX + detailW - 7;
				int barTrackH = scrollHeight - 6;
				g.fill(scrollBarX, scrollTop + 3, scrollBarX + 3, scrollTop + 3 + barTrackH, 0xFFB8A377);
				int thumbH = Math.max(12, (int) ((scrollHeight / (float) totalContentHeight) * barTrackH));
				int thumbY = scrollTop + 3 + (int) ((this.detailScrollOffset / (float) this.maxDetailScroll) * (barTrackH - thumbH));
				g.fill(scrollBarX, thumbY, scrollBarX + 3, thumbY + thumbH, 0xFF6B4C30);
			}
		} else {
			this.maxDetailScroll = 0;
			this.detailScrollOffset = 0;
		}

		for (Button btn : this.questButtons) {
			btn.render(g, mouseX, mouseY, partialTick);
		}
		this.actionButton.render(g, mouseX, mouseY, partialTick);
		this.abandonButton.render(g, mouseX, mouseY, partialTick);
	}

	private static void drawRecessedParchment(GuiGraphics g, int x1, int y1, int x2, int y2) {
		g.fill(x1, y1, x2, y2, 0xFFD9C596);
		g.fill(x1, y1, x2, y1 + 1, 0xFFA89060);
		g.fill(x1, y1, x1 + 1, y2, 0xFFA89060);
		g.fill(x1, y2 - 1, x2, y2, 0xFFF2E5C2);
		g.fill(x2 - 1, y1, x2, y2, 0xFFF2E5C2);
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
