package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.terra.NoiteDoNether.Estado;

import org.junit.jupiter.api.Test;

/**
 * A JANELA DA NOITE DOS MOBS DO NETHER, sem {@code Level} (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 8.1, com as
 * correções dos críticos: a saída em 540, o atraso 539 antes de 24.000, o salto do sono vira SAINDO).
 */
class NoiteDoNetherTest {
	@Test
	void aJanelaPeloRelogio() {
		assertFalse(NoiteDoNether.noite(11_999));
		assertTrue(NoiteDoNether.noite(12_000));
		assertTrue(NoiteDoNether.noite(23_459));
		assertFalse(NoiteDoNether.noite(23_460));
		assertFalse(NoiteDoNether.noite(0));
		assertTrue(NoiteDoNether.noite(24_000L * 7 + 18_000), "o dayTime acima de 24.000");
		assertTrue(NoiteDoNether.noite(-6_000), "o dayTime negativo: -6.000 é 18.000 do dia anterior");
		assertFalse(NoiteDoNether.noite(-13_000), "-13.000 é 11.000");
	}

	@Test
	void asRampasPeloHash() {
		for (int h : new int[] {0, 1, -1, 299, 300, -300, Integer.MIN_VALUE, Integer.MAX_VALUE, 123_456_789}) {
			int r = NoiteDoNether.rampa(h);
			int s = NoiteDoNether.saida(h);
			assertTrue(r >= 0 && r < 300, "a rampa " + r);
			assertTrue(s >= 0 && s < 540, "a saída " + s);
			assertTrue(NoiteDoNether.SAIDA_INICIO + s < NoiteDoNether.DIA, "a saída cabe antes de 24.000: " + s);
		}
		assertEquals(540, NoiteDoNether.SAIDA_RAMPA);
		assertEquals(23_460, NoiteDoNether.SAIDA_INICIO);
	}

	@Test
	void oPanicoDeCadaUm() {
		// o hash 0: começa em 12.000, sai em 23.460
		assertFalse(NoiteDoNether.emPanico(0, 11_999));
		assertTrue(NoiteDoNether.emPanico(0, 12_000));
		assertTrue(NoiteDoNether.emPanico(0, 23_459));
		assertFalse(NoiteDoNether.emPanico(0, 23_460));
		// o hash 299 (a rampa 299; a saída 299)
		assertFalse(NoiteDoNether.emPanico(299, 12_298));
		assertTrue(NoiteDoNether.emPanico(299, 12_299));
		assertTrue(NoiteDoNether.emPanico(299, 23_758));
		assertFalse(NoiteDoNether.emPanico(299, 23_759));
		// o atraso 539 (a saída mais tarde): ainda em pânico em 23.998, fora em 23.999 e em 24.000 (o 0 do dia seguinte)
		assertTrue(NoiteDoNether.emPanico(539, 23_998));
		assertFalse(NoiteDoNether.emPanico(539, 23_999));
		assertFalse(NoiteDoNether.emPanico(539, 24_000));
		// o hash negativo
		assertTrue(NoiteDoNether.emPanico(-1, 18_000));
	}

	@Test
	void aMaquinaPelaHora() {
		// o começo
		assertEquals(Estado.BUSCANDO, NoiteDoNether.pelaHora(Estado.DIA, true, false));
		assertEquals(Estado.SUBINDO, NoiteDoNether.pelaHora(Estado.DIA, true, true), "o ghast sobe");
		assertEquals(Estado.DIA, NoiteDoNether.pelaHora(Estado.DIA, false, false));
		// no pânico, os estados da fuga ficam (o condutor os move)
		for (Estado e : new Estado[] {Estado.BUSCANDO, Estado.FUGINDO, Estado.ABRIGADO, Estado.SEM_ABRIGO, Estado.SUBINDO}) {
			assertEquals(e, NoiteDoNether.pelaHora(e, true, false));
			// fora do pânico, por QUALQUER caminho (o sono: de 12.500 para 0), todo estado da fuga vira SAINDO na hora
			assertEquals(Estado.SAINDO, NoiteDoNether.pelaHora(e, false, false), e.name());
		}
		// o SAINDO fica SAINDO fora do pânico (o condutor o leva ao DIA) e volta a BUSCANDO se a noite volta (o /time set)
		assertEquals(Estado.SAINDO, NoiteDoNether.pelaHora(Estado.SAINDO, false, false));
		assertEquals(Estado.BUSCANDO, NoiteDoNether.pelaHora(Estado.SAINDO, true, false));
	}

	@Test
	void oSaltoDoSono() {
		// o jogador dorme em 12.500: o relógio salta para 0 do dia seguinte
		int hash = 77;
		assertTrue(NoiteDoNether.emPanico(hash, 12_500));
		boolean depois = NoiteDoNether.emPanico(hash, 24_000);
		assertFalse(depois);
		assertEquals(Estado.SAINDO, NoiteDoNether.pelaHora(Estado.ABRIGADO, depois, false));
	}

	@Test
	void osEstadosDaFuga() {
		assertFalse(Estado.DIA.daFuga());
		assertFalse(Estado.SAINDO.daFuga());
		assertTrue(Estado.BUSCANDO.daFuga());
		assertTrue(Estado.ABRIGADO.daFuga());
		assertTrue(Estado.SUBINDO.daFuga());
	}
}
