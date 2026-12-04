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
		assertEquals(0.28F, ExpressaoDoPiglin.mandibula(Estado.PANICO, 0.1F, 0F, 0F), 1e-6);
		assertEquals(0.50F, ExpressaoDoPiglin.mandibula(Estado.PANICO, 0.1F, 0.6F, 0F), 1e-6);
		for (float t = 0; t < 400; t += 0.37F) {
			float c = ExpressaoDoPiglin.mandibula(Estado.CALMO, 0.2F, 0F, t);
			float a = ExpressaoDoPiglin.mandibula(Estado.AGRESSIVO, 0.2F, 0F, t);
			float p = ExpressaoDoPiglin.mandibula(Estado.PANICO, 0.2F, 0F, t);
			assertTrue(c >= 0F && c <= 0.23F + 1e-6);
			assertTrue(a >= 0.56F - 1e-6 && a <= ExpressaoDoPiglin.MANDIBULA_MAX);
			assertTrue(p >= 0.18F - 1e-6 && p <= 0.38F + 1e-6);
			// o agressivo sempre mais aberto que o calmo por >= 0,3 rad (a crítica: as expressões quase iguais)
			assertTrue(a - c >= 0.3F);
		}
		assertEquals(0.45F, ExpressaoDoPiglin.sobrancelha(Estado.AGRESSIVO, 0.1F), 1e-6);
		assertEquals(-0.25F, ExpressaoDoPiglin.sobrancelha(Estado.PANICO, 0.1F), 1e-6);
		assertEquals(ExpressaoDoPiglin.SOBRANCELHA_MAX, ExpressaoDoPiglin.sobrancelha(Estado.AGRESSIVO, 0.6F), 1e-6);
		assertEquals(0F, ExpressaoDoPiglin.torcao(Estado.AGRESSIVO, 0.12F));
		assertEquals(-ExpressaoDoPiglin.TORCAO_PANICO, ExpressaoDoPiglin.torcao(Estado.PANICO, -0.12F));
		assertEquals(ExpressaoDoPiglin.TORCAO_PANICO, ExpressaoDoPiglin.torcao(Estado.PANICO, 0F));
	}

	/**
	 * A sobrancelha nunca passa do contorno da cabeça (a crítica de arte, 03/12/2026): os 4 cantos da caixa da esquerda (x de 0 a 4, y de
	 * −0,5 a 0,5 em volta do pivô (1, −6 + a altura)), girados pelo {@code zRot = −ângulo} em todo estado e em toda base do indivíduo (−0,15 a
	 * +0,25), ficam com o x ≤ 5,05 (a lateral da cabeça) e o y ≥ −8,05 (o alto); a da direita é o espelho.
	 */
	@Test
	void aSobrancelhaNaoPassaDaCabeca() {
		for (Estado e : Estado.values()) {
			for (float base = -0.15F; base <= 0.25F + 1e-6; base += 0.01F) {
				float ang = -ExpressaoDoPiglin.sobrancelha(e, base);
				float py = -6F + ExpressaoDoPiglin.alturaDaSobrancelha(e);
				for (float[] c : new float[][] {{0F, -0.5F}, {4F, -0.5F}, {0F, 0.5F}, {4F, 0.5F}}) {
					double x = 1F + c[0] * Math.cos(ang) - c[1] * Math.sin(ang);
					double y = py + c[0] * Math.sin(ang) + c[1] * Math.cos(ang);
					assertTrue(x <= 5.05, e + " base " + base + " x " + x);
					assertTrue(y >= -8.05, e + " base " + base + " y " + y);
				}
			}
		}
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
