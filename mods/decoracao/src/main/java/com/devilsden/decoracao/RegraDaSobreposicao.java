package com.devilsden.decoracao;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente B4 dos ajustes da Alpha (22/11/2026, "nada dentro de nada": o extintor da parede dentro da cadeira de pressão da
 * farmácia; o molde é a RegraDaAutoauditoria), só para as provas das digitais: dentro do naRegraDeAntes, a decoração sai como no main de antes
 * da B4 (9307c7ee), sem o passe final do Interiores.parteDois (o nadaDentroDeNada: a caixa real de cada móvel contra a dos vizinhos, o estado
 * que volta e o que sai). As provas das frentes de antes rodam nela (as digitais e as frações delas são as do mundo delas); a prova da B4 é o
 * NadaDentroDeNadaTest. No jogo, nunca.
 */
public final class RegraDaSobreposicao {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDaSobreposicao() {
	}

	/** A conta feita na regra de antes da B4 (as contas guardadas têm de ser feitas de novo: o Mobiliar guarda). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** O passe final da B4 vale nesta conta? */
	public static boolean ativa() {
		return !ANTES.get();
	}

	/**
	 * Liga ou desliga a regra de antes da B4 na linha do teste (o @BeforeEach e o @AfterEach das provas que afirmam as digitais e as frações
	 * de antes; a prova da B4 é o NadaDentroDeNadaTest). Só os testes chamam.
	 */
	public static void naLinhaDoTeste(boolean antes) {
		ANTES.set(antes);
	}
}
