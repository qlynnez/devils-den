package com.devilsden.criaturas.novas.gargula;

import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.VariacaoDoNether;

/**
 * OS NÚMEROS DO COMPORTAMENTO DA GÁRGULA (as criaturas novas, 04/12/2026; a especificação 08, seções 3.3 a 3.7, com as correções A7 e B9).
 * Os do corpo (a vida, a armadura, o dano, as velocidades) ficam no {@code ParametrosDasNovas} da base; aqui, os do voo, da caça, da volta e
 * da luz. Todos PROPOSTA até o dono jogar; os medidos vão ao doc 21, na 13.3.
 */
public final class ParametrosDaGargula {
	private ParametrosDaGargula() {
	}

	// ---------------------------------------------------------------- o planar (3.4, A7)
	/** A velocidade do planar (blocos por tique). */
	public static final double PLANAR = 0.5;
	/** A descida máxima do voo direto (graus); com a queda maior, a espiral. */
	public static final double DESCIDA_MAXIMA = 70.0;
	/** A espiral para quando ela chega à altura do alvo mais isto. */
	public static final double ESPIRAL_ACIMA = 4.0;
	public static final double ESPIRAL_RAIO_MIN = 3.0;
	public static final double ESPIRAL_RAIO_MAX = 5.0;
	/** Perto assim do ponto de ataque, ela para de planar e fica no golpe. */
	public static final double PERTO = 1.6;

	// ---------------------------------------------------------------- o golpe (3.4)
	/** O intervalo do golpe (tiques; o do {@code MeleeAttackGoal}). */
	public static final int GOLPE_A_CADA = 20;
	/** O alcance do golpe: no plano e na altura (blocos, entre os centros). */
	public static final double GOLPE_NO_PLANO = 2.0;
	public static final double GOLPE_NA_ALTURA = 2.2;

	// ---------------------------------------------------------------- o alvo (3.1)
	/** O alcance do alvo no plano (blocos). */
	public static final double ALVO_NO_PLANO = 40.0;
	/** A procura do alvo (tiques). */
	public static final int PROCURA_A_CADA = 20;
	/** No máximo tantas caçando o mesmo jogador (PROPOSTA). */
	public static final int POR_JOGADOR = 3;
	/** Sem alcançar o alvo por tanto, ela larga e vigia (tiques). */
	public static final int SEM_ALCANCAR = 30 * 20;
	/** Sem alvo por tanto, ela volta ao poleiro (tiques). */
	public static final int SEM_ALVO = 60 * 20;
	/** Depois de largar o alvo, tanto tempo sem procurar (tiques). */
	public static final int DESCANSO = 5 * 20;

	// ---------------------------------------------------------------- a volta (3.5, 3.6)
	/** A subida reta da volta (blocos por tique). */
	public static final double SUBIDA = 0.3;
	/** A altura sobre o poleiro na ida em linha reta. */
	public static final double ACIMA_DO_POLEIRO = 2.0;
	/** Cada batida na parede sobe tanto, até o teto. */
	public static final double SOBE_NA_BATIDA = 4.0;
	public static final double SOBE_NO_MAXIMO = 16.0;
	/** A descida no bloco (blocos por tique). */
	public static final double DESCIDA_NO_POLEIRO = 0.2;
	/** Com tanto tempo sem chegar, a navegação do voo assume (tiques). */
	public static final int VOLTA_PELA_NAVEGACAO = 40 * 20;
	/** O poleiro sumido: uma borda firme a até tanto. O poleiro aceso: a borda escura a até tanto. */
	public static final int BORDA_FIRME = 6;
	public static final int BORDA_ESCURA = 8;

	// ---------------------------------------------------------------- a luz (3.7)
	public static final double RECUO_MIN = 4.0;
	public static final double RECUO_MAX = 6.0;
	public static final int ESPERA_MIN = 3 * 20;
	public static final int ESPERA_MAX = 5 * 20;

	// ---------------------------------------------------------------- os sais (no SAIS da AparenciaDaGargula, conferidos)
	public static final String SAL_RECUO = "gargula/recuo";
	public static final String SAL_ESPERA = "gargula/espera";
	public static final String SAL_RAIO = "gargula/espiral_raio";
	public static final String SAL_LADO = "gargula/espiral_lado";

	public static double recuo(UUID u) {
		return VariacaoDoNether.faixa(u, SAL_RECUO, (float) RECUO_MIN, (float) RECUO_MAX);
	}

	public static int espera(UUID u) {
		return ESPERA_MIN + VariacaoDoNether.indice(u, SAL_ESPERA, ESPERA_MAX - ESPERA_MIN + 1);
	}

	public static double raioDaEspiral(UUID u) {
		return VariacaoDoNether.faixa(u, SAL_RAIO, (float) ESPIRAL_RAIO_MIN, (float) ESPIRAL_RAIO_MAX);
	}

	/** A espiral no sentido horário? */
	public static boolean horario(UUID u) {
		return VariacaoDoNether.chance(u, SAL_LADO, 0.5);
	}
}
