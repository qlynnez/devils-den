package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;

/**
 * OS NÚMEROS DA CAÇA DE UMA CRIATURA (a V4, pacote 1; a {@code lista-v4p1.md}, M-02, M-08, M-09, M-11): o que a semente decide sobre o jeito
 * dela caçar. Conta pura, a mesma para a mesma semente em qualquer máquina, testada sem o jogo ({@code NumerosDaCacaTest}, 10.000
 * sementes). Os tempos de cada acontecimento (o aviso, o bote, o recuo, a imunidade, o atordoado) se sorteiam na hora, no {@link Caca}.
 * <p>
 * A VELOCIDADE: a do jogo cresce com o quadrado do atributo (blocos/s ≈ 43,2 × s², {@code Mob.java:500-503}, {@code LivingEntity.java:2546};
 * a pesquisa do terror, §1.4). A caça vai de 5,0 a 5,8 blocos/s pela velocidade do genoma (a corrida do jogador é 5,612); a corredora no
 * teto, a paciente no piso. As metas pedem o modificador da navegação pela conta {@link #modificador(double, double)}.
 * <p>
 * Os sais da faixa da V4, pacote 1 ({@code 0xA1FA_0400L} a {@code 0xA1FA_047FL}, o {@code SaisTest}).
 *
 * @param jeito            o temperamento (provisório pela semente até a V2)
 * @param golpe            o dano do golpe, de 3 a 6 (a armadura conta)
 * @param memoria          os tiques sem perceber o alvo até perdê-lo (de 120 a 240: 6 a 12 s; a corredora, 120)
 * @param distanciaDePerder a que distância ela o perde (de 20 a 32 blocos)
 * @param presenca         os tiques à vista a menos de 12 blocos que viram o bote pelo flanco (de 400 a 800: 20 a 40 s)
 * @param caca             a velocidade da caça, em blocos/s (de 5,0 a 5,8)
 * @param freioNaLuz       quanto a luz de bloco ≥ 8 a freia (de 0,30 a 0,50)
 * @param bote             a velocidade do bote, em blocos/s (de 7,0 a 7,5)
 * @param busca            a velocidade da busca, em blocos/s (de 3,5 a 4,0)
 * @param rondar           a velocidade de rondar, em blocos/s (de 2,5 a 3,0)
 */
public record NumerosDaCaca(JeitoDaCaca jeito, float golpe, int memoria, double distanciaDePerder, int presenca, double caca, double freioNaLuz,
		double bote, double busca, double rondar) {
	static final long SAL_GOLPE = 0xA1FA_0401L;
	static final long SAL_MEMORIA = 0xA1FA_0402L;
	static final long SAL_PERDER = 0xA1FA_0403L;
	static final long SAL_PRESENCA = 0xA1FA_0404L;
	static final long SAL_FREIO = 0xA1FA_0405L;
	static final long SAL_BOTE = 0xA1FA_0406L;
	static final long SAL_PASSOS = 0xA1FA_0407L;

	public static final float GOLPE_MIN = 3.0F;
	public static final float GOLPE_MAX = 6.0F;
	public static final int MEMORIA_MIN = 120;
	public static final int MEMORIA_MAX = 240;
	public static final double PERDER_MIN = 20.0;
	public static final double PERDER_MAX = 32.0;
	public static final int PRESENCA_MIN = 400;
	public static final int PRESENCA_MAX = 800;
	public static final double CACA_MIN = 5.0;
	public static final double CACA_MAX = 5.8;
	public static final double FREIO_MIN = 0.30;
	public static final double FREIO_MAX = 0.50;
	public static final double BOTE_MIN = 7.0;
	public static final double BOTE_MAX = 7.5;
	public static final double BUSCA_MIN = 3.5;
	public static final double BUSCA_MAX = 4.0;
	public static final double RONDAR_MIN = 2.5;
	public static final double RONDAR_MAX = 3.0;
	/** A conta da velocidade do jogo: blocos/s ≈ 43,2 × s² (no chão comum, em regime). */
	public static final double BLOCOS_POR_S2 = 43.2;

	/** Os números da criatura deste genoma (o jeito provisório pela semente). */
	public static NumerosDaCaca de(Genoma genoma) {
		long s = genoma.semente();
		JeitoDaCaca jeito = JeitoDaCaca.daSemente(s);
		float golpe = (float) faixa(s, SAL_GOLPE, GOLPE_MIN, GOLPE_MAX);
		int memoria = jeito == JeitoDaCaca.CORREDORA ? MEMORIA_MIN : (int) Math.round(faixa(s, SAL_MEMORIA, MEMORIA_MIN, MEMORIA_MAX));
		double perder = faixa(s, SAL_PERDER, PERDER_MIN, PERDER_MAX);
		int presenca = (int) Math.round(faixa(s, SAL_PRESENCA, PRESENCA_MIN, PRESENCA_MAX));
		double fracao = (genoma.velocidade() - Genomas.VELOCIDADE_MIN) / (double) (Genomas.VELOCIDADE_MAX - Genomas.VELOCIDADE_MIN);
		fracao = Math.max(0.0, Math.min(1.0, fracao));
		double caca = switch (jeito) {
			case CORREDORA -> CACA_MAX;
			case PACIENTE -> CACA_MIN;
			default -> CACA_MIN + (CACA_MAX - CACA_MIN) * fracao;
		};
		double freio = faixa(s, SAL_FREIO, FREIO_MIN, FREIO_MAX);
		double bote = faixa(s, SAL_BOTE, BOTE_MIN, BOTE_MAX);
		double busca = faixa(s, SAL_PASSOS, BUSCA_MIN, BUSCA_MAX);
		double rondar = faixa(Genomas.mistura(s ^ SAL_PASSOS), SAL_PASSOS, RONDAR_MIN, RONDAR_MAX);
		return new NumerosDaCaca(jeito, golpe, memoria, perder, presenca, caca, freio, bote, busca, rondar);
	}

	/** Um número em [min, max] da semente e do sal. */
	static double faixa(long semente, long sal, double min, double max) {
		long h = Genomas.mistura(semente ^ sal);
		double u = (h >>> 11) / (double) (1L << 53);
		return min + (max - min) * u;
	}

	/** O atributo × modificador (o s da conta) que dá esta velocidade em blocos/s. */
	public static double atributoPara(double blocosPorSegundo) {
		return Math.sqrt(Math.max(0.0, blocosPorSegundo) / BLOCOS_POR_S2);
	}

	/** O modificador da navegação para andar a {@code blocosPorSegundo} com o atributo de velocidade {@code atributo} (o valor de agora). */
	public static double modificador(double blocosPorSegundo, double atributo) {
		return atributo <= 1.0E-6 ? 1.0 : atributoPara(blocosPorSegundo) / atributo;
	}

	/** A velocidade da caça com a luz: na luz de bloco ≥ 8 nos pés dela, freada pelo {@link #freioNaLuz}. */
	public double cacaNaLuz(boolean claro) {
		return claro ? this.caca * (1.0 - this.freioNaLuz) : this.caca;
	}
}
