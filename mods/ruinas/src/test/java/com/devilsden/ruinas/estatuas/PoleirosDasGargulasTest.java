package com.devilsden.ruinas.estatuas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

import org.junit.jupiter.api.Test;

/**
 * ONDE FICAM AS GÁRGULAS, a conta pura (a especificação 08, seções 7.2 e 9.1, com a correção B3; a frente novo-gargula, 04/12/2026): as
 * chances por tipo com ±1,5 ponto; nada no prédio arruinado nem nos tipos de fora; de 1 a 2 (a igreja, até 3); a coluna pelo Volume, nunca o
 * canto do lote, sempre no telhado; a faixa da busca do topo + 1 ao piso + 4; o giro para fora com ±15°; o degrau da torre escalonada; o
 * mesmo prédio, os mesmos pontos.
 */
class PoleirosDasGargulasTest {
	static Predio predio(Predio.Tipo tipo, double estado, long semente, int w, int d) {
		return new Predio(tipo, 100, 200, 100 + w - 1, 200 + d - 1, 3, 64, Predio.Estilo.CONCRETO, Predio.Frente.SUL, estado, semente);
	}

	/** Um prédio-caixa: o miolo de 1 a w−2 × 1 a d−2 (o quintal em volta, como no lote de verdade), alto de {@code altura}. */
	static Volume caixa(int w, int d, int altura) {
		Volume v = new Volume(w, altura + 4, d);
		for (int x = 1; x < w - 1; x++) {
			for (int z = 1; z < d - 1; z++) {
				v.por(x, 0, z, Peca.PISO);
				for (int y = 1; y <= altura; y++) {
					if (x == 1 || z == 1 || x == w - 2 || z == d - 2 || y == altura) {
						v.por(x, y, z, Peca.PAREDE);
					}
				}
			}
		}
		return v;
	}

	@Test
	void asChancesPorTipo() {
		Random r = new Random(20261204);
		int n = 40_000;
		for (Predio.Tipo t : Predio.Tipo.values()) {
			double esperada = PoleirosDasGargulas.chance(t);
			int sim = 0;
			for (int i = 0; i < n; i++) {
				sim += PoleirosDasGargulas.sorteado(predio(t, 0.8, r.nextLong(), 12, 12)) ? 1 : 0;
			}
			assertEquals(esperada, sim / (double) n, 0.015, t.name());
		}
		assertEquals(0.70, PoleirosDasGargulas.chance(Predio.Tipo.IGREJA));
		assertEquals(0.30, PoleirosDasGargulas.chance(Predio.Tipo.TORRE));
		assertEquals(0.25, PoleirosDasGargulas.chance(Predio.Tipo.EDIFICIO));
		assertEquals(0.20, PoleirosDasGargulas.chance(Predio.Tipo.BANCO));
		assertEquals(0.10, PoleirosDasGargulas.chance(Predio.Tipo.SOBRADO));
		assertEquals(0.0, PoleirosDasGargulas.chance(Predio.Tipo.CASA));
	}

	@Test
	void nadaNoArruinado() {
		Volume v = caixa(12, 12, 12);
		for (long s = 0; s < 2000; s++) {
			Predio p = predio(Predio.Tipo.IGREJA, 0.39, s, 12, 12);
			assertFalse(PoleirosDasGargulas.podeTer(p));
			assertTrue(PoleirosDasGargulas.pontos(p, v).isEmpty());
		}
	}

	@Test
	void osPontosNoTelhado() {
		int w = 14, d = 11, alto = 13;
		Volume v = caixa(w, d, alto);
		int comPontos = 0, max = 0;
		for (Predio.Tipo t : new Predio.Tipo[] {Predio.Tipo.IGREJA, Predio.Tipo.TORRE, Predio.Tipo.SOBRADO}) {
			for (long s = 0; s < 5000; s++) {
				Predio p = predio(t, 0.9, s * 7919L, w, d);
				List<PontoDeEstatua> pts = PoleirosDasGargulas.pontos(p, v);
				assertEquals(pts, PoleirosDasGargulas.pontos(p, v), "o mesmo prédio, os mesmos pontos");
				assertTrue(pts.size() <= (t == Predio.Tipo.IGREJA ? 3 : 2), t + ": " + pts.size());
				if (!pts.isEmpty()) {
					comPontos++;
				}
				max = Math.max(max, pts.size());
				for (PontoDeEstatua q : pts) {
					int lx = q.x() - p.x0(), lz = q.z() - p.z0();
					assertFalse(PoleirosDasGargulas.canteDoLote(lx, lz, w, d), "o canto do lote");
					assertEquals(alto, PoleirosDasGargulas.altura(v, lx, lz), "fora do telhado: " + lx + "," + lz);
					assertEquals(p.piso() + PoleirosDasGargulas.ACIMA_DO_PISO, q.yDe());
					assertEquals(p.piso() + alto + 1, q.yAte());
					// a borda: um vizinho mais baixo (ela olha a rua)
					boolean borda = false;
					for (int[] k : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
						borda |= PoleirosDasGargulas.altura(v, lx + k[0], lz + k[1]) < alto;
					}
					assertTrue(borda, "não está na borda: " + lx + "," + lz);
					// o giro para fora: o olhar (−sen, cos) aponta do centro para a coluna, com ±15° (e a folga da quina)
					double cx = (w - 1) / 2.0, cz = (d - 1) / 2.0;
					double fora = Math.toDegrees(Math.atan2(-(lx - cx), lz - cz));
					double dif = Math.abs(((q.giro() - fora) % 360 + 540) % 360 - 180);
					assertTrue(dif <= PoleirosDasGargulas.GIRO_SORTEADO + 1e-3, "o giro: " + dif);
				}
			}
		}
		assertTrue(comPontos > 3000);
		assertEquals(3, max);
	}

	@Test
	void oDegrauDaTorreEscalonada() {
		// a base 14 x 14 alta de 8 e a torre de cima, 6 x 6 no meio, alta de 20: o terraço do degrau
		int w = 14, d = 14;
		Volume v = caixa(w, d, 8);
		Volume alto = new Volume(w, 24, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				for (int y = 0; y < 12; y++) {
					alto.por(x, y, z, v.em(x, y, z));
				}
				if (x >= 4 && x <= 9 && z >= 4 && z <= 9) {
					for (int y = 9; y <= 20; y++) {
						alto.por(x, y, z, Peca.PAREDE);
					}
				}
			}
		}
		int[][] h = new int[w][d];
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				h[x][z] = PoleirosDasGargulas.altura(alto, x, z);
			}
		}
		int[] c = PoleirosDasGargulas.degrau(h, 20, new java.util.SplittableRandom(1));
		assertTrue(c != null);
		assertEquals(8, h[c[0]][c[1]]);
		int noDegrau = 0, total = 0;
		for (long s = 0; s < 4000; s++) {
			for (PontoDeEstatua q : PoleirosDasGargulas.pontos(predio(Predio.Tipo.TORRE, 1.0, s, w, d), alto)) {
				total++;
				noDegrau += PoleirosDasGargulas.altura(alto, q.x() - 100, q.z() - 200) == 8 ? 1 : 0;
			}
		}
		// o degrau é 20% dos sorteios; os cantos e os meios pegam a torre (a coluna mais alta) e repetem mais (a coluna repetida sai): entre
		// os pontos que ficam, o degrau sobe um pouco acima dos 20%
		double f = noDegrau / (double) total;
		assertTrue(f >= 0.16 && f <= 0.32, "no degrau: " + f);
	}
}
