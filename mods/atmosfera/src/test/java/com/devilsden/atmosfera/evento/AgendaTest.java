package com.devilsden.atmosfera.evento;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AgendaTest {
	private static final TipoDeEvento AREIA = TipoDeEvento.TEMPESTADE_DE_AREIA;

	@Test
	void comecaDuraEAcaba() {
		Agenda agenda = new Agenda();
		assertTrue(agenda.podeComecar(AREIA, 100));
		agenda.comecar(AREIA, 100, 2400);
		assertTrue(agenda.ativo(AREIA, 100));
		assertEquals(2400, agenda.restante(AREIA, 100));
		assertFalse(agenda.acabou(AREIA, 2499));
		assertTrue(agenda.acabou(AREIA, 2500));
		assertFalse(agenda.ativo(AREIA, 2500));
	}

	@Test
	void depoisDeAcabarEsperaOIntervalo() {
		Agenda agenda = new Agenda();
		agenda.comecar(AREIA, 0, 100);
		agenda.encerrar(AREIA, 100, 30000);
		assertFalse(agenda.ativo(AREIA, 101));
		assertFalse(agenda.podeComecar(AREIA, 30099));
		assertTrue(agenda.podeComecar(AREIA, 30100));
	}

	@Test
	void umEventoNaoMexeNoOutro() {
		Agenda agenda = new Agenda();
		agenda.comecar(TipoDeEvento.TERREMOTO, 0, 400);
		assertFalse(agenda.ativo(AREIA, 10));
		assertTrue(agenda.ativo(TipoDeEvento.TERREMOTO, 10));
	}

	@Test
	void primeiraVezCaiDentroDoIntervalo() {
		Agenda agenda = new Agenda();
		agenda.sortearPrimeiraVez(1000, () -> 0.5);
		for (TipoDeEvento tipo : TipoDeEvento.values()) {
			long esperado = 1000 + tipo.intervalo(0.5);
			assertEquals(esperado, agenda.proximo(tipo), tipo.nome());
			assertFalse(agenda.podeComecar(tipo, 1000));
		}
	}

	@Test
	void salvaECarrega() {
		Agenda agenda = new Agenda();
		agenda.comecar(AREIA, 5, 50);
		agenda.encerrar(TipoDeEvento.RAIOS_SECOS, 7, 70);
		Agenda outra = new Agenda();
		outra.deNumeros(agenda.comoNumeros());
		assertArrayEquals(agenda.comoNumeros(), outra.comoNumeros());
	}

	@Test
	void duracoesDoPedido() {
		// ⚑ proposta do agente: tempestades de 2 a 4 min, terremoto de 15 a 30 s
		assertEquals(120 * 20, AREIA.duracao(0.0));
		assertEquals(240 * 20, AREIA.duracao(1.0));
		assertEquals(15 * 20, TipoDeEvento.TERREMOTO.duracao(0.0));
		assertEquals(TipoDeEvento.GRANDE_ERUPCAO, TipoDeEvento.peloNome("grande_erupcao"));
	}
}
