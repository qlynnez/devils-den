package com.devilsden.ruinas;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da autoauditoria final da decoração parte 3 nas Ruínas (13/11/2026; o molde é a RegraDa4R), só para as provas: dentro do
 * naRegraDeAntes, as Ruínas saem como no main de antes dela (1932658c): o terceiro trilho da 4R no nível 0 (o desenho de antes, afundado no
 * lastro da beira na maioria das linhas) e o auto de linha do Carros com as caixas de antes (o item B.5). As provas de antes do Carros rodam
 * nela (a NaRegraDeAntesDaAutoauditoria dos testes do Carros liga as duas regras); a prova dela é o AutoauditoriaCarrosTest. No jogo, nunca.
 */
public final class RegraDaAutoauditoria {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaAutoauditoria() {
	}

	/** A conta feita na regra de antes (as contas guardadas têm de ser feitas de novo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Os consertos da autoauditoria valem nesta conta? */
	public static boolean ativa() {
		return !ANTES.get();
	}

	/** Liga ou desliga a regra de antes na linha do teste (a extensão dos testes do Carros). Só os testes chamam. */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
