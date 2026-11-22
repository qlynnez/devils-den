package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.VolumeDoDiretor;
import com.devilsden.nucleo.som.AtenuacaoDoJogo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * O VOLUME DOS SONS DO DIRETOR com e sem o Sound Physics Remastered (a V5, o pedido do integrador, 21/11/2026; a V6 achou: o mod subia os
 * sons do diretor 6 dB além de ~9 blocos). O volume que o diretor manda dá, a 16 a 40 blocos (e no resto do alcance), o MESMO nível com e
 * sem o mod: o nível do desenho no jogo puro. A lei do jogo é a do núcleo ({@code AtenuacaoDoJogo}). E os sinais do mundo (o integrador,
 * 21/11/2026): o sussurro de cada toque chega no ouvido, a 16 a 64 blocos, no nível escolhido, com e sem o mod.
 */
class VolumeDoDiretorTest {
	/** Os volumes do desenho (no jogo puro): o som longe dos sinais, o aviso, o chamado, o presságio. */
	static final float[] VOLUMES = { 2.5F, 3.0F, 3.5F, 4.0F };
	/** O fator do Sound Physics (o {@code attenuation_factor}: o mod aceita de 0,1 a 1, e 1 é o padrão do pack). */
	static final double[] FATORES = { 1.0, 0.75, 0.5, 0.1 };

	@AfterEach
	void desliga() {
		AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
	}

	/**
	 * O nível que SAI do toque com o volume {@code v} na distância, pela conta do núcleo, de fora do {@code VolumeDoDiretor}: o canal em
	 * min(v, 1), o alcance em max(v, 1) × 16 e o produto pelo fator da distância cortado em 1 (o {@code nivelQueSai}; a medida do WAV da V6,
	 * 21/11/2026: com o Sound Physics, o fator passa de 1 antes da metade do alcance).
	 */
	static double queSai(float v, double d) {
		return AtenuacaoDoJogo.nivelQueSai(Math.min(v, 1.0), d, Math.max(v, 1.0) * VolumeDoDiretor.ATENUACAO);
	}

	@Test
	void oVolumePedidoDaOMesmoNivelComESemOSoundPhysics() {
		for (float v0 : VOLUMES) {
			double alcance = v0 * VolumeDoDiretor.ATENUACAO;
			// de perto até além do alcance do desenho (lá, o nível 0: mudo com e sem o mod)
			for (double d = 1.0; d < 1.6 * alcance; d += 0.5) {
				AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
				double alvo = VolumeDoDiretor.nivelNoJogoPuro(v0, d);
				float sem = VolumeDoDiretor.naDistancia(v0, d);
				assertEquals(v0, sem, 1e-6F, "sem o mod, o volume mudou");
				assertEquals(alvo, queSai(sem, d), 1e-9, "sem o mod, o nível mudou");
				for (double fator : FATORES) {
					AtenuacaoDoJogo.usarSoundPhysics(true, fator);
					float com = VolumeDoDiretor.naDistancia(v0, d);
					double nivel = queSai(com, d);
					assertEquals(alvo, nivel, 1e-3, String.format(Locale.ROOT,
							"com o mod (o fator %.2f), o volume %.2f a %.1f blocos dá o nível %.3f, e sem ele %.3f (o volume do desenho daria %.3f)", fator,
							v0, d, nivel, alvo, queSai(v0, d)));
				}
			}
		}
	}

	/** A faixa do pedido (16 a 40 blocos, o fator padrão): o nível igual, e o volume com o mod sempre menor que o do desenho. */
	@Test
	void de16a40BlocosOMesmoNivelEOVolumeMenor() {
		for (float v0 : VOLUMES) {
			for (double d = 16.0; d <= 40.0; d += 1.0) {
				AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
				double sem = queSai(VolumeDoDiretor.naDistancia(v0, d), d);
				AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
				float volumeCom = VolumeDoDiretor.naDistancia(v0, d);
				double com = queSai(volumeCom, d);
				assertEquals(sem, com, 1e-3, String.format(Locale.ROOT, "o volume %.1f a %.0f blocos: %.3f sem o mod e %.3f com ele", v0, d, sem, com));
				if (sem > 0.0) {
					assertTrue(volumeCom < v0, String.format(Locale.ROOT, "com o mod, o volume %.2f não desceu de %.1f a %.0f blocos", volumeCom, v0, d));
				}
			}
		}
	}

	/** Os níveis do sussurro dos 5 toques (a porta, a de ferro, os cacos, o metal, o móvel; o {@code ParametrosDaNoite}). */
	static final float[] SUSSURROS = { ParametrosDaNoite.SUSSURRO_PORTA, ParametrosDaNoite.SUSSURRO_PORTA_DE_FERRO, ParametrosDaNoite.SUSSURRO_CACOS,
			ParametrosDaNoite.SUSSURRO_METAL, ParametrosDaNoite.SUSSURRO_MOVEL };

