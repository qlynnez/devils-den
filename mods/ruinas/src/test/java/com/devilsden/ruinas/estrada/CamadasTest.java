package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * As camadas do lastro (M4A1a): a altura vai de 2 em 2 px, como a neve (o LASTRO e o CASCALHO, bloco Camadas, e o NIVEL
 * do TRILHO). Conta pura: o bloco lê daqui a altura das camadas (o formato e a colisão são a mesma caixa de 2n px).
 */
class CamadasTest {
	@Test
	void asCamadasDe2Px() {
		for (int n = 1; n <= 8; n++) {
			assertEquals(2 * n, GeometriaDoTrilho.alturaDasCamadas(n));
		}
		assertEquals(16, GeometriaDoTrilho.alturaDasCamadas(8), "8 camadas: o bloco cheio");
		assertEquals(3, GeometriaDoTrilho.TOPO_DO_TRILHO, 1e-12, "o topo do trilho fica 3 px acima do lastro");
		assertEquals(GeometriaDoTrilho.NIVEIS * GeometriaDoTrilho.CAMADA, 16);
	}

	/** O topo do lastro T (px absolutos) e o (bloco, nível) do trilho: 16·Y + 2n = T, n de 0 a 7, para baixo de zero também. */
	@Test
	void oTopoViraBlocoENivel() {
		for (int t = -64 * 16; t <= 320 * 16; t += 2) {
			int y = GeometriaDoTrilho.blocoDoTopo(t), n = GeometriaDoTrilho.nivelDoTopo(t);
			assertTrue(n >= 0 && n < GeometriaDoTrilho.NIVEIS);
			assertEquals(t, 16 * y + GeometriaDoTrilho.CAMADA * n);
		}
	}

	/** Na rampa de 1 em 40, o topo sobe de 2 em 2 px, um degrau a cada 5 blocos (a laje daria 8 px a cada 20). */
	@Test
	void naRampaODegrauEDe2Px() {
		int anterior = GeometriaDoTrilho.topoEmPx(64), degraus = 0;
		for (int s = 1; s <= 400; s++) {
			int t = GeometriaDoTrilho.topoEmPx(64 + s / 40.0);
			assertTrue(t % 2 == 0);
			assertTrue(t - anterior == 0 || t - anterior == 2, "s " + s);
			if (t != anterior) {
				degraus++;
			}
			anterior = t;
		}
		assertEquals(80, degraus, "400 blocos a 1 em 40 sobem 10 blocos = 160 px = 80 degraus de 2 px, um a cada 5 blocos");
	}
}
