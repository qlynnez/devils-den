package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.genoma.Genomas;

/**
 * O JEITO DE CAÇAR: os 5 temperamentos no comportamento (a V4, pacote 1; o plano da Alpha, 2.1 "A noite como jogo", item 11; a crítica do
 * terror, A9; a {@code lista-v4p1.md}, T-01 a T-05). O GENE é da V2 (a família V-g, o {@code Temperamentos}); o comportamento é daqui; o som
 * (a barulhenta, a silenciosa) é da V6.
 * <p>
 * ⚑ PROVISÓRIO até o genoma da V2 ter o gene: {@link #daSemente(long)} sorteia pela semente com o sal desta frente, nas fatias da lista
 * (23% cada um dos 4 primeiros, 8% a silenciosa). Quando a V2 entregar, a troca é uma linha no {@code NumerosDaCaca.de}: o jeito vem do
 * gene. Jeito novo vai no fim.
 */
public enum JeitoDaCaca {
	/** a que espreita: vista a mais de 6 blocos, recua para fora da vista e volta por outro lado; o bote só fora da vista */
	QUE_ESPREITA,
	/** a corredora: a caça a 5,8 blocos/s; perde o jogador em 6 s; dois botes seguidos */
	CORREDORA,
	/** a paciente: a caça a 5,0; segue a 10 a 14 blocos enquanto vista; perdido o jogador, espera parada no escuro antes de procurar */
	PACIENTE,
	/** a barulhenta: o grito ao achar o alvo a mais de 16 blocos e a cada 15 a 25 s caçando */
	BARULHENTA,
	/** a silenciosa: sem som até menos de 8 blocos (a V6); nunca na N1 e N2 (o filtro é da V5) */
	SILENCIOSA;

	/** O sal do sorteio provisório (a faixa da V4, pacote 1: {@code 0xA1FA_0400L} a {@code 0xA1FA_047FL}). */
	static final long SAL_JEITO = 0xA1FA_0400L;
	/** As fatias provisórias, em milésimos (a soma é 1.000): 230, 230, 230, 230, 80. */
	static final int[] FATIAS = {230, 230, 230, 230, 80};

	private static final JeitoDaCaca[] TODOS = values();

	/** O jeito PROVISÓRIO da semente (o mesmo para a mesma semente, em qualquer máquina). */
	public static JeitoDaCaca daSemente(long semente) {
		int sorteio = (int) Long.remainderUnsigned(Genomas.mistura(semente ^ SAL_JEITO), 1000L);
		int acumulado = 0;
		for (int i = 0; i < FATIAS.length; i++) {
			acumulado += FATIAS[i];
			if (sorteio < acumulado) {
				return TODOS[i];
			}
		}
		return TODOS[TODOS.length - 1];
	}
}
