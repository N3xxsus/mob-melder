package de.momentum;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Alle Regler, gespeichert in config/momentum.json. Prozente beziehen sich auf das Grundtempo. */
public class Settings {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("momentum.json");

	// Nach oben offen, nur negative Werte sind nicht erlaubt
	public double gainPer30s = 10;
	public double lossPer30s = 20;
	public double delaySeconds = 10;
	public double maxBonus = 300;
	public double usage = 100;
	public double diagonalBoost = 50;  // Aufschlag beim Schraeglaufen (z. B. W + A)
	public boolean showHud = true;
	public boolean enabled = true;

	public static Settings load() {
		if (Files.exists(FILE)) {
			try {
				Settings settings = GSON.fromJson(Files.readString(FILE), Settings.class);
				if (settings != null) {
					return settings;
				}
			} catch (IOException | RuntimeException e) {
				System.err.println("[momentum] Einstellungen nicht lesbar: " + e);
			}
		}
		return new Settings();
	}

	public void save() {
		try {
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException e) {
			System.err.println("[momentum] Einstellungen nicht speicherbar: " + e);
		}
	}
}
