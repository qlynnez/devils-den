package com.devilsden.decoracao;

import java.util.function.Supplier;

import com.devilsden.ruinas.cidade.RegraDaParte3;

/**
 * A REGRA DE ANTES da frente 3I da decoração parte 3 (a onda 3, 05/11/2026; o molde é a RegraDa2A), só para as provas das digitais: dentro
 * do naRegraDeAntes, a decoração sai como no main de antes da 3I (099bc73d, com a onda 2, a 3O, a 3R, a 3C e o conserto das respostas): a
 * indústria por dentro sem a prensa, o posto de solda, a esteira de roletes, o relógio de ponto, os EPIs, a porta-pallet caída, o dominó,
 * o turno interrompido e a placa de segurança; a rua sem o vento, a calçada da frente, o enganchado e o lixo de verdade da 3I (o saco
 * rasgado, o casco, o copo, a embalagem, a sacola, o lixo acumulado, os perdidos, o bota-fora, as mesas na calçada, os móveis da barricada,
 * os jornais da banca, a folha presa); o metrô sem o abrigo e sem os miúdos da 3I. No mundo sem a parte 3 (o RegraDaParte3.antes das
 * Ruínas), a 3I também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa3I {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa3I() {
	}

	/** A conta feita na regra de antes da 3I (as contas guardadas têm de ser feitas de novo: o Mobiliar e os caches da rua guardam). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** A 3I vale nesta conta: nem a regra de antes dela, nem o mundo sem a parte 3. */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
