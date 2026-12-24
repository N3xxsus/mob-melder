package de.momentum.client;

import com.mojang.blaze3d.platform.InputConstants;
import de.momentum.Momentum;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class MomentumClient implements ClientModInitializer {
	public static KeyMapping settingsKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("momentum", "main"));
		settingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.momentum.settings", InputConstants.Type.KEYSYM, InputConstants.KEY_M, category));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (settingsKey.consumeClick()) {
				client.setScreen(new SettingsScreen());
			}
		});
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath("momentum", "hud"), MomentumClient::renderHud);
	}

	private static void renderHud(GuiGraphics graphics, DeltaTracker delta) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null || !Momentum.settings.showHud) {
			return;
		}
		AttributeInstance speed = client.player.getAttribute(Attributes.MOVEMENT_SPEED);
		AttributeModifier modifier = speed == null ? null : speed.getModifier(Momentum.SPEED_ID);
		if (modifier == null) {
			return;
		}
		String text = "Momentum +" + Math.round(modifier.amount() * 100) + " %";
		AttributeInstance step = client.player.getAttribute(Attributes.STEP_HEIGHT);
		if (step != null && step.getModifier(Momentum.STEP_ID) != null) {
			text += "  |  Stufe " + Math.round(step.getValue() * 10) / 10.0;
		}
		graphics.drawString(client.font, text, 6, 6, 0xFFFFFFFF, true);
	}
}
