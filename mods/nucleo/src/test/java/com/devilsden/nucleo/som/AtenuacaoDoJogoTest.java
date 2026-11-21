package com.devilsden.nucleo.som;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * A ATENUAÇÃO DO JOGO (a revisão independente, 21/11/2026; a conta da V6 levada ao núcleo para a V5 e a S2): as duas leis do ganho pela
 * distância (o jogo puro e o Sound Physics Remastered, com o fator) e o volume que dá o nível pedido nas duas.
 */
class AtenuacaoDoJogoTest {
	@Test
	void asDuasLeisDoGanho() {
		// o jogo puro: 1 − d/M
		assertEquals(0.5, AtenuacaoDoJogo.ganhoSemSoundPhysics(8.0, 16.0), 1e-9);
		assertEquals(1.0, AtenuacaoDoJogo.ganhoSemSoundPhysics(0.0, 48.0), 1e-9);
		// o Sound Physics: o fator 2·(1 − d/M'), cortado só em 0 (acima de 1 antes de M'/2: o AL_MAX_GAIN corta o produto com o volume;
		// medido no WAV do jogo em 21/11/2026)
		assertEquals(1.5, AtenuacaoDoJogo.ganhoComSoundPhysics(4.0, 16.0, 1.0), 1e-9, "antes de M/2, o fator passa de 1");
		assertEquals(1.0, AtenuacaoDoJogo.ganhoComSoundPhysics(8.0, 16.0, 1.0), 1e-9);
		assertEquals(0.5, AtenuacaoDoJogo.ganhoComSoundPhysics(12.0, 16.0, 1.0), 1e-9);
		assertEquals(0.0, AtenuacaoDoJogo.ganhoComSoundPhysics(20.0, 16.0, 1.0), 1e-9, "além do alcance, nada");
		// em toda distância, +6 dB do jogo puro (o fator, antes do corte do produto)
		for (double d = 1.0; d < 16.0; d += 0.5) {
			double dB = 20 * Math.log10(AtenuacaoDoJogo.ganhoComSoundPhysics(d, 16.0, 1.0) / AtenuacaoDoJogo.ganhoSemSoundPhysics(d, 16.0));
			assertEquals(6.02, dB, 0.01, "a " + d + " blocos");
		}
		// o fator 2: o alcance pela metade
		assertEquals(0.0, AtenuacaoDoJogo.ganhoComSoundPhysics(8.0, 16.0, 2.0), 1e-9);
		assertEquals(1.0, AtenuacaoDoJogo.ganhoComSoundPhysics(4.0, 16.0, 2.0), 1e-9);
	}

	/**
	 * O que o WAV do jogo mediu em 21/11/2026 (a voz a 8, 16, 32 e 64 blocos, com e sem o mod): com a trava no fator sozinho, o volume
	 * saía 1,33 vezes (+2,5 dB) onde o fator passa de 1 (8 blocos no alcance 24, 16 no 48, 32 no 96) e igual onde não passa (64 no 96). Com
	 * a trava no produto, o nível que sai é o pedido nos quatro.
	 */
	@Test
	void oQueOWavMediu() {
		try {
			AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
			double[][] casos = {{8, 24}, {16, 48}, {32, 96}, {64, 96}};
			for (double[] c : casos) {
				double nivel = 0.3;
				float v = AtenuacaoDoJogo.volumePara(nivel, c[0], c[1]);
				assertEquals(nivel, AtenuacaoDoJogo.nivelQueSai(v, c[0], c[1]), 1e-6, "a " + c[0] + " blocos");
				// a trava de antes (o fator cortado em 1 antes do volume): +2,5 dB onde o fator passa de 1
				double fator = AtenuacaoDoJogo.ganhoComSoundPhysics(c[0], c[1], 1.0);
				double vAntes = Math.min(1.0, nivel / Math.min(1.0, fator));
				double dBAntes = 20 * Math.log10(Math.min(1.0, vAntes * fator) / nivel);
				assertEquals(fator > 1.0 ? 2.50 : 0.0, dBAntes, 0.01, "o resto de antes a " + c[0] + " blocos");
			}
		} finally {
			AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
		}
	}

	@Test
	void aChaveEOVolumeParaONivel() {
		try {
			AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
			assertFalse(AtenuacaoDoJogo.comSoundPhysics());
			assertEquals(1.0, AtenuacaoDoJogo.fatorDoSoundPhysics(), 1e-9);
			assertEquals(0.25, AtenuacaoDoJogo.ganhoDoJogo(36.0, 48.0), 1e-9);
			// o nível pedido sai igual nas duas leis (onde o volume não passa de 1)
			for (boolean comMod : new boolean[] {false, true}) {
				AtenuacaoDoJogo.usarSoundPhysics(comMod, 1.0);
				for (double d = 30.0; d < 90.0; d += 1.0) {
					double nivel = 0.15;
					float v = AtenuacaoDoJogo.volumePara(nivel, d, 96.0);
					if (v > 0.0F && v < 0.999F) {
						assertEquals(nivel, v * AtenuacaoDoJogo.ganhoDoJogo(d, 96.0), 1e-6, (comMod ? "com" : "sem") + " o mod, a " + d);
					}
				}
			}
			AtenuacaoDoJogo.usarSoundPhysics(true, 2.0);
			assertTrue(AtenuacaoDoJogo.comSoundPhysics());
			assertEquals(2.0, AtenuacaoDoJogo.fatorDoSoundPhysics(), 1e-9);
			assertEquals(0.0F, AtenuacaoDoJogo.volumePara(0.5, 47.6, 96.0), "o fim do alcance (M' = 48): o toque não sai");
			AtenuacaoDoJogo.usarSoundPhysics(true, -1.0);
			assertEquals(1.0, AtenuacaoDoJogo.fatorDoSoundPhysics(), 1e-9, "o fator inválido vira 1");
		} finally {
			AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
		}
	}
}
