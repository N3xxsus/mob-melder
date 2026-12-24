package de.huehnerreitermelder;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen, gespeichert in config/huehnerreitermelder.json. */
public class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("huehnerreitermelder.json");

	// Position als Anteil des freien Platzes: 0 = links/oben, 1 = rechts/unten
	public double x = 1.0;
	public double y = 0.8;
	public boolean sound = true;
	public double scale = 1.0;
	// Eigene Farbe der Box (erst aktiv, wenn im Farbkreis gewaehlt)
	public boolean customColor = false;
	public double hue = 0.66;
	public double saturation = 0.7;
	public double brightness = 1.0;
	public String textAdult = "Baby-Zombie-Dorfbewohner auf Huhn!";
	public String textBaby = "Baby-Zombie-Dorfbewohner auf Huhn!";

	public static Config load() {
		if (Files.exists(FILE)) {
			try {
				Config config = GSON.fromJson(Files.readString(FILE), Config.class);
				if (config != null && config.textAdult != null && config.textBaby != null) {
					return config;
				}
			} catch (IOException | RuntimeException e) {
				System.err.println("[huehnerreitermelder] Konfiguration nicht lesbar: " + e);
			}
		}
		return new Config();
	}

	public void save() {
		try {
			Files.writeString(FILE, GSON.toJson(this));
		} catch (IOException e) {
			System.err.println("[huehnerreitermelder] Konfiguration nicht speicherbar: " + e);
		}
	}
}
