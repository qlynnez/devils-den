package com.devilsden.dev;

import java.util.List;
import java.util.UUID;

import com.devilsden.criaturas.novas.RegistroDasNovas;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

/**
 * A vitrine do dragão deformado para o {@code /dd tex vitrine} (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seções 8.2 e
 * 9.4). O dragão não segura nada: sem equipamento. Os traços são os da {@link AparenciaDoDragao#cumpre} ({@code maximo}, {@code minimo},
 * {@code duas_cabecas}, {@code uma_cabeca}, {@code asas_inteiras|rasgadas|furadas}, {@code chifres=par|quebrado|nenhum}, {@code costelas},
 * {@code cotoco}, {@code atrofiada}, {@code quebrado}, {@code grande}, {@code pequeno}) e mais dois só da vitrine: {@code v=N} escolhe a
 * variante N (de 0) no lugar da ordem da fileira, e {@code qualquer} aceita qualquer textura (o {@code minimo} sai em ~1 de 47.000 UUIDs;
 * com a textura fixa, 1 em ~380.000). O dragão tem 2,2 de largura e as asas abertas ~7: o roteiro chama a vitrine com N = 1, um por
 * chamada.
 */
final class VitrineDoDragao implements ComandosTexturas.Vitrine {
	static final VitrineDoDragao VITRINE = new VitrineDoDragao();

	@Override
	public EntityType<? extends Mob> tipo() {
		return RegistroDasNovas.DRAGAO;
	}

	@Override
	public int variantes() {
		return AparenciaDoDragao.TEXTURAS;
	}

	@Override
	public boolean cumpre(UUID u, int variante, List<String> tracos) {
		AparenciaDoDragao a = AparenciaDoDragao.de(u);
		int alvo = variante;
		boolean qualquer = false;
		for (String t : tracos) {
			if (t.startsWith("v=")) {
				alvo = Integer.parseInt(t.substring(2));
			} else if (t.equals("qualquer")) {
				qualquer = true;
			}
		}
		if (!qualquer && a.textura() != alvo) {
			return false;
		}
		for (String t : tracos) {
			if (!t.startsWith("v=") && !t.equals("qualquer") && !a.cumpre(t)) {
				return false;
			}
		}
		return true;
	}

	@Override
	public void equipar(Mob mob, int i) {
	}
}
