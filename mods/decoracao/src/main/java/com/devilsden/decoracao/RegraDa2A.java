package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 2A da decoração parte 3 (a onda 2, 31/10/2026; o molde é a RegraDa2S), só para as provas das digitais: dentro
 * do naRegraDeAntes, a decoração sai como no main de antes da 2A (f4360468, com a 2B, a 2R, a 2C e a 2S): o saguão que perdeu o teto fica
 * sem cômodo, a delegacia, o quartel e o presídio com os cômodos de antes (a sala da frente, as celas, a receita dos bombeiros, o
 * refeitório), a revista do terminal com a receita da 1D, nenhum dos blocos novos da 2A, o organizador de fila e a mesa de escritório só com
 * as variantes de antes. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas), a 2A também fica de fora: ela é da parte 3. No jogo,
 * nunca.
 */
public final class RegraDa2A {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa2A() {
	}

	/** A conta feita na regra de antes da 2A (as contas guardadas têm de ser feitas de novo: o Interiores não guarda nada; o Mobiliar sim). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 2A vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
