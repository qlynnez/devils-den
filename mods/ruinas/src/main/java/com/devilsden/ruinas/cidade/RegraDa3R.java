package com.devilsden.ruinas.cidade;

import java.util.function.Supplier;

/**
 * A REGRA DE ANTES da frente 3R da decoração parte 3 (a onda 3, 31/10/2026), só para as provas das digitais (como a RegraDa2R): dentro do
 * naRegraDeAntes, a cidade e a rodovia saem como no main de antes da 3R (f9b4c346): o esqueleto sem o andaime, a praça e o parque sem o
 * coreto, o muro sem o tapume, nenhum cartaz colado (nem no muro, nem na fachada, nem no tapume, nem no poste), a rodovia sem a borracharia,
 * sem a defensa e sem a cruz, a vila sem a barricada dos moradores, a coleta sem a caçamba de entulho, a cidade sem o ponto de táxi e sem a
 * fita zebrada (nem no bloqueio, nem na porta da delegacia, nem na interdição do prédio caído). No mundo sem a parte 3 (o
 * RegraDaParte3.antes, o semParte3 do Rodovias), a 3R também fica de fora: ela é da parte 3. No jogo, nunca.
 */
public final class RegraDa3R {
	private static final ThreadLocal<Boolean> ANTES = ThreadLocal.withInitial(() -> false);

	private RegraDa3R() {
	}

	/** A conta feita na regra de antes da 3R (a planta pedida aqui dentro tem de ser nova: o Rodovias guarda as plantas). */
	public static <T> T naRegraDeAntes(Supplier<T> conta) {
		boolean antes = ANTES.get();
		ANTES.set(true);
		try {
			return conta.get();
		} finally {
			ANTES.set(antes);
		}
	}

	/** Está na regra de antes da 3R (só ela)? */
	public static boolean antes() {
		return ANTES.get();
	}

	/** A 3R vale nesta conta: nem a regra de antes dela nem a da parte 3 inteira (o mundo semParte3). */
	public static boolean ativa() {
		return !ANTES.get() && !RegraDaParte3.antes();
	}
}
