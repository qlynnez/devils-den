package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoWither;

import org.junit.jupiter.api.Test;

/**
 * A aparência do wither skeleton pelo UUID (a especificação 06, seções 4.4 e 7.1; a frente tex-wither, 03/12/2026): as chances da tabela,
 * nenhum traço ligado/desligado fora de 10% a 90%, as combinações, a conta dos vértices (de 176 a 320) e os sais sem repetição.
 */
class AparenciaDoWitherTest {
	static final int N = 100_000;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261203);
		int[] tex = new int[AparenciaDoWither.TEXTURAS];
		int[] costelas = new int[3];
		int[] lugares = new int[4];
		int capuz = 0, partido = 0, lasca = 0, torta = 0, olhos = 0, lascaE = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoWither a = AparenciaDoWither.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			costelas[a.costelas()]++;
			lugares[a.costela1()]++;
			assertNotEquals(a.costela1(), a.costela2());
			capuz += a.capuz() ? 1 : 0;
			partido += a.bracoPartido() ? 1 : 0;
			lasca += a.lasca() ? 1 : 0;
			lascaE += a.lasca() && a.lascaAEsquerda() ? 1 : 0;
			torta += a.mandibulaZ() != 0F ? 1 : 0;
			olhos += a.olhos() ? 1 : 0;
			assertTrue(a.mandibulaRepouso() >= 0.04F && a.mandibulaRepouso() < 0.16F);
			assertTrue(a.partidoX() >= 0.45F && a.partidoX() < 1.05F);
			assertTrue(a.partidoZ() >= 0.15F && a.partidoZ() < 0.45F);
		}
		for (int c : tex) {
			assertEquals(1.0 / AparenciaDoWither.TEXTURAS, c / (double) N, 0.015);
		}
		for (int c : lugares) {
			assertEquals(0.25, c / (double) N, 0.015);
		}
		assertEquals(0.5, lascaE / (double) lasca, 0.02);
		double[][] tabela = {{capuz, 0.35}, {partido, 0.30}, {N - costelas[0], 0.60}, {costelas[2], 0.25}, {lasca, 0.25}, {torta, 0.30},
				{olhos, 1.0 / 3.0}};
		for (double[] t : tabela) {
			double f = t[0] / N;
			assertEquals(t[1], f, 0.015);
			// nenhum traço ligado/desligado abaixo de 10% nem acima de 90% ([[nada-com-cara-de-padrao]])
			assertTrue(f >= 0.10 && f <= 0.90, "fora de 10% a 90%: " + f);
		}
		assertEquals(0.40, costelas[0] / (double) N, 0.015);
		assertEquals(0.35, costelas[1] / (double) N, 0.015);
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(20261203);
		Map<String, Integer> c = new HashMap<>();
		Map<String, Integer> rosto = new HashMap<>();
		for (int i = 0; i < N; i++) {
			AparenciaDoWither a = AparenciaDoWither.de(new UUID(r.nextLong(), r.nextLong()));
			c.merge(a.chaveDiscreta(), 1, Integer::sum);
			// o crânio (a textura, a mandíbula e os olhos) com o ângulo do repouso: nenhum igual em mais de 1% (a correção 20)
			rosto.merge(a.textura() + "/" + Math.round(a.mandibulaRepouso() * 100) + "/" + a.mandibulaZ() + "/" + a.olhos(), 1, Integer::sum);
		}
		int max = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 3000, "combinações distintas: " + c.size());
		assertTrue(max <= N / 100, "a mais comum: " + max);
		int maxRosto = rosto.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(maxRosto <= N / 100, "o crânio mais comum: " + maxRosto);
	}

	@Test
	void osVertices() {
		Random r = new Random(7);
		int min = Integer.MAX_VALUE, max = 0, maxOlhos = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoWither a = AparenciaDoWither.de(new UUID(r.nextLong(), r.nextLong()));
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
			maxOlhos = Math.max(maxOlhos, a.verticesComOsOlhos());
			assertTrue(a.vertices() <= AparenciaDoWither.TETO_VERTICES);
		}
		assertEquals(176, min);
		assertEquals(320, max);
		assertEquals(376, maxOlhos);
		assertEquals(168, AparenciaDoWither.VERTICES_DO_JOGO);
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(1);
		boolean achouMax = false, achouMin = false, achouOlhos = false, achouPartido = false;
		for (int i = 0; i < 200_000 && !(achouMax && achouMin && achouOlhos && achouPartido); i++) {
			AparenciaDoWither a = AparenciaDoWither.de(new UUID(r.nextLong(), r.nextLong()));
			achouMax |= a.cumpre("maximo");
			achouMin |= a.cumpre("minimo");
			achouOlhos |= a.cumpre("olhos");
			achouPartido |= a.cumpre("partido");
			if (a.cumpre("maximo")) {
				assertEquals(320, a.vertices());
				assertTrue(a.bracoPartido() && a.capuz() && a.costelas() == 2 && a.lasca());
			}
			if (a.cumpre("minimo")) {
				assertEquals(176, a.vertices());
			}
		}
		assertTrue(achouMax && achouMin && achouOlhos && achouPartido);
	}

	@Test
	void osSaisSaoUnicos() {
		Set<String> nomes = new HashSet<>(AparenciaDoWither.SAIS);
		Set<Integer> hashes = new HashSet<>();
		AparenciaDoWither.SAIS.forEach(s -> hashes.add(s.hashCode()));
		assertEquals(AparenciaDoWither.SAIS.size(), nomes.size());
		assertEquals(AparenciaDoWither.SAIS.size(), hashes.size());
		for (String s : AparenciaDoWither.SAIS) {
			assertTrue(s.startsWith("wither/"), s);
		}
	}

	@Test
	void oMesmoUuidDaASempreOMesmo() {
		UUID u = new UUID(0x1234_5678_9ABC_DEF0L, 0x0FED_CBA9_8765_4321L);
		AparenciaDoWither a = AparenciaDoWither.de(u);
		for (int i = 0; i < 1000; i++) {
			assertEquals(a, AparenciaDoWither.de(u));
		}
	}

	@Test
	void aMandibulaFicaNosLimites() {
		for (float t = 0; t < 400; t += 0.37F) {
			float m = AparenciaDoWither.mandibula(true, 0.1F, t);
			assertTrue(m >= 0.34F && m <= AparenciaDoWither.MANDIBULA_MAX, "agressivo " + m);
			float c = AparenciaDoWither.mandibula(false, 0.1F, t);
			assertTrue(c >= 0.07F && c <= 0.13F, "calmo " + c);
		}
	}
}
