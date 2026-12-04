package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.nether.aparencia.ExpressaoDoPiglin;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoPiglin.Estado;
import com.devilsden.terra.NoiteDoNether;

import org.junit.jupiter.api.Test;

/** As expressões do piglin (a especificação 06, seção 4.1; as correções 6 e 7 dos críticos). */
class ExpressaoDoPiglinTest {
	/** 3 hashes com a rampa 0, 150 e 299 (o floorMod por 300). */
	static final int[] HASHES = {300, 150, 299};

	@Test
	void oPanicoEhAContaDoServidor() {
		for (int h : HASHES) {
			int rampa = NoiteDoNether.rampa(h);
			int saida = NoiteDoNether.saida(h);
			assertFalse(ExpressaoDoPiglin.panico(h, 12_000 + rampa - 1, true));
			assertTrue(ExpressaoDoPiglin.panico(h, 12_000 + rampa, true));
			assertTrue(ExpressaoDoPiglin.panico(h, 23_460 + saida - 1, true));
			assertFalse(ExpressaoDoPiglin.panico(h, 23_460 + saida, true));
			// o dia seguinte e o relógio negativo: pelo módulo
			assertTrue(ExpressaoDoPiglin.panico(h, 24_000 * 3 + 12_000 + rampa, true));
			assertEquals(NoiteDoNether.emPanico(h, -24_000 + 13_000), ExpressaoDoPiglin.panico(h, -24_000 + 13_000, true));
			// fora do ermo, nunca
			assertFalse(ExpressaoDoPiglin.panico(h, 18_000, false));
		}
	}

	@Test
	void aAgressaoVenceOPanico() {
		assertEquals(Estado.AGRESSIVO, ExpressaoDoPiglin.estado(true, false, true));
		assertEquals(Estado.AGRESSIVO, ExpressaoDoPiglin.estado(false, true, true));
		assertEquals(Estado.PANICO, ExpressaoDoPiglin.estado(false, false, true));
		assertEquals(Estado.CALMO, ExpressaoDoPiglin.estado(false, false, false));
	}

	@Test
	void osAngulos() {
		assertEquals(0.35F, ExpressaoDoPiglin.mandibula(Estado.PANICO, 0.1F, 0F, 0F), 1e-6);
		assertEquals(0.45F, ExpressaoDoPiglin.mandibula(Estado.PANICO, 0.1F, 0.6F, 0F), 1e-6);
		for (float t = 0; t < 400; t += 0.37F) {
			float c = ExpressaoDoPiglin.mandibula(Estado.CALMO, 0.2F, 0F, t);
			float a = ExpressaoDoPiglin.mandibula(Estado.AGRESSIVO, 0.2F, 0F, t);
			assertTrue(c >= 0F && c <= 0.23F + 1e-6);
			assertTrue(a >= 0.40F - 1e-6 && a <= ExpressaoDoPiglin.MANDIBULA_MAX);
		}
		assertEquals(0.40F, ExpressaoDoPiglin.sobrancelha(Estado.AGRESSIVO, 0.1F), 1e-6);
		assertEquals(-0.25F, ExpressaoDoPiglin.sobrancelha(Estado.PANICO, 0.1F), 1e-6);
		assertEquals(ExpressaoDoPiglin.SOBRANCELHA_MAX, ExpressaoDoPiglin.sobrancelha(Estado.AGRESSIVO, 0.6F), 1e-6);
	}

	/** A suavização chega a 95% em 6 tiques, com 10 ou com 240 quadros por segundo. */
	@Test
	void aSuavizacaoPeloTempo() {
		for (int qps : new int[] {10, 60, 240}) {
			ExpressaoDoPiglin.Suave s = new ExpressaoDoPiglin.Suave();
			s.seguir(0F, 0F, 0F, 100F);
			float passo = 20F / qps;
			float t = 100F;
			while (t < 106F - 1e-4) {
				t += passo;
				s.seguir(1F, 1F, 1F, t);
			}
			assertEquals(0.95F, s.mandibula, 0.01F, "qps " + qps);
		}
	}
}
