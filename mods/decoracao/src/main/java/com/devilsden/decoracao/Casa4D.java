package com.devilsden.decoracao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A CASA DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.14 e a parte da 4D da garagem_da_casa; ⚑ os números são
 * proposta do agente, para o dono julgar nas fotos).
 */
public final class Casa4D {
	/** Os ambientes de cada item novo da casa da 4D (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of();

	private Casa4D() {
	}

	/** A receita da garagem (só no refazer da 4D: as receitas de sempre pulam a GARAGEM). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}

	/** O refazer da garagem da casa. */
	static void garagens(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
	}

	/** O pós-passe da casa da 4D no cômodo (com o sorteio da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
	}
}
