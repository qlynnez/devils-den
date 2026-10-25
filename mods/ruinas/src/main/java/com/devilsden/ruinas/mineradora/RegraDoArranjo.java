package com.devilsden.ruinas.mineradora;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES do arranjo da mineradora (o conserto da onda 1 da decoração parte 3, 25/10/2026: o dono pediu que a planta varie de uma
 * mina para outra), só para a prova da digital (como o RegraDaParte3 das cidades): dentro do naRegraDeAntes, toda mina sai com o arranjo de
 * 18/10/2026 (sem o espelho, sem a troca da britagem e com a cava de rampa na parede do lado: PlantaDaMineradora). No jogo, nunca.
 */
public final class RegraDoArranjo {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDoArranjo() {
	}

	/** A conta feita na regra de antes (a planta pedida aqui dentro tem de ser nova: o MineradorasDoMundo guarda as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes (o arranjo único de 18/10/2026)? */
	public static boolean antes() {
		return ANTES.get();
	}
}
