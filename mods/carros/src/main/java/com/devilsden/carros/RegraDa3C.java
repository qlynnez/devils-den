package com.devilsden.carros;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 3C da decoração parte 3 (a onda 3, 31/10/2026; o molde é a RegraDa2C), só para as provas das digitais: dentro do
 * naRegraDeAntes, o mod Carros sai como no main de antes da 3C (fa794514): nenhuma escavadeira, nenhuma pá carregadeira, o fora de estrada sem a
 * caçamba basculada e o sem pneu de antes, nenhuma carroça, nenhum carro-forte, nenhum táxi, nenhuma bicicleta presa, encostada ou depenada,
 * o vagão do metrô por dentro como era. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas) e na regra de antes da parte 3 do Carros
 * (Estacionar.semAParte3), a 3C também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa3C {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa3C() {
	}

	/** A conta feita na regra de antes da 3C (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 3C vale nesta conta: nem a regra de antes dela, nem a da parte 3 do Carros, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !Estacionar.semAParte3Agora() && !RegraDaParte3.antes();
	}
}
