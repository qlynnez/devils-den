package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.novas.aparencia.AparenciaDaGargula;
import com.devilsden.criaturas.novas.aparencia.PoseDaGargula;

import org.junit.jupiter.api.Test;

/**
 * A aparência da gárgula pelo UUID (a especificação 08, seções 6.2 e 9.1; a frente novo-gargula, 04/12/2026): em 100.000 UUIDs, cada chance
 * da tabela com ±1,5 ponto; os opcionais entre 10% e 90%; ≥ 4.000 combinações; a mais comum ≤ 1%; os vértices dentro do mínimo (396; eram 380 antes das costas dos planos) e do
 * máximo (660; eram 620), e os dois alcançados; os traços da vitrine; o mesmo UUID, a mesma cara.
 */
class AparenciaDaGargulaTest {
	static final int N = 100_000;
	static final double TOL = 0.015;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261204);
		int[] tex = new int[AparenciaDaGargula.TEXTURAS];
		int[] chifres = new int[5];
		int[] asas = new int[3];
		int[] cauda = new int[3];
		int[] faces = new int[3];
		int[] poses = new int[PoseDaGargula.POSES_DE_PEDRA];
		int comprido = 0, orelhas = 0, barba = 0, lingua = 0, olhos = 0, chifreE = 0, asaE = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDaGargula a = AparenciaDaGargula.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			chifres[a.chifres()]++;
			asas[a.asas()]++;
			cauda[a.cauda()]++;
			faces[a.face()]++;
			poses[a.pose()]++;
			comprido += a.focinhoComprido() ? 1 : 0;
			orelhas += a.orelhas() ? 1 : 0;
			barba += a.barba() ? 1 : 0;
			lingua += a.lingua() ? 1 : 0;
			olhos += a.olhos() ? 1 : 0;
			chifreE += a.chifres() == AparenciaDaGargula.CHIFRE_QUEBRADO && a.chifreQuebradoAEsquerda() ? 1 : 0;
			asaE += a.asas() == AparenciaDaGargula.ASA_QUEBRADA && a.asaQuebradaAEsquerda() ? 1 : 0;
			assertTrue(a.escala() >= AparenciaDaGargula.ESCALA_MIN && a.escala() <= AparenciaDaGargula.ESCALA_MAX);
			assertTrue(Math.abs(a.giroDaCabeca()) <= AparenciaDaGargula.GIRO_DA_CABECA);
		}
		for (int c : tex) {
			assertEquals(1.0 / AparenciaDaGargula.TEXTURAS, c / (double) N, TOL);
		}
		for (int i = 0; i < 5; i++) {
			assertEquals(AparenciaDaGargula.P_CHIFRES[i], chifres[i] / (double) N, TOL, "chifres " + i);
		}
		for (int i = 0; i < 3; i++) {
			assertEquals(AparenciaDaGargula.P_ASAS[i], asas[i] / (double) N, TOL, "asas " + i);
			assertEquals(AparenciaDaGargula.P_CAUDA[i], cauda[i] / (double) N, TOL, "cauda " + i);
			assertEquals(1.0 / 3.0, faces[i] / (double) N, TOL, "face " + i);
		}
		for (int c : poses) {
			assertEquals(0.25, c / (double) N, TOL);
		}
		assertEquals(0.5, chifreE / (double) chifres[AparenciaDaGargula.CHIFRE_QUEBRADO], 0.02);
		assertEquals(0.5, asaE / (double) asas[AparenciaDaGargula.ASA_QUEBRADA], 0.02);
		double[][] tabela = {{comprido, AparenciaDaGargula.P_FOCINHO_COMPRIDO}, {orelhas, AparenciaDaGargula.P_ORELHAS},
				{barba, AparenciaDaGargula.P_BARBA}, {lingua, AparenciaDaGargula.P_LINGUA}, {olhos, AparenciaDaGargula.P_OLHOS}};
		for (double[] t : tabela) {
			double f = t[0] / N;
			assertEquals(t[1], f, TOL);
			assertTrue(f >= 0.10 && f <= 0.90, "fora de 10% a 90%: " + f);
		}
	}

	@Test
	void asCombinacoesEOsVertices() {
		Random r = new Random(7);
		Map<String, Integer> c = new HashMap<>();
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDaGargula a = AparenciaDaGargula.de(new UUID(r.nextLong(), r.nextLong()));
			c.merge(a.chaveDiscreta(), 1, Integer::sum);
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
			assertTrue(a.vertices() <= AparenciaDaGargula.TETO_VERTICES && a.vertices() >= AparenciaDaGargula.MINIMO_VERTICES);
		}
		int maisComum = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 4000, "combinações: " + c.size());
		assertTrue(maisComum <= N / 100, "a mais comum: " + maisComum);
		assertEquals(660, AparenciaDaGargula.TETO_VERTICES);
		assertEquals(396, AparenciaDaGargula.MINIMO_VERTICES);
		assertEquals(AparenciaDaGargula.MINIMO_VERTICES, min);
		assertEquals(AparenciaDaGargula.TETO_VERTICES, max);
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(1);
		boolean maximo = false, minimo = false;
		for (int i = 0; i < 400_000 && !(maximo && minimo); i++) {
			AparenciaDaGargula a = AparenciaDaGargula.de(new UUID(r.nextLong(), r.nextLong()));
			if (a.cumpre("maximo")) {
				maximo = true;
				assertEquals(AparenciaDaGargula.CHIFRES_DE_BODE, a.chifres());
				assertTrue(a.orelhas() && a.barba() && a.lingua() && a.asas() == AparenciaDaGargula.ASAS_ABERTAS && a.cauda() == 0);
			}
			if (a.cumpre("minimo")) {
				minimo = true;
				assertEquals(AparenciaDaGargula.ASA_QUEBRADA, a.asas());
			}
			for (int p = 0; p < 4; p++) {
				assertEquals(a.pose() == p, a.cumpre("pose=" + p));
			}
			assertEquals(a.focinhoComprido(), a.cumpre("comprido"));
			assertEquals(!a.olhos(), a.cumpre("sem_olhos"));
		}
		assertTrue(maximo && minimo);
	}

	@Test
	void oMesmoUuidDaASempreOMesmo() {
		UUID u = new UUID(0x1234_5678_9ABC_DEF0L, 0x0FED_CBA9_8765_4321L);
		AparenciaDaGargula a = AparenciaDaGargula.de(u);
		for (int i = 0; i < 1000; i++) {
			assertEquals(a, AparenciaDaGargula.de(u));
		}
	}

	@Test
	void osSaisComecamComGargula() {
		for (String s : AparenciaDaGargula.SAIS) {
			assertTrue(s.startsWith("gargula/"), s);
		}
		assertEquals(AparenciaDaGargula.SAIS.size(), new java.util.HashSet<>(AparenciaDaGargula.SAIS).size());
	}
}
