package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * A CONTA DA BOLHA DOS 100 BLOCOS (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seções 5.1 e 7.1, e a decisão 3): bloqueia a
 * 99,9 blocos e libera a 100; inativa não bloqueia; desliga quando um jogador passa de 100 ou no primeiro amanhecer.
 */
class ProtecaoDoInicioTest {
	@Test
	void aBolhaBloqueiaAte100() {
		assertTrue(ProtecaoDoInicio.dentro(true, 99.9, 0.0));
		assertTrue(ProtecaoDoInicio.dentro(true, 0.0, -99.9));
		assertTrue(ProtecaoDoInicio.dentro(true, 70.0, 70.0), "a 98,99 na diagonal");
		assertFalse(ProtecaoDoInicio.dentro(true, 100.0, 0.0), "a 100 libera");
		assertFalse(ProtecaoDoInicio.dentro(true, 71.0, 71.0), "a 100,4 na diagonal");
		assertFalse(ProtecaoDoInicio.dentro(false, 0.0, 0.0), "inativa não bloqueia");
		assertTrue(ProtecaoDoInicio.dentro(true, 115.9, 0.0, 16.0), "a folga do diretor: até 116");
		assertFalse(ProtecaoDoInicio.dentro(true, 116.0, 0.0, 16.0));
	}

	@Test
	void aVigiaDesliga() {
		long ate = ProtecaoDoInicio.proximoAmanhecer(0L);
		assertEquals(24000L, ate);
		assertEquals(48000L, ProtecaoDoInicio.proximoAmanhecer(30000L));
		assertFalse(ProtecaoDoInicio.desliga(true, new double[] {0.0, 99.9 * 99.9}, 1000L, ate), "todos dentro, de dia");
		assertTrue(ProtecaoDoInicio.desliga(true, new double[] {0.0, 100.0 * 100.0}, 1000L, ate), "um jogador a 100");
		assertTrue(ProtecaoDoInicio.desliga(true, new double[] {0.0}, 24000L, ate), "o 1º amanhecer");
		assertFalse(ProtecaoDoInicio.desliga(true, new double[0], 23999L, ate), "sem jogador, até o amanhecer");
		assertFalse(ProtecaoDoInicio.desliga(false, new double[] {1.0E6}, 99999L, ate), "a desligada não liga de novo");
	}
}
