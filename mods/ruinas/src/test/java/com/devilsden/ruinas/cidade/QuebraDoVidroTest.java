package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.bloco.VidroQuebravel.Estagio;

/**
 * O GOLPE NO VIDRO (a frente 2G da atualização de variação, 17/10/2026; o plano da variação, §6.1, "As provas"): a tabela soma 1 (com os
 * dois modificadores também), a média de cliques até o vão (2,9 no comum e 1,9 no fumê, ±0,2), o estouro de primeira, o ponto mais perto
 * (dos 9 de dentro), o acerto em px do modelo nos dois eixos, a metade que sobra longe do ponto. Conta pura: nenhum registro do jogo.
 */
class QuebraDoVidroTest {
	@Test
	void aTabelaSomaUm() {
		for (boolean fume : new boolean[] {false, true}) {
			for (Estagio de : Estagio.values()) {
				for (boolean longe : new boolean[] {false, true}) {
					for (boolean ferramenta : new boolean[] {false, true}) {
						double[] c = QuebraDoVidro.chances(de, fume, longe, ferramenta);
						double soma = 0;
						for (int k = 0; k < c.length; k++) {
							assertTrue(c[k] >= 0, "chance negativa");
							// do estágio de agora só se vai para a frente (nunca volta nem fica)
							assertTrue(k + 1 > de.ordinal() || c[k] == 0, de + " volta para " + k);
							soma += c[k];
						}
						assertEquals(1.0, soma, 1e-12, "a linha " + de + (fume ? " fumê" : " comum") + " longe " + longe + " ferramenta " + ferramenta);
					}
				}
			}
		}
	}

	@Test
	void aMediaDeCliquesEOEstouroDePrimeira() {
		double comum = QuebraDoVidro.mediaDeCliques(false);
		double fume = QuebraDoVidro.mediaDeCliques(true);
		System.out.printf("[medida] a média de cliques até o vão: o comum %.3f, o fumê %.3f%n", comum, fume);
		assertEquals(2.9, comum, 0.2);
		assertEquals(1.9, fume, 0.2);
		// a cadeia sorteada (200 mil vidros de cada) bate com a conta
		for (boolean f : new boolean[] {false, true}) {
			SplittableRandom r = new SplittableRandom(2020);
			long cliques = 0;
			int vidros = 200_000;
			for (int i = 0; i < vidros; i++) {
				Estagio e = Estagio.INTEIRO;
				while (e != null) {
					e = QuebraDoVidro.proximo(e, f, false, false, r.nextDouble());
					cliques++;
				}
			}
			double media = cliques / (double) vidros;
			System.out.printf("[medida] sorteado (%s): %.3f cliques%n", f ? "fumê" : "comum", media);
			assertEquals(f ? fume : comum, media, 0.02);
		}
		// o comum estoura de primeira em 10% (15% contando o estilhaçado); o fumê em 35% (50%)
		double[] c = QuebraDoVidro.chances(Estagio.INTEIRO, false, false, false);
		double[] fu = QuebraDoVidro.chances(Estagio.INTEIRO, true, false, false);
		assertEquals(0.10, c[QuebraDoVidro.VAO], 1e-12);
		assertEquals(0.15, c[QuebraDoVidro.VAO] + c[3], 1e-12);
		assertEquals(0.35, fu[QuebraDoVidro.VAO], 1e-12);
		assertEquals(0.50, fu[QuebraDoVidro.VAO] + fu[3], 1e-12);
		// o estilhaçado sempre some no próximo golpe
		assertNull(QuebraDoVidro.proximo(Estagio.ESTILHACADO, false, false, false, 0.0));
	}

	@Test
	void osModificadores() {
		// o golpe longe do ponto: +20% no vão, o resto na proporção
		double[] t = QuebraDoVidro.chances(Estagio.TRINCADO, false, true, false);
		assertEquals(0.40, t[QuebraDoVidro.VAO], 1e-12);
		assertEquals(0.40 * 0.6 / 0.8, t[1], 1e-12);
		// a ferramenta dobra o vão do inteiro (e só do inteiro)
		assertEquals(0.20, QuebraDoVidro.chances(Estagio.INTEIRO, false, false, true)[QuebraDoVidro.VAO], 1e-12);
		assertEquals(0.70, QuebraDoVidro.chances(Estagio.INTEIRO, true, false, true)[QuebraDoVidro.VAO], 1e-12);
		assertEquals(0.20, QuebraDoVidro.chances(Estagio.TRINCADO, false, false, true)[QuebraDoVidro.VAO], 1e-12);
		// o longe não vale no inteiro (não há ponto de antes)
		assertEquals(0.10, QuebraDoVidro.chances(Estagio.INTEIRO, false, true, false)[QuebraDoVidro.VAO], 1e-12);
	}

