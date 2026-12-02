package com.devilsden.ruinas.nether;

/**
 * OS NÚMEROS DOS MOBS DO NETHER (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seção 3, com as decisões e as correções dos críticos
 * do quadro do topo). Todos são PROPOSTA até a medida da seção 7.3 (o número medido vale); o dono pode mudar qualquer um.
 */
public final class ParametrosDoNether {
	public static final int SEGUNDO = 20;

	// ---------------------------------------------------------------- o raio e o anel
	/**
	 * O raio de presença: a população se conta até aqui de cada jogador, e o alvo sai da parte deste círculo que cai em cada disco. 128, o
	 * raio do despawn do jogo (a correção dos críticos: "a população conta até 128 blocos"); a especificação de antes dizia 64.
	 */
	public static final double RAIO_DE_PRESENCA = 128.0;
	/** O anel de nascer: de 24 a 128 blocos do jogador (a correção: "o anel do diretor vai até 128"), fora da vista de todos. */
	public static final int NASCER_PERTO = 24;
	public static final int NASCER_LONGE = 128;
	/** As colunas olhadas por tique, entre todos os eventos (o LUGARES_POR_TIQUE da noite). */
	public static final int LUGARES_POR_TIQUE = 6;
	/** As colunas de um evento de nascer antes de ele desistir. */
	public static final int TENTATIVAS_POR_EVENTO = 24;
	/** Nenhum nasce a menos disto do ponto de nascer do mundo (a regra do jogo e da noite). */
	public static final double LONGE_DO_PONTO_DE_NASCER = 24.0;
	/** O piglin: de cima (o heightmap) até tanto abaixo, todos os lugares válidos da coluna (o telhado, um andar, a rua, o metrô). */
	public static final int DESCIDA_DO_PIGLIN = 48;
	/**
	 * O despawn do jogo é em 3D ({@code Mob.checkDespawn}: o {@code distanceToSqr} até o jogador mais perto, mais de 128 da categoria MONSTER,
	 * na hora). O anel do diretor sorteia no plano até 128 e o pé do piglin desce até 48: o pé a mais disto em 3D do jogador mais perto é
	 * recusado (os 128 menos uma folga de caminhada), senão o jogo o apagaria no tique seguinte (o achado da revisão de 02/12/2026: a
	 * rotatividade de 84 postos para 12 vivos).
	 */
	public static final double LONGE_EM_3D = 120.0;

	// ---------------------------------------------------------------- os piglins ("quanto maior a cidade, mais piglins")
	/** O alvo com o círculo de presença todo dentro do disco: a metrópole 12, a vila metade (6; a decisão 2). */
	public static final int CHEIO_METROPOLE = 12;
	public static final int CHEIO_VILA = 6;
	/** A ruína conta como cidade pequena: até 2 piglins com a ruína toda perto do jogador (a decisão 2, PROPOSTA). */
	public static final int CHEIO_RUINA = 2;
	public static final int TETO_PIGLINS = 12;

	// ---------------------------------------------------------------- os outros três
	/** O hoglin: fora dos discos mais esta folga, a céu aberto (PROPOSTA); 4 por jogador, em grupos de 2 a 3. */
	public static final int FOLGA_DO_HOGLIN = 16;
	public static final int HOGLINS = 4;
	public static final int HOGLIN_GRUPO_MIN = 2;
	public static final int HOGLIN_GRUPO_MAX = 3;
	/** O wither skeleton: 4 com o círculo todo no vulcão, 2 nos arredores (até 32 blocos da borda, por 4 amostras N, S, L, O). */
	public static final int WITHERS_NO_VULCAO = 4;
	public static final int WITHERS_NOS_ARREDORES = 2;
	public static final int ARREDORES = 32;
	/** O ghast: 3 no deserto queimado, 1 nos outros 4 biomas (as cidades incluídas: o dono não as tirou). */
	public static final int GHASTS_NO_DESERTO = 3;
	public static final int GHASTS_FORA = 1;

	/** O teto de todos os 4 juntos, no mundo (o contador pelos eventos de carregar e descarregar, sem varrer o mundo). */
	public static final int TETO_GLOBAL = 60;

	// ---------------------------------------------------------------- o relógio
	/** O diretor escreve no log a média e o pior do próprio tique a cada tanto. */
	public static final int RELOGIO_A_CADA = 60 * SEGUNDO;

	private ParametrosDoNether() {
	}
}
