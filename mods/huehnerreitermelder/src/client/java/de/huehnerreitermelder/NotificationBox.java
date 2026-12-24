package de.huehnerreitermelder;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Zeichnet das Textfeld. */
public final class NotificationBox {
	private static final int PADDING = 5;
	private static final int BASE_HEIGHT = 2 * PADDING + 20;

	private NotificationBox() {
	}

	public static void renderHud(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		List<Finding> found = HuehnerReiterMelderClient.current();
		if (client.player == null || found.isEmpty() || client.screen instanceof EditScreen) {
			return;
		}

		// Babys zuerst, danach das naechste Tier in der eigenen Dimension
		Finding best = null;
		double bestScore = Double.MAX_VALUE;
		for (Finding f : found) {
			double score = distance(client, f);
			if (score < 0) {
				score = 1.0e9;
			}
			if (!f.baby()) {
				score += 1.0e12;
			}
			if (score < bestScore) {
				best = f;
				bestScore = score;
			}
		}

		Config config = HuehnerReiterMelderClient.config;
		String title = best.baby() ? config.textBaby : config.textAdult;
		double distance = distance(client, best);
		String info = best.x() + " " + best.y() + " " + best.z()
				+ (distance < 0 ? " (" + best.dimension().getPath() + ")" : " (" + Math.round(distance) + " m)")
				+ (found.size() > 1 ? "  +" + (found.size() - 1) : "");
		draw(graphics, title, info);
	}

	/** -1, wenn das Tier in einer anderen Dimension ist. */
	private static double distance(Minecraft client, Finding f) {
		if (!client.player.level().dimension().identifier().equals(f.dimension())) {
			return -1;
		}
		return Math.sqrt(client.player.distanceToSqr(f.x() + 0.5, f.y(), f.z() + 0.5));
	}

	public static int width(String title, String info) {
		Font font = Minecraft.getInstance().font;
		return (int) Math.ceil(baseWidth(font, title, info) * HuehnerReiterMelderClient.config.scale);
	}

	/** Hoehe auf dem Bildschirm, mit eingestellter Groesse. */
	public static int height() {
		return (int) Math.ceil(BASE_HEIGHT * HuehnerReiterMelderClient.config.scale);
	}

	private static int baseWidth(Font font, String title, String info) {
		return Math.max(font.width(title), font.width(info)) + 2 * PADDING;
	}

	/** Farbe aus Farbton, Saettigung und Helligkeit (jeweils 0 bis 1), ohne Deckkraft. */
	public static int hsv(double hue, double saturation, double value) {
		return (channel(5, hue, saturation, value) << 16)
				| (channel(3, hue, saturation, value) << 8)
				| channel(1, hue, saturation, value);
	}

	private static int channel(int offset, double hue, double saturation, double value) {
		double k = (offset + hue * 6) % 6;
		double part = Math.max(0, Math.min(1, Math.min(k, 4 - k)));
		return (int) Math.round(255 * value * (1 - saturation * part));
	}

	/** Linke Kante bzw. Oberkante aus dem gespeicherten Anteil. */
	public static int position(double share, int screen, int size) {
		return (int) Math.round(share * Math.max(0, screen - size));
	}

	public static void draw(GuiGraphics graphics, String title, String info) {
		Config config = HuehnerReiterMelderClient.config;
		Font font = Minecraft.getInstance().font;
		int width = baseWidth(font, title, info);
		int x = position(config.x, graphics.guiWidth(), width(title, info));
		int y = position(config.y, graphics.guiHeight(), height());

		int background = 0xC0101020;
		int stripe = 0xFF5555FF;
		int titleColor = 0xFF8899FF;
		int infoColor = 0xFFCCCCCC;
		boolean shadow = true;
		if (config.customColor) {
			int rgb = hsv(config.hue, config.saturation, config.brightness);
			// Helle Box bekommt dunkle Schrift, damit man sie lesen kann
			boolean light = 0.299 * (rgb >> 16 & 255) + 0.587 * (rgb >> 8 & 255) + 0.114 * (rgb & 255) > 140;
			background = 0xE0000000 | rgb;
			stripe = light ? 0xFF000000 : 0xFFFFFFFF;
			titleColor = stripe;
			infoColor = light ? 0xFF222222 : 0xFFDDDDDD;
			shadow = !light;
		}

		graphics.pose().pushMatrix();
		graphics.pose().translate((float) x, (float) y);
		graphics.pose().scale((float) config.scale, (float) config.scale);

		graphics.fill(0, 0, width, BASE_HEIGHT, background);
		graphics.fill(0, 0, 2, BASE_HEIGHT, stripe);
		graphics.drawString(font, title, PADDING, PADDING, titleColor, shadow);
		graphics.drawString(font, info, PADDING, PADDING + 11, infoColor, shadow);
		graphics.pose().popMatrix();
	}
}
