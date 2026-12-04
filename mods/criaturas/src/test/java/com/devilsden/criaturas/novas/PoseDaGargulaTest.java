package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;
import com.devilsden.criaturas.novas.aparencia.PoseDaGargula;

import org.junit.jupiter.api.Test;

/**
 * As poses de pedra da gárgula (a especificação 08, seção 3.2: "os pés SEMPRE no bloco de apoio"; a frente novo-gargula, 04/12/2026): em
 * cada uma das 4 poses e em 20.000 UUIDs, a sola mais baixa encosta no chão do modelo (y 24, o pé da entidade), as 2 solas ficam em cima do
 * bloco (o z de −8 a 8, nada além da beirada da frente) e nenhuma mão passa do chão; a pose viva (voando ou não) dá números finitos.
 */
class PoseDaGargulaTest {
	@Test
	void osPesNoBlocoEmTodasAsPoses() {
		Random r = new Random(20261204);
		int[] vistas = new int[PoseDaGargula.POSES_DE_PEDRA];
		for (int i = 0; i < 20_000; i++) {
			AparenciaDaGargula a = AparenciaDaGargula.de(new UUID(r.nextLong(), r.nextLong()));
			vistas[a.pose()]++;
			float[] p = PoseDaGargula.pedra(a);
			float pe = -Float.MAX_VALUE;
			for (boolean e : new boolean[] {true, false}) {
				float[] s = PoseDaGargula.sola(p, e);
				pe = Math.max(pe, s[1]);
				assertTrue(s[2] >= PoseDaGargula.BEIRADA - 1e-3 && s[3] <= 8.0F, "a sola fora do bloco, pose " + a.pose() + ": " + s[2] + ".." + s[3]);
				float[] m = PoseDaGargula.mao(p, e);
				assertTrue(m[1] <= PoseDaGargula.CHAO + 0.01F, "a mão abaixo do chão, pose " + a.pose() + ": " + m[1]);
			}
			assertEquals(PoseDaGargula.CHAO, pe, 0.01F, "o pé fora do chão, pose " + a.pose());
		}
		for (int v : vistas) {
			assertTrue(v > 4000);
		}
	}

	@Test
	void aPoseVivaEFinita() {
		Random r = new Random(3);
		for (int i = 0; i < 2000; i++) {
			AparenciaDaGargula a = AparenciaDaGargula.de(new UUID(r.nextLong(), r.nextLong()));
			for (boolean voando : new boolean[] {true, false}) {
				float[] p = PoseDaGargula.viva(a, i * 0.7F, i * 0.3F, 0.8F, voando, (i % 10) / 10F, 0.4F, -0.2F);
				assertEquals(PoseDaGargula.CANAIS, p.length);
				for (float f : p) {
					assertTrue(Float.isFinite(f));
				}
			}
		}
	}
}
