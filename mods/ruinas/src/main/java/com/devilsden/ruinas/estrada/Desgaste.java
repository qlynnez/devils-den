package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O ESTRAGO das rodovias. O dono pediu (04/10/2026) estradas "parcialmente quebradas, com trechos
 * ausentes, sem calçada ou com postes de iluminação danificados", no clima de Mad Max:
 * - TRECHO DESTRUÍDO: em cada 80 blocos, 30% de chance de um pedaço de 5 a 23 blocos sem asfalto
 *   (sobra o aterro, com entulho; na ponte, sobra o buraco e os pilares);
 * - COBERTURA: em cada 56 blocos, 25% de chance de areia, cascalho ou terra cobrindo parte da pista
 *   (até 3/4 dela no meio do pedaço);
 * - BURACOS e BORDA ESFARELADA: manchas pequenas, por ruído;
 * - FAIXA do meio: tracejada (6 pintados, 6 não), e 30% dos traços já se apagaram.
 * Perto dos povoados (80 blocos), a estrada fica inteira.
 *
 * Tudo sai da semente do mundo e da posição (Povoados.dado): o mesmo mundo dá sempre o mesmo estrago,
 * não importa a ordem em que os chunks nascem. ⚑ Os números são proposta, para o dono ajustar.
 */
public final class Desgaste {
	static final double CADA_DESTRUIDO = 80;
	static final double CHANCE_DESTRUIDO = 0.3;
	static final double CADA_COBERTURA = 56;
	static final double CHANCE_COBERTURA = 0.25;
	/** No meio do pedaço coberto, a parte da pista coberta. ⛑ 04/10/2026 — cobrindo tudo, a estrada sumia (foto m3a_de_cima). */
	static final double COBERTURA_MAXIMA = 0.75;
	static final double TRACO = 6;
	static final double FAIXA_APAGADA = 0.3;
	/** Perto do centro de um povoado (até aqui), a estrada fica inteira. */
	static final double INTEIRA_PERTO_DO_POVOADO = 80;

	private final Povoados povoados;

	public Desgaste(Povoados povoados) {
		this.povoados = povoados;
	}

	/** A estrada sumiu nesta estação? (sobra o chão, com entulho) A rua de vila é curta e não some inteira. */
	public boolean destruido(Trecho t, double s) {
		if (t.rua() || s < INTEIRA_PERTO_DO_POVOADO || s > t.comprimento() - INTEIRA_PERTO_DO_POVOADO) {
			return false;
		}
		long k = (long) Math.floor(s / CADA_DESTRUIDO);
		if (this.povoados.dado(t.semente(), k, 11) >= CHANCE_DESTRUIDO) {
			return false;
		}
		double inicio = k * CADA_DESTRUIDO + 8 + this.povoados.dado(t.semente(), k, 12) * 40;
		double fim = inicio + 5 + this.povoados.dado(t.semente(), k, 13) * 18;
		return s >= inicio && s < fim;
	}

	/**
	 * O pedaço destruído da célula k (de CADA_DESTRUIDO blocos) do trecho: {início, fim}, em estações (as
	 * mesmas de 'destruido'), ou null se a célula não tem. A placa de atenção da rodovia fica antes dele.
	 */
	double[] destruidoNaCelula(Trecho t, long k) {
		if (t.rua() || this.povoados.dado(t.semente(), k, 11) >= CHANCE_DESTRUIDO) {
			return null;
		}
		double inicio = Math.max(INTEIRA_PERTO_DO_POVOADO, k * CADA_DESTRUIDO + 8 + this.povoados.dado(t.semente(), k, 12) * 40);
		double fim = Math.min(t.comprimento() - INTEIRA_PERTO_DO_POVOADO,
				k * CADA_DESTRUIDO + 8 + this.povoados.dado(t.semente(), k, 12) * 40 + 5 + this.povoados.dado(t.semente(), k, 13) * 18);
		return fim > inicio ? new double[] {inicio, fim} : null;
	}

	/** Quanto a pista está coberta (de areia, cascalho ou terra) nesta estação: de 0 a 3/4. */
	public double cobertura(Trecho t, double s) {
		if (!t.rua() && (s < INTEIRA_PERTO_DO_POVOADO || s > t.comprimento() - INTEIRA_PERTO_DO_POVOADO)) {
			return 0;
		}
		long k = (long) Math.floor(s / CADA_COBERTURA);
		if (this.povoados.dado(t.semente(), k, 14) >= CHANCE_COBERTURA) {
			return 0;
		}
		double centro = k * CADA_COBERTURA + 10 + this.povoados.dado(t.semente(), k, 15) * 36;
		double meia = 5 + this.povoados.dado(t.semente(), k, 16) * 12;
		return COBERTURA_MAXIMA * Math.max(0, 1 - Math.abs(s - centro) / meia);
	}

	/** Nesta estação, o meio da pista tem faixa pintada? (a rua de vila não tem) */
	public boolean faixa(Trecho t, double s) {
		if (t.rua()) {
			return false;
		}
		long k = (long) Math.floor(s / (2 * TRACO));
		return s - k * 2 * TRACO < TRACO && this.povoados.dado(t.semente(), k, 17) >= FAIXA_APAGADA;
	}

	/** Um buraco no asfalto em (x, z)? Manchas de 1 a 3 blocos em cerca de 3% da pista (medido numa amostra de 1 milhão de colunas, 04/10/2026). */
	public boolean buraco(int x, int z) {
		return this.ruido(x, z, 2.5, 18) < 0.12;
	}

	/**
	 * Ruído suave de 0 a 1 em (x, z), com manchas de cerca de 'escala' blocos; cada 'canal' é um
	 * ruído diferente. Os valores perto de 0 e de 1 são mais raros que os do meio (a mistura de 4
	 * sorteios): abaixo de 0,16 fica cerca de 6% das colunas; abaixo de 0,42, 38%; abaixo de 0,7, 80%.
	 */
	public double ruido(int x, int z, double escala, long canal) {
		double gx = x / escala;
		double gz = z / escala;
		long x0 = (long) Math.floor(gx);
		long z0 = (long) Math.floor(gz);
		double fx = suave(gx - x0);
		double fz = suave(gz - z0);
		double a = this.povoados.dado(x0, z0, canal);
		double b = this.povoados.dado(x0 + 1, z0, canal);
		double c = this.povoados.dado(x0, z0 + 1, canal);
		double d = this.povoados.dado(x0 + 1, z0 + 1, canal);
		return (a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz;
	}

	/** Um número de 0 a 1 que só depende da semente do mundo e dos três números. */
	public double dado(long a, long b, long c) {
		return this.povoados.dado(a, b, c);
	}

	private static double suave(double u) {
		return u * u * (3 - 2 * u);
	}
}
