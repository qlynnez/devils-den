package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Locale;

import com.devilsden.criaturas.noite.VolumeDoDiretor;
import com.devilsden.nucleo.som.AtenuacaoDoJogo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

/**
 * O VOLUME DOS SONS DO DIRETOR com e sem o Sound Physics Remastered (a V5, o pedido do integrador, 21/11/2026; a V6 achou: o mod subia os
 * sons do diretor 6 dB além de ~9 blocos). O volume que o diretor manda dá, a 16 a 40 blocos (e no resto do alcance), o MESMO nível com e
 * sem o mod: o nível do desenho no jogo puro. A lei do jogo é a do núcleo ({@code AtenuacaoDoJogo}).
 */
class VolumeDoDiretorTest {
	/** Os volumes do desenho (no jogo puro): o som longe dos sinais, o aviso, o chamado, o presságio. */
	static final float[] VOLUMES = { 2.5F, 3.0F, 3.5F, 4.0F };
	/** O fator do Sound Physics (o {@code attenuation_factor}: 1 é o padrão dele). */
	static final double[] FATORES = { 1.0, 0.75, 1.5 };

	@AfterEach
	void desliga() {
		AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
	}

	@Test
	void oVolumePedidoDaOMesmoNivelComESemOSoundPhysics() {
		for (float v0 : VOLUMES) {
			double alcance = v0 * VolumeDoDiretor.ATENUACAO;
			for (double d = 2.0; d < alcance; d += 0.5) {
				AtenuacaoDoJogo.usarSoundPhysics(false, 1.0);
				double alvo = VolumeDoDiretor.nivelNoJogoPuro(v0, d);
				float sem = VolumeDoDiretor.naDistancia(v0, d);
				assertEquals(v0, sem, 1e-6F, "sem o mod, o volume mudou");
				assertEquals(alvo, VolumeDoDiretor.nivel(sem, d), 1e-9, "sem o mod, o nível mudou");
				for (double fator : FATORES) {
					AtenuacaoDoJogo.usarSoundPhysics(true, fator);
					float com = VolumeDoDiretor.naDistancia(v0, d);
					double nivel = VolumeDoDiretor.nivel(com, d);
					assertEquals(alvo, nivel, 1e-3, String.format(Locale.ROOT,
							"com o mod (o fator %.2f), o volume %.2f a %.1f blocos dá o nível %.3f, e sem ele %.3f (o volume do desenho daria %.3f)", fator,
							v0, d, nivel, alvo, VolumeDoDiretor.nivel(v0, d)));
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
				double sem = VolumeDoDiretor.nivel(VolumeDoDiretor.naDistancia(v0, d), d);
				AtenuacaoDoJogo.usarSoundPhysics(true, 1.0);
				float volumeCom = VolumeDoDiretor.naDistancia(v0, d);
				double com = VolumeDoDiretor.nivel(volumeCom, d);
				assertEquals(sem, com, 1e-3, String.format(Locale.ROOT, "o volume %.1f a %.0f blocos: %.3f sem o mod e %.3f com ele", v0, d, sem, com));
				if (sem > 0.0) {
					assertTrue(volumeCom < v0, String.format(Locale.ROOT, "com o mod, o volume %.2f não desceu de %.1f a %.0f blocos", volumeCom, v0, d));
				}
			}
		}
	}
}
