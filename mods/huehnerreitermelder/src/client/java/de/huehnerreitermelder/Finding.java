package de.huehnerreitermelder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;

import java.util.UUID;

/** Momentaufnahme eines gesuchten Tiers oder Monsters. */
public record Finding(UUID id, boolean baby, int x, int y, int z, Identifier dimension) {
	/** Liefert null, wenn die Entity nicht gesucht wird. */
	public static Finding of(Entity entity, Identifier dimension) {
		if (entity instanceof ZombieVillager mob && mob.isAlive() && mob.isBaby() && mob.getVehicle() instanceof Chicken) {
			return new Finding(mob.getUUID(), mob.isBaby(),
					mob.getBlockX(), mob.getBlockY(), mob.getBlockZ(), dimension);
		}
		return null;
	}
}
