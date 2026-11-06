package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente 4R da decoração parte 3 (a onda 4, 06/11/2026), só para as provas das digitais (como a RegraDa3R): dentro do
 * naRegraDeAntes, as Ruínas saem como no main de antes da 4R (105118e9): a casa sem a garagem, o banco sem a porta giratória, o posto e a
 * loja sem a gaiola de botijões, a delegacia e o presídio sem a teresa, a torre de treino sem a escada, as mangueiras e a corda, o hospital
 * sem a biruta, as luzes e a tela do heliponto, as quadras sem a tabela, a praça e o parque sem a cabine da polícia e o parque sem a pista
 * de skate; nenhum posto de saúde (o lote vazio fica vazio); os bloqueios sem a fita de pregos e os cones de antes; a rua sem o pilarete,
 * a vala da obra parada e o tapume do lote vazio; os fios sem nada preso; as bases sem a pista de obstáculos, a maca, a cadeira e o
 * extintor; os silos sem o tombador; a química sem a válvula; a mina sem a caçamba solta e a malha de furos; o aterro com o fardo de
 * entulho de antes; nenhum lixão; o pátio do aeroporto sem os miúdos; o metrô sem o terceiro trilho e o sinal; a ferrovia sem o sinal de
 * mastro. No mundo sem a parte 3 (o RegraDaParte3.antes, o semParte3 do Rodovias), a 4R também fica de fora: ela é da parte 3. No jogo,
 * nunca.
 */
public final class RegraDa4R {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa4R() {
	}

	/** A conta feita na regra de antes da 4R (a planta e o Volume pedidos aqui dentro têm de ser novos: o Rodovias e os sítios guardam). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes da 4R (só ela)? */
	public static boolean antes() {
		return ANTES.get();
	}

	/** A 4R vale nesta conta: nem a regra de antes dela nem a da parte 3 inteira (o mundo semParte3). */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
