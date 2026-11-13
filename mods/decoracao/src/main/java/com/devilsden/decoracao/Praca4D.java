package com.devilsden.decoracao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PRAÇA, A ESCOLA, A IGREJA E A ESTAÇÃO DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.16 e §3.17, a parte da
 * 4D da pista_de_skate e o corte 11, a cabine da polícia; ⚑ os números são proposta do agente, para o dono julgar nas fotos).
 */
public final class Praca4D {
	/** Os ambientes de cada item novo da praça, da escola, da igreja e da estação da 4D (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of();

	private Praca4D() {
	}

	/** A receita das caras da 4D (a cabine, a plataforma, o armazém: só no refazer da 4D). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}

	/** O refazer da cabine da polícia (o cômodo de dentro da base comunitária da 4R). */
	static void cabines(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
	}

	/** O refazer da plataforma da estação e do armazém do terminal (as caras novas pelo Ambiente.doNome). */
	static void daFerrovia(Predio p, Volume v, List<Comodo> comodos, Ambiente[] base, Interiores.Sala[] salas) {
	}

	/** O pós-passe da praça, da escola, da igreja e da estação da 4D no cômodo (com o sorteio da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
	}
}
