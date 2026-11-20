package com.devilsden.atmosfera.vento;

/**
 * Quanto o jogador está exposto ao vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026): a conta pura; o {@code MotorDoVento} mede no
 * mundo e chama aqui.
 * <ul>
 * <li><b>Ao ar livre:</b> nada que barre o movimento acima dos olhos (o mapa de alturas {@code MOTION_BLOCKING}: o teto e o vidro contam).
 * O {@code canSeeSky} do jogo é pela luz do céu, que passa pelo vidro: debaixo de um telhado de vidro ele diria "ao ar livre".</li>
 * <li><b>Debaixo de teto:</b> {@link #DIRECOES} raios na altura dos olhos, até {@link #ALCANCE} blocos. A direção é ABERTA quando acha o
 * céu (o mapa de alturas) sem bater em nada no caminho (o {@code clip} pela colisão: a parede, o vidro e a porta fechada barram; a porta
 * aberta e o buraco na parede não). A medida do pedido ({@code Ceu.distanciaAteOCeu}) não olha as paredes: numa casa fechada, ela acha o
 * céu do outro lado da parede, a 3 blocos, e o vento tocaria quase como fora (o risco "o laço no volume cheio dentro de casa").</li>
 * </ul>
 * Dois números saem daqui:
 * <ul>
 * <li>{@link #exposicao} {@code e}, de 0 a 1: a mistura da cama (fora, {@code √e}) com a gêmea abafada (dentro, {@code √(1 − e)}), com a
 * potência igual;</li>
 * <li>{@link #nivel} {@code a}, de 0 a 1: o nível geral do vento (as duas camadas, o assobio e as rajadas): cai com a distância até a
 * abertura e, num lugar fechado, com o teto acima (a caverna funda: 0, o vento some).</li>
 * </ul>
 */
public final class Exposicao {
	/** Os raios em volta (a cada 11,25°): a porta de 1 bloco a 5 blocos ocupa ~11°. */
	public static final int DIRECOES = 32;
	/** Até onde se procura a abertura (o mesmo alcance do {@code Ceu}). */
	public static final int ALCANCE = 24;
	/** O teto da exposição debaixo de teto: na porta, ~metade fora e metade dentro. */
	static final float TETO_DEBAIXO = 0.6F;

	private Exposicao() {
	}

	/**
	 * A exposição {@code e}: 1 ao ar livre; 0 sem nenhuma direção aberta; no meio, 0,6 × √(a fração aberta × 2, no máximo 1) / (1 + (d − 1)/2),
	 * com {@code d} a abertura mais perto, em blocos.
	 */
	public static float exposicao(boolean aoArLivre, int abertas, float distancia) {
		if (aoArLivre) {
			return 1F;
		}
		if (abertas <= 0 || !(distancia < Float.POSITIVE_INFINITY)) {
			return 0F;
		}
		double fracao = Math.min(1.0, Math.sqrt(2.0 * abertas / DIRECOES));
		double perto = 1.0 / (1.0 + Math.max(0.0, distancia - 1.0) / 2.0);
		return (float) (TETO_DEBAIXO * fracao * perto);
	}

	/**
	 * O nível geral {@code a}: 1 ao ar livre; com abertura, 1 − 0,6 × (d − 1)/23 (0,4 no fim do alcance); fechado, 0,5 sob até 3 blocos de
	 * teto, caindo até 0 com 16 (o subsolo, a caverna: o vento some).
	 */
	public static float nivel(boolean aoArLivre, int abertas, float distancia, int tetoAcima) {
		if (aoArLivre) {
			return 1F;
		}
		if (abertas > 0 && distancia < Float.POSITIVE_INFINITY) {
			double d = Math.max(0.0, Math.min(1.0, (distancia - 1.0) / (ALCANCE - 1.0)));
			return (float) (1.0 - 0.6 * d);
		}
		double fundo = Math.max(0.0, Math.min(1.0, (tetoAcima - 3.0) / 13.0));
		return (float) (0.5 * (1.0 - fundo));
	}

	/** O ganho da cama (fora) pela exposição: √e. */
	public static float cama(float e) {
		return (float) Math.sqrt(Math.max(0F, Math.min(1F, e)));
	}

	/** O ganho da gêmea (dentro) pela exposição: √(1 − e). */
	public static float gemea(float e) {
		return (float) Math.sqrt(1F - Math.max(0F, Math.min(1F, e)));
	}
}
