package com.pocketwave.client.settings;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import com.pocketwave.client.MusicController;
import com.pocketwave.client.MusicHud;
import com.pocketwave.client.onboarding.OnboardingManager;

public final class SettingsScreen extends Screen {
	private int panelW;
	private int panelH;
	private int panelLeft;
	private int panelTop;

	private int previewX;
	private int previewY;
	private boolean draggingHud;
	private double dragOffsetX;
	private double dragOffsetY;

	SettingsScreen() {
		super(Component.literal("PocketWave Settings"));
	}

	@Override
	protected void init() {
		this.panelW = Math.min(340, Math.max(300, this.width - 48));
		this.panelH = 236;
		this.panelLeft = (this.width - this.panelW) / 2;
		this.panelTop = (this.height - this.panelH) / 2;

		MusicSettings settings = MusicSettings.INSTANCE;
		this.previewX = settings.hudX();
		this.previewY = settings.hudY();
		clampPreview();

		int pad = 12;
		int inner = this.panelW - pad * 2;
		int x = this.panelLeft + pad;
		int y = this.panelTop + 10;

		addRenderableWidget(new StringWidget(x, y, inner, 12, this.title, this.font));
		y += 18;
		addRenderableWidget(new StringWidget(
				x, y, inner, 12,
				Component.literal("Drag the HUD preview to move it"),
				this.font
		));
		y += 18;

		addRenderableWidget(new VolumeSlider(x, y, inner, 20, settings.volumePercent() / 100.0));
		y += 24;
		addRenderableWidget(new StepSlider(x, y, inner, 20, (settings.volumeStepPercent() - 1) / 24.0));
		y += 24;
		addRenderableWidget(Checkbox.builder(Component.literal("Show now-playing HUD"), this.font)
				.pos(x, y)
				.selected(settings.showHud())
				.onValueChange((checkbox, selected) -> settings.setShowHud(selected))
				.build());
		y += 24;
		addRenderableWidget(Checkbox.builder(Component.literal("Allow ffmpeg download (~25MB)"), this.font)
				.pos(x, y)
				.selected(settings.allowFfmpegDownload())
				.onValueChange((checkbox, selected) -> settings.setAllowFfmpegDownload(selected))
				.build());
		y += 26;
		addRenderableWidget(Button.builder(Component.literal("Setup guide"), button ->
						OnboardingManager.startOnboarding(this))
				.bounds(x, y, (inner - 8) / 2, 20)
				.build());
		addRenderableWidget(Button.builder(Component.literal("Reset HUD"), button -> {
					MusicSettings.INSTANCE.resetHudPosition();
					this.previewX = MusicSettings.INSTANCE.hudX();
					this.previewY = MusicSettings.INSTANCE.hudY();
					clampPreview();
				})
				.bounds(x + (inner - 8) / 2 + 8, y, (inner - 8) / 2, 20)
				.build());

		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.bounds(this.panelLeft + (this.panelW - 120) / 2, this.panelTop + this.panelH - 30, 120, 20)
				.build());
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		this.extractBlurredBackground(graphics);
		this.extractMenuBackground(graphics, this.panelLeft, this.panelTop, this.panelW, this.panelH);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);
		MusicHud.drawPreview(
				graphics,
				this.font,
				this.previewX,
				this.previewY,
				MusicSettings.INSTANCE.volumePercent(),
				true
		);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == 0 && MusicHud.contains(this.font, this.previewX, this.previewY, true, event.x(), event.y())) {
			this.draggingHud = true;
			this.dragOffsetX = event.x() - this.previewX;
			this.dragOffsetY = event.y() - this.previewY;
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (this.draggingHud && event.button() == 0) {
			this.previewX = (int) Math.round(event.x() - this.dragOffsetX);
			this.previewY = (int) Math.round(event.y() - this.dragOffsetY);
			clampPreview();
			return true;
		}
		return super.mouseDragged(event, dx, dy);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (this.draggingHud && event.button() == 0) {
			this.draggingHud = false;
			clampPreview();
			MusicSettings.INSTANCE.setHudPosition(this.previewX, this.previewY);
			return true;
		}
		return super.mouseReleased(event);
	}

	private void clampPreview() {
		int[] xy = {this.previewX, this.previewY};
		MusicHud.clampToScreen(this.minecraft, xy);
		this.previewX = xy[0];
		this.previewY = xy[1];
	}

	private static final class VolumeSlider extends AbstractSliderButton {
		VolumeSlider(int x, int y, int width, int height, double value) {
			super(x, y, width, height, Component.empty(), value);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			int percent = (int) Math.round(this.value * 100.0);
			setMessage(Component.literal("Default volume: " + percent + "%"));
		}

		@Override
		protected void applyValue() {
			int percent = (int) Math.round(this.value * 100.0);
			MusicSettings.INSTANCE.setVolumePercent(percent);
			MusicController.INSTANCE.applySavedVolume();
		}
	}

	private static final class StepSlider extends AbstractSliderButton {
		StepSlider(int x, int y, int width, int height, double value) {
			super(x, y, width, height, Component.empty(), value);
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.literal("Volume up/down step: " + stepPercent() + "%"));
		}

		@Override
		protected void applyValue() {
			MusicSettings.INSTANCE.setVolumeStepPercent(stepPercent());
		}

		private int stepPercent() {
			return (int) Math.round(this.value * 24.0) + 1;
		}
	}
}
