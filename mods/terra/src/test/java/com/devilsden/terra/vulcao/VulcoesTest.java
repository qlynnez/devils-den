package com.devilsden.terra.vulcao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A geometria dos vulcões confere com o pedido do dono (03/10/2026). */
class VulcoesTest {
	private static final long SAL = 0x5EED_2026_1003L;

	@Test
	void mesmoSalDaOMesmoVulcao() {
		assertEquals(Vulcoes.centroDaCelula(SAL, 3, -7), Vulcoes.centroDaCelula(SAL, 3, -7));
		assertNotEquals(Vulcoes.centroDaCelula(SAL, 3, -7), Vulcoes.centroDaCelula(SAL + 1, 3, -7));
	}

	@Test
	void oCentroFicaLongeDaBordaDoQuadrado() {
		for (int cx = -20; cx <= 20; cx++) {
			for (int cz = -20; cz <= 20; cz++) {
				Vulcoes.Centro c = Vulcoes.centroDaCelula(SAL, cx, cz);
				int lx = c.x() - cx * Vulcoes.CELULA;
				int lz = c.z() - cz * Vulcoes.CELULA;
				assertTrue(lx >= Vulcoes.MARGEM && lx < Vulcoes.CELULA - Vulcoes.MARGEM, "x fora: " + lx);
				assertTrue(lz >= Vulcoes.MARGEM && lz < Vulcoes.CELULA - Vulcoes.MARGEM, "z fora: " + lz);
				assertEquals(c, Vulcoes.centro(SAL, c.x(), c.z()));
			}
		}
	}

	@Test
	void aRegiaoTemCercaDeUmQuilometroENuncaSaiDoQuadrado() {
		for (int cx = 0; cx < 30; cx++) {
			Vulcoes.Centro c = Vulcoes.centroDaCelula(SAL, cx, 5);
			for (int i = 0; i < 360; i++) {
				double r = Vulcoes.raioDaRegiao(c, Math.toRadians(i));
				assertTrue(r >= 455 && r <= 580, "raio " + r);
				assertTrue(r < Vulcoes.MARGEM, "a região sairia do quadrado");
				assertTrue(r > Vulcoes.RAIO_CONE + 100, "o cone encostaria na borda da região");
			}
		}
	}

	@Test
	void ocupaCercaDeCincoPorCentoDoMapa() {
		int dentro = 0;
		int total = 0;
		for (int x = 0; x < 8 * Vulcoes.CELULA; x += 16) {
			for (int z = 0; z < 8 * Vulcoes.CELULA; z += 16) {
				total++;
				if (Vulcoes.naRegiao(SAL, x, z)) {
					dentro++;
				}
			}
		}
		double parte = (double) dentro / total;
		assertTrue(parte > 0.045 && parte < 0.056, "parte vulcânica: " + parte);
	}

	@Test
	void oConeTemCemBlocosNoTopoEDesceAteOChao() {
		assertEquals(100.0, Vulcoes.alturaDoCone(0), 1e-9);
		assertEquals(100.0, Vulcoes.alturaDoCone(Vulcoes.RAIO_TOPO), 1e-9);
		assertEquals(0.0, Vulcoes.alturaDoCone(Vulcoes.RAIO_CONE), 1e-9);
		double antes = Double.MAX_VALUE;
		for (double d = 0; d <= Vulcoes.RAIO_CONE + 50; d += 1) {
			double h = Vulcoes.alturaDoCone(d);
			assertTrue(h <= antes, "o cone voltou a subir em " + d);
			antes = h;
		}
		// côncavo: na metade do caminho, bem abaixo da metade da altura
		assertTrue(Vulcoes.alturaDoCone((Vulcoes.RAIO_TOPO + Vulcoes.RAIO_CONE) / 2) < 40);
	}

	@Test
	void oMaisPertoEhODoProprioQuadradoPertoDoCentro() {
		Vulcoes.Centro c = Vulcoes.centroDaCelula(SAL, -2, 4);
		assertEquals(c, Vulcoes.maisPerto(SAL, c.x() + 30, c.z() - 50));
	}
}
