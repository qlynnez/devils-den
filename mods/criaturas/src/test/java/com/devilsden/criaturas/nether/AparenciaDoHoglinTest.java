package com.devilsden.criaturas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

import com.devilsden.criaturas.nether.aparencia.AparenciaDoHoglin;
import com.devilsden.criaturas.nether.aparencia.AparenciaDoPiglin;
import com.devilsden.criaturas.nether.aparencia.ExpressaoDoHoglin;

import org.junit.jupiter.api.Test;

/**
 * A aparência do hoglin pelo UUID (a especificação 06, seções 4.3 e 7.1; o molde do {@code AparenciaDoPiglinTest}, com as correções 1, 10
 * e 20 dos críticos): as chances da tabela, nenhum traço opcional ligado/desligado fora de 10% a 90%, as combinações, a conta dos vértices
 * e o teto de 648 (os chifres em segmentos e os dentes de cima, 04/12/2026), os sais únicos (também contra os do piglin) e a boca (o golpe pela conta do jogo).
 */
class AparenciaDoHoglinTest {
	static final int N = 100_000;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261203);
		int[] tex = new int[AparenciaDoHoglin.TEXTURAS];
		int[] costelas = new int[4];
		int[] espinhos = new int[4];
		int[] segE = new int[4];
		int[] segD = new int[4];
		int presas = 0, tumor = 0, torta = 0, costelasE = 0, comCostelas = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoHoglin a = AparenciaDoHoglin.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			costelas[a.costelas()]++;
			espinhos[a.espinhos()]++;
			segE[a.chifreE()]++;
			segD[a.chifreD()]++;
			assertTrue(a.chifreCurva() >= AparenciaDoHoglin.CURVA_MIN && a.chifreCurva() < AparenciaDoHoglin.CURVA_MAX);
			assertTrue(a.chifreAbertura() >= AparenciaDoHoglin.ABERTURA_MIN && a.chifreAbertura() < AparenciaDoHoglin.ABERTURA_MAX);
			assertTrue(a.chifreEscala() >= AparenciaDoHoglin.ESCALA_MIN && a.chifreEscala() < AparenciaDoHoglin.ESCALA_MAX);
			presas += a.presasBaixas() ? 1 : 0;
			tumor += a.tumor() != 0 ? 1 : 0;
			torta += a.mandibulaZ() != 0F ? 1 : 0;
			if (a.costelas() > 0) {
				comCostelas++;
				costelasE += a.costelasAEsquerda() ? 1 : 0;
			}
			assertTrue(a.mandibulaRepouso() >= 0.06F && a.mandibulaRepouso() < 0.22F);
			assertTrue(Math.abs(a.tumorDz()) <= 2.5F);
		}
		for (int c : tex) {
			assertEquals(1.0 / AparenciaDoHoglin.TEXTURAS, c / (double) N, 0.015);
		}
		for (int k = 0; k < 4; k++) {
			assertEquals(AparenciaDoHoglin.P_COSTELAS[k], costelas[k] / (double) N, 0.015);
			assertEquals(AparenciaDoHoglin.P_ESPINHOS[k], espinhos[k] / (double) N, 0.015);
		}
		assertEquals(0.5, costelasE / (double) comCostelas, 0.015);
		assertEquals(0, segE[0] + segD[0]);
		for (int k = 1; k <= 3; k++) {
			assertEquals(AparenciaDoHoglin.P_CHIFRE_SEGMENTOS[k - 1], segE[k] / (double) N, 0.015);
			assertEquals(AparenciaDoHoglin.P_CHIFRE_SEGMENTOS[k - 1], segD[k] / (double) N, 0.015);
		}
		double[][] tabela = {{segE[3], 0.55}, {segD[3], 0.55}, {segE[1], 0.20}, {segD[1], 0.20}, {presas, 0.35}, {tumor, 0.20}, {torta, 0.25}, {N - costelas[0], 0.60},
				{N - espinhos[0], 0.55}};
		for (double[] t : tabela) {
			double f = t[0] / N;
			assertEquals(t[1], f, 0.015);
			// nenhum traço opcional ligado/desligado abaixo de 10% nem acima de 90% ([[nada-com-cara-de-padrao]])
			assertTrue(f >= 0.10 && f <= 0.90, "fora de 10% a 90%: " + f);
		}
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(20261203);
		Map<String, Integer> c = new HashMap<>();
		Map<String, Integer> inteiro = new HashMap<>();
		for (int i = 0; i < N; i++) {
			AparenciaDoHoglin a = AparenciaDoHoglin.de(new UUID(r.nextLong(), r.nextLong()));
			c.merge(a.chaveDiscreta(), 1, Integer::sum);
			// a cara (a textura e a abertura da boca): nenhuma igual em mais de 1% (a correção 20)
			inteiro.merge(a.textura() + "/" + Math.round(a.mandibulaRepouso() * 100) + "/" + a.mandibulaZ(), 1, Integer::sum);
		}
		int max = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 4000, "combinações distintas: " + c.size());
		assertTrue(max <= N / 100, "a mais comum: " + max);
		int maxRosto = inteiro.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(maxRosto <= N / 100, "a cara mais comum: " + maxRosto);
	}

	@Test
	void osVertices() {
		Random r = new Random(7);
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoHoglin a = AparenciaDoHoglin.de(new UUID(r.nextLong(), r.nextLong()));
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
			assertTrue(a.vertices() <= AparenciaDoHoglin.TETO_VERTICES);
		}
		assertEquals(AparenciaDoHoglin.MINIMO_VERTICES, min);
		assertEquals(AparenciaDoHoglin.TETO_VERTICES, max);
		assertEquals(336, AparenciaDoHoglin.MINIMO_VERTICES);
		assertEquals(648, AparenciaDoHoglin.TETO_VERTICES);
		assertEquals(264, AparenciaDoHoglin.VERTICES_DO_JOGO);
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(1);
		boolean achouMax = false, achouMin = false;
		for (int i = 0; i < 2_000_000 && !(achouMax && achouMin); i++) {
			AparenciaDoHoglin a = AparenciaDoHoglin.de(new UUID(r.nextLong(), r.nextLong()));
			achouMax |= a.cumpre("maximo");
			achouMin |= a.cumpre("minimo");
			if (a.cumpre("maximo")) {
				assertEquals(648, a.vertices());
			}
			if (a.cumpre("minimo")) {
				assertEquals(336, a.vertices());
			}
		}
		assertTrue(achouMax && achouMin);
	}

	@Test
	void osSaisNaoSeRepetem() {
		Set<String> s = new HashSet<>(AparenciaDoHoglin.SAIS);
		assertEquals(AparenciaDoHoglin.SAIS.size(), s.size());
		Set<Integer> h = new HashSet<>();
		for (String sal : AparenciaDoPiglin.SAIS) {
			h.add(sal.hashCode());
		}
		for (String sal : s) {
			assertTrue(sal.startsWith("hoglin/"), sal);
			assertTrue(h.add(sal.hashCode()), "o hash do sal repete (também contra o piglin): " + sal);
		}
	}

	@Test
	void aBocaEOGolpe() {
		// o golpe do jogo: 10 tiques; l = 1 − |10 − 2k| / 10 (o pico no k = 5)
		assertEquals(0F, ExpressaoDoHoglin.golpe(0));
		assertEquals(1F, ExpressaoDoHoglin.golpe(5), 1e-6);
		assertEquals(0.2F, ExpressaoDoHoglin.golpe(1), 1e-6);
		assertEquals(0F, ExpressaoDoHoglin.golpe(10), 1e-6);
		assertEquals(ExpressaoDoHoglin.Estado.GOLPE, ExpressaoDoHoglin.estado(false, 0.2F));
		assertEquals(ExpressaoDoHoglin.Estado.GOLPE, ExpressaoDoHoglin.estado(true, 0.2F));
		assertEquals(ExpressaoDoHoglin.Estado.AGRESSIVO, ExpressaoDoHoglin.estado(true, 0F));
		assertEquals(ExpressaoDoHoglin.Estado.CALMO, ExpressaoDoHoglin.estado(false, 0F));
		// os ângulos dentro dos limites, em todo o tempo
		for (float t = 0; t < 400; t += 0.37F) {
			float calmo = ExpressaoDoHoglin.base(false, 0.22F, t);
			float bravo = ExpressaoDoHoglin.base(true, 0.06F, t);
			assertTrue(calmo >= 0.03F && calmo <= 0.26F, "calmo " + calmo);
			assertTrue(bravo >= 0.45F && bravo <= 0.59F, "agressivo " + bravo);
			// o agressivo se lê: no mínimo 0,23 rad a mais que o repouso mais aberto (a correção 1 do crítico)
			assertTrue(bravo - calmo >= 0.19F, "agressivo contra o calmo " + (bravo - calmo));
			for (int k = 0; k <= 10; k++) {
				float m = ExpressaoDoHoglin.mandibula(bravo, ExpressaoDoHoglin.golpe(k));
				assertTrue(m >= 0F && m <= ExpressaoDoHoglin.MANDIBULA_MAX);
			}
		}
		// a cabeça: o repouso do jogo, a do agressivo e o golpe do jogo por cima, de qualquer um
		assertEquals(ExpressaoDoHoglin.CABECA_REPOUSO, ExpressaoDoHoglin.cabeca(0F, 0F), 1e-6);
		assertEquals(0.45F, ExpressaoDoHoglin.cabeca(1F, 0F), 1e-6);
		assertEquals((float) (-Math.PI / 9), ExpressaoDoHoglin.cabeca(1F, 1F), 1e-6);
		assertEquals((float) (-Math.PI / 9), ExpressaoDoHoglin.cabeca(0F, 1F), 1e-6);
		// no meio do golpe a boca escancara (o calmo + 0,60)
		assertEquals(0.15F + 0.60F, ExpressaoDoHoglin.mandibula(0.15F, 1F), 1e-6);
	}
}
