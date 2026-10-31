package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 2S da decoração parte 3 (a onda 2, 30/10/2026; o molde é a RegraDa2C do Carros e a RegraDa2R das Ruínas), só
 * para as provas das digitais: dentro do naRegraDeAntes, a decoração sai como no main de antes da 2S (f2bf2cf2): o hospital é a recepção e
 * os quartos (nenhum setor), nada no teto além da luminária, nenhum dos blocos novos, a farmácia sem o saque e sem os remédios no chão, o
 * corredor sem os leitos da cena, a mancha do socorro como a da bagagem, a base com os beliches de antes, sem o baú, sem a partida às
 * pressas e com o paiol de antes. No mundo sem a parte 3 (o RegraDaParte3.antes das Ruínas, o semParte3 do Rodovias), a 2S também fica de
 * fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa2S {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa2S() {
	}

	/** A conta feita na regra de antes da 2S (as contas guardadas têm de ser feitas de novo: o Interiores não guarda nada; o Mobiliar sim). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 2S vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
