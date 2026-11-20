package com.devilsden.dev.roteiro;

import java.util.Arrays;

/**
 * A conta do passo {@code medir_fps} (a E1 da Alpha, 19/11/2026): de uma lista de tempos de quadro, em nanossegundos, a mediana, o p95, o
 * p99, o 1% mais lento e o pior quadro.
 * <ul>
 * <li>a mediana: o quadro do meio (com número par, a média dos dois do meio);</li>
 * <li>o p95 e o p99: o percentil pelo posto mais perto (o menor quadro que deixa P% dos quadros abaixo dele ou iguais);</li>
 * <li>o 1% mais lento: a MÉDIA do 1% de quadros mais demorados (pelo menos um), e o FPS dela ("o FPS do 1% mais lento");</li>
 * <li>o FPS médio: os quadros pelo tempo somado.</li>
 * </ul>
 * Lógica pura, sem Minecraft: testada pelo {@code RoteiroTest}.
 */
public final class Quadros {
	private Quadros() {
	}

	/** O resumo de uma medida. Os tempos em milissegundos; {@code quadros} 0 é a medida vazia (um defeito: o executor escreve ERRO). */
	public record Resumo(int quadros, double segundos, double fpsMedio, double medianaMs, double p95Ms, double p99Ms, double lento1Ms,
			double fpsLento1, double piorMs) {
		public boolean vazio() {
			return this.quadros == 0;
		}
	}

	/** O resumo dos {@code n} primeiros tempos (em ns) de {@code nanos}; o vetor não muda. */
	public static Resumo resumir(long[] nanos, int n) {
		if (n <= 0) {
			return new Resumo(0, 0, 0, 0, 0, 0, 0, 0, 0);
		}
		long[] o = Arrays.copyOf(nanos, n);
		Arrays.sort(o);
		long soma = 0;
		for (long t : o) {
			soma += t;
		}
		double segundos = soma / 1e9;
		double mediana = n % 2 == 1 ? o[n / 2] : (o[n / 2 - 1] + o[n / 2]) / 2.0;
		int lentos = Math.max(1, (n + 99) / 100);
		long somaLentos = 0;
		for (int i = n - lentos; i < n; i++) {
			somaLentos += o[i];
		}
		double lento1 = somaLentos / (double) lentos;
		return new Resumo(n, segundos, soma > 0 ? n / segundos : 0, ms(mediana), ms(posto(o, 95)), ms(posto(o, 99)), ms(lento1),
				lento1 > 0 ? 1e9 / lento1 : 0, ms(o[n - 1]));
	}

	/** O percentil P pelo posto mais perto, num vetor já ordenado. */
	static long posto(long[] ordenados, int p) {
		int i = (int) ((p * (long) ordenados.length + 99) / 100) - 1;
		return ordenados[Math.max(0, Math.min(ordenados.length - 1, i))];
	}

	private static double ms(double nanos) {
		return nanos / 1e6;
	}
}
