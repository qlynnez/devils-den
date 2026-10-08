package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Tipo;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/** O greide segue o terreno sem passar da subida máxima, passa por cima do vale estreito e chega no povoado na altura dele. */
class GreideTest {
	private static final Povoados POVOADOS = new Povoados(42, (x, z) -> false);
	private static final Povoado A = new Povoado(Tipo.VILA, 0, 0, 100, 11);
	private static final Povoado B = new Povoado(Tipo.VILA, 2000, 300, 100, 22);
	private static final Povoado C = new Povoado(Tipo.VILA, -500, 1800, 100, 33);

	@Test
	void noPlanoFicaNoPlano() {
		Greide g = new Greide((x, z) -> 70);
		Trecho t = POVOADOS.trecho(A, B);
		for (double s = 0; s <= t.comprimento(); s += 3) {
			assertEquals(70, g.altura(t, s), 1e-9);
		}
	}

	@Test
	void passaPorCimaDeUmValeEstreito() {
		// um vale de 16 blocos de largura e 20 de fundura cortando o caminho
		Greide g = new Greide((x, z) -> x >= 990 && x < 1006 ? 50 : 70);
		Trecho t = POVOADOS.trecho(A, B);
		double menor = Double.MAX_VALUE;
		for (double s = 0; s <= t.comprimento(); s += 1) {
			menor = Math.min(menor, g.altura(t, s));
		}
		assertTrue(menor > 68.5, "a estrada desceu no vale até " + menor);
	}

	@Test
	void sobeUmaRampaSemDegrauGrande() {
		// uma encosta: o chão sobe 30 blocos em 60 (meio bloco por bloco andado para leste), depois fica plano
		Greide g = new Greide((x, z) -> 64 + Math.max(0, Math.min(30, (x - 500) / 2)));
		Trecho t = POVOADOS.trecho(A, B);
		double maior = 0;
		for (double s = 0; s + 1 <= t.comprimento(); s += 1) {
			maior = Math.max(maior, Math.abs(g.altura(t, s + 1) - g.altura(t, s)));
		}
		assertTrue(maior <= Greide.INCLINACAO_MAXIMA + 1e-9, "subida de " + maior + " bloco por bloco");
	}

	@Test
	void numPenhascoAEstradaNaoViraEscada() {
		// um degrau de 40 blocos no meio do caminho: a estrada sobe no máximo 1 bloco a cada 3
		Greide g = new Greide((x, z) -> x < 1000 ? 60 : 100);
		Trecho t = POVOADOS.trecho(A, B);
		double maior = 0;
		for (double s = 0; s + 1 <= t.comprimento(); s += 1) {
			maior = Math.max(maior, Math.abs(g.altura(t, s + 1) - g.altura(t, s)));
		}
		assertTrue(maior <= Greide.INCLINACAO_MAXIMA + 1e-9, "subida de " + maior + " bloco por bloco");
		assertEquals(g.alturaDoNo(A), g.altura(t, 0), 1e-9);
		assertEquals(g.alturaDoNo(B), g.altura(t, t.comprimento()), 1e-9);
	}

	@Test
	void duasEstradasChegamNoPovoadoNaMesmaAltura() {
		Greide g = new Greide((x, z) -> 60 + (int) (10 * Math.sin(x / 50.0) + 8 * Math.cos(z / 70.0)));
		Trecho ab = POVOADOS.trecho(A, B);
		Trecho ac = POVOADOS.trecho(A, C);
		assertEquals(g.alturaDoNo(A), g.altura(ab, 0), 1e-9);
		assertEquals(g.alturaDoNo(A), g.altura(ac, 0), 1e-9);
		assertEquals(g.alturaDoNo(B), g.altura(ab, ab.comprimento()), 1e-9);
	}

