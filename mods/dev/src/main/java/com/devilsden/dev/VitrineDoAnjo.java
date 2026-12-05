package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine do anjo adormecido para o {@code /dd tex vitrine} (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1; a frente
 * {@code novo-anjo}): a variante é a textura (a pedra e o musgo, 8) e os traços são os do {@link AparenciaDoAnjo#cumpre} (as asas, o rosto,
 * o sono, o antebraço, o véu, a cabeça). Nada a equipar: o anjo não carrega item.
 */
final class VitrineDoAnjo implements ComandosTexturas.Vitrine {
	static final VitrineDoAnjo VITRINE = new VitrineDoAnjo();

	@Override
	public EntityType<? extends Mob> tipo() {
		return RegistroDasNovas.ANJO;
	}

	@Override
	public int variantes() {
		return AparenciaDoAnjo.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoAnjo a = AparenciaDoAnjo.de(u);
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
	}
}
