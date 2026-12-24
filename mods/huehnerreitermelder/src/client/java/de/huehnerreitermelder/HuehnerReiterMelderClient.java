package de.huehnerreitermelder;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class HuehnerReiterMelderClient implements ClientModInitializer {
	public static final String MOD_ID = "huehnerreitermelder";
	public static Config config;
	public static KeyMapping editKey;

	/** Alle aktuell geladenen Treffer. */
	private static List<Finding> current = List.of();
	/** Bereits gemeldete Tiere, damit Ton und Chat nur einmal kommen. */
	private static final Set<UUID> announced = new HashSet<>();
	private static int timer = 0;
	/** Zaehlt Weltwechsel, um verspaetete Ergebnisse zu verwerfen. */
	private static int session = 0;

	public static List<Finding> current() {
		return current;
	}

	@Override
	public void onInitializeClient() {
		config = Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		editKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.huehnerreitermelder.edit", InputConstants.Type.KEYSYM, InputConstants.KEY_O, category));

		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
				Identifier.fromNamespaceAndPath(MOD_ID, "notification"), NotificationBox::renderHud);

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> reset());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (editKey.consumeClick()) {
				client.setScreen(new EditScreen());
			}
			// Einmal pro Sekunde suchen
			if (client.level != null && ++timer >= 20) {
				timer = 0;
				scan(client);
			}
		});
	}

	private static void reset() {
		session++;
		current = List.of();
		announced.clear();
		timer = 0;
	}

	private static void scan(Minecraft client) {
		IntegratedServer server = client.getSingleplayerServer();
		if (server == null) {
			// Server: nur die Tiere, die der Server an diesen Client schickt
			ClientLevel level = client.level;
			Identifier dimension = level.dimension().identifier();
			List<Finding> found = new ArrayList<>();
			for (Entity entity : level.entitiesForRendering()) {
				Finding finding = Finding.of(entity, dimension);
				if (finding != null) {
					found.add(finding);
				}
			}
			update(client, found);
		} else {
			// Einzelspieler/LAN-Host: alle geladenen Tiere in allen Dimensionen
			int startedIn = session;
			server.execute(() -> {
				List<Finding> found = new ArrayList<>();
				for (ServerLevel level : server.getAllLevels()) {
					Identifier dimension = level.dimension().identifier();
					for (Entity entity : level.getAllEntities()) {
						Finding finding = Finding.of(entity, dimension);
						if (finding != null) {
							found.add(finding);
						}
					}
				}
				client.execute(() -> {
					if (startedIn == session) {
						update(client, found);
					}
				});
			});
		}
	}

	private static void update(Minecraft client, List<Finding> found) {
		current = found;
		if (client.player == null) {
			return;
		}
		boolean playSound = false;
		for (Finding f : found) {
			if (announced.add(f.id())) {
				String text = f.baby() ? config.textBaby : config.textAdult;
				client.player.displayClientMessage(Component.literal(
						"§9" + text + " §7(" + f.x() + " " + f.y() + " " + f.z() + ", " + f.dimension().getPath() + ")"), false);
				playSound = true;
			}
		}
		if (playSound && config.sound) {
			client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8F));
		}
	}
}
