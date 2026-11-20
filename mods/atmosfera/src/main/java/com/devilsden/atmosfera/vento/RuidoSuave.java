package com.devilsden.atmosfera.vento;

/**
 * Um ruído suave no tempo, de 0 a 1 (a S2 da Alpha jogável, o pacote 2, 20/11/2026): o que mexe o tom (0,8 a 1,3) e o volume (0 a 0,4)
 * de cada laço do assobio. A modulação é OBRIGATÓRIA: parado, o assobio sozinho repete (a prova do pacote 1: 0,36 nos períodos de 37 e
 * 43 s; mexido, 0,04).
 * <p>
 * Duas oitavas de ruído de valor (os nós sorteados por um hash da semente, a curva de 5º grau entre eles: sem quina), com períodos que não
 * se alinham (o período e 0,381 dele), esticadas em volta do meio para cobrir a faixa. Sem estado: o mesmo instante dá o mesmo valor
 * (a mesma semente, a mesma curva), e o tempo pode pular.
 */
public final class RuidoSuave {
	/** A segunda oitava: 0,381 do período (a razão áurea ao quadrado, que não se alinha com a primeira). */
	static final double SEGUNDA = 0.381966;
	static final double PESO_DA_SEGUNDA = 0.3;
	/**
	 * O esticão em volta de 0,5 (a soma de duas curvas puxa para o meio). Medido em 20/11/2026 (1.200 curvas de 10 min, os períodos de 8
	 * a 20 s): com 1,3, 2% não chegavam abaixo de 0,1 e acima de 0,9; com 1,5, 0,3%, o maior passo por tique 0,024 e ~8% do tempo na
	 * ponta (o assobio some ou fica no tom mais alto por uns segundos).
	 */
	static final double ESTICAO = 1.5;

	private final long semente;
	private final double periodo;

	/** {@code periodoTiques}: a distância entre os nós da 1ª oitava, em tiques. */
	public RuidoSuave(long semente, double periodoTiques) {
		this.semente = semente;
		this.periodo = Math.max(1.0, periodoTiques);
	}

	/** O valor no instante {@code t} (em tiques), de 0 a 1. */
	public double valor(double t) {
		double a = oitava(t / this.periodo, this.semente);
		double b = oitava(t / (this.periodo * SEGUNDA), this.semente ^ 0x5DEECE66DL);
		double v = (1.0 - PESO_DA_SEGUNDA) * a + PESO_DA_SEGUNDA * b;
		v = 0.5 + (v - 0.5) * ESTICAO;
		return Math.max(0.0, Math.min(1.0, v));
	}

	public double periodo() {
		return this.periodo;
	}

	private static double oitava(double x, long semente) {
		double piso = Math.floor(x);
		long i = (long) piso;
		double f = x - piso;
		double s = f * f * f * (f * (f * 6.0 - 15.0) + 10.0);
		double a = no(i, semente);
		double b = no(i + 1, semente);
		return a + (b - a) * s;
	}

	/** O nó {@code i}: um número de 0 a 1 tirado do hash (o SplitMix64) da semente com o índice. */
	static double no(long i, long semente) {
		long z = semente + i * 0x9E3779B97F4A7C15L;
		z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
		z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
		z = z ^ (z >>> 31);
		return (z >>> 11) * 0x1.0p-53;
	}
}
