package com.devilsden.carros;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 4C da decoração parte 3 (a onda 4, 05/11/2026; o molde é a RegraDa3C), só para as provas das digitais: dentro do
 * naRegraDeAntes, o mod Carros sai como no main de antes da 4C (2abd32d7): nenhuma viatura com os acessórios novos, nenhuma persiana aberta,
 * nenhum veículo novo da frota dos bombeiros, do aeroporto, das bases e da mina, nenhuma bicicleta infantil, nenhum calço. No mundo sem a parte
 * 3 (o RegraDaParte3.antes das Ruínas) e na regra de antes da parte 3 do Carros (Estacionar.semAParte3), a 4C também fica de fora: ela é da
 * parte 3. No jogo, nunca.
 */
public final class RegraDa4C {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4C() {
	}

	/** A conta feita na regra de antes da 4C (as contas guardadas têm de ser esquecidas antes: DevilsDenCarros.esquecerOMundo). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 4C vale nesta conta: nem a regra de antes dela, nem a da parte 3 do Carros, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !Estacionar.semAParte3Agora() && !RegraDaParte3.antes();
	}
}
