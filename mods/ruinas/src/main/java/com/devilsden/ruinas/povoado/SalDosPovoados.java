package com.devilsden.ruinas.povoado;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;

import net.minecraft.server.level.ServerLevel;

/**
 * Os Povoados de um mundo: a mesma fonte de semente dos vulcões (SalDosVulcoes, ver a lição
 * semente-no-terreno-vem-de-um-ruido), misturada com um número próprio para os povoados não
 * seguirem os vulcões. Nada nasce dentro das regiões vulcânicas. Um objeto por mundo, guardado
 * (o Povoados guarda as vilas já calculadas).
 *
 * Desde a J2 (26/11/2026), o mapa do jogo é o Povoados.doJogo: os povoados 30% maiores na área, nos mesmos centros. Quem lê o mapa
 * do jogo (o Rodovias.de, o nascer pela dificuldade da J1) passa por aqui.
 */
public final class SalDosPovoados {
	private static final Map<ServerLevel, Povoados> POR_MUNDO = new WeakHashMap<>();

	private SalDosPovoados() {
	}

	public static synchronized Povoados de(ServerLevel level) {
		return POR_MUNDO.computeIfAbsent(level, mundo -> {
			long salDosVulcoes = SalDosVulcoes.de(mundo);
			return Povoados.doJogo(salDoMundo(salDosVulcoes), (x, z) -> Vulcoes.naRegiao(salDosVulcoes, x, z));
		});
	}

	/** O sal dos povoados a partir do sal dos vulcões do mundo (o mesmo do jogo; os testes do mundo escalado o usam). */
	/**
	 * Esquece os povoados de todos os mundos (a revisão da B1 da rota nova, 29/11/2026: no SERVER_STOPPED, junto do Rodovias.esquecerOsMundos).
	 * O valor não lê a chave, mas o WeakHashMap só tira a entrada do mundo de antes no acesso seguinte, e ninguém pede os povoados de novo
	 * depois do nascer do Rodovias: o roteiro b1-mundos via os povoados do mundo de antes vivos com o mundo B aberto.
	 */
	public static synchronized void esquecerOsMundos() {
		POR_MUNDO.clear();
	}

	public static long salDoMundo(long salDosVulcoes) {
		return Povoados.mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L);
	}
}
