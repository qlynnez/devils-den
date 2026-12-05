package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine da gárgula para o {@code /dd tex vitrine} (as criaturas novas, 04/12/2026; a especificação 08, seção 8.1): as 8 texturas (4
 * pedras x 2 desenhos de rachadura) na ordem, e os traços da {@link AparenciaDaGargula#cumpre} ({@code pose=0..3}, {@code chifres=0..4},
 * {@code asas=0..2}, {@code cauda=0..2}, {@code face=...}, {@code olhos}, {@code comprido}, {@code orelhas}, {@code barba}, {@code lingua},
 * {@code maximo}, {@code minimo}) e, desde a crítica de 04/12/2026, {@code textura=K} (a textura K, de 0 a 7, no lugar da da ordem). A vitrine nasce sem IA e de pedra; o {@code /dd novas acordar} a acorda (a textura acordada).
 */
final class VitrineDaGargula implements ComandosTexturas.Vitrine {
	static final VitrineDaGargula VITRINE = new VitrineDaGargula();

	@Override
	public EntityType<? extends Mob> tipo() {
		return RegistroDasNovas.GARGULA;
	}

	@Override
	public int variantes() {
		return AparenciaDaGargula.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDaGargula a = AparenciaDaGargula.de(u);
		// textura=K (a crítica de 04/12/2026: a prancha das poses e dos chifres numa pedra clara): a textura K no lugar da da ordem
		int pedida = variante;
		for (String t : tracos) {
			if (t.startsWith("textura=")) {
				pedida = Integer.parseInt(t.substring(8));
			}
		}
		if (a.textura() != pedida) {
			return false;
		}
		for (String t : tracos) {
			if (!t.startsWith("textura=") && !a.cumpre(t)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
	}
}
