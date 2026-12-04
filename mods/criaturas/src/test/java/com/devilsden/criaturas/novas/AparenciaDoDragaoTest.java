package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao.Asa;
import com.devilsden.criaturas.novas.aparencia.AparenciaDoDragao.Chifres;
import com.devilsden.criaturas.novas.dragao.DragaoDeformado;
import com.devilsden.criaturas.novas.dragao.ParametrosDoDragao;

import org.junit.jupiter.api.Test;

/**
 * A aparência do dragão deformado pelo UUID (a especificação 08, seções 6 e 9.1; a frente {@code novo-dragao}, 04/12/2026): em 100.000 UUIDs,
 * cada chance da tabela com ±1,5 ponto; os opcionais entre 10% e 90%; ≥ 4.000 combinações e a mais comum ≤ 1%; os vértices dentro do mínimo
 * e do máximo (≤ 800); as asas do desenho e do som pela mesma conta.
 */
class AparenciaDoDragaoTest {
	static final int N = 100_000;
	static final double TOL = 0.015;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261204);
		int[] tex = new int[AparenciaDoDragao.TEXTURAS];
		int duas = 0, direita = 0, quebrado = 0, costelas = 0, cotoco = 0, perna = 0, chifreD = 0, umQuebrado = 0;
		int[] asaE = new int[3], asaD = new int[3], chifres = new int[3], espinho = new int[6];
		int[] quebradoQual = new int[3];
		for (int i = 0; i < N; i++) {
			AparenciaDoDragao a = AparenciaDoDragao.de(new UUID(r.nextLong(), r.nextLong()));
			tex[a.textura()]++;
			duas += a.duasCabecas() ? 1 : 0;
			direita += a.cabeca2ADireita() ? 1 : 0;
			if (a.pescocoQuebrado() >= 0) {
				quebrado++;
				quebradoQual[a.pescocoQuebrado()]++;
				assertEquals(AparenciaDoDragao.PESCOCO_QUEBRADO, Math.abs(a.pescocoGiro(a.pescocoQuebrado())), 1e-6);
			}
			for (int k = 0; k < 3; k++) {
				if (k != a.pescocoQuebrado()) {
					assertTrue(Math.abs(a.pescocoGiro(k)) <= AparenciaDoDragao.PESCOCO_TORTO);
				}
				assertTrue(Math.abs(a.pescocoTombo(k)) <= AparenciaDoDragao.PESCOCO_TORTO);
			}
			asaE[a.asaE().ordinal()]++;
			asaD[a.asaD().ordinal()]++;
			chifres[a.chifres().ordinal()]++;
			if (a.chifres() == Chifres.UM_QUEBRADO) {
				umQuebrado++;
				chifreD += a.chifreQuebradoADireita() ? 1 : 0;
			}
			for (int k = 0; k < 6; k++) {
				espinho[k] += a.espinho(k) ? 1 : 0;
			}
			costelas += a.costelas() != 0 ? 1 : 0;
			cotoco += a.cotoco() ? 1 : 0;
			perna += a.pernaAtrofiada() != 0 ? 1 : 0;
			assertTrue(a.escala() >= AparenciaDoDragao.ESCALA_MIN && a.escala() < AparenciaDoDragao.ESCALA_MAX);
		}
		for (int c : tex) {
			assertEquals(1.0 / AparenciaDoDragao.TEXTURAS, c / (double) N, TOL);
		}
		assertEquals(AparenciaDoDragao.P_DUAS_CABECAS, duas / (double) N, TOL);
		assertEquals(0.5, direita / (double) N, TOL);
		assertEquals(AparenciaDoDragao.P_PESCOCO_QUEBRADO, quebrado / (double) N, TOL);
		for (int c : quebradoQual) {
			assertEquals(1.0 / 3, c / (double) quebrado, 0.03);
		}
		for (int k = 0; k < 3; k++) {
			assertEquals(AparenciaDoDragao.P_ASA[k], asaE[k] / (double) N, TOL);
			assertEquals(AparenciaDoDragao.P_ASA[k], asaD[k] / (double) N, TOL);
			assertEquals(AparenciaDoDragao.P_CHIFRES[k], chifres[k] / (double) N, TOL);
		}
		assertEquals(0.5, chifreD / (double) umQuebrado, 0.03);
		for (int c : espinho) {
			assertEquals(AparenciaDoDragao.P_ESPINHO, c / (double) N, TOL);
		}
		assertEquals(AparenciaDoDragao.P_COSTELAS, costelas / (double) N, TOL);
		assertEquals(AparenciaDoDragao.P_COTOCO, cotoco / (double) N, TOL);
		assertEquals(AparenciaDoDragao.P_PERNA_ATROFIADA, perna / (double) N, TOL);
		// os opcionais entre 10% e 90% ([[nada-com-cara-de-padrao]])
		double[] opcionais = {duas / (double) N, quebrado / (double) N, costelas / (double) N, cotoco / (double) N, perna / (double) N,
				(N - chifres[Chifres.NENHUM.ordinal()]) / (double) N, espinho[0] / (double) N, (N - asaE[Asa.INTEIRA.ordinal()]) / (double) N};
		for (double f : opcionais) {
			assertTrue(f >= 0.10 && f <= 0.90, "opcional " + f);
		}
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(20261204);
		Map<String, Integer> c = new HashMap<>();
		for (int i = 0; i < N; i++) {
			c.merge(AparenciaDoDragao.de(new UUID(r.nextLong(), r.nextLong())).chaveDiscreta(), 1, Integer::sum);
		}
		int max = c.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		assertTrue(c.size() >= 4000, "combinações distintas: " + c.size());
		assertTrue(max <= N / 100, "a mais comum: " + max);
	}

	@Test
	void osVertices() {
		assertEquals(732, AparenciaDoDragao.TETO_VERTICES);
		assertEquals(392, AparenciaDoDragao.MINIMO_VERTICES);
		assertTrue(AparenciaDoDragao.TETO_VERTICES <= 800, "a régua da especificação 6.1");
		Random r = new Random(7);
		int min = Integer.MAX_VALUE, max = 0;
		for (int i = 0; i < N; i++) {
			AparenciaDoDragao a = AparenciaDoDragao.de(new UUID(r.nextLong(), r.nextLong()));
			assertEquals(a.cubos() * 24 + a.planos() * 4, a.vertices());
			min = Math.min(min, a.vertices());
			max = Math.max(max, a.vertices());
		}
		assertTrue(min >= AparenciaDoDragao.MINIMO_VERTICES && max <= AparenciaDoDragao.TETO_VERTICES, min + ".." + max);
		float[] reto = new float[6];
		AparenciaDoDragao cheio = new AparenciaDoDragao(0, true, true, reto, -1, Asa.FURADA, Asa.INTEIRA, Chifres.PAR, false, 0b111111, 1, false,
				1, 1F, 0L);
		assertEquals(AparenciaDoDragao.TETO_VERTICES, cheio.vertices());
		assertTrue(cheio.cumpre("maximo"));
		AparenciaDoDragao minimo = new AparenciaDoDragao(0, false, false, reto, -1, Asa.RASGADA, Asa.RASGADA, Chifres.NENHUM, false, 0, 0, true,
				0, 1F, 0L);
		assertEquals(AparenciaDoDragao.MINIMO_VERTICES, minimo.vertices());
		assertTrue(minimo.cumpre("minimo"));
	}

	@Test
	void osPaineisDasAsas() {
		assertEquals(3, Asa.INTEIRA.paineis());
		assertEquals(2, Asa.RASGADA.paineis());
		assertEquals(3, Asa.FURADA.paineis());
		for (int i = 1; i <= 3; i++) {
			assertTrue(!Asa.INTEIRA.furado(i) && Asa.INTEIRA.aparece(i));
			assertTrue(Asa.FURADA.furado(i) && Asa.FURADA.aparece(i));
		}
		// a rasgada: o painel de fora desligado e o do meio furado
		assertTrue(Asa.RASGADA.aparece(1) && !Asa.RASGADA.furado(1));
		assertTrue(Asa.RASGADA.aparece(2) && Asa.RASGADA.furado(2));
		assertTrue(!Asa.RASGADA.aparece(3));
	}

	@Test
	void asBatidasEOPlanar() {
		Random r = new Random(11);
		for (int n = 0; n < 200; n++) {
			AparenciaDoDragao a = AparenciaDoDragao.de(new UUID(r.nextLong(), r.nextLong()));
			// no mergulho, as asas paradas (fechadas: o desenho cuida)
			for (int t = 0; t < 200; t++) {
				assertEquals(0F, a.asa(t, DragaoDeformado.Fase.MERGULHO));
			}
			// no círculo: em cada bloco de 80, uma série de 3 batidas (3 descidas, o som) e de 20 a 62 tiques de planar
			int bloco = ParametrosDoDragao.BLOCO_DAS_ASAS;
			for (int b = 0; b < 20; b++) {
				int descidas = 0, parado = 0;
				for (int t = b * bloco; t < (b + 1) * bloco; t++) {
					descidas += a.desceAAsa(t, DragaoDeformado.Fase.CIRCULO) ? 1 : 0;
					parado += a.asa(t, DragaoDeformado.Fase.CIRCULO) == 0F ? 1 : 0;
				}
				assertEquals(ParametrosDoDragao.BATIDAS_POR_SERIE, descidas, "bloco " + b);
				assertTrue(parado >= 20 && parado <= 62 + ParametrosDoDragao.BATIDAS_POR_SERIE * 2, "o planar " + parado);
			}
			// na subida, bate sem parar: uma descida a cada batida
			int descidas = 0;
			for (int t = 0; t < 13 * 10; t++) {
				descidas += a.desceAAsa(t, DragaoDeformado.Fase.SUBIDA) ? 1 : 0;
			}
			assertEquals(10, descidas, 1);
		}
	}
}
