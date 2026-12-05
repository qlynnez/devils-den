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

	// ---------------------------------------------------------------- o dragão deformado (as criaturas novas, 04/12/2026; a especificação 08, 2.6)
	/** ~1 dragão para cada 3 ghasts (a proposta aceita pelo dono em 04/12/2026: "Pode fazer as três juntas, do jeito que você propôs"). */
	public static final int GHASTS_POR_DRAGAO = 3;
	/** A janela do sorteio do alvo dos dragões: 6.000 tiques de jogo (5 min; PROPOSTA). */
	public static final int DRAGAO_JANELA = 6_000;
	/** Os pés do dragão posto: de tanto a tanto acima do MOTION_BLOCKING da coluna (PROPOSTA). */
	public static final int DRAGAO_ALTURA_MIN = 24;
	public static final int DRAGAO_ALTURA_MAX = 40;
	/** A parte das tentativas que sorteia a coluna dentro de um disco de cidade a até 128 do jogador, se houver (PROPOSTA). */
	public static final double DRAGAO_NA_CIDADE = 0.7;

	/** O teto de todos os 4 juntos, no mundo (o contador pelos eventos de carregar e descarregar, sem varrer o mundo). */
	public static final int TETO_GLOBAL = 60;

	// ---------------------------------------------------------------- a noite (a etapa 4, 02/12/2026; a especificação 04-etapa4, seções 3, 5 e 7)
	/** O abrigo: a luz do CÉU no lugar até tanto (PROPOSTA: pelo menos 3 blocos de corredor coberto até o céu aberto). */
	public static final int ABRIGO_CEU_MAX = 12;
	/** O abrigo a mais disto de todo jogador (PROPOSTA: não a base nem o cômodo dele). */
	public static final double ABRIGO_LONGE_DO_JOGADOR = 16.0;
	/** Dois abrigos reservados a pelo menos tanto. */
	public static final double ABRIGO_ENTRE = 2.0;
	/** As colunas da busca num disco deste raio (o FOLLOW_RANGE 16: o caminho de 256 nós). */
	public static final int ABRIGO_RAIO = 16;
	/**
	 * O passo da GRADE da busca (a revisão da busca, 03/12/2026; PROPOSTA): as colunas a cada 5 blocos, numa fase sorteada, da mais perto à
	 * mais longe; 30 a 34 colunas no disco de 16 (antes, 12 colunas sorteadas, o ABRIGO_COLUNAS). Todo cômodo de 5 x 5 inteiro no disco tem
	 * uma coluna da grade (o {@link AbrigoDoNether#grade}).
	 */
	public static final int ABRIGO_PASSO = 5;
	/**
	 * As PISTAS (a revisão da busca, 03/12/2026; PROPOSTA): os lugares que os vizinhos acharam nesta noite. Cada busca olha antes da grade as
	 * colunas em volta das {@code PISTAS_POR_BUSCA} mais perto (a até {@link #ABRIGO_RAIO}); achou ali, a busca conclui sem a grade (o prédio
	 * do vizinho serve). O SEM_ABRIGO anda para a pista mais perto a até {@code PISTA_LONGE} (aos pedaços de 16) antes de andar ao acaso.
	 * O mundo guarda as {@code PISTAS_GUARDADAS} mais novas.
	 */
	public static final int PISTAS_POR_BUSCA = 2;
	/**
	 * As candidatas guardadas por busca (a revisão da busca, 03/12/2026; PROPOSTA): na conclusão, a melhor com o caminho que chega (o
	 * {@code canReach}), uma conferência por candidata, do orçamento das {@link #CONFERENCIAS_POR_TIQUE}.
	 */
	public static final int CANDIDATAS_POR_BUSCA = 3;
	/** As conferências de caminho por tique, entre todas as buscas (a revisão da busca, 03/12/2026; PROPOSTA). */
	public static final int CONFERENCIAS_POR_TIQUE = 2;
	public static final double PISTA_LONGE = 48.0;
	public static final int PISTAS_GUARDADAS = 64;
	/** Cada coluna de pés + 8 a pés - 8 (no máximo 17 células: a correção dos críticos). */
	public static final int ABRIGO_FAIXA = 8;
	/** As células lidas por tique, entre todas as buscas (8 colunas de 17). */
	public static final int ABRIGO_CELULAS_POR_TIQUE = 136;
	/** Os destinos NOVOS por tique (o caminho se faz no tique seguinte; o repor do mesmo destino não conta). */
	public static final int CAMINHOS_POR_TIQUE = 4;
	/** Desiste do abrigo depois disto sem chegar. */
	public static final int FUGA_TETO = 30 * SEGUNDO;
	/** Desiste do abrigo com o caminho sem alcance (o CANT_REACH_WALK_TARGET_SINCE) há tanto. */
	public static final int SEM_ALCANCE = 5 * SEGUNDO;
	/**
	 * Preso: sem andar 0,5 bloco em tanto tempo, a corrida desiste do lugar (a 3ª rodada do topo-nether-e4-panico, 03/12/2026: em 13.000, 3
	 * dos 22 seguiam FUGINDO parados, a velocidade 0, o caminho "achado" mas sem passagem).
	 */
	public static final int PRESO = 3 * SEGUNDO;
	/** Buscas seguidas sem lugar até o SEM_ABRIGO; e a nova busca dele. */
	public static final int BUSCAS_ATE_SEM_ABRIGO = 3;
	/** O preso que troca de abrigo tantas vezes sem sair do lugar vira SEM_ABRIGO (a revisão de 03/12/2026; PROPOSTA). */
	public static final int PRESO_TROCAS = 3;
	/** O "mesmo lugar" do preso: a até tanto de onde a 1ª troca o achou. */
	public static final double PRESO_MESMO_LUGAR = 2.0;
	/** A nova busca do SEM_ABRIGO, enquanto anda (a revisão da busca, 03/12/2026: era 5 s; PROPOSTA). */
	public static final int SEM_ABRIGO_REBUSCA = 2 * SEGUNDO;
	/** A velocidade da corrida, sorteada por mob pelo UUID (a correção: nada com cara de padrão); a de andar quieto. */
	public static final double VELOCIDADE_MIN = 1.15;
	public static final double VELOCIDADE_MAX = 1.40;
	public static final float VELOCIDADE_QUIETO = 0.6F;
	/** A parte dos mobs que tocam o som do recuo (pelo UUID). */
	public static final int SOM_EM_CEM = 70;
	/** A saída: o céu aberto a até tanto; vira DIA ao chegar ou depois disto. */
	public static final int SAIDA_RAIO = 16;
	public static final int SAIDA_TETO = 20 * SEGUNDO;
	/** O hoglin sem abrigo corre para o povoado a até tanto. */
	public static final double POVOADO_DO_HOGLIN = 96.0;
	/** Sem abrigo, foge do pesadelo a até tanto, para tanto longe. */
	public static final double LONGE_DO_PESADELO = 24.0;
	public static final int FUGA_DO_PESADELO = 16;
	/** O ghast sobe de 24 a 40 acima do chão e vai 32 mais longe do jogador mais perto; um ponto novo a cada 3 s. */
	public static final int GHAST_SUBIDA_MIN = 24;
	public static final int GHAST_SUBIDA_MAX = 40;
	public static final double GHAST_LONGE = 32.0;
	public static final int GHAST_A_CADA = 3 * SEGUNDO;

	// ---------------------------------------------------------------- o relógio
	/** O diretor escreve no log a média e o pior do próprio tique a cada tanto. */
	public static final int RELOGIO_A_CADA = 60 * SEGUNDO;

	private ParametrosDoNether() {
	}
}
