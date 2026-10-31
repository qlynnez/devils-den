package com.devilsden.carros;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 2C da decoração parte 3 (a onda 2, 30/10/2026; o molde é a RegraDa2R das Ruínas), só para as provas das digitais:
 * dentro do naRegraDeAntes, o mod Carros sai como no main de antes da 2C (1cfab92c): nenhum camburão, nenhuma ambulância de caixa, nada no pátio
 * de apreensão, nas baias, no pátio do quartel, na marquise, no pátio do aeroporto da 2C, nos hangares, nos destroços (o carrinho de bordo, as
 * malas novas), nenhum caça em manutenção, nenhum pertence largado. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas, o semParte3 do
 * Rodovias) e na regra de antes da parte 3 do Carros (Estacionar.semAParte3), a 2C também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa2C {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa2C() {
	}

	/** A conta feita na regra de antes da 2C (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 2C vale nesta conta: nem a regra de antes dela, nem a da parte 3 do Carros, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !Estacionar.semAParte3Agora() && !RegraDaParte3.antes();
	}
}
