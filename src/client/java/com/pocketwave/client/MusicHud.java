package com.pocketwave.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

import com.pocketwave.PocketWave;
import com.pocketwave.client.settings.MusicSettings;
import com.pocketwave.client.settings.SettingsScreen;

/**
 * Tiny now-playing widget — title, thin track progress, XP volume bar, status.
 * Position is saved in settings and can be dragged from {@code /music settings}.
 */
public final class MusicHud {
	public static final int DEFAULT_X = 6;
	public static final int DEFAULT_Y = 14;
	/** Compact fixed content width — long titles are ellipsized to fit. */
	public static final int CONTENT_WIDTH = 96;
	private static final int PROGRESS_HEIGHT = 2;
	private static final int PROGRESS_GAP = 2;
	private static final int BAR_HEIGHT = 5;
	private static final int BAR_GAP = 3;
	private static final int STATUS_GAP = 2;
	private static final int PAD = 4;

	private static final Identifier XP_BAR_BACKGROUND = Identifier.withDefaultNamespace("hud/experience_bar_background");
	private static final Identifier XP_BAR_PROGRESS = Identifier.withDefaultNamespace("hud/experience_bar_progress");

	private static final int SCRIM = 0x66000000;
	private static final int TITLE_COLOR = CommonColors.WHITE;
	private static final int PAUSED_COLOR = 0xFFB0B0B0;
	private static final int STATUS_COLOR = 0xFFA8E6A0;
	private static final int STATUS_DIM = 0xFF9A9A9A;
	private static final int PREVIEW_OUTLINE = 0xFFFFFFFF;
	/** Dim track under the played portion (YouTube-style scrub bar). */
	private static final int PROGRESS_TRACK = 0x55FFFFFF;
	private static final int PROGRESS_FILL = 0xFFE53935;

	private static String cachedTitleSource;
	private static String cachedLabel = "";
	private static String cachedStatus = "";
	private static boolean cachedPaused;
	private static boolean cachedLooping;
	private static int cachedQueued = -1;

	private MusicHud() {
	}

	public static void register() {
		HudElementRegistry.attachElementAfter(
				VanillaHudElements.MISC_OVERLAYS,
				PocketWave.id("now_playing"),
				MusicHud::extract
		);
	}

	public static int boxWidth() {
		return CONTENT_WIDTH + PAD * 2;
	}

	public static int boxHeight(Font font, boolean showStatus) {
		return PAD + font.lineHeight
				+ PROGRESS_GAP + PROGRESS_HEIGHT
				+ BAR_GAP + BAR_HEIGHT
				+ (showStatus ? STATUS_GAP + font.lineHeight : 0) + PAD;
	}

	public static boolean contains(Font font, int hudX, int hudY, boolean showStatus, double mouseX, double mouseY) {
		int w = boxWidth();
		int h = boxHeight(font, showStatus);
		return mouseX >= hudX && mouseX < hudX + w && mouseY >= hudY && mouseY < hudY + h;
	}

	public static void clampToScreen(Minecraft client, int[] xy) {
		if (client == null) {
			return;
		}
		int maxX = Math.max(0, client.getWindow().getGuiScaledWidth() - boxWidth());
		int maxY = Math.max(0, client.getWindow().getGuiScaledHeight() - boxHeight(client.font, true));
		xy[0] = Math.max(0, Math.min(maxX, xy[0]));
		xy[1] = Math.max(0, Math.min(maxY, xy[1]));
	}

	/**
	 * Draws a sample HUD used while arranging it in settings.
	 */
	public static void drawPreview(GuiGraphicsExtractor graphics, Font font, int x, int y, int volumePercent, boolean outline) {
		drawAt(graphics, font, x, y, "PocketWave", "Drag to move", false, volumePercent, 0.42f);
		if (outline) {
			int right = x + boxWidth();
			int bottom = y + boxHeight(font, true);
			graphics.fill(x - 1, y - 1, right + 1, y, PREVIEW_OUTLINE);
			graphics.fill(x - 1, bottom, right + 1, bottom + 1, PREVIEW_OUTLINE);
			graphics.fill(x - 1, y, x, bottom, PREVIEW_OUTLINE);
			graphics.fill(right, y, right + 1, bottom, PREVIEW_OUTLINE);
		}
	}

