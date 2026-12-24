package de.schafmelder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.item.DyeColor;

import java.util.UUID;

/** Momentaufnahme eines gesuchten Tiers oder Monsters. */
public record Finding(UUID id, boolean baby, int x, int y, int z, Identifier dimension) {
	/** Liefert null, wenn die Entity nicht gesucht wird. */
	public static Finding of(Entity entity, Identifier dimension) {
		if (entity instanceof Sheep mob && mob.isAlive() && mob.isBaby() && mob.getColor() == DyeColor.PINK) {
			return new Finding(mob.getUUID(), mob.isBaby(),
					mob.getBlockX(), mob.getBlockY(), mob.getBlockZ(), dimension);
		}
		return null;
	}
}
