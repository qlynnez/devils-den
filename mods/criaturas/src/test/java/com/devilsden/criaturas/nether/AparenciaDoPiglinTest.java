package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;

import org.junit.jupiter.api.Test;

/**
 * A aparência do piglin pelo UUID (a especificação 06, seções 4.1 e 7.1; as correções 1, 10 e 20 dos críticos): as chances da tabela, nenhum
 * traço ligado/desligado fora de 10% a 90%, as combinações, a conta dos vértices e o teto.
 */
class AparenciaDoPiglinTest {
	static final int N = 100_000;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261203);
		int[] tex = new int[12];
		int duas = 0, uma = 0, nenhuma = 0, oe = 0, od = 0, tumor = 0, estaca = 0, ombreira = 0, tanga = 0, mangas = 0, torta = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoPiglin a = AparenciaDoPiglin.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			switch (a.presas()) {
				case DUAS -> duas++;
				case UMA_QUEBRADA -> uma++;
				case NENHUMA -> nenhuma++;
			}
			oe += a.orelhaERasgada() ? 1 : 0;
			od += a.orelhaDRasgada() ? 1 : 0;
			tumor += a.tumor() != 0 ? 1 : 0;
			estaca += a.estaca() ? 1 : 0;
			ombreira += a.ombreira() ? 1 : 0;
			tanga += a.tanga() ? 1 : 0;
			mangas += a.mangas() ? 1 : 0;
			torta += a.mandibulaZ() != 0F ? 1 : 0;
			assertTrue(a.mandibulaRepouso() >= 0.05F && a.mandibulaRepouso() < 0.20F);
			assertTrue(a.sobrancelhaE() >= -0.15F && a.sobrancelhaE() < 0.25F);
		}
		for (int c : tex) {
			assertEquals(1 / 12.0, c / (double) N, 0.015);
		}
		double[][] tabela = {{duas, 0.55}, {uma, 0.30}, {nenhuma, 0.15}, {oe, 0.30}, {od, 0.30}, {tumor, 0.25}, {estaca, 0.15},
				{ombreira, 0.30}, {tanga, 0.40}, {mangas, 0.70}, {torta, 0.25}};
		for (double[] t : tabela) {
			double f = t[0] / N;
			assertEquals(t[1], f, 0.015);
			// nenhum traço ligado/desligado abaixo de 10% nem acima de 90% ([[nada-com-cara-de-padrao]])
			assertTrue(f >= 0.10 && f <= 0.90, "fora de 10% a 90%: " + f);
		}
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(20261203);
		Map<String, Integer> c = new HashMap<>();
		Map<String, Integer> inteiro = new HashMap<>();
		for (int i = 0; i < N; i++) {
			AparenciaDoPiglin a = AparenciaDoPiglin.de(new UUID(r.nextLong(), r.nextLong()));
			c.merge(a.chaveDiscreta(), 1, Integer::sum);
			// os ângulos contínuos com a textura: nenhum par igual em mais de 1% (a correção 20)
			inteiro.merge(a.textura() + "/" + Math.round(a.mandibulaRepouso() * 100) + "/" + Math.round(a.sobrancelhaE() * 100) + "/"
					+ Math.round(a.sobrancelhaD() * 100), 1, Integer::sum);
		}
		int max = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 4000, "combinações distintas: " + c.size());
		assertTrue(max <= N / 100, "a mais comum: " + max);
		int maxRosto = inteiro.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(maxRosto <= N / 100, "o rosto mais comum: " + maxRosto);
	}

	@Test
	void osVertices() {
		Random r = new Random(7);
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoPiglin a = AparenciaDoPiglin.de(new UUID(r.nextLong(), r.nextLong()));
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
			assertTrue(a.vertices() <= AparenciaDoPiglin.TETO_VERTICES);
		}
		assertEquals(372, min);
		assertEquals(544, max);
		assertEquals(384, AparenciaDoPiglin.VERTICES_DO_JOGO);
	}

	/** O bruto (o ajuste da crítica de arte, 03/12/2026): a couraça da mesma pele, a mandíbula de 1,15 a 1,35 e sempre a estaca ou o tumor,
	 * com as duas peças entre 10% e 90% (nenhuma das duas em todos) e o resto igual ao do piglin do mesmo UUID. */
	@Test
	void oBruto() {
		Random r = new Random(20261203);
		int estaca = 0, tumor = 0;
		float min = 9F, max = 0F;
		for (int i = 0; i < N; i++) {
			UUID u = new UUID(r.nextLong(), r.nextLong());
			AparenciaDoPiglin p = AparenciaDoPiglin.de(u);
			AparenciaDoPiglin b = AparenciaDoPiglin.deBruto(u);
			assertTrue(b.bruto() && !p.bruto());
			assertTrue(b.estaca() || b.tumor() != 0);
			assertEquals(p.textura(), b.textura());
			assertEquals(AparenciaDoPiglin.TEXTURAS + p.textura() / 3, b.arquivo());
			assertEquals(p.textura(), p.arquivo());
			assertEquals(p.presas(), b.presas());
			assertEquals(1F, p.escalaMandibula());
			assertTrue(b.vertices() <= AparenciaDoPiglin.TETO_VERTICES);
			estaca += b.estaca() ? 1 : 0;
			tumor += b.tumor() != 0 ? 1 : 0;
			min = Math.min(min, b.escalaMandibula());
			max = Math.max(max, b.escalaMandibula());
		}
		assertTrue(min >= 1.15F && max < 1.35F && max - min > 0.15F);
		for (int c : new int[] {estaca, tumor}) {
			double f = c / (double) N;
			assertTrue(f >= 0.10 && f <= 0.90, "fora de 10% a 90%: " + f);
		}
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(1);
		boolean achouMax = false, achouMin = false;
		for (int i = 0; i < 200_000 && !(achouMax && achouMin); i++) {
			AparenciaDoPiglin a = AparenciaDoPiglin.de(new UUID(r.nextLong(), r.nextLong()));
			achouMax |= a.cumpre("maximo");
			achouMin |= a.cumpre("minimo");
			if (a.cumpre("maximo")) {
				assertEquals(544, a.vertices());
			}
			if (a.cumpre("minimo")) {
				assertEquals(372, a.vertices());
			}
		}
		assertTrue(achouMax && achouMin);
	}
}
