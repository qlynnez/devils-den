package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import com.devilsden.criaturas.novas.aparencia.AparenciaDoAnjo;

import org.junit.jupiter.api.Test;

/**
 * A APARÊNCIA DO ANJO ADORMECIDO pelo UUID (as criaturas novas, 04/12/2026; a especificação 08, 6.3; a frente {@code novo-anjo}): as chances
 * da tabela (±1,5 ponto em 100.000), cada traço opcional entre 10% e 90%, mais de 4.000 combinações e a mais comum em até 1%, a conta dos
 * vértices entre 300 e 340 (abaixo da régua de 430), o mesmo UUID, a mesma aparência.
 */
class AparenciaDoAnjoTest {
	static final int N = 100_000;

	@Test
	void asChancesDaTabela() {
		Random r = new Random(20261204);
		int[] tex = new int[AparenciaDoAnjo.TEXTURAS];
		int[] asas = new int[4];
		int[] rosto = new int[3];
		int[] sono = new int[4];
		int ante = 0, veu = 0, reta = 0, quebradaE = 0, uma = 0;
		for (int i = 0; i < N; i++) {
			UUID u = new UUID(r.nextLong(), r.nextLong());
			AparenciaDoAnjo a = AparenciaDoAnjo.de(u);
			assertEquals(a, AparenciaDoAnjo.de(u));
			tex[a.textura()]++;
			asas[a.asas().ordinal()]++;
			rosto[a.rosto().ordinal()]++;
			sono[a.sono().ordinal()]++;
			ante += a.antebracoQuebrado() != 0 ? 1 : 0;
			veu += a.veu() ? 1 : 0;
			reta += Math.abs(a.cabecaZ()) < AparenciaDoAnjo.CABECA_RETA ? 1 : 0;
			if (a.asas() == AparenciaDoAnjo.Asas.UMA_QUEBRADA) {
				uma++;
				quebradaE += a.quebradaAEsquerda() ? 1 : 0;
			}
			assertTrue(Math.abs(a.cabecaZ()) <= AparenciaDoAnjo.CABECA_MAX);
			assertTrue(a.tamanho() >= AparenciaDoAnjo.TAMANHO_MIN && a.tamanho() <= AparenciaDoAnjo.TAMANHO_MAX);
			assertTrue(a.vertices() >= AparenciaDoAnjo.MINIMO_VERTICES && a.vertices() <= AparenciaDoAnjo.TETO_VERTICES);
			assertTrue(a.vertices() >= 300 && a.vertices() <= 340 && a.vertices() < AparenciaDoAnjo.REGUA_VERTICES);
		}
		for (int c : tex) {
			assertEquals(1.0 / AparenciaDoAnjo.TEXTURAS, c / (double) N, 0.015);
		}
		assertEquals(0.30, asas[0] / (double) N, 0.015);
		assertEquals(0.35, asas[1] / (double) N, 0.015);
		assertEquals(0.20, asas[2] / (double) N, 0.015);
		assertEquals(0.15, asas[3] / (double) N, 0.015);
		assertEquals(0.40, rosto[0] / (double) N, 0.015);
		assertEquals(0.35, rosto[1] / (double) N, 0.015);
		assertEquals(0.25, rosto[2] / (double) N, 0.015);
		assertEquals(0.20, sono[0] / (double) N, 0.015);
		assertEquals(0.30, sono[1] / (double) N, 0.015);
		assertEquals(0.30, sono[2] / (double) N, 0.015);
		assertEquals(0.20, sono[3] / (double) N, 0.015);
		assertEquals(0.20, ante / (double) N, 0.015);
		assertEquals(0.35, veu / (double) N, 0.015);
		assertEquals(0.5, quebradaE / (double) uma, 0.015);
		for (double p : new double[] {ante / (double) N, veu / (double) N, reta / (double) N}) {
			assertTrue(p >= 0.10 && p <= 0.90, String.valueOf(p));
		}
	}

	@Test
	void asCombinacoes() {
		Random r = new Random(4122026);
		Map<String, Integer> vistas = new HashMap<>();
		for (int i = 0; i < N; i++) {
			vistas.merge(AparenciaDoAnjo.de(new UUID(r.nextLong(), r.nextLong())).chaveDiscreta(), 1, Integer::sum);
		}
		int maior = vistas.values().stream().mapToInt(Integer::intValue).max().orElse(0);
		System.out.println("[anjo] " + vistas.size() + " combinações em " + N + "; a mais comum " + maior);
		assertTrue(vistas.size() >= 4000, String.valueOf(vistas.size()));
		assertTrue(maior <= N / 100, String.valueOf(maior));
	}

	@Test
	void osTracosDaVitrine() {
		Random r = new Random(7);
		for (int i = 0; i < 2000; i++) {
			AparenciaDoAnjo a = AparenciaDoAnjo.de(new UUID(r.nextLong(), r.nextLong()));
			assertTrue(a.cumpre("veu") != a.cumpre("sem_veu"));
			assertTrue(a.cumpre("antebraco") != a.cumpre("sem_antebraco"));
			assertTrue(a.cumpre("reta") != a.cumpre("inclinada"));
			assertEquals(a.asas() == AparenciaDoAnjo.Asas.TOCOS, a.cumpre("tocos"));
			assertEquals(a.rosto() == AparenciaDoAnjo.Rosto.SEM_ROSTO, a.cumpre("sem_rosto"));
			assertEquals(a.sono() == AparenciaDoAnjo.Sono.BRACO_ESTENDIDO, a.cumpre("braco_estendido"));
		}
	}
}
