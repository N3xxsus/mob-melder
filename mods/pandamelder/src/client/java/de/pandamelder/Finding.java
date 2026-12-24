package de.pandamelder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.panda.Panda;

import java.util.UUID;

/** Momentaufnahme eines gesuchten Tiers oder Monsters. */
public record Finding(UUID id, boolean baby, int x, int y, int z, Identifier dimension) {
	/** Liefert null, wenn die Entity nicht gesucht wird. */
	public static Finding of(Entity entity, Identifier dimension) {
		if (entity instanceof Panda mob && mob.isAlive() && mob.isBaby() && mob.getVariant() == Panda.Gene.BROWN) {
			return new Finding(mob.getUUID(), mob.isBaby(),
					mob.getBlockX(), mob.getBlockY(), mob.getBlockZ(), dimension);
		}
		return null;
	}
}
