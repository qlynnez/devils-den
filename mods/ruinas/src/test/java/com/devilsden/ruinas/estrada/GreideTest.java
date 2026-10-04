package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
