package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * As cores da tela da vitória por NÚMERO (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 5.3; o dono é daltônico): o
 * título e as linhas contra o fundo com o contraste WCAG de pelo menos 10:1 (medido: o título 15,6:1; as linhas 10,7:1).
 */
class TelaDaVitoriaCoresTest {
	@Test
	void oTextoSeSeparaDoFundoPeloBrilho() {
		double titulo = CoresDaVitoria.contraste(CoresDaVitoria.TITULO, CoresDaVitoria.FUNDO);
		double linha = CoresDaVitoria.contraste(CoresDaVitoria.LINHA, CoresDaVitoria.FUNDO);
		assertTrue(titulo >= CoresDaVitoria.CONTRASTE_MINIMO, "o título: " + titulo);
		assertTrue(linha >= CoresDaVitoria.CONTRASTE_MINIMO, "as linhas: " + linha);
		assertTrue(titulo > linha, "o título não é o mais claro");
	}

	@Test
	void oContrasteDoBrancoComOPretoE21() {
		double c = CoresDaVitoria.contraste(0xFFFFFFFF, 0xFF000000);
		assertTrue(Math.abs(c - 21.0) < 1e-9, "a conta WCAG: " + c);
	}
}
