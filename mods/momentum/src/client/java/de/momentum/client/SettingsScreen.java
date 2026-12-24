package de.momentum.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.momentum.Momentum;
import de.momentum.Settings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

public class SettingsScreen extends Screen {
	private boolean waitingForKey;
	private Button keyButton;

	public SettingsScreen() {
		super(Component.literal("Momentum-Einstellungen"));
	}

	@Override
	protected void init() {
		Settings s = Momentum.settings;
		int left = width / 2 - 155;
		int right = width / 2 + 5;
		int top = height / 2 - 70;

		slider(left, top, "Zuwachs/30 s: ", " %", 1, 50, s.gainPer30s, v -> s.gainPer30s = v);
		slider(left, top + 24, "Verlust/30 s: ", " %", 1, 100, s.lossPer30s, v -> s.lossPer30s = v);
		slider(left, top + 48, "Abfall nach: ", " s", 1, 60, s.delaySeconds, v -> s.delaySeconds = v);
		slider(left, top + 72, "Maximum: +", " %", 50, 1000, s.maxBonus, v -> s.maxBonus = v);
		slider(left, top + 96, "Davon nutzen: ", " %", 0, 100, s.usage, v -> s.usage = v);

		addRenderableWidget(new Slider(right, top, 150, (s.maxStep - 0.6) / 3.4,
				v -> "Max. Stufe: " + Math.round((0.6 + v * 3.4) * 10) / 10.0,
				v -> s.maxStep = Math.round((0.6 + v * 3.4) * 10) / 10.0));
		slider(right, top + 24, "Stufe ab: +", " %", 0, 300, s.stepStart, v -> s.stepStart = v);
		slider(right, top + 48, "Volle Stufe: +", " %", 10, 1000, s.stepFull, v -> s.stepFull = v);

		addRenderableWidget(Button.builder(hudLabel(), button -> {
			s.showHud = !s.showHud;
			button.setMessage(hudLabel());
		}).bounds(right, top + 72, 150, 20).build());

		keyButton = addRenderableWidget(Button.builder(keyLabel(), button -> {
			waitingForKey = true;
			button.setMessage(Component.literal("Taste drücken..."));
		}).bounds(right, top + 96, 150, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> onClose())
				.bounds(width / 2 - 75, top + 130, 150, 20).build());
	}

	private void slider(int x, int y, String before, String after, int min, int max, int current,
			IntConsumer onChange) {
		addRenderableWidget(new Slider(x, y, 150, (current - min) / (double) (max - min),
				v -> before + Math.round(min + v * (max - min)) + after,
				v -> onChange.accept((int) Math.round(min + v * (max - min)))));
	}

	private static Component hudLabel() {
		return Component.literal("Anzeige: " + (Momentum.settings.showHud ? "an" : "aus"));
	}

	private static Component keyLabel() {
		return Component.literal("Taste: ").append(MomentumClient.settingsKey.getTranslatedKeyMessage());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!waitingForKey) {
			return super.keyPressed(event);
		}
		if (event.key() != InputConstants.KEY_ESCAPE) {
			MomentumClient.settingsKey.setKey(InputConstants.getKey(event));
			KeyMapping.resetMapping();
			minecraft.options.save();
		}
		waitingForKey = false;
		keyButton.setMessage(keyLabel());
		return true;
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, title, width / 2, height / 2 - 90, 0xFFFFFFFF);
	}

	@Override
	public void removed() {
		Momentum.settings.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
