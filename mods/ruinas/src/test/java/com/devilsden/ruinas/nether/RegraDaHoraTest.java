package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A REGRA DA HORA DA NOITE (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 4.2 e 8.1): não nasce de 12.000 a 23.459. */
class RegraDaHoraTest {
	@Test
	void foraDaNoite() {
		assertTrue(RegraDaHora.foraDaNoite(11_999));
		assertFalse(RegraDaHora.foraDaNoite(12_000));
		assertFalse(RegraDaHora.foraDaNoite(18_000));
		assertFalse(RegraDaHora.foraDaNoite(23_459));
		assertTrue(RegraDaHora.foraDaNoite(23_460));
		assertTrue(RegraDaHora.foraDaNoite(24_000 + 6_000));
		assertFalse(RegraDaHora.foraDaNoite(24_000 * 3 + 13_000));
	}
}
