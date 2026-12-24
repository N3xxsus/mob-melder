package de.diamonstermelder;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Textfeld mit der Maus verschieben, Texte und Ton aendern. */
public class EditScreen extends Screen {
	private static final String EXAMPLE_INFO = "100 63 -200 (12 m)";
	private boolean dragging;
	private boolean waitingForKey;
	private Button keyButton;
	private double grabX;
	private double grabY;

	public EditScreen() {
		super(Component.literal("Dia-Monster-Meldung bearbeiten"));
	}

	@Override
	protected void init() {
		Config config = DiaMonsterMelderClient.config;
		int left = width / 2 - 100;
		int top = height / 2 - 40;

		addRenderableWidget(textField(left, top, config.textAdult, value -> config.textAdult = value));
		addRenderableWidget(textField(left, top + 36, config.textBaby, value -> config.textBaby = value));

		addRenderableWidget(Button.builder(soundLabel(), button -> {
			config.sound = !config.sound;
			button.setMessage(soundLabel());
		}).bounds(left, top + 64, 98, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> onClose())
				.bounds(left + 102, top + 64, 98, 20).build());

		keyButton = addRenderableWidget(Button.builder(keyLabel(), button -> {
			waitingForKey = true;
			button.setMessage(Component.literal("Neue Taste drücken (Esc = abbrechen)"));
		}).bounds(left, top + 88, 200, 20).build());
	}

	private static Component keyLabel() {
		return Component.literal("Taste: ").append(DiaMonsterMelderClient.editKey.getTranslatedKeyMessage());
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!waitingForKey) {
			return super.keyPressed(event);
		}
		if (event.key() != InputConstants.KEY_ESCAPE) {
			DiaMonsterMelderClient.editKey.setKey(InputConstants.getKey(event));
			KeyMapping.resetMapping();
			minecraft.options.save();
		}
		waitingForKey = false;
		keyButton.setMessage(keyLabel());
		return true;
	}

	private EditBox textField(int x, int y, String value, java.util.function.Consumer<String> onChange) {
		EditBox box = new EditBox(font, x, y, 200, 20, Component.literal("Meldungstext"));
		box.setMaxLength(60);
		box.setValue(value);
		box.setResponder(onChange);
		return box;
	}

	private static Component soundLabel() {
		return Component.literal("Ton: " + (DiaMonsterMelderClient.config.sound ? "an" : "aus"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		int top = height / 2 - 40;
		graphics.drawCenteredString(font, "Die Box mit der Maus an die gewünschte Stelle ziehen", width / 2, top - 28, 0xFFFFFFFF);
		graphics.drawString(font, "Text: erwachsen", width / 2 - 100, top - 10, 0xFFAAAAAA, true);
		graphics.drawString(font, "Text: Baby", width / 2 - 100, top + 26, 0xFFAAAAAA, true);
		NotificationBox.draw(graphics, DiaMonsterMelderClient.config.textBaby, EXAMPLE_INFO);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Config config = DiaMonsterMelderClient.config;
		int boxWidth = NotificationBox.width(config.textBaby, EXAMPLE_INFO);
		int x = NotificationBox.position(config.x, width, boxWidth);
		int y = NotificationBox.position(config.y, height, NotificationBox.HEIGHT);
		if (event.button() == 0 && event.x() >= x && event.x() < x + boxWidth
				&& event.y() >= y && event.y() < y + NotificationBox.HEIGHT) {
			dragging = true;
			grabX = event.x() - x;
			grabY = event.y() - y;
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!dragging) {
			return super.mouseDragged(event, dx, dy);
		}
		Config config = DiaMonsterMelderClient.config;
		int freeX = Math.max(1, width - NotificationBox.width(config.textBaby, EXAMPLE_INFO));
		int freeY = Math.max(1, height - NotificationBox.HEIGHT);
		config.x = Math.clamp((event.x() - grabX) / freeX, 0.0, 1.0);
		config.y = Math.clamp((event.y() - grabY) / freeY, 0.0, 1.0);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		return super.mouseReleased(event);
	}

	@Override
	public void removed() {
		DiaMonsterMelderClient.config.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
