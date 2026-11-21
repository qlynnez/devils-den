package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.devilsden.criaturas.noite.JanelaDaNoite;
import com.devilsden.criaturas.noite.JanelaDaNoite.Momento;

import org.junit.jupiter.api.Test;

/** A janela da noite por faixa do relógio (a lista da V0, V0-22): as bordas e os saltos do relógio. */
class JanelaDaNoiteTest {
	@Test
	void asBordasDaFaixa() {
		assertFalse(JanelaDaNoite.podeHaver(12_599));
		assertTrue(JanelaDaNoite.podeHaver(12_600));
		assertTrue(JanelaDaNoite.podeHaver(23_459));
		assertFalse(JanelaDaNoite.podeHaver(23_460));
		assertFalse(JanelaDaNoite.podeHaver(0));
		assertFalse(JanelaDaNoite.podeHaver(6_000));
		assertFalse(JanelaDaNoite.podeHaver(23_999));
	}

	@Test
	void osMomentos() {
		assertEquals(Momento.DIA, JanelaDaNoite.momento(12_599));
		assertEquals(Momento.REVELACAO, JanelaDaNoite.momento(12_600));
		assertEquals(Momento.REVELACAO, JanelaDaNoite.momento(12_999));
		assertEquals(Momento.CACADAS, JanelaDaNoite.momento(13_000));
		assertEquals(Momento.CACADAS, JanelaDaNoite.momento(18_000));
		assertEquals(Momento.CACADAS, JanelaDaNoite.momento(22_500));
		assertEquals(Momento.MADRUGADA, JanelaDaNoite.momento(22_501));
		assertEquals(Momento.MADRUGADA, JanelaDaNoite.momento(22_999));
		assertEquals(Momento.CAVAR, JanelaDaNoite.momento(23_000));
		assertEquals(Momento.CAVAR, JanelaDaNoite.momento(23_459));
		assertEquals(Momento.DIA, JanelaDaNoite.momento(23_460));
		// a revelação vai até 13.200, dentro das caçadas
		assertTrue(JanelaDaNoite.revelacao(13_200));
		assertFalse(JanelaDaNoite.revelacao(13_201));
		assertTrue(JanelaDaNoite.cacadas(13_000));
		assertFalse(JanelaDaNoite.cacadas(12_999));
		assertTrue(JanelaDaNoite.cavar(23_000));
		assertFalse(JanelaDaNoite.cavar(22_999));
	}

	/** O relógio é o dayTime módulo 24.000 em qualquer dia; o dayTime negativo (por comando) também. */
	@Test
	void oRelogioEmQualquerDia() {
		for (long dia = -3; dia <= 1_000; dia++) {
			long base = dia * JanelaDaNoite.DIA;
			assertFalse(JanelaDaNoite.podeHaver(base + 12_599), "dia " + dia);
			assertTrue(JanelaDaNoite.cacadas(base + 18_000), "dia " + dia);
			assertTrue(JanelaDaNoite.podeHaver(base + 23_459), "dia " + dia);
			assertFalse(JanelaDaNoite.podeHaver(base + 23_460), "dia " + dia);
			assertEquals(dia, JanelaDaNoite.noite(base + 12_600), "a noite do dia " + dia);
			assertEquals(dia, JanelaDaNoite.noite(base + 23_459), "a noite do dia " + dia);
		}
		assertEquals(23_999, JanelaDaNoite.relogio(-1));
	}

	/**
	 * Os saltos do relógio: por qualquer caminho, o que vale é a faixa de agora, sem memória de antes. ⚑ O {@code /time set} do 1.20.1 é
	 * ABSOLUTO (o {@code TimeCommand.setTime} chama o {@code setDayTime(t)}; o day é 1.000, o noon 6.000, o night 13.000 e o midnight 18.000:
	 * todos no dia 0), e não "o dia seguinte mais 1.000", como este teste dizia até a revisão independente (21/11/2026). O /time set day no
	 * meio da caçada recolhe e volta o número da noite ao 0 (o diretor trata a volta: o {@code DiretorDaNoite.marcarSalto}); o /time add que
	 * pula a noite inteira também recolhe; o /time set midnight de dia abre a caçada na hora, no dia 0.
	 */
	@Test
	void osSaltosDoRelogio() {
		long antes = 5L * JanelaDaNoite.DIA + 18_000;
		assertTrue(JanelaDaNoite.cacadas(antes));
		long timeSetDay = 1_000L;
		assertFalse(JanelaDaNoite.podeHaver(timeSetDay), "o /time set day no meio da caçada recolhe");
		assertEquals(0, JanelaDaNoite.noite(timeSetDay), "o /time set day leva ao dia 0");
		assertTrue(JanelaDaNoite.noite(timeSetDay) < JanelaDaNoite.noite(antes), "o número da noite volta (o diretor esquece as contas de lá)");
		long timeSetNoon = 6_000L;
		assertFalse(JanelaDaNoite.podeHaver(timeSetNoon), "o /time set noon recolhe");
		assertEquals(0, JanelaDaNoite.noite(timeSetNoon));
		assertTrue(JanelaDaNoite.cacadas(antes + 24_000), "/time add 24000: a mesma hora da noite seguinte");
		assertFalse(JanelaDaNoite.podeHaver(antes + 6_000), "/time add 6000: amanheceu (24.000 = 0)");
		long timeSetMidnight = 18_000L;
		assertTrue(JanelaDaNoite.cacadas(timeSetMidnight), "o /time set midnight abre a caçada na hora");
		assertEquals(0, JanelaDaNoite.noite(timeSetMidnight), "o /time set midnight é a noite 0 (o número de uma noite que pode já ter passado)");
		long timeSetNight = 13_000L;
		assertTrue(JanelaDaNoite.cacadas(timeSetNight));
		assertEquals(0, JanelaDaNoite.noite(timeSetNight));
	}
}
