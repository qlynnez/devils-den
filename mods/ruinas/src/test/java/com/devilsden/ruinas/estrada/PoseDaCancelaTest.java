package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FichaDaCancela.Cruz;
import com.devilsden.ruinas.estrada.FichaDaCancela.Lanca;
import com.devilsden.ruinas.estrada.FichaDaCancela.Mastro;
import com.devilsden.ruinas.estrada.FichaDaCancela.Sinal;
import com.devilsden.ruinas.estrada.PoseDaCancela.Desenho;
import com.devilsden.ruinas.estrada.PoseDaCancela.Matriz;
import com.devilsden.ruinas.estrada.PoseDaCancela.Peca;

/**
 * A convenção dos giros da cancela (o M4A1a; a lição [[a-convencao-do-sinal-mora-num-lugar-so]]): a lança aponta
 * para o rumo da ficha (o do Carro.rumo: 0 sul, 90 oeste, vetor (-sen, cos)) em qualquer ângulo, sobe com a erguida,
 * o pedaço e o mastro deitados seguem o rumo deles e o mastro deitado fica com a frente para cima. Conferido pelos
 * pontos (a ponta, as pontas dos eixos) nos casos tortos (rumos quebrados, a lança erguida e pendendo), não só no
 * rumo 0. A Matriz faz o que o PoseStack faz (os giros do Axis do jogo, pela mão direita).
 */
class PoseDaCancelaTest {
	private static final double EPS = 1e-9;

	private static FichaDaCancela ficha(Lanca lanca, double rumo, double erguida, double comprimento) {
		return new FichaDaCancela(lanca, (float) rumo, (float) erguida, (float) comprimento, false, 0, 0, 0, 0, 0, 0, Mastro.INTEIRO, 0, 0, 0, 0, 0,
				0, Sinal.APAGADO, Cruz.INTEIRA);
	}

	@Test
	void oRumoDoVetorEOInverso() {
		double[] sul = PoseDaCancela.vetorDoRumo(0);
		assertEquals(0, sul[0], EPS);
		assertEquals(1, sul[1], EPS);
		double[] oeste = PoseDaCancela.vetorDoRumo(90);
		assertEquals(-1, oeste[0], EPS);
		assertEquals(0, oeste[1], EPS);
		for (double r = 0; r < 360; r += 7.25) {
			double[] v = PoseDaCancela.vetorDoRumo(r);
			assertEquals(r, PoseDaCancela.rumoDoVetor(v[0], v[1]), 1e-6);
			assertEquals(1, Math.hypot(v[0], v[1]), EPS);
		}
	}

	@Test
	void aRotacao16OlhaParaORumo() {
		for (int r = 0; r < 16; r++) {
			assertEquals(r, PoseDaCancela.rotacao16(r * 22.5));
			assertEquals(r, PoseDaCancela.rotacao16(r * 22.5 + 10));
			assertEquals(r * 22.5, PoseDaCancela.rumoDaRotacao16(r), EPS);
		}
		assertEquals(0, PoseDaCancela.rotacao16(359));
		assertEquals(8, PoseDaCancela.rotacao16(-180));
		// 0 olha para o sul (+z), 4 para o oeste (-x), 8 para o norte, 12 para o leste
		assertEquals(1, PoseDaCancela.vetorDoRumo(PoseDaCancela.rumoDaRotacao16(0))[1], EPS);
		assertEquals(-1, PoseDaCancela.vetorDoRumo(PoseDaCancela.rumoDaRotacao16(4))[0], EPS);
		assertEquals(-1, PoseDaCancela.vetorDoRumo(PoseDaCancela.rumoDaRotacao16(8))[1], EPS);
		assertEquals(1, PoseDaCancela.vetorDoRumo(PoseDaCancela.rumoDaRotacao16(12))[0], EPS);
	}

	/** A ponta da lança, vista do pivô, fica no rumo dela, na altura da erguida, em qualquer ângulo. */
	@Test
	void aLancaApontaParaORumoEmQualquerAngulo() {
		for (double rumo = 0; rumo < 360; rumo += 13.7) {
			for (double erguida : new double[] {0, 2.5, 33, 80, -20}) {
				FichaDaCancela f = ficha(Lanca.ABAIXADA, rumo, erguida, 3.7);
				double[] pv = PoseDaCancela.pivo(f);
				double[] pt = PoseDaCancela.pontaDaLanca(f);
				double[] v = PoseDaCancela.vetorDoRumo(rumo);
				double h = 3.7 * Math.cos(Math.toRadians(erguida));
				assertEquals(v[0] * h, pt[0] - pv[0], 1e-6, "rumo " + rumo + ", erguida " + erguida);
				assertEquals(v[1] * h, pt[2] - pv[2], 1e-6, "rumo " + rumo + ", erguida " + erguida);
				assertEquals(3.7 * Math.sin(Math.toRadians(erguida)), pt[1] - pv[1], 1e-6);
			}
		}
	}

