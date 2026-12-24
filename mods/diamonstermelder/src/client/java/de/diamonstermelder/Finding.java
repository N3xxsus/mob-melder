package de.diamonstermelder;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Items;

import java.util.UUID;

/** Momentaufnahme eines gesuchten Tiers oder Monsters. */
public record Finding(UUID id, boolean baby, int x, int y, int z, Identifier dimension) {
	/** Liefert null, wenn die Entity nicht gesucht wird. */
	public static Finding of(Entity entity, Identifier dimension) {
		if (entity instanceof Mob mob && mob instanceof Enemy && mob.isAlive()
				&& (mob.getItemBySlot(EquipmentSlot.HEAD).is(Items.DIAMOND_HELMET)
				|| mob.getItemBySlot(EquipmentSlot.CHEST).is(Items.DIAMOND_CHESTPLATE)
				|| mob.getItemBySlot(EquipmentSlot.LEGS).is(Items.DIAMOND_LEGGINGS)
				|| mob.getItemBySlot(EquipmentSlot.FEET).is(Items.DIAMOND_BOOTS))) {
			return new Finding(mob.getUUID(), mob.isBaby(),
					mob.getBlockX(), mob.getBlockY(), mob.getBlockZ(), dimension);
		}
		return null;
	}
}
