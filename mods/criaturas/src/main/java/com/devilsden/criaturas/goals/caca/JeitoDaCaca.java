package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Temperamentos.Temperamento;

/**
 * O JEITO DE CAÇAR: os 5 temperamentos no comportamento (a V4, pacote 1; o plano da Alpha, 2.1 "A noite como jogo", item 11; a crítica do
 * terror, A9; a {@code lista-v4p1.md}, T-01 a T-05). O GENE é da V2 ({@code Genoma.temperamento()}, as fatias e o filtro da silenciosa nas
 * noites 1 e 2); o comportamento é daqui; o som (a barulhenta, a silenciosa) é da V6. Com a Q26 desligada ({@code Genomas.Q26_TEMPERAMENTOS}),
 * todas caçam do jeito {@link #COMUM}. Jeito novo vai no fim.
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
	/** a silenciosa: sem som até menos de 8 blocos (a V6); nunca na N1 e N2 (o filtro é da V2 e da V5) */
	SILENCIOSA,
	/** sem temperamento (a Q26 desligada): a caça de partida */
	COMUM;

	/** O jeito do genoma (o gene da V2; COMUM com a Q26 desligada ou sem gene). */
	public static JeitoDaCaca de(Genoma genoma) {
		if (!Genomas.Q26_TEMPERAMENTOS || genoma.temperamento() == null) {
			return COMUM;
		}
		return de(genoma.temperamento());
	}

	/** O jeito de cada temperamento da V2 (um para um). */
	public static JeitoDaCaca de(Temperamento t) {
		return switch (t) {
			case ESPREITA -> QUE_ESPREITA;
			case CORREDORA -> CORREDORA;
			case PACIENTE -> PACIENTE;
			case BARULHENTA -> BARULHENTA;
			case SILENCIOSA -> SILENCIOSA;
		};
	}
}
