package com.devilsden.atmosfera.vento;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** O relógio do motor: o tempo real só com o jogo rodando; a pausa não conta (o pedido S2: "o relógio para quando Minecraft.isPaused()"). */
class RelogioDoVentoTest {
	static final long SEGUNDO = 1_000_000_000L;

	@Test
	void rodando20TiquesPorSegundo() {
		RelogioDoVento r = new RelogioDoVento();
		assertEquals(0.0, r.avancar(5 * SEGUNDO, false), 1e-12, "a 1ª chamada não pula");
		double soma = 0;
		for (int i = 1; i <= 200; i++) {
			soma += r.avancar(5 * SEGUNDO + i * 50_000_000L, false);
		}
		assertEquals(200.0, soma, 1e-6);
		assertEquals(200.0, r.tiques(), 1e-6);
	}

	@Test
	void parado10SegundosNaPausa() {
		RelogioDoVento r = new RelogioDoVento();
		r.avancar(0, false);
		r.avancar(SEGUNDO, false);
		double antes = r.tiques();
		for (int i = 1; i <= 200; i++) {
			assertEquals(0.0, r.avancar(SEGUNDO + i * 50_000_000L, true), 1e-12, "andou com o jogo pausado");
		}
		assertEquals(antes, r.tiques(), 1e-12);
		// a volta: só o tempo depois da pausa conta
		assertEquals(1.0, r.avancar(11 * SEGUNDO + 50_000_000L, false), 1e-9);
	}

	@Test
	void oEngasgoContaOTempoReal() {
		RelogioDoVento r = new RelogioDoVento();
		r.avancar(0, false);
		assertEquals(60.0, r.avancar(3 * SEGUNDO, false), 1e-9, "3 s de engasgo: o áudio andou 60 tiques");
	}

	@Test
	void oTempoQueVoltaNaoConta() {
		RelogioDoVento r = new RelogioDoVento();
		r.avancar(10 * SEGUNDO, false);
		assertEquals(0.0, r.avancar(9 * SEGUNDO, false), 1e-12);
		assertEquals(0.0, r.tiques(), 1e-12);
	}

	@Test
	void zerarRecomecaSemPulo() {
		RelogioDoVento r = new RelogioDoVento();
		r.avancar(0, false);
		r.avancar(SEGUNDO, false);
		r.zerar();
		assertEquals(0.0, r.avancar(100 * SEGUNDO, false), 1e-12);
		assertEquals(0.0, r.tiques(), 1e-12);
	}
}
