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
	private static final int RADIUS = 40;
	private boolean draggingWheel;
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
		int left = width / 2 - 150;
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

		addRenderableWidget(new Slider(left, top + 112, 200, (config.scale - 0.5) / 2.5,
				value -> "Größe: " + Math.round((0.5 + value * 2.5) * 100) + " %",
				value -> config.scale = 0.5 + value * 2.5));

		Slider brightness = addRenderableWidget(new Slider(wheelX() - 45, wheelY() + RADIUS + 8, 90,
				config.brightness,
				value -> "Hell: " + Math.round(value * 100) + " %",
				value -> {
					config.brightness = value;
					config.customColor = true;
				}));

		addRenderableWidget(Button.builder(Component.literal("Standard"), button -> {
			config.customColor = false;
		}).bounds(brightness.getX(), brightness.getY() + 24, 90, 20).build());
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

	private int wheelX() {
		return width / 2 + 105;
	}

	private int wheelY() {
		return height / 2 - 6;
	}

	private void drawWheel(GuiGraphics graphics) {
		Config config = DiaMonsterMelderClient.config;
		for (int dx = -RADIUS; dx < RADIUS; dx += 2) {
			for (int dy = -RADIUS; dy < RADIUS; dy += 2) {
				double distance = Math.hypot(dx + 1, dy + 1);
				if (distance <= RADIUS) {
					double hue = (Math.atan2(dy + 1, dx + 1) / (2 * Math.PI) + 1) % 1;
					graphics.fill(wheelX() + dx, wheelY() + dy, wheelX() + dx + 2, wheelY() + dy + 2,
							0xFF000000 | NotificationBox.hsv(hue, distance / RADIUS, 1.0));
				}
			}
		}
		if (config.customColor) {
			double angle = config.hue * 2 * Math.PI;
			int x = wheelX() + (int) Math.round(Math.cos(angle) * config.saturation * RADIUS);
			int y = wheelY() + (int) Math.round(Math.sin(angle) * config.saturation * RADIUS);
			graphics.fill(x - 3, y - 3, x + 3, y + 3, 0xFF000000);
			graphics.fill(x - 2, y - 2, x + 2, y + 2, 0xFFFFFFFF);
		}
	}

	private void pickColor(double mouseX, double mouseY) {
		Config config = DiaMonsterMelderClient.config;
		double dx = mouseX - wheelX();
		double dy = mouseY - wheelY();
		config.hue = (Math.atan2(dy, dx) / (2 * Math.PI) + 1) % 1;
		config.saturation = Math.min(1.0, Math.hypot(dx, dy) / RADIUS);
		config.customColor = true;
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
		// Box zuerst zeichnen, damit sie die Bedienelemente nicht verdeckt
		NotificationBox.draw(graphics, DiaMonsterMelderClient.config.textBaby, EXAMPLE_INFO);
		super.render(graphics, mouseX, mouseY, delta);
		drawWheel(graphics);
		graphics.drawCenteredString(font, "Farbe", wheelX(), wheelY() - RADIUS - 12, 0xFFFFFFFF);
		int top = height / 2 - 40;
		graphics.drawCenteredString(font, "Die Box mit der Maus an die gewünschte Stelle ziehen", width / 2, top - 28, 0xFFFFFFFF);
		graphics.drawString(font, "Text: erwachsen", width / 2 - 150, top - 10, 0xFFAAAAAA, true);
		graphics.drawString(font, "Text: Baby", width / 2 - 150, top + 26, 0xFFAAAAAA, true);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		Config config = DiaMonsterMelderClient.config;
		int boxWidth = NotificationBox.width(config.textBaby, EXAMPLE_INFO);
		int x = NotificationBox.position(config.x, width, boxWidth);
		int y = NotificationBox.position(config.y, height, NotificationBox.height());
		// Farbkreis und Knoepfe haben Vorrang vor der Box
		if (event.button() == 0 && Math.hypot(event.x() - wheelX(), event.y() - wheelY()) <= RADIUS) {
			draggingWheel = true;
			pickColor(event.x(), event.y());
			return true;
		}
		if (super.mouseClicked(event, doubleClick)) {
			return true;
		}
		if (event.button() == 0 && event.x() >= x && event.x() < x + boxWidth
				&& event.y() >= y && event.y() < y + NotificationBox.height()) {
			dragging = true;
			grabX = event.x() - x;
			grabY = event.y() - y;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (draggingWheel) {
			pickColor(event.x(), event.y());
			return true;
		}
		if (!dragging) {
			return super.mouseDragged(event, dx, dy);
		}
		Config config = DiaMonsterMelderClient.config;
		int freeX = Math.max(1, width - NotificationBox.width(config.textBaby, EXAMPLE_INFO));
		int freeY = Math.max(1, height - NotificationBox.height());
		config.x = Math.clamp((event.x() - grabX) / freeX, 0.0, 1.0);
		config.y = Math.clamp((event.y() - grabY) / freeY, 0.0, 1.0);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		draggingWheel = false;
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
