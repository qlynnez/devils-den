package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine do anjo adormecido para o {@code /dd tex vitrine} (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1). VAZIA na base:
 * qualquer UUID serve e não há variantes; a frente {@code novo-anjo} a preenche com a aparência (as variantes e os traços).
 */
final class VitrineDoAnjo implements ComandosTexturas.Vitrine {
	static final VitrineDoAnjo VITRINE = new VitrineDoAnjo();

	@Override
	public EntityType<? extends Mob> tipo() {
		return RegistroDasNovas.ANJO;
	}

	@Override
	public int variantes() {
		return 0;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
	}
}
