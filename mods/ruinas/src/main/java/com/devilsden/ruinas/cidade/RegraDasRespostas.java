package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES do conserto das respostas do dono (as respostas de 01/11/2026 ao resumo das ondas 2 e 3 da decoração parte 3; o conserto
 * em 05/11/2026), só para as provas das digitais (como a RegraDa3R): dentro do naRegraDeAntes, a coleta sai como no main de antes do conserto
 * (1ae030fa: a caçamba de entulho só na tentativa de 55% dos esqueletos) e o quartel como na 2C (a cena das baias em 40% dos quartéis, o
 * caminhão só pelo sorteio de cada baia). Fora dele, as duas respostas que mudam números: a caçamba em ~20% dos esqueletos (a 2ª passada,
 * PontosDeColeta) e o caminhão de bombeiro na baia em ~15 de 25 cenas (NoQuartel, no Carros). As outras três (a traseira do carro-forte, a
 * fuligem do transformador, os pendurados presos) são de modelo e de textura: não passam por aqui. No mundo sem a parte 3 (o
 * RegraDaParte3.antes), o conserto também fica de fora: ele é da parte 3. No jogo, nunca.
 */
public final class RegraDasRespostas {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDasRespostas() {
	}

	/** A conta feita na regra de antes do conserto (a planta pedida aqui dentro tem de ser nova: o Rodovias guarda as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes do conserto (só ele)? */
	public static boolean antes() {
		return ANTES.get();
	}

	/** O conserto vale nesta conta: nem a regra de antes dele nem a da parte 3 inteira (o mundo semParte3). */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