	private static void extract(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		MusicController music = MusicController.INSTANCE;
		if (!MusicSettings.INSTANCE.showHud() || !music.shouldShowHud()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		Screen screen = client.gui.screen();
		// Settings draws its own draggable preview.
		if (screen instanceof SettingsScreen) {
			return;
		}

		Font font = client.font;
		boolean paused = music.isPaused();
		boolean looping = music.isLooping();
		int queued = music.queueSize();
		String title = music.hudTitle();
		if (cachedTitleSource == null || !cachedTitleSource.equals(title)
				|| cachedPaused != paused || cachedLooping != looping || cachedQueued != queued) {
			cachedTitleSource = title;
			cachedPaused = paused;
			cachedLooping = looping;
			cachedQueued = queued;
			cachedLabel = ellipsize(font, title, CONTENT_WIDTH);
			cachedStatus = statusLine(paused, looping, queued);
		}

		int x = MusicSettings.INSTANCE.hudX();
		int y = MusicSettings.INSTANCE.hudY();
		drawAt(
				graphics,
				font,
				x,
				y,
				cachedLabel,
				cachedStatus,
				paused,
				music.getVolumePercent(),
				music.playbackProgress()
		);
	}

	private static void drawAt(
			GuiGraphicsExtractor graphics,
			Font font,
			int x,
			int y,
			String label,
			String status,
			boolean paused,
			int volumePercent,
			float progressFraction
	) {
		boolean showStatus = status != null && !status.isEmpty();
		int boxBottom = y + boxHeight(font, showStatus);
		int boxRight = x + boxWidth();

		graphics.fill(x, y, boxRight, boxBottom, SCRIM);

		int textX = x + PAD;
		int textY = y + PAD;
		graphics.text(font, label, textX, textY, paused ? PAUSED_COLOR : TITLE_COLOR, true);

		int progressY = textY + font.lineHeight + PROGRESS_GAP;
		drawProgressBar(graphics, textX, progressY, CONTENT_WIDTH, progressFraction);

		int barX = textX;
		int barY = progressY + PROGRESS_HEIGHT + BAR_GAP;
		drawXpVolumeBar(graphics, barX, barY, CONTENT_WIDTH, volumePercent);

		if (showStatus) {
			int statusY = barY + BAR_HEIGHT + STATUS_GAP;
			String statusLabel = ellipsize(font, status, CONTENT_WIDTH);
			graphics.text(font, statusLabel, textX, statusY, STATUS_COLOR, true);
		}
	}

	private static void drawProgressBar(GuiGraphicsExtractor graphics, int x, int y, int barWidth, float fraction) {
		float clamped = Math.max(0f, Math.min(1f, fraction));
		int fillWidth = Math.round(barWidth * clamped);

		graphics.fill(x, y, x + barWidth, y + PROGRESS_HEIGHT, PROGRESS_TRACK);
		if (fillWidth > 0) {
			graphics.fill(x, y, x + fillWidth, y + PROGRESS_HEIGHT, PROGRESS_FILL);
		}
	}

	/**
	 * Stretch the full XP sprites so both end caps stay rounded.
	 * Partial volume scissors the stretched progress (flat mid cut, like vanilla XP).
	 */
	private static void drawXpVolumeBar(GuiGraphicsExtractor graphics, int x, int y, int barWidth, int volumePercent) {
		int fillWidth = Math.round(barWidth * (Math.max(0, Math.min(100, volumePercent)) / 100f));

		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, XP_BAR_BACKGROUND, x, y, barWidth, BAR_HEIGHT);

		if (fillWidth <= 0) {
			return;
		}

		if (fillWidth >= barWidth) {
			graphics.blitSprite(RenderPipelines.GUI_TEXTURED, XP_BAR_PROGRESS, x, y, barWidth, BAR_HEIGHT);
			return;
		}

		graphics.enableScissor(x, y, x + fillWidth, y + BAR_HEIGHT);
		graphics.blitSprite(RenderPipelines.GUI_TEXTURED, XP_BAR_PROGRESS, x, y, barWidth, BAR_HEIGHT);
		graphics.disableScissor();
	}

	private static String statusLine(boolean paused, boolean looping, int queued) {
		StringBuilder status = new StringBuilder();
		if (paused) {
			status.append("Paused");
		}
		if (looping) {
			if (!status.isEmpty()) {
				status.append("  ·  ");
			}
			status.append("Loop");
		}
		if (queued > 0) {
			if (!status.isEmpty()) {
				status.append("  ·  ");
			}
			status.append("+").append(queued);
		}
		return status.toString();
	}

	private static String ellipsize(Font font, String text, int maxWidth) {
		if (font.width(text) <= maxWidth) {
			return text;
		}

		String ellipsis = "...";
		int budget = maxWidth - font.width(ellipsis);
		if (budget <= 0) {
			return ellipsis;
		}

		int low = 0;
		int high = text.length();
		while (low < high) {
			int mid = (low + high + 1) / 2;
			if (font.width(text.substring(0, mid)) <= budget) {
				low = mid;
			} else {
				high = mid - 1;
			}
		}
		return text.substring(0, low) + ellipsis;
	}
}
