package com.devilsden.criaturas.novas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.novas.comum.EstadoDaEstatua;
import com.devilsden.criaturas.novas.comum.ParametrosDasNovas;
import com.devilsden.terra.NoiteDoNether;

import org.junit.jupiter.api.Test;

/**
 * O RELÓGIO DAS ESTÁTUAS (as criaturas novas, 04/12/2026; a especificação 08, 9.1). Para 3 hashes: a estátua acorda em 12.000 + a rampa e
 * volta à pedra em 23.460 + a saída, iguais ao {@link NoiteDoNether#emPanico} da fuga; a bolha e o Pacífico seguram; a gárgula volta ao
 * poleiro de 22.500 + a rampa; o sono que pula o relógio (de 13.000 para o amanhecer do dia seguinte) a devolve à pedra.
 */
class EstadoDaEstatuaTest {
	static final int[] HASHES = {0, 1_234_567, -987_654_321};

	@Test
	void acordaEVoltaComAFuga() {
		for (int h : HASHES) {
			int acorda = NoiteDoNether.PANICO_INICIO + NoiteDoNether.rampa(h);
			int volta = NoiteDoNether.SAIDA_INICIO + NoiteDoNether.saida(h);
			assertFalse(EstadoDaEstatua.acordada(h, acorda - 1, false, false), "antes da rampa: " + h);
			assertTrue(EstadoDaEstatua.acordada(h, acorda, false, false), "na rampa: " + h);
			assertTrue(EstadoDaEstatua.acordada(h, volta - 1, false, false), "antes da saída: " + h);
			assertFalse(EstadoDaEstatua.acordada(h, volta, false, false), "na saída: " + h);
			for (long t = 0; t < 2 * NoiteDoNether.DIA; t += 37) {
				assertEquals(NoiteDoNether.emPanico(h, t), EstadoDaEstatua.acordada(h, t, false, false), "o relógio da fuga em " + t);
			}
		}
	}

	@Test
	void aBolhaEOPacificoSeguram() {
		for (int h : HASHES) {
			assertFalse(EstadoDaEstatua.acordada(h, 18_000, true, false), "a bolha");
			assertFalse(EstadoDaEstatua.acordada(h, 18_000, false, true), "o Pacífico");
			assertTrue(EstadoDaEstatua.acordada(h, 18_000, false, false));
		}
	}

	@Test
	void aHoraDeVoltarAoPoleiro() {
		for (int h : HASHES) {
			int v = ParametrosDasNovas.VOLTA_AO_POLEIRO + NoiteDoNether.rampa(h);
			assertFalse(EstadoDaEstatua.horaDeVoltar(h, v - 1));
			assertTrue(EstadoDaEstatua.horaDeVoltar(h, v));
			assertFalse(EstadoDaEstatua.horaDeVoltar(h, 6_000), "de dia não há volta: já é pedra");
		}
	}

	@Test
	void oSonoPulaORelogio() {
		for (int h : HASHES) {
			long noite = 13_000L + 5L * NoiteDoNether.DIA;
			assertTrue(EstadoDaEstatua.acordada(h, noite, false, false));
			long acordou = (NoiteDoNether.numero(noite) + 1) * NoiteDoNether.DIA;
			assertFalse(EstadoDaEstatua.acordada(h, acordou, false, false), "o amanhecer depois do sono");
		}
	}
}