	/**
	 * Os sinais do mundo CHEGAM (o integrador, 21/11/2026: antes, o volume 0,25 a 0,8 × (d/16 + 0,3) não cobria a distância, e o sinal a 30
	 * blocos nem chegava): o sinal perto dela (24 a 64) e o alarme falso (16 a 40) saem no nível do sussurro no ouvido, sem e com o Sound
	 * Physics (os fatores 1, 0,75 e 1,5), e o alcance do som passa da distância.
	 */
	@Test
	void oSinalDoMundoChegaNoSussurro() {
		// o caso do pedido: a 30 blocos, a porta chega no sussurro, sem e com o mod (antes, o volume 0,268 × 2,175 = 0,58 não passava dos 16)
		AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
		assertEquals(ParametrosDaNoite.SUSSURRO_PORTA, queSai(VolumeDoDiretor.doSinal(ParametrosDaNoite.SUSSURRO_PORTA, 30.0), 30.0), 1e-3,
				"a porta a 30 blocos não chega");
		AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
		assertEquals(ParametrosDaNoite.SUSSURRO_PORTA, queSai(VolumeDoDiretor.doSinal(ParametrosDaNoite.SUSSURRO_PORTA, 30.0), 30.0), 1e-3,
				"a porta a 30 blocos, com o Sound Physics, não chega no sussurro");
		for (float nivel : SUSSURROS) {
			for (double d = 1.0; d <= 64.0; d += 1.0) {
				for (double fator : new double[] { 0.0, 1.0, 0.75, 0.5, 0.1 }) {
					AtenuacaoDoJogo.usarSoundPhysics(fator > 0.0, fator > 0.0 ? fator : 1.0);
					float v = VolumeDoDiretor.doSinal(nivel, d);
					double chega = queSai(v, d);
					String caso = String.format(Locale.ROOT, "o sussurro %.3f a %.0f blocos (%s): o volume %.2f", nivel, d,
							fator > 0.0 ? "o fator " + fator : "sem o mod", v);
					assertTrue(chega > 0.0, caso + ": não chega");
					assertEquals(nivel, chega, 1e-3, caso + " chega em " + chega);
				}
			}
		}
	}

	/**
	 * Além do alcance do desenho, o som do diretor fica MUDO também com o Sound Physics (a reverificação, 21/11/2026, N28): com o fator abaixo
	 * de 1, o alcance do mod passa do desenho, e o volume do desenho entregava de longe a criatura que o desenho deixa muda (o som longe de 2,5,
	 * o do sinal de verdade, a 40,1 blocos: 0,496 no fator 0,75 e 0,998 no 0,5; a 45, 0,312 e 0,875). O aviso além de 48 e o presságio além
	 * de 64, o mesmo.
	 */
	@Test
	void alemDoAlcanceDoDesenhoMudoComOMod() {
		float[][] casos = { { 2.5F, 40.1F }, { 2.5F, 45.0F }, { 3.0F, 48.5F }, { 4.0F, 64.5F } };
		for (float[] c : casos) {
			for (double fator : new double[] { 0.75, 0.5, 0.1 }) {
				AtenuacaoDoJogo.usarSoundPhysics(true, fator);
				float v = VolumeDoDiretor.naDistancia(c[0], c[1]);
				assertEquals(0.0, queSai(v, c[1]), 1e-9, String.format(Locale.ROOT, "o volume %.1f a %.1f blocos, no fator %.2f, sai %.3f (o desenho: mudo)",
						c[0], c[1], fator, queSai(v, c[1])));
			}
		}
	}

	/**
	 * O sussurro a menos de 8 blocos (a reverificação, 21/11/2026, N44, fechada pelo {@code 73942c74}): com o mod, o fator da distância passa
	 * de 1 antes da metade do alcance, e o corte é no produto; o sussurro sai no nível pedido também colado e a 4 blocos (antes, +5,7 dB colado
	 * e +3,5 dB a 4).
	 */
	@Test
	void oSussurroPertoNoNivelComOMod() {
		for (double fator : new double[] { 1.0, 0.75, 0.5, 0.1 }) {
			AtenuacaoDoJogo.usarSoundPhysics(true, fator);
			for (float nivel : SUSSURROS) {
				for (double d : new double[] { 0.5, 1.0, 2.0, 4.0, 6.0, 7.9 }) {
					double sai = queSai(VolumeDoDiretor.doSinal(nivel, d), d);
					assertEquals(nivel, sai, 1e-3, String.format(Locale.ROOT, "o sussurro %.3f a %.1f blocos, no fator %.2f, sai %.3f (%+.1f dB)", nivel, d,
							fator, sai, 20 * Math.log10(sai / nivel)));
				}
			}
		}
	}
}
