package com.devilsden.criaturas.entidade;

import org.jetbrains.annotations.Nullable;

/**
 * A FASE da criatura: a máquina de estados mínima da V0 (o pedido da V0, 4.6), sincronizada com o cliente como {@code INT} (o ordinal).
 * Fase nova vai no FIM (o ordinal viaja no pacote e no NBT de teste).
 */
public enum Fase {
	/** ronda fora da vista, sem alvo de caça */
	ESPREITA,
	/** caça o alvo */
	CACA,
	/** perdeu o alvo e procura (a V4: pelo som) */
	PROCURA,
	/** a barra do atordoamento zerou: parada, sem IA, até o tempo acabar */
	ATORDOADA,
	/** o levantar de 1 s antes de voltar (o aviso ao jogador) */
	LEVANTANDO,
	/** saindo da terra: invulnerável, sem IA */
	EMERGINDO,
	/** se enterrando: sem IA; no fim, sai do mundo (ou some, se a volta foi pedida: a {@link #SUMIDA}) */
	ENTERRANDO,
	/** (a V4) foge do fogo, gritando, antes de se enterrar: a IA anda (a meta da fuga), nenhuma ordem a interrompe */
	FUGINDO,
	/** (a V4) enterrada, esperando a volta: invisível, invulnerável, sem IA; no fim, sai da terra perto do alvo (o EMERGINDO) */
	SUMIDA;

	private static final Fase[] TODAS = values();

	/** Nas fases paradas a IA não roda (o {@code isImmobile}). */
	public boolean parada() {
		return this == ATORDOADA || this == LEVANTANDO || this == EMERGINDO || this == ENTERRANDO || this == SUMIDA;
	}

	/** (a V4) As fases em que as ordens de andar ficam para depois: as paradas e a fuga do fogo. */
	public boolean ocupada() {
		return this.parada() || this == FUGINDO;
	}

	/** (a V4) As fases em que ela caça, procura ou ronda: as metas da caça rodam. */
	public boolean andando() {
		return this == ESPREITA || this == CACA || this == PROCURA;
	}

	/** A fase do ordinal sincronizado (o desconhecido vira ESPREITA). */
	public static Fase de(int ordinal) {
		return ordinal >= 0 && ordinal < TODAS.length ? TODAS[ordinal] : ESPREITA;
	}

	/** A fase pelo nome (sem caixa), ou null. */
	@Nullable
	public static Fase porNome(String nome) {
		for (Fase f : TODAS) {
			if (f.name().equalsIgnoreCase(nome)) {
				return f;
			}
		}
		return null;
	}
}
