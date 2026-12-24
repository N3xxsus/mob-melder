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

	public int gainPer30s = 10;       // 1 bis 50
	public int lossPer30s = 20;       // 1 bis 100
	public int delaySeconds = 10;     // 1 bis 60
	public int maxBonus = 300;        // 50 bis 1000
	public int usage = 100;           // 0 bis 100
	public double maxStep = 3.0;      // 0.6 (normal) bis 4 Bloecke
	public int stepStart = 30;        // ab diesem Bonus waechst die Stufenhoehe
	public int stepFull = 200;        // bei diesem Bonus ist sie voll
	public boolean showHud = true;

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
