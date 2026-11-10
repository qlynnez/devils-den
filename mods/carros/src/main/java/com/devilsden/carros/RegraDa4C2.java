package com.devilsden.carros;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da 2ª parte da frente 4C da decoração parte 3 (a onda 4, 10/11/2026; o molde é a RegraDa4C), só para as provas: dentro do
 * naRegraDeAntes, o mod Carros sai como no main de antes da 2ª parte (0d12eb5a: a 4C da 1ª parte inteira, nada dos cortes das frentes de antes
 * que a 2ª parte fez). Fora da 4C (a regra de antes dela, a da parte 3 do Carros, o mundo sem a parte 3), a 2ª parte também fica de fora: ela é
 * da 4C. No jogo, nunca.
 */
public final class RegraDa4C2 {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4C2() {
	}

	/** A conta feita na regra de antes da 2ª parte (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 2ª parte vale nesta conta: nem a regra de antes dela, nem fora da 4C. */
	public static boolean ativa() {
		return !ANTES.get() && RegraDa4C.ativa();
	}
}
