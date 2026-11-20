package com.devilsden.criaturas.corpo;

import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genomas;

/**
 * A PELE de um indivíduo (a V1, pacote 2, 20/11/2026): qual das texturas de base, qual camada úmida e a TINTA quase preta de cada passada.
 * Conta pura, no lado comum; o cliente a guarda com a árvore do indivíduo (a semente e a volta) e o desenhista a lê.
 * <p>
 * As texturas são CINZA (feitas por código: {@code lab/gera_pele_criatura.py}, a arte nossa) e a cor sai da tinta de cada passada (o jeito do
 * peixe tropical do jogo: poucas texturas, a tinta por indivíduo, e nenhuma {@code DynamicTexture}, que guardaria um {@code RenderType} para
 * sempre). A base vai do cinza {@link #CINZA_MIN} ao {@link #CINZA_MAX}; com a tinta nominal ({@link #TINTA_NOMINAL}), o sRGB fica de 18 a 39,
 * a pele do Trailer 3 (o levantamento da criatura, 3.5: de (20, 19, 18) no molhado a (39, 36, 35) no fosco).
 * <p>
 * <b>Os genes</b> (a pele do fenótipo da V2: a textura de 0 a 7, o preto e a umidade de 0 a 1, a umidade já com a crosta): a base é a textura
 * pelo resto das {@link #BASES} (o "pacote 2 usa o resto pelo número de texturas da V1"); a tinta vai de {@link #TINTA_MIN} (o preto 0, o mais
 * fundo) a {@link #TINTA_MAX} (o preto 1); a umidade abaixo de {@link #UMIDA_MIN} não tem a camada úmida (a pele seca: a crosta), e acima dela
 * escolhe a camada, da mais rala (1) à mais encharcada ({@link #UMIDAS}). O tom puxa um pouco para o quente ou para o frio pela semente (o sal
 * {@link #SAL_PELE}, da faixa da V1 do {@code SaisTest}; o trailer é quente: o vermelho um pouco acima do azul). A camada úmida usa a mesma
 * tinta, um pouco mais fria (o molhado). As manchas do gene (10 a 40) ficam nas bases (o molhado de 10 a 28% da 1 à 4), não na conta.
 *
 * @param base  a textura de base, de 1 a {@link #BASES}
 * @param umida a camada úmida, de 1 a {@link #UMIDAS}; 0 sem ela
 * @param r     a tinta da base (o multiplicador da cor do vértice, de 0 a 1)
 */
public record Pele(int base, int umida, float r, float g, float b) {
	/** As texturas de base ({@code pele_<n>.png}) e as camadas úmidas ({@code umida_<n>.png}). */
	public static final int BASES = 4;
	public static final int UMIDAS = 4;
	/** A faixa do cinza da base (o gerador e o teste das texturas a usam). */
	public static final int CINZA_MIN = 72;
	public static final int CINZA_MAX = 156;
	/** A tinta nominal (o cinza × ela dá o sRGB 18 a 39) e a faixa das tintas (o preto do gene). */
	public static final float TINTA_NOMINAL = 0.25F;
	public static final float TINTA_MIN = 0.21F;
	public static final float TINTA_MAX = 0.28F;
	/** A umidade (do gene, já com a crosta) abaixo da qual não há a camada úmida. */
	public static final float UMIDA_MIN = 0.2F;
	/** O quanto a tinta puxa para o quente (o vermelho acima, o azul abaixo), no meio e nos extremos. */
	static final float QUENTE = 0.06F;
	static final float QUENTE_VARIA = 0.03F;
	/** A camada úmida: a tinta da base, um pouco mais fria. */
	public static final float UMIDA_R = 0.96F;
	public static final float UMIDA_B = 1.05F;
	/** A pele de quem não tem genes (a caixa de reserva): a base 1, sem a úmida, a tinta nominal. */
	public static final Pele NOMINAL = new Pele(1, 0, TINTA_NOMINAL, TINTA_NOMINAL, TINTA_NOMINAL);

	/** O sal do tom (a faixa da V1, {@code 0xA1FA_01NN}). */
	static final long SAL_PELE = 0xA1FA_0101L;

	/** A pele do fenótipo (a textura, o preto e a umidade com a crosta). */
	public static Pele doFenotipo(Fenotipo f) {
		return de(f.semente(), f.textura(), f.preto(), f.umidade());
	}

	/** A pele dos genes (a mesma em qualquer máquina). */
	public static Pele de(long semente, int textura, float preto, float umidade) {
		int base = 1 + Math.floorMod(textura, BASES);
		int umida = umidade < UMIDA_MIN ? 0 : 1 + Math.min(UMIDAS - 1, (int) ((umidade - UMIDA_MIN) / (1.0F - UMIDA_MIN) * UMIDAS));
		float t = TINTA_MIN + (TINTA_MAX - TINTA_MIN) * Math.max(0.0F, Math.min(1.0F, preto));
		long h = Genomas.mistura(semente ^ SAL_PELE);
		float quente = QUENTE + QUENTE_VARIA * (2.0F * unidade(h) - 1.0F);
		return new Pele(base, umida, t * (1.0F + quente), t, t * (1.0F - quente));
	}

	/** Tem a camada úmida (a 2ª passada)? */
	public boolean temUmida() {
		return this.umida > 0;
	}

	/** A tinta da camada úmida (a da base, mais fria), em r, g, b. */
	public float[] tintaUmida() {
		return new float[] {this.r * UMIDA_R, this.g, Math.min(1.0F, this.b * UMIDA_B)};
	}

	private static float unidade(long h) {
		return (h >>> 40) / (float) (1L << 24);
	}
}
