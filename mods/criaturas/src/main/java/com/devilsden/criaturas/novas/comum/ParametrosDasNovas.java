package com.devilsden.criaturas.novas.comum;

/**
 * OS NÚMEROS COMUNS DAS CRIATURAS NOVAS (04/12/2026; a especificação 08, seção 1, a tabela das entidades). Todos são PROPOSTA até a medida
 * (o número medido no jogo vale); o dono pode mudar qualquer um. Os números do comportamento de cada uma ficam nos {@code Parametros...} da
 * frente dela ({@code ParametrosDoDragao}, {@code ParametrosDaGargula}, {@code ParametrosDoAnjo}).
 */
public final class ParametrosDasNovas {
	public static final int SEGUNDO = 20;

	/** O desenho fixo da gárgula e do anjo: a estátua tem de parecer decoração, sem surgir do nada a 70 blocos. */
	public static final double DESENHO_FIXO = 128.0;

	// ---------------------------------------------------------------- o dragão deformado
	public static final float DRAGAO_LARGURA = 2.2F;
	public static final float DRAGAO_ALTURA = 1.3F;
	/** O rastreio do ghast (10 chunks: 160 blocos; o alcance do DespawnDaNoite). */
	public static final int DRAGAO_RASTREIO = 10;
	public static final double DRAGAO_VIDA = 40.0;
	public static final double DRAGAO_ARMADURA = 2.0;
	/** A mordida; o arranhão das garras é {@link #DRAGAO_ARRANHAO}. */
	public static final double DRAGAO_MORDIDA = 6.0;
	public static final double DRAGAO_ARRANHAO = 4.0;
	public static final double DRAGAO_SEGUIR = 64.0;
	public static final double DRAGAO_RECUO = 0.3;
	public static final int DRAGAO_XP = 10;
	/** O dragão some só a mais disto (em 3D) do jogador mais perto, nunca pelo sorteio do jogo (a correção A3 da crítica). */
	public static final double DRAGAO_SOME_ALEM = 128.0;

	// ---------------------------------------------------------------- a gárgula
	public static final float GARGULA_LARGURA = 0.9F;
	public static final float GARGULA_ALTURA = 1.6F;
	public static final int GARGULA_RASTREIO = 8;
	public static final double GARGULA_VIDA = 30.0;
	public static final double GARGULA_ARMADURA = 6.0;
	public static final double GARGULA_DANO = 4.0;
	public static final double GARGULA_VELOCIDADE = 0.28;
	/** O {@code FLYING_SPEED}, que o {@code FlyingMoveControl} lê no ar. */
	public static final double GARGULA_VOO = 0.55;
	public static final double GARGULA_SEGUIR = 40.0;
	public static final double GARGULA_RECUO = 0.5;
	public static final int GARGULA_XP = 6;

	// ---------------------------------------------------------------- o anjo adormecido
	public static final float ANJO_LARGURA = 0.8F;
	public static final float ANJO_ALTURA = 2.1F;
	public static final int ANJO_RASTREIO = 8;
	/** A posição a cada tique (a correção A5 da crítica: sem o resto da rede depois do olhar). */
	public static final int ANJO_ATUALIZACAO = 1;
	public static final double ANJO_VIDA = 60.0;
	public static final double ANJO_ARMADURA = 12.0;
	public static final double ANJO_DANO = 6.0;
	public static final double ANJO_VELOCIDADE = 0.32;
	public static final double ANJO_SEGUIR = 48.0;
	public static final double ANJO_RECUO = 1.0;
	public static final int ANJO_XP = 8;

	// ---------------------------------------------------------------- o relógio das estátuas (a seção 3.5)
	/** A gárgula volta ao poleiro a partir daqui (mais a rampa do UUID), ainda dentro da janela. */
	public static final int VOLTA_AO_POLEIRO = 22_500;
	/** O acordar e o petrificar: tantos tiques de transição. */
	public static final int TRANSICAO = 30;

	private ParametrosDasNovas() {
	}
}
