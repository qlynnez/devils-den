package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

/**
 * O envelope do perfil (M4A1c, o metrô): a conta O(n) contra a força bruta (o envelope.py do estudo, portado), e o
 * limitador dentro das faixas e das subidas.
 */
class EnvelopeTest {
	/** As alturas em oitavos de bloco (a subida de 1 em 8 é um passo de 1 oitavo). */
	private static final int PASSOS = 40;

	@Test
	void aEnvoltoriaEIgualAForcaBruta() {
		SplittableRandom r = new SplittableRandom(7);
		int casos = 0;
		int viaveis = 0;
		for (int caso = 0; caso < 3000; caso++) {
			int n = 2 + r.nextInt(14);
			int[] lo = new int[n];
			int[] hi = new int[n];
			int[] sub = new int[n - 1];
			for (int i = 0; i < n; i++) {
				int a = r.nextInt(PASSOS);
				int b = r.nextInt(PASSOS);
				lo[i] = Math.min(a, b);
				hi[i] = Math.max(a, b);
			}
			for (int i = 0; i < n - 1; i++) {
				sub[i] = r.nextInt(4) == 0 ? 0 : 1 + r.nextInt(3);
			}
			// a força bruta: o que se alcança de cada ponta, oitavo por oitavo
			boolean[][] ida = new boolean[n][PASSOS];
			boolean[][] volta = new boolean[n][PASSOS];
			for (int v = lo[0]; v <= hi[0]; v++) {
				ida[0][v] = true;
			}
			for (int i = 1; i < n; i++) {
				for (int v = lo[i]; v <= hi[i]; v++) {
					for (int w = Math.max(0, v - sub[i - 1]); w <= Math.min(PASSOS - 1, v + sub[i - 1]); w++) {
						ida[i][v] |= ida[i - 1][w];
					}
				}
			}
			for (int v = lo[n - 1]; v <= hi[n - 1]; v++) {
				volta[n - 1][v] = true;
			}
			for (int i = n - 2; i >= 0; i--) {
				for (int v = lo[i]; v <= hi[i]; v++) {
					for (int w = Math.max(0, v - sub[i]); w <= Math.min(PASSOS - 1, v + sub[i]); w++) {
						volta[i][v] |= volta[i + 1][w];
					}
				}
			}
			double[] dlo = new double[n];
			double[] dhi = new double[n];
			double[] dsub = new double[n - 1];
			for (int i = 0; i < n; i++) {
				dlo[i] = lo[i] / 8.0;
				dhi[i] = hi[i] / 8.0;
			}
			for (int i = 0; i < n - 1; i++) {
				dsub[i] = sub[i] / 8.0;
			}
			boolean cabe = Envelope.envoltoria(dlo, dhi, dsub);
			boolean cabeNaForca = false;
			for (int v = 0; v < PASSOS; v++) {
				cabeNaForca |= ida[0][v] && volta[0][v];
			}
			assertEquals(cabeNaForca, cabe, "caso " + caso);
			casos++;
			if (!cabe) {
				continue;
			}
			viaveis++;
			for (int i = 0; i < n; i++) {
				int menor = Integer.MAX_VALUE;
				int maior = Integer.MIN_VALUE;
				for (int v = 0; v < PASSOS; v++) {
					if (ida[i][v] && volta[i][v]) {
						menor = Math.min(menor, v);
						maior = Math.max(maior, v);
					}
				}
				assertEquals(menor / 8.0, dlo[i], 1e-9, "o mínimo do ponto " + i + " no caso " + caso);
				assertEquals(maior / 8.0, dhi[i], 1e-9, "o máximo do ponto " + i + " no caso " + caso);
			}
			// o limitador: dentro das faixas e das subidas, para qualquer alvo
			double[] alvo = new double[n];
			for (int i = 0; i < n; i++) {
				alvo[i] = r.nextDouble() * PASSOS / 8.0;
			}
			double[] h = Envelope.limitar(alvo, dlo, dhi, dsub);
			for (int i = 0; i < n; i++) {
				assertTrue(h[i] >= dlo[i] - 1e-9 && h[i] <= dhi[i] + 1e-9, "fora da faixa no caso " + caso);
				if (i > 0) {
					assertTrue(Math.abs(h[i] - h[i - 1]) <= dsub[i - 1] + 1e-9, "subida demais no caso " + caso);
				}
			}
		}
		System.out.printf("[medida] envelope: %d casos, %d viáveis, todos iguais à força bruta%n", casos, viaveis);
		assertTrue(viaveis > 300 && viaveis < casos, "poucos casos de cada tipo: " + viaveis);
	}
}
