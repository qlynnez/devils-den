package com.devilsden.atmosfera;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** A neblina "visível apenas pela manhã e dissipando ao longo do dia" (pedido do dono, 03/10/2026). */
class NeblinaDaManhaTest {
	@Test
	void cheiaNoAmanhecer() {
		assertEquals(1.0, NeblinaDaManha.fator(23500), 1e-9);
		assertEquals(1.0, NeblinaDaManha.fator(0), 1e-9);
		assertEquals(1.0, NeblinaDaManha.fator(999), 1e-9);
	}

	@Test
	void sumiuDaTardeAteAMadrugada() {
		for (long t : new long[] {6000, 9000, 12000, 15000, 18000, 21000}) {
			assertEquals(0.0, NeblinaDaManha.fator(t), 1e-9, "hora " + t);
		}
	}

	@Test
	void dissipaAoLongoDaManha() {
		double antes = 1.0;
		for (long t = 1000; t <= 6000; t += 250) {
			double agora = NeblinaDaManha.fator(t);
			assertTrue(agora <= antes, "a neblina voltou a crescer em " + t);
			antes = agora;
		}
		double meio = NeblinaDaManha.fator(3500);
		assertTrue(meio > 0.3 && meio < 0.7, "no meio da manhã, meia neblina: " + meio);
	}

	@Test
	void seFormaNaMadrugadaSemPulo() {
		assertEquals(0.0, NeblinaDaManha.fator(21500), 1e-9);
		assertTrue(NeblinaDaManha.fator(22250) > 0.3 && NeblinaDaManha.fator(22250) < 0.7);
		assertEquals(1.0, NeblinaDaManha.fator(23000), 1e-9);
	}

	@Test
	void valeEmQualquerDia() {
		assertEquals(NeblinaDaManha.fator(2000), NeblinaDaManha.fator(24000L * 37 + 2000), 1e-12);
		assertEquals(NeblinaDaManha.fator(23400), NeblinaDaManha.fator(-600), 1e-12);
	}
}
