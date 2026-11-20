package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A exposição: fora, a cama; dentro, a gêmea abafada; na porta, metade de cada (a potência igual); no fundo, o vento some. */
class ExposicaoTest {
	static final int N = Exposicao.DIRECOES;

	@Test
	void aoArLivre() {
		assertEquals(1F, Exposicao.exposicao(true, 0, Float.POSITIVE_INFINITY), 1e-6);
		assertEquals(1F, Exposicao.nivel(true, 0, Float.POSITIVE_INFINITY, 0), 1e-6);
	}

	@Test
	void fechado() {
		assertEquals(0F, Exposicao.exposicao(false, 0, Float.POSITIVE_INFINITY), 1e-6);
		assertEquals(0.5F, Exposicao.nivel(false, 0, Float.POSITIVE_INFINITY, 2), 1e-6, "a casa fechada: o vento abafado pela metade");
		assertEquals(0F, Exposicao.nivel(false, 0, Float.POSITIVE_INFINITY, 16), 1e-6, "a caverna funda: o vento some");
		assertTrue(Exposicao.nivel(false, 0, Float.POSITIVE_INFINITY, 9) < 0.5F);
	}

	@Test
	void naPortaMetadeDeCada() {
		// a porta: a 1 bloco, com 12 a 16 das 32 direções abertas (o meio plano de fora)
		for (int abertas = N * 3 / 8; abertas <= N / 2; abertas++) {
			float e = Exposicao.exposicao(false, abertas, 1F);
			assertTrue(e >= 0.4F && e <= 0.6F, abertas + " abertas: e = " + e);
		}
		assertEquals(1F, Exposicao.nivel(false, N / 2, 1F, 3), 1e-6);
	}

	@Test
	void caiComADistanciaESobeComAsAbertas() {
		float antes = 2F;
		for (int d = 1; d <= Exposicao.ALCANCE; d++) {
			float e = Exposicao.exposicao(false, 4, d);
			assertTrue(e < antes, "a exposição não caiu com a distância em " + d);
			antes = e;
			float a = Exposicao.nivel(false, 4, d, 3);
			assertTrue(a >= 0.4F - 1e-6 && a <= 1F, "o nível " + a + " em " + d);
		}
		antes = -1F;
		for (int n = 1; n <= N; n++) {
			float e = Exposicao.exposicao(false, n, 3F);
			assertTrue(e >= antes, "a exposição caiu com mais abertas em " + n);
			antes = e;
		}
		assertTrue(Exposicao.exposicao(false, 2, 3F) < 0.25F, "a sala com uma janela aberta a 3 blocos: quase toda gêmea");
	}

	@Test
	void aPotenciaIgual() {
		for (float e = 0F; e <= 1.0001F; e += 0.05F) {
			float f = Exposicao.cama(e);
			float d = Exposicao.gemea(e);
			assertEquals(1.0, f * f + d * d, 1e-5, "a potência em e = " + e);
		}
		assertEquals(0F, Exposicao.gemea(1F), 1e-6);
		assertEquals(0F, Exposicao.cama(0F), 1e-6);
	}
}