	/**
	 * As cotas da passagem de nível (o ajuste do dono de 07/10/2026; a conta do Greide, sem o trilho): no trecho plano a
	 * rodovia fica na cota; na rampa, a até RAMPA_DA_PASSAGEM·d dela; a subida nunca passa de 1 em 3; além da rampa (a até
	 * ALCANCE_DA_RAMPA) é o greide base; a segunda cota que não cabe com a primeira (a rodovia não sobe tanto entre as duas)
	 * fica de fora; e o alcanca (o que o trilho pergunta antes) diz o mesmo que a conta da rodovia.
	 */
	@Test
	void aCotaDaPassagemDeNivel() {
		Greide.Chao encosta = (x, z) -> 64 + x / 40 + (int) (3 * Math.sin(x / 23.0));
		Trecho t = POVOADOS.trecho(A, B);
		double s0 = 1000;
		double s1 = 1012;
		Greide base = new Greide(encosta);
		double v = Math.floor(base.alturaBase(t, (s0 + s1) / 2)) - 2 + Greide.NO_BLOCO;
		assertTrue(base.alcanca(t, s0, s1, v), "a cota de teste não cabe");
		assertTrue(!base.alcanca(t, s0, s1, v - 4), "a cota 4 blocos mais longe coube");
		Greide g = new Greide(encosta);
		Greide.Cota primeira = new Greide.Cota(s0, s1, v);
		// a segunda, 20 blocos depois e 6 acima: a rodovia não sobe 6 em 20 no cone de 1 em 4
		Greide.Cota segunda = new Greide.Cota(s1 + 20, s1 + 30, v + 6);
		g.ligarCotas(r -> List.of(primeira, segunda));
		Greide so = new Greide(encosta);
		so.ligarCotas(r -> List.of(primeira));
		double maior = 0;
		double alcance = 0;
		for (double s = 0; s + 1 <= t.comprimento(); s += 0.5) {
			double a = g.altura(t, s);
			assertEquals(so.altura(t, s), a, 1e-12, "a segunda cota entrou em " + s);
			maior = Math.max(maior, Math.abs(g.altura(t, s + 1) - a));
			double d = Math.max(0, Math.max(s0 - s, s - s1));
			if (d == 0) {
				assertEquals(v, a, 1e-12, "fora da cota em " + s);
			} else if (d > Greide.ALCANCE_DA_RAMPA) {
				assertEquals(base.alturaBase(t, s), a, 1e-12, "a rampa passou do alcance em " + s);
			} else {
				assertTrue(Math.abs(a - v) <= Greide.RAMPA_DA_PASSAGEM * d + 1e-9, "fora do cone em " + s);
				if (Math.abs(a - base.alturaBase(t, s)) > 1e-9) {
					alcance = Math.max(alcance, d);
				}
			}
		}
		assertTrue(maior <= Greide.INCLINACAO_MAXIMA + 1e-9, "subida de " + maior);
		assertTrue(alcance > 4, "a rampa não mexeu na rodovia: " + alcance);
		System.out.printf(java.util.Locale.ROOT, "[medida] a cota de teste: a rampa até %.0f blocos da cota, a maior subida %.3f por bloco%n", alcance,
				maior);
	}

	/**
	 * O TRECHO FIXO (a revisão de 08/10/2026: debaixo do viaduto do trilho, em cima do trilho que passa por baixo): o fixo que
	 * vem antes recusa a cota cuja rampa encosta nele (a rodovia fica no base, e o vão medido nela continua); o fixo que vem
	 * depois só segura o que já está lá (a cota de mais prioridade fica); e o fixo longe não muda nada.
	 */
	@Test
	void oFixoSeguraARodovia() {
		Greide.Chao encosta = (x, z) -> 64 + x / 40 + (int) (3 * Math.sin(x / 23.0));
		Trecho t = POVOADOS.trecho(A, B);
		double s0 = 1000;
		double s1 = 1012;
		Greide base = new Greide(encosta);
		double v = Math.floor(base.alturaBase(t, (s0 + s1) / 2)) - 2 + Greide.NO_BLOCO;
		Greide.Cota cota = new Greide.Cota(s0, s1, v);
		Greide.Cota perto = Greide.Cota.fixo(s1 + 4, s1 + 12);
		Greide.Cota longe = Greide.Cota.fixo(s1 + 200, s1 + 210);
		Greide so = new Greide(encosta);
		so.ligarCotas(r -> List.of(cota));
		Greide fixoAntes = new Greide(encosta);
		fixoAntes.ligarCotas(r -> List.of(perto, cota));
		Greide fixoDepois = new Greide(encosta);
		fixoDepois.ligarCotas(r -> List.of(cota, perto));
		Greide fixoLonge = new Greide(encosta);
		fixoLonge.ligarCotas(r -> List.of(longe, cota));
		boolean mexeu = false;
		for (double s = 0; s <= t.comprimento(); s += 0.5) {
			assertEquals(base.alturaBase(t, s), fixoAntes.altura(t, s), 1e-12, "a cota entrou com a rampa no fixo, em " + s);
			assertEquals(so.altura(t, s), fixoDepois.altura(t, s), 1e-12, "o fixo de depois mexeu na cota, em " + s);
			assertEquals(so.altura(t, s), fixoLonge.altura(t, s), 1e-12, "o fixo longe mexeu na cota, em " + s);
			mexeu |= Math.abs(so.altura(t, s) - base.alturaBase(t, s)) > 1e-9 && s > s1 + 4;
		}
		assertTrue(mexeu, "a rampa da cota de teste não chega no fixo: o teste não separa");
		// a montagem diz o mesmo antes (o que o trilho pergunta ao escolher a cota)
		Greide.Montagem m = base.montagem(t);
		assertTrue(m.cabe(cota));
		m.por(perto);
		assertTrue(!m.cabe(cota), "a montagem aceitou a cota encostada no fixo");
	}
}
