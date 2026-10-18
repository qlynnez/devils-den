package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente 1R da decoração parte 3 (18/10/2026), só para as provas das digitais (como o Estabelecimentos.naRegraDeAntes):
 * dentro do naRegraDeAntes, a vila sorteia os estabelecimentos grandes como antes (sem a vocação: PlantaDaVila) e o terminal sai sem a parte
 * 3 (a fileira do check-in, a esteira e os números: PrediosDoAeroporto.parte3), o metrô sem a parede da parte 3 (PlanoDoMetro) e a rua sem
 * os hidrantes e os orelhões (Sinalizacao). No jogo, nunca.
 */
public final class RegraDaParte3 {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaParte3() {
	}

	/** A conta feita na regra de antes (a planta pedida aqui dentro tem de ser nova: o Rodovias guarda as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes (a vila sem a vocação, o terminal e o metrô sem a parte 3, a rua sem os hidrantes e os orelhões)? */
	public static boolean antes() {
		return ANTES.get();
	}
}
