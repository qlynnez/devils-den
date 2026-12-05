package com.devilsden.criaturas.novas.dragao;

/**
 * OS NÚMEROS DO COMPORTAMENTO DO DRAGÃO DEFORMADO (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seções 2.2 a 2.5). Todos
 * são PROPOSTA até a medida (o número medido no jogo vale); o dono pode mudar qualquer um. Os da entidade (a vida, o dano, a caixa) ficam no
 * {@code ParametrosDasNovas} da base. As velocidades estão nas unidades do {@code PhantomMoveControl} do jogo (o alvo do vetor por tique;
 * com o lerp de 0,2 e o atrito de 0,91 do {@code FlyingMob}, o dragão anda ~0,67 disso por tique: 0,6 dá ~8 blocos/s, 1,4 dá ~19).
 */
public final class ParametrosDoDragao {
	// ---------------------------------------------------------------- o voo (2.2)
	/** O giro máximo por tique, em graus: no cruzeiro e no mergulho. */
	public static final float GIRO_CRUZEIRO = 4.0F;
	public static final float GIRO_MERGULHO = 8.0F;
	/** A velocidade-alvo no cruzeiro (e na subida) e no mergulho. */
	public static final float VEL_CRUZEIRO = 0.6F;
	public static final float VEL_MERGULHO = 1.4F;
	/** A velocidade mínima (depois de bater na parede, como o phantom). */
	public static final float VEL_MINIMA = 0.1F;
	/** O lerp do vetor por tique (o do phantom). */
	public static final double LERP = 0.2;
	/** O pitch máximo, em graus (para cima e para baixo). */
	public static final float PITCH_MAX = 75.0F;
	/** No {@code horizontalCollision}, ele sobe tantos blocos antes de seguir (no lugar da meia-volta do phantom). */
	public static final double SUBIDA_NA_PAREDE = 4.0;

	// ---------------------------------------------------------------- o círculo (2.2)
	public static final double RAIO_MIN = 18.0;
	public static final double RAIO_MAX = 36.0;
	/** O ponto do círculo avança tanto (em graus) quando o dragão chega a {@link #CHEGOU} blocos dele. */
	public static final float PASSO_DO_CIRCULO = 15.0F;
	public static final double CHEGOU = 2.0;
	/** A âncora se refaz a cada 3 a 6 s (as 9 amostras da altura, a 2.3). */
	public static final int ANCORA_MIN = 60;
	public static final int ANCORA_MAX = 120;

	// ---------------------------------------------------------------- a altura (2.3, com a correção A3)
	/** Acima do telhado mais alto das 9 amostras: de 20 a 32 (pelo UUID). */
	public static final int SOBRE_O_TELHADO_MIN = 20;
	public static final int SOBRE_O_TELHADO_MAX = 32;
	/** O teto: o y do alvo (ou do lugar de nascer) + 72 (a correção A3: dentro dos 128 do despawn). */
	public static final int TETO_SOBRE_O_ALVO = 72;

	// ---------------------------------------------------------------- o alvo
	/** O jogador em sobrevivência mais perto a até 64 no plano, revisto a cada 20 tiques; perde a 96. */
	public static final double ALVO_PLANO = 64.0;
	public static final double ALVO_PERDE = 96.0;
	public static final int ALVO_REVISAO = 20;

	// ---------------------------------------------------------------- a estratégia e o mergulho (2.4)
	/** O turno do mergulho: a cada 6 a 12 s. */
	public static final int TURNO_MIN = 120;
	public static final int TURNO_MAX = 240;
	/** O 1º turno depois de achar o alvo (o phantom: 10 tiques; aqui 1 a 3 s, para ele se ajeitar no círculo). */
	public static final int PRIMEIRO_TURNO_MIN = 20;
	public static final int PRIMEIRO_TURNO_MAX = 60;
	/** O mergulho termina sozinho depois disto. */
	public static final int MERGULHO_MAX = 120;
	/** A mordida (60%) ou o arranhão (40%), por mergulho. */
	public static final double CHANCE_DA_MORDIDA = 0.6;
	/** O golpe sai quando a caixa dele, inflada disto, toca a do alvo. */
	public static final double GOLPE_INFLA = 0.4;
	/** Na subida, a âncora fica de +20 a +32 sobre o alvo. */
	public static final int SUBIDA_MIN = 20;
	public static final int SUBIDA_MAX = 32;
	/** A subida acaba a esta distância da âncora (ou acima dela). */
	public static final double SUBIDA_CHEGOU = 3.0;

	// ---------------------------------------------------------------- a luz (2.5)
	/** Depois do mergulho cortado pela luz, a âncora vai de 16 a 24 blocos para longe dela, por 10 a 20 s. */
	public static final double LONGE_DA_LUZ_MIN = 16.0;
	public static final double LONGE_DA_LUZ_MAX = 24.0;
	public static final int FUGA_DA_LUZ_MIN = 200;
	public static final int FUGA_DA_LUZ_MAX = 400;

	// ---------------------------------------------------------------- as asas (a aparência, no cliente)
	/** Uma batida dura tanto; as batidas vêm em séries de 3, e o planar entre as séries dura de 20 a 62 tiques (o bloco de 80). */
	public static final int BATIDA = 13;
	public static final int BATIDAS_POR_SERIE = 3;
	public static final int BLOCO_DAS_ASAS = 80;

	private ParametrosDoDragao() {
	}
}
