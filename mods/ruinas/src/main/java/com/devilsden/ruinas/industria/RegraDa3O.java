package com.devilsden.ruinas.industria;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente 3O da decoração parte 3 (a onda 3, 31/10/2026), só para as provas das digitais (como a RegraDa2R): dentro do
 * naRegraDeAntes, as obras saem como no main de antes da 3O (c6c32440): os lotes da indústria sem a bobina, o moitão, a bomba, o contentor,
 * a bombona, o carretel, a placa, a seccionadora e o saque do cobre; as subestações das cidades sem a seccionadora, o carretel e a placa; a
 * mina sem a bomba de drenagem, a torre de peneiramento, os pneus gigantes, os carretéis e as placas; a rede da rodovia sem o transformador
 * de poste; e a rodovia sem a cerca e a porteira. No mundo sem a parte 3 (o RegraDaParte3.antes, o semParte3 do Rodovias), a 3O também
 * fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa3O {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa3O() {
	}

	/** A conta feita na regra de antes da 3O (a planta pedida aqui dentro tem de ser nova: o Rodovias e os sítios guardam as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes da 3O (só ela)? */
	public static boolean antes() {
		return ANTES.get();
	}

	/** A 3O vale nesta conta: nem a regra de antes dela nem a da parte 3 inteira (o mundo semParte3). */
	public static boolean ativa() {
		return !ANTES.get() && !com.devilsden.ruinas.cidade.RegraDaParte3.antes();
	}
}
