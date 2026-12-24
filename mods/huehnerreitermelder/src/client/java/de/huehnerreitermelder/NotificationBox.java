package de.huehnerreitermelder;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

import java.util.List;

/** Zeichnet das Textfeld. */
public final class NotificationBox {
	private static final int PADDING = 5;
	public static final int HEIGHT = 2 * PADDING + 20;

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
		return Math.max(font.width(title), font.width(info)) + 2 * PADDING;
	}

	/** Linke Kante bzw. Oberkante aus dem gespeicherten Anteil. */
	public static int position(double share, int screen, int size) {
		return (int) Math.round(share * Math.max(0, screen - size));
	}

	public static void draw(GuiGraphics graphics, String title, String info) {
		Config config = HuehnerReiterMelderClient.config;
		Font font = Minecraft.getInstance().font;
		int width = width(title, info);
		int x = position(config.x, graphics.guiWidth(), width);
		int y = position(config.y, graphics.guiHeight(), HEIGHT);

		graphics.fill(x, y, x + width, y + HEIGHT, 0xC0101020);
		graphics.fill(x, y, x + 2, y + HEIGHT, 0xFF5555FF);
		graphics.drawString(font, title, x + PADDING, y + PADDING, 0xFF8899FF, true);
		graphics.drawString(font, info, x + PADDING, y + PADDING + 11, 0xFFCCCCCC, true);
	}
}
