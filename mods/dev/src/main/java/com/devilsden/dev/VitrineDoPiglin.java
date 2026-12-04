package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A vitrine do piglin (e do bruto) para o {@code /dd tex vitrine} (a retexturização, 03/12/2026). O equipamento: os pares com a besta e os
 * ímpares com a espada de ouro; o nº 2 com a armadura de ouro completa, o nº 5 só com o capacete de ouro, o nº 7 com a mão vazia.
 */
final class VitrineDoPiglin implements ComandosTexturas.Vitrine {
	private final EntityType<? extends Mob> tipo;

	VitrineDoPiglin(EntityType<? extends Mob> tipo) {
		this.tipo = tipo;
	}

	@Override
	public EntityType<? extends Mob> tipo() {
		return this.tipo;
	}

	@Override
	public int variantes() {
		return AparenciaDoPiglin.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoPiglin a = AparenciaDoPiglin.de(u);
		if (a.textura() != variante) {
			return false;
		}
		for (String t : tracos) {
			if (!a.cumpre(t)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
		if (i != 7) {
			mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(i % 2 == 0 ? Items.CROSSBOW : Items.GOLDEN_SWORD));
		}
		if (i == 2) {
			mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
			mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
			mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.GOLDEN_LEGGINGS));
			mob.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
		}
		if (i == 5) {
			mob.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
		}
		for (EquipmentSlot s : EquipmentSlot.values()) {
			mob.setDropChance(s, 0F);
		}
	}
}
