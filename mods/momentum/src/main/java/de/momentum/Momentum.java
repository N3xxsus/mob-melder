package de.momentum;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class Momentum implements ModInitializer {
	public static final Identifier SPEED_ID = Identifier.fromNamespaceAndPath("momentum", "speed");
	public static final Identifier STEP_ID = Identifier.fromNamespaceAndPath("momentum", "step");
	private static final double NORMAL_STEP = 0.6;
	public static Settings settings;

	private static final Map<UUID, State> STATES = new HashMap<>();

	private static class State {
		double bonus;   // gesammeltes Momentum in Prozent
		int idleTicks;
		double x;
		double z;
		boolean started;
	}

	@Override
	public void onInitialize() {
		settings = Settings.load();
		ServerTickEvents.END_SERVER_TICK.register(server -> {
			for (ServerPlayer player : server.getPlayerList().getPlayers()) {
				tick(player);
			}
		});
		ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
				STATES.remove(handler.getPlayer().getUUID()));
	}

	private static void tick(ServerPlayer player) {
		State state = STATES.computeIfAbsent(player.getUUID(), id -> new State());
		double dx = player.getX() - state.x;
		double dz = player.getZ() - state.z;
		double moved = Math.sqrt(dx * dx + dz * dz);
		state.x = player.getX();
		state.z = player.getZ();

		// Tod und Zuschauermodus setzen alles zurueck
		if (!player.isAlive() || player.isSpectator()) {
			state.bonus = 0;
			state.idleTicks = 0;
		} else {
			// Spruenge ueber 20 Bloecke pro Tick sind Teleports, Fahrzeuge zaehlen nicht
			boolean moving = state.started && moved > 0.03 && moved < 20 && !player.isPassenger();
			// 30 Sekunden sind 600 Ticks
			if (moving) {
				state.idleTicks = 0;
				state.bonus += settings.gainPer30s / 600.0;
			} else if (++state.idleTicks > settings.delaySeconds * 20) {
				state.bonus -= settings.lossPer30s / 600.0;
			}
		}
		state.started = true;
		state.bonus = Math.max(0, Math.min(settings.maxBonus, state.bonus));

		double used = state.bonus * settings.usage / 100.0;
		// auf 0,1 % gerundet, damit nicht jeden Tick ein Update verschickt wird
		apply(player.getAttribute(Attributes.MOVEMENT_SPEED), SPEED_ID,
				Math.round(used * 10) / 1000.0, AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

		int full = Math.max(settings.stepFull, settings.stepStart + 1);
		double share = Math.max(0, Math.min(1, (used - settings.stepStart) / (full - settings.stepStart)));
		double extra = share * Math.max(0, settings.maxStep - NORMAL_STEP);
		apply(player.getAttribute(Attributes.STEP_HEIGHT), STEP_ID,
				Math.round(extra * 10) / 10.0, AttributeModifier.Operation.ADD_VALUE);
	}

	private static void apply(AttributeInstance attribute, Identifier id, double amount,
			AttributeModifier.Operation operation) {
		if (attribute == null) {
			return;
		}
		AttributeModifier old = attribute.getModifier(id);
		if (amount <= 0) {
			if (old != null) {
				attribute.removeModifier(id);
			}
		} else if (old == null || old.amount() != amount) {
			attribute.addOrUpdateTransientModifier(new AttributeModifier(id, amount, operation));
		}
	}
}