	/**
	 * O pivô fica na altura dele, ao lado do mastro (no plano da lança, fora do cano) e ATRÁS dele: do lado oposto à
	 * frente da caixa, para onde o sinal e a cruz olham (⛑ 07/10/2026, a revisão: na frente, a lança levantada
	 * atravessava a caixa de luz). A frente da caixa (o -Z do modelo girado) é o frenteDaCaixa do rumo.
	 */
	@Test
	void oPivoFicaAtrasDoMastro() {
		for (double rumo = 0; rumo < 360; rumo += 17.5) {
			FichaDaCancela f = ficha(Lanca.ABAIXADA, rumo, 0, 3);
			double[] pv = PoseDaCancela.pivo(f);
			assertEquals(PoseDaCancela.PIVO_Y, pv[1], EPS);
			assertEquals(Math.abs(0.5 - PoseDaCancela.PIVO_Z), Math.hypot(pv[0] - 0.5, pv[2] - 0.5), 1e-9);
			assertTrue(Math.hypot(pv[0] - 0.5, pv[2] - 0.5) > 0.125 + 1.5 / 16, "a lança fora do cano");
			// o desvio do pivô é de lado (perpendicular à lança)
			double[] v = PoseDaCancela.vetorDoRumo(rumo);
			assertEquals(0, (pv[0] - 0.5) * v[0] + (pv[2] - 0.5) * v[1], 1e-9);
			// a frente da caixa: o -Z do modelo da CAIXA desenhado; o pivô fica do outro lado
			Matriz m = new Matriz();
			PoseDaCancela.desenhar(f, true, m);
			Desenho caixa = m.desenhos().get(0);
			assertEquals(Peca.CAIXA, caixa.peca());
			double[] frente = PoseDaCancela.vetorDoRumo(PoseDaCancela.frenteDaCaixa(rumo));
			assertEquals(frente[0], -caixa.eixoZ()[0], 1e-9, "a frente da caixa no rumo " + rumo);
			assertEquals(frente[1], -caixa.eixoZ()[2], 1e-9, "a frente da caixa no rumo " + rumo);
			assertTrue((pv[0] - 0.5) * frente[0] + (pv[2] - 0.5) * frente[1] < -0.3, "o pivô atrás do mastro, no rumo " + rumo);
		}
		assertEquals(270, PoseDaCancela.frenteDaCaixa(0), EPS);
		assertEquals(0, PoseDaCancela.frenteDaCaixa(90), EPS);
		assertEquals(180, PoseDaCancela.frenteDaCaixa(270), EPS);
	}

	/** O desenho e a conta da ponta concordam: o fim do último gomo é a ponta da lança; a caixa gira com a lança. */
	@Test
	void oDesenhoBateComAConta() {
		for (double comprimento : new double[] {0.7, 2.4, 3.7, 4.5}) {
			FichaDaCancela f = ficha(Lanca.ABAIXADA, 33, 2, comprimento);
			Matriz m = new Matriz();
			PoseDaCancela.desenhar(f, true, m);
			List<Desenho> gomos = new ArrayList<>();
			Desenho caixa = null;
			for (Desenho d : m.desenhos()) {
				if (d.peca() == Peca.LANCA || d.peca() == Peca.PONTA) {
					gomos.add(d);
				}
				if (d.peca() == Peca.CAIXA) {
					caixa = d;
				}
			}
			assertEquals(Math.max(1, Math.round(comprimento)), gomos.size(), "gomos de " + comprimento);
			assertEquals(Peca.PONTA, gomos.get(gomos.size() - 1).peca());
			double[] fim = gomos.get(gomos.size() - 1).ponto(1, 0.5, 0.5);
			double[] pt = PoseDaCancela.pontaDaLanca(f);
			for (int i = 0; i < 3; i++) {
				assertEquals(pt[i], fim[i], 1e-9);
			}
			double[] v = PoseDaCancela.vetorDoRumo(33);
			assertEquals(v[0], caixa.eixoX()[0], 1e-9);
			assertEquals(v[1], caixa.eixoX()[2], 1e-9);
		}
	}

