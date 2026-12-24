package de.axolotlmelder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.axolotl.Axolotl;

import java.util.UUID;

/** Momentaufnahme eines blauen Axolotls. */
public record Finding(UUID id, boolean baby, int x, int y, int z, Identifier dimension) {
	/** Liefert null, wenn die Entity kein lebendes blaues Axolotl ist. */
	public static Finding of(Entity entity, Identifier dimension) {
		if (entity instanceof Axolotl axolotl && axolotl.isAlive() && axolotl.getVariant() == Axolotl.Variant.BLUE) {
			return new Finding(axolotl.getUUID(), axolotl.isBaby(),
					axolotl.getBlockX(), axolotl.getBlockY(), axolotl.getBlockZ(), dimension);
		}
		return null;
	}
}
