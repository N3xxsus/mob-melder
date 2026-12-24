# Blaues-Axolotl-Melder (Fabric, Minecraft 1.21.11)

Stand: noch nicht kompiliert und nicht im Spiel getestet.

## Bauen (auf dem PC)
1. JDK 25 installieren (z. B. Adoptium Temurin).
2. ZIP entpacken, Terminal in diesem Ordner öffnen.
3. Windows: `gradlew.bat build` - macOS/Linux: `./gradlew build`
4. Die Mod liegt in `build/libs/axolotlmelder-1.0.0.jar` (nicht die `-sources.jar`).

## Installieren
1. Fabric Loader für 1.21.11 installieren (fabricmc.net).
2. `axolotlmelder-1.0.0.jar` und die Fabric API (für 1.21.11) in den Ordner `mods` legen.

## Benutzen
- Taste **K**: Box verschieben, Texte ändern, Ton an/aus (Taste in den Steuerungsoptionen änderbar).
- Die Box erscheint, solange ein blaues Axolotl geladen ist. Pro Tier gibt es einmal Ton und Chatmeldung.

## Grenzen
- Nicht geladene Chunks kann die Mod nicht durchsuchen.
- Auf Servern sieht sie nur Tiere in deiner Umgebung.
- Axolotl im Eimer zählen erst, wenn sie ausgesetzt sind.

## Weitere Melder
| Datei | Meldet | Taste |
|---|---|---|
| axolotlmelder | blaues Axolotl (auch Baby) | K |
| pandamelder | braunes Baby-Panda | J |
| pilzkuhmelder | braune Baby-Pilzkuh | H |
| schafmelder | pinkes Baby-Schaf | U |
| diamonstermelder | Monster mit mindestens einem Dia-Rüstungsteil | I |
| huehnerreitermelder | Baby-Zombie-Dorfbewohner auf Huhn | O |
