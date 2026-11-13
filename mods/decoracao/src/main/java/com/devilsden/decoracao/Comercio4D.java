package com.devilsden.decoracao;

import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.cidade.Predio;

/**
 * O COMÉRCIO DA 4D (a decoração parte 3, a onda 4, a frente 4D, 13/11/2026; a lista §3.12; ⚑ os números são proposta do agente, para o dono
 * julgar nas fotos). O jeito é o da 3D (o Comercio3D): o pós-passe com o sorteio da 4D, nos cômodos de sempre.
 */
public final class Comercio4D {
	/** Os ambientes de cada item novo do comércio da 4D (a complementaridade: o Frente4DTest reprova o item fora da lista dele). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of();

	private Comercio4D() {
	}

	/** O pós-passe do comércio da 4D no cômodo (com o sorteio da 4D). */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
	}
}
