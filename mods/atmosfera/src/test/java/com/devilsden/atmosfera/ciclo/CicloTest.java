package com.devilsden.atmosfera.ciclo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * O CICLO 50/50 DO TOPO DO NETHER (a etapa 1, 02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 3.1 e 6.1): o
 * pedido do dono, "o dia e a noite ficam, com duração 50/50". O dia é a claridade da tela acima da metade (o getSkyDarken >= 0,6).
 */
class CicloTest {
	@Test
	void oMeioDiaEAMeiaNoiteNaoMudam() {
		assertEquals(0.0, Ciclo.tempoDoDia(6000), 1e-6);
		assertEquals(0.5, Ciclo.tempoDoDia(18000), 1e-6);
	}

	@Test
	void crescenteEPeriodica() {
		// de 6.000 (o meio-dia, tod 0) a 29.999 (o meio-dia seguinte menos 1), o tod sobe de 0 a quase 1 sem voltar
		float antes = -1;
		for (long t = 6000; t < 30000; t++) {
			float tod = Ciclo.tempoDoDia(t);
			assertTrue(tod > antes, "não cresce no tique " + t + ": " + antes + " -> " + tod);
			antes = tod;
		}
		for (long t = -50000; t < 50000; t += 137) {
			assertEquals(Ciclo.tempoDoDia(t), Ciclo.tempoDoDia(t + 24000), 1e-6, "tique " + t);
		}
	}

	@Test
	void metadeClaraMetadeEscura() {
		int claros = 0;
		int primeiro = Integer.MAX_VALUE;
		int ultimo = Integer.MIN_VALUE;
		for (int t = 0; t < 24000; t++) {
			if (Ciclo.claridade(Ciclo.tempoDoDia(t)) >= 0.6F) {
				claros++;
				primeiro = Math.min(primeiro, t);
				ultimo = Math.max(ultimo, t);
			}
		}
		assertTrue(Math.abs(claros - 12000) <= 2, "claros: " + claros);
		assertEquals(0, primeiro, "o claro começa no tique 0");
		assertTrue(ultimo >= 11997 && ultimo <= 12001, "o claro acaba no 11.999 (±2): " + ultimo);
		// hoje (a curva do jogo): 52% (de 23.758 a 12.242)
		int hoje = 0;
		for (int t = 0; t < 24000; t++) {
			if (Ciclo.claridade(Ciclo.tempoDoDiaDoJogo(t)) >= 0.6F) {
				hoje++;
			}
		}
		assertTrue(Math.abs(hoje - 12485) <= 5, "hoje: " + hoje);
	}

	@Test
	void aCamaNaoRepeteEOIsDay() {
		assertTrue(Ciclo.ehDia(Ciclo.tempoDoDia(0)), "no tique 0 (onde a cama acorda) já é dia");
		int dias = 0;
		for (int t = 0; t < 24000; t++) {
			if (Ciclo.ehDia(Ciclo.tempoDoDia(t))) {
				dias++;
			}
		}
		assertTrue(Math.abs(dias - 12625) <= 2, "isDay: " + dias);
	}

	@Test
	void aTabelaDaEspecificacao() {
		long[] tiques = {0, 1000, 6000, 11700, 11800, 12000, 12600, 13000, 13200, 18000, 22500, 23000, 23459, 23800};
		double[] claridade = {0.600, 0.994, 1.000, 0.723, 0.682, 0.600, 0.347, 0.200, 0.200, 0.200, 0.200, 0.200, 0.372, 0.517};
		int[] luz = {13, 15, 15, 15, 14, 13, 10, 7, 6, 4, 4, 7, 10, 12};
		for (int i = 0; i < tiques.length; i++) {
			float tod = Ciclo.tempoDoDia(tiques[i]);
			assertEquals(claridade[i], Ciclo.claridade(tod), 0.005, "claridade no tique " + tiques[i]);
			assertEquals(luz[i], Ciclo.luzDoCeu(tod), "luz no tique " + tiques[i]);
		}
	}
}
