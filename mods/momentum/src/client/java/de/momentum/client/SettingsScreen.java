package de.momentum.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.momentum.Momentum;
import de.momentum.Settings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;

public class SettingsScreen extends Screen {
	private boolean waitingForKey;
	private Button keyButton;

	public SettingsScreen() {
		super(Component.literal("Momentum-Einstellungen"));
	}

	private static final String[] LABELS = {
		"Zuwachs pro 30 s Bewegung (%)", "Verlust pro 30 s Stillstand (%)", "Abfall beginnt nach (Sekunden)",
		"Maximales Momentum (+%)", "Davon nutzen (%)", "45°-Boost (%)"
	};

	private int top() {
		return height / 2 - 100;
	}

	@Override
	protected void init() {
		Settings s = Momentum.settings;
		int left = width / 2 - 155;
		int right = width / 2 + 5;
		int top = top();

		field(0, s.gainPer30s, v -> s.gainPer30s = v);
		field(1, s.lossPer30s, v -> s.lossPer30s = v);
		field(2, s.delaySeconds, v -> s.delaySeconds = v);
		field(3, s.maxBonus, v -> s.maxBonus = v);
		field(4, s.usage, v -> s.usage = v);
		field(5, s.diagonalBoost, v -> s.diagonalBoost = v);

		addRenderableWidget(Button.builder(enabledLabel(), button -> {
			s.enabled = !s.enabled;
			button.setMessage(enabledLabel());
		}).bounds(left, top + 138, 150, 20).build());

		addRenderableWidget(Button.builder(hudLabel(), button -> {
			s.showHud = !s.showHud;
			button.setMessage(hudLabel());
		}).bounds(right, top + 138, 150, 20).build());

		keyButton = addRenderableWidget(Button.builder(keyLabel(), button -> {
			waitingForKey = true;
			button.setMessage(Component.literal("Taste drücken..."));
		}).bounds(left, top + 162, 150, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> onClose())
				.bounds(right, top + 162, 150, 20).build());
	}

	/** Eingabefeld: uebernimmt jede Zahl ab 0, ungueltige Eingaben werden rot. */
	private void field(int row, double current, DoubleConsumer onChange) {
		EditBox box = new EditBox(font, width / 2 + 55, top() + row * 22, 100, 18, Component.literal(LABELS[row]));
		box.setMaxLength(12);
		box.setValue(current == Math.rint(current) ? String.valueOf((long) current) : String.valueOf(current));
		box.setResponder(text -> {
			double value = parse(text);
			if (value >= 0) {
				onChange.accept(value);
				box.setTextColor(0xFFE0E0E0);
			} else {
				box.setTextColor(0xFFFF5555);
			}
		});
		addRenderableWidget(box);
	}

	/** -1 bei ungueltiger Eingabe. "100.000" wird als Hunderttausend gelesen. */
	private static double parse(String text) {
		String clean = text.replace("%", "").trim();
		if (clean.matches("[1-9]\\d{0,2}(\\.\\d{3})+")) {
			clean = clean.replace(".", "");
		}
		try {
			double value = Double.parseDouble(clean.replace(',', '.'));
			return Double.isFinite(value) && value >= 0 ? value : -1;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	private static Component enabledLabel() {
		return Component.literal("Momentum: " + (Momentum.settings.enabled ? "AN" : "AUS"));
	}

	private static Component hudLabel() {
		return Component.literal("Anzeige oben links: " + (Momentum.settings.showHud ? "an" : "aus"));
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
		graphics.drawCenteredString(font, title, width / 2, top() - 14, 0xFFFFFFFF);
		for (int row = 0; row < LABELS.length; row++) {
			graphics.drawString(font, LABELS[row], width / 2 - 155, top() + row * 22 + 5, 0xFFCCCCCC, true);
		}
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
