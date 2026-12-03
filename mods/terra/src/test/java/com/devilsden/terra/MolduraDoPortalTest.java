package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * A moldura do portal dos bosses (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 3.1 e 3.3), a conta pura: a obsidiana
 * dos bosses serve SEMPRE (o cliente nunca apaga o portal que o servidor acendeu); a comum só onde a regra do Devils Den não vale; o resto
 * (a pedra, o ar) nunca. O quadro mínimo é o do jogo sem os cantos.
 */
class MolduraDoPortalTest {
	@Test
	void osDosBossesServemSempre() {
		assertTrue(PortalDosBosses.serveDeMoldura(true, false, true));
		assertTrue(PortalDosBosses.serveDeMoldura(true, false, false));
	}

	@Test
	void aComumSoForaDoDevilsDen() {
		assertFalse(PortalDosBosses.serveDeMoldura(false, true, true), "a comum acendeu no Devils Den");
		assertTrue(PortalDosBosses.serveDeMoldura(false, true, false), "a comum não acendeu fora do Devils Den (o jogo)");
	}

	@Test
	void oRestoNunca() {
		assertFalse(PortalDosBosses.serveDeMoldura(false, false, true));
		assertFalse(PortalDosBosses.serveDeMoldura(false, false, false));
	}

	@Test
	void oQuadroMinimoESemOsCantos() {
		// 2 × 3 por dentro: 2 em baixo, 2 em cima, 3 + 3 dos lados
		assertEquals(2 + 2 + 3 + 3, PortalDosBosses.QUADRO_MINIMO);
	}
}