	/** A lança partida: o toco termina na PARTIDA, e o pedaço no chão começa na PARTIDA virada (a ponta para trás). */
	@Test
	void aQuebradaTemAsPontasPartidas() {
		FichaDaCancela f = new FichaDaCancela(Lanca.QUEBRADA, 120, -15, 1.4F, true, 1.2F, 0, -0.8F, 145, 0, 2.2F, Mastro.INTEIRO, 0, 0, 0, 0, 0, 0,
				Sinal.APAGADO, Cruz.INTEIRA);
		Matriz m = new Matriz();
		PoseDaCancela.desenhar(f, true, m);
		List<Desenho> partidas = new ArrayList<>();
		for (Desenho d : m.desenhos()) {
			if (d.peca() == Peca.PARTIDA_DESBOTADA) {
				partidas.add(d);
			}
		}
		assertEquals(2, partidas.size());
		double[] v = PoseDaCancela.vetorDoRumo(145);
		// a do pedaço está virada: o +X dela aponta contra o rumo do pedaço
		assertEquals(-v[0], partidas.get(1).eixoX()[0], 1e-9);
		assertEquals(-v[1], partidas.get(1).eixoX()[2], 1e-9);
		double[] e = PoseDaCancela.eixoDoPedaco(f);
		assertEquals(2.2 * v[0], e[3] - e[0], 1e-6);
		assertEquals(2.2 * v[1], e[5] - e[2], 1e-6);
		assertEquals(PoseDaCancela.MEIA_ALTURA_DA_LANCA, e[1], 1e-9);
	}

	/** O mastro deitado: o eixo ao longo do rumo, na altura do raio do poste, e a frente do sinal e da cruz para cima. */
	@Test
	void oMastroDeitadoFicaComAFrenteParaCima() {
		for (double rumo = 0; rumo < 360; rumo += 22.5) {
			FichaDaCancela f = new FichaDaCancela(Lanca.SEM_LANCA, 0, 0, 0, false, 0, 0, 0, 0, 0, 0, Mastro.DERRUBADO, 0.8F, 0.5F, 0.3F,
					(float) rumo, 0, 2, Sinal.QUEBRADO, Cruz.MEIA);
			double[] e = PoseDaCancela.eixoDoMastro(f);
			double[] v = PoseDaCancela.vetorDoRumo(rumo);
			double comp = f.comprimentoDoMastroDeitado();
			assertEquals(0.8, e[0], 1e-6);
			assertEquals(0.5 + PoseDaCancela.RAIO_DO_POSTE, e[1], 1e-6);
			assertEquals(comp * v[0], e[3] - e[0], 1e-6);
			assertEquals(0, e[4] - e[1], 1e-6);
			assertEquals(comp * v[1], e[5] - e[2], 1e-6);
			double[] frente = PoseDaCancela.frenteDoMastroDeitado(f);
			assertEquals(1, frente[1], 1e-9, "a frente do mastro deitado no rumo " + rumo);
			// o desenho põe 2 postes, o sinal e a cruz, nessa ordem, ao longo do eixo
			Matriz m = new Matriz();
			PoseDaCancela.desenhar(f, false, m);
			List<Peca> ordem = new ArrayList<>();
			for (Desenho d : m.desenhos()) {
				ordem.add(d.peca());
			}
			assertEquals(List.of(Peca.POSTE, Peca.POSTE, Peca.SINAL, Peca.CRUZ), ordem);
			assertEquals(Cruz.MEIA.ordinal(), m.desenhos().get(3).estado());
		}
	}

	/** O pé toco (o mastro derrubado) não tem caixa nem lança; o alcance cobre o desenho. */
	@Test
	void oTocoNaoTemCaixa() {
		FichaDaCancela f = FichaDaCancela.abaixada(10, 3.5F);
		Matriz m = new Matriz();
		PoseDaCancela.desenhar(f, false, m);
		assertTrue(m.desenhos().isEmpty());
		Matriz n = new Matriz();
		PoseDaCancela.desenhar(f, true, n);
		for (Desenho d : n.desenhos()) {
			double[] p = d.ponto(0.5, 0.5, 0.5);
			assertTrue(Math.hypot(p[0] - 0.5, p[2] - 0.5) <= f.alcance(), "a peça " + d.peca() + " fora do alcance");
		}
	}
}