	@Test
	void oProximoSegueATabela() {
		for (boolean fume : new boolean[] {false, true}) {
			for (Estagio de : Estagio.values()) {
				double[] c = QuebraDoVidro.chances(de, fume, false, false);
				int[] conta = new int[5];
				int n = 100_000;
				for (int i = 0; i < n; i++) {
					Estagio para = QuebraDoVidro.proximo(de, fume, false, false, (i + 0.5) / n);
					conta[para == null ? QuebraDoVidro.VAO : para.ordinal() - 1]++;
				}
				for (int k = 0; k < 5; k++) {
					assertEquals(c[k], conta[k] / (double) n, 2e-5, de + " para " + k);
				}
			}
		}
	}

	@Test
	void oPontoMaisPerto() {
		for (double u = 0; u <= 16; u += 0.25) {
			for (double v = 0; v <= 16; v += 0.25) {
				int p = QuebraDoVidro.pontoMaisPerto(u, v);
				double melhor = Double.MAX_VALUE;
				for (int q = 0; q < QuebraDoVidro.PONTOS; q++) {
					melhor = Math.min(melhor, QuebraDoVidro.distancia(q, u, v));
				}
				assertEquals(melhor, QuebraDoVidro.distancia(p, u, v), 1e-9, "o acerto (" + u + ", " + v + ") foi para " + p);
			}
		}
		assertEquals(0, QuebraDoVidro.pontoMaisPerto(4, 4));
		assertEquals(4, QuebraDoVidro.pontoMaisPerto(8, 8));
		assertEquals(8, QuebraDoVidro.pontoMaisPerto(12, 12));
		assertEquals(2, QuebraDoVidro.pontoMaisPerto(15, 0.5));
		assertEquals(6, QuebraDoVidro.pontoMaisPerto(0, 16));
	}

	@Test
	void oAcertoNoModelo() {
		// a placa do eixo x: o u é o x do bloco; a do eixo z: o z (o y 90 do blockstate leva o x do modelo para o z do mundo)
		assertArrayEquals(new double[] {4, 12}, QuebraDoVidro.noModelo(100.25, 64.75, -20.5, 100, 64, -21, true), 1e-9);
		assertArrayEquals(new double[] {8, 2}, QuebraDoVidro.noModelo(-5.5, 10.125, 30.5, -6, 10, 30, false), 1e-9);
		// o acerto na beira não sai de 0 a 16
		assertArrayEquals(new double[] {16, 0}, QuebraDoVidro.noModelo(101.0, 64.0, 0, 100, 64, 0, true), 1e-9);
	}

	@Test
	void aMetadeSobraLongeDoPonto() {
		for (int p = 0; p < QuebraDoVidro.PONTOS; p++) {
			int[] r = QuebraDoVidro.metadeQueSobrou(p);
			assertEquals(128, (r[2] - r[0]) * (r[3] - r[1]), "a metade do ponto " + p);
			double cu = (r[0] + r[2]) / 2.0;
			double cv = (r[1] + r[3]) / 2.0;
			// o centro da metade que caiu é o espelho do da que sobrou pelo meio da placa
			double du = 16 - cu;
			double dv = 16 - cv;
			assertTrue(QuebraDoVidro.distancia(p, cu, cv) > QuebraDoVidro.distancia(p, du, dv) - 1e-9, "a metade do ponto " + p + " ficou do lado dele");
			assertTrue(QuebraDoVidro.arteDoEstilhacado(p) >= 0 && QuebraDoVidro.arteDoEstilhacado(p) < 3);
		}
		// as quatro metades aparecem (a da esquerda, a da direita, a de baixo, a de cima)
		java.util.Set<String> formas = new java.util.HashSet<>();
		for (int p = 0; p < QuebraDoVidro.PONTOS; p++) {
			formas.add(java.util.Arrays.toString(QuebraDoVidro.metadeQueSobrou(p)));
		}
		assertEquals(4, formas.size(), "as metades: " + formas);
	}
}
