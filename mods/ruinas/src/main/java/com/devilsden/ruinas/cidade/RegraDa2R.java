package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente 2R da decoração parte 3 (a onda 2, 30/10/2026), só para as provas das digitais (como o RegraDaParte3 da 1R):
 * dentro do naRegraDeAntes, a cidade sai como no main de antes da 2R (8df24d93): o quartel sem o poste de descida e sem a sirene na torre,
 * a delegacia sem as paredes do andar de cima, a rua sem a lista da 2R (a sirene, a banca, o abrigo, a estação, as tampas), a calçada de um
 * material só e o metrô com a grade de antes no lugar da catraca, sem a máquina de bilhetes, o guichê e o portão sanfonado. No mundo sem a
 * parte 3 (o RegraDaParte3.antes, o semParte3 do Rodovias), a 2R também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa2R {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa2R() {
	}

	/** A conta feita na regra de antes da 2R (a planta pedida aqui dentro tem de ser nova: o Rodovias guarda as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes da 2R (só ela)? */
	public static boolean antes() {
		return ANTES.get();
	}

	/** A 2R vale nesta conta: nem a regra de antes dela nem a da parte 3 inteira (o mundo semParte3). */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
