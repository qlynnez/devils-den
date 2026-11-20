package com.devilsden.criaturas.genoma;

import java.util.UUID;

/**
 * O SORTEIO do genoma pela semente (a Alpha jogável; o plano da Alpha, 2.1 "O genoma"): conta pura, determinística, sem o mundo.
 * <p>
 * O CONTRATO da V0 (19/11/2026), PROVISÓRIO: {@link #sortear(long)} e {@link #assinatura(long)} dão um genoma e uma assinatura de partida
 * (a forma, a escala, a velocidade), só para o tronco rodar; a V2 (a família V-g) troca o corpo dos dois métodos sem mudar as assinaturas
 * (o genoma da Alpha, a assinatura grossa, a memória por jogador, os temperamentos). Toda semente em {@code long}.
 * <p>
 * Os sais da faixa da V0 ({@code 0xA1FA_00NNL}, o SaisTest).
 */
public final class Genomas {
	static final long SAL_GENOMA = 0xA1FA_0001L;
	static final long SAL_UUID = 0xA1FA_0002L;

	/** A escala de partida: a largura máxima 0,9 × 1,1 = 0,99 fica abaixo de 1 bloco (passa na porta). */
	public static final float ESCALA_MIN = 0.90F;
	public static final float ESCALA_MAX = 1.10F;
	public static final float VELOCIDADE_MIN = 0.92F;
	public static final float VELOCIDADE_MAX = 1.08F;
	/** Os degraus da assinatura provisória: a forma × 5 da escala × 4 da velocidade = 60 classes. */
	public static final int DEGRAUS_DA_ESCALA = 5;
	public static final int DEGRAUS_DA_VELOCIDADE = 4;

	private Genomas() {
	}

	/** O genoma da semente (o mesmo para a mesma semente, em qualquer máquina). */
	public static Genoma sortear(long semente) {
		long h = mistura(semente ^ SAL_GENOMA);
		int forma = (int) Long.remainderUnsigned(h, Genoma.FORMAS);
		h = mistura(h);
		float escala = ESCALA_MIN + (ESCALA_MAX - ESCALA_MIN) * unidade(h);
		h = mistura(h);
		float velocidade = VELOCIDADE_MIN + (VELOCIDADE_MAX - VELOCIDADE_MIN) * unidade(h);
		// o corpo rastejando passa da caixa (1,97 × 2,55 m contra 0,9 de largura: o plano, 2.1): ~1 bloco para cada lado, com a escala
		float alcance = 1.0F * escala;
		return new Genoma(semente, forma, escala, velocidade, alcance, false);
	}

	/**
	 * A assinatura grossa da semente: duas sementes com a mesma assinatura são lidas como "a mesma criatura" (a V2 a usa na memória do
	 * jogador: nunca a mesma duas vezes). PROVISÓRIA: a forma × o degrau da escala × o degrau da velocidade.
	 */
	public static long assinatura(long semente) {
		Genoma g = sortear(semente);
		int escala = degrau(g.escala(), ESCALA_MIN, ESCALA_MAX, DEGRAUS_DA_ESCALA);
		int velocidade = degrau(g.velocidade(), VELOCIDADE_MIN, VELOCIDADE_MAX, DEGRAUS_DA_VELOCIDADE);
		return g.forma() * 100L + escala * 10L + velocidade;
	}

	/** A semente padrão de quem nasce sem semente dada (o {@code /summon}, o ovo): sai do UUID dela. */
	public static long sementeDoUuid(UUID uuid) {
		return mistura(uuid.getMostSignificantBits() ^ Long.rotateLeft(uuid.getLeastSignificantBits(), 29) ^ SAL_UUID);
	}

	/** O misturador do SplitMix64 (o finalizador de Stafford, a variante 13): espalha os bits de um {@code long}. */
	public static long mistura(long z) {
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		return z ^ (z >>> 31);
	}

	/** Um número em [0, 1) dos 24 bits altos. */
	static float unidade(long h) {
		return (h >>> 40) / (float) (1L << 24);
	}

	static int degrau(float valor, float min, float max, int degraus) {
		int d = (int) ((valor - min) / (max - min) * degraus);
		return Math.max(0, Math.min(degraus - 1, d));
	}
}
