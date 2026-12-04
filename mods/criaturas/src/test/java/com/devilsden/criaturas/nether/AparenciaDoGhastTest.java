package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoGhast;

import org.junit.jupiter.api.Test;

/**
 * A aparência do ghast pelo UUID (a especificação 06, seções 4.2 e 7.1): as chances da tabela, nenhum traço opcional ligado fora de 10% a
 * 90%, as combinações, a escala, a conta dos vértices e os comprimentos dos tentáculos do jogo.
 */
class AparenciaDoGhastTest {
	static final int N = 100_000;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261203);
		int[] tex = new int[12];
		int[] pontas = new int[9];
		int[] nTum = new int[4];
		int[] nOss = new int[3];
		int[] tumor = new int[4];
		int[] osso = new int[3];
		for (int i = 0; i < N; i++) {
			AparenciaDoGhast a = AparenciaDoGhast.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			for (int k = 0; k < 9; k++) {
				pontas[k] += a.ponta(k) ? 1 : 0;
			}
			nTum[a.quantosTumores()]++;
			nOss[a.quantosOssos()]++;
			for (int k = 1; k <= 3; k++) {
				tumor[k] += a.tumor(k) ? 1 : 0;
				float e = a.escalaDoTumor(k);
				assertTrue(e >= 0.6F && e < 1.0F);
			}
			for (int k = 1; k <= 2; k++) {
				osso[k] += a.osso(k) ? 1 : 0;
			}
			assertTrue(a.escala() >= 0.92F && a.escala() < 1.08F);
			assertTrue(a.mandibulaRepouso() >= 0.28F && a.mandibulaRepouso() < 0.40F);
		}
		for (int c : tex) {
			assertEquals(1 / 12.0, c / (double) N, 0.015);
		}
		for (int c : pontas) {
			assertEquals(0.25, c / (double) N, 0.015);
		}
		for (int k = 0; k < 4; k++) {
			assertEquals(AparenciaDoGhast.P_TUMORES[k], nTum[k] / (double) N, 0.015);
		}
		for (int k = 0; k < 3; k++) {
			assertEquals(AparenciaDoGhast.P_OSSOS[k], nOss[k] / (double) N, 0.015);
		}
		// cada parte opcional entre 10% e 90% ([[nada-com-cara-de-padrao]]): a ponta 25%, cada tumor ~43%, cada osso ~32,5%
		for (int k = 1; k <= 3; k++) {
			double f = tumor[k] / (double) N;
			assertEquals(0.4333, f, 0.015);
			assertTrue(f >= 0.10 && f <= 0.90);
		}
		for (int k = 1; k <= 2; k++) {
			double f = osso[k] / (double) N;
			assertEquals(0.325, f, 0.015);
			assertTrue(f >= 0.10 && f <= 0.90);
		}
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(20261203);
		Map<String, Integer> c = new HashMap<>();
		for (int i = 0; i < N; i++) {
			c.merge(AparenciaDoGhast.de(new UUID(r.nextLong(), r.nextLong())).chaveDiscreta(), 1, Integer::sum);
		}
		int max = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 4000, "combinações distintas: " + c.size());
		assertTrue(max <= N / 100, "a mais comum: " + max);
	}

	@Test
	void osVertices() {
		Random r = new Random(7);
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoGhast a = AparenciaDoGhast.de(new UUID(r.nextLong(), r.nextLong()));
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
			assertTrue(a.vertices() <= AparenciaDoGhast.TETO_VERTICES);
		}
		assertEquals(276, AparenciaDoGhast.MINIMO_VERTICES);
		assertEquals(708, AparenciaDoGhast.TETO_VERTICES);
		assertEquals(240, AparenciaDoGhast.VERTICES_DO_JOGO);
		assertEquals(276, min);
		assertTrue(max >= 600 && max <= 708, "o máximo visto: " + max);
		AparenciaDoGhast cheio = new AparenciaDoGhast(0, 1F, 0x1FF, 0.3F, 0b111, 1F, 1F, 1F, 0F, 0F, 0b11, 0.05F);
		assertEquals(708, cheio.vertices());
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(1);
		boolean cheio = false, liso = false;
		for (int i = 0; i < 200_000 && !(cheio && liso); i++) {
			AparenciaDoGhast a = AparenciaDoGhast.de(new UUID(r.nextLong(), r.nextLong()));
			cheio |= a.cumpre("cheio");
			liso |= a.cumpre("liso");
			if (a.cumpre("liso")) {
				assertEquals(276, a.vertices());
			}
		}
		assertTrue(cheio && liso);
	}

	@Test
	void aMandibula() {
		AparenciaDoGhast a = AparenciaDoGhast.de(new UUID(1, 2));
		for (float t = 0; t < 200; t += 0.37F) {
			float f = a.mandibula(false, t);
			float b = a.mandibula(true, t);
			assertTrue(f >= 0.25F && f < 0.43F);
			assertTrue(b >= 0.75F && b <= 0.85F);
		}
	}

	@Test
	void osSaisSemRepeticao() {
		assertEquals(AparenciaDoGhast.SAIS.size(), new HashSet<>(AparenciaDoGhast.SAIS).size());
		HashSet<Integer> h = new HashSet<>();
		AparenciaDoGhast.SAIS.forEach(s -> h.add(s.hashCode()));
		assertEquals(AparenciaDoGhast.SAIS.size(), h.size());
	}

	/** Os comprimentos dos tentáculos escritos na CamadaDoGhast são os do jogo: o RandomSource.create(1660L) é o LCG do java.util.Random. */
	@Test
	void osComprimentosDoJogo() {
		Random r = new Random(1660L);
		int[] j = new int[9];
		for (int i = 0; i < 9; i++) {
			j[i] = r.nextInt(7) + 8;
		}
		assertArrayEquals(new int[] {8, 13, 9, 11, 11, 10, 12, 9, 12}, j);
	}
}
