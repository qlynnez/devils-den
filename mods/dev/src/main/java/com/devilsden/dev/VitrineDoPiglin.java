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
 * ímpares com a espada de ouro; o nº 2 com a armadura de ouro completa, o nº 5 só com o capacete de ouro, o nº 7 com a mão vazia. O BRUTO
 * (desde o ajuste da crítica de arte, 03/12/2026): as 4 variantes são as 4 couraças (uma por pele: a {@code AparenciaDoPiglin.deBruto}),
 * todos com o machado de ouro (o do bruto do jogo).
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

	private boolean bruto() {
		return this.tipo == EntityType.PIGLIN_BRUTE;
	}

	@Override
	public int variantes() {
		return this.bruto() ? AparenciaDoPiglin.TEXTURAS_BRUTO : AparenciaDoPiglin.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoPiglin a = this.bruto() ? AparenciaDoPiglin.deBruto(u) : AparenciaDoPiglin.de(u);
		if (this.bruto() ? a.arquivo() != AparenciaDoPiglin.TEXTURAS + variante : a.textura() != variante) {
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
		if (this.bruto()) {
			mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.GOLDEN_AXE));
		} else if (i != 7) {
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
