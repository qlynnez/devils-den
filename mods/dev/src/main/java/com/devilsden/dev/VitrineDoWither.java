package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoWither;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * A vitrine do wither skeleton para o {@code /dd tex vitrine} (a retexturização, 03/12/2026; a especificação 06, seções 1.4 e 7.4). O
 * equipamento: todos com a espada de pedra (a do jogo); o nº 5 de cada fileira (o último da fileira de 6) é CANHOTO ({@code LeftHanded}):
 * a espada vai na mão esquerda, e o braço partido, se houver, passa para o direito (o braço da arma nunca parte).
 */
final class VitrineDoWither implements ComandosTexturas.Vitrine {
	static final VitrineDoWither VITRINE = new VitrineDoWither();

	@Override
	public EntityType<? extends Mob> tipo() {
		return EntityType.WITHER_SKELETON;
	}

	@Override
	public int variantes() {
		return AparenciaDoWither.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoWither a = AparenciaDoWither.de(u);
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
		mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.STONE_SWORD));
		if (i % ComandosTexturas.POR_FILA == 5) {
			mob.setLeftHanded(true);
		}
		for (EquipmentSlot s : EquipmentSlot.values()) {
			mob.setDropChance(s, 0F);
		}
	}
}
