package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * O CRITÉRIO DO ABRIGO, sem {@code Level} (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 3.3 e 8.1): o teto, o céu 12, o
 * jogador a 16, a reserva a 2, a nota, as caixas que não cabem, a coluna de no máximo 17 células; a velocidade e o som sorteados.
 */
class AbrigoDoNetherTest {
	@Test
	void oLugarServe() {
		assertTrue(AbrigoDoNether.serve(12, true, 16.0, 2.0), "o céu 12, o jogador a 16, a reserva a 2");
		assertFalse(AbrigoDoNether.serve(13, true, 40.0, 9.0), "o céu 13 recusa");
		assertFalse(AbrigoDoNether.serve(0, false, 40.0, 9.0), "sem teto recusa");
		assertFalse(AbrigoDoNether.serve(0, true, 15.9, 9.0), "o jogador a 15,9 recusa");
		assertFalse(AbrigoDoNether.serve(0, true, 40.0, 1.9), "outra reserva a 1,9 recusa");
	}

	@Test
	void oTeto() {
		// o piglin (1,95: ceil 2) nos pés em y = 64: o mapa de alturas tem de passar de 66 (o teto em 66 dá o mapa 67)
		assertTrue(AbrigoDoNether.teto(67, 64, 1.95));
		assertFalse(AbrigoDoNether.teto(66, 64, 1.95), "o bloco em 65 é a cabeça dele: não é teto");
		assertFalse(AbrigoDoNether.teto(64, 64, 1.95), "a céu aberto: o mapa nos pés");
		// o wither (2,4: ceil 3)
		assertFalse(AbrigoDoNether.teto(67, 64, 2.4));
		assertTrue(AbrigoDoNether.teto(68, 64, 2.4));
	}

	@Test
	void aNota() {
		assertTrue(AbrigoDoNether.nota(3, 10.0, false, 0) < AbrigoDoNether.nota(4, 1.0, false, 0), "menos céu primeiro");
		assertTrue(AbrigoDoNether.nota(5, 4.0, false, 0) < AbrigoDoNether.nota(5, 9.0, false, 0), "depois, mais perto");
		assertEquals(AbrigoDoNether.nota(5, 12.0, false, 0), AbrigoDoNether.nota(6, 12.0, true, 0), 1e-9, "o disco do piglin vale 1 de céu");
		assertTrue(AbrigoDoNether.nota(6, 12.0, true, 0) < AbrigoDoNether.nota(6, 12.0, false, 0), "dentro do disco ganha");
		assertEquals(AbrigoDoNether.nota(5, 12.0, false, 7), AbrigoDoNether.nota(6, 12.0, false, 8), 1e-9, "a luz de bloco 8 vale 1 de céu");
	}

	@Test
	void quemCabeOnde() {
		// as caixas do EntityType (1.20.1): o piglin 0,6 x 1,95; o hoglin 1,3965 x 1,4; o wither 0,7 x 2,4
		assertTrue(AbrigoDoNether.cabe(0.6, 1.95, 1, 2), "o piglin na porta de 1 x 2");
		assertFalse(AbrigoDoNether.cabe(1.3965, 1.4, 1, 2), "o hoglin não cabe no vão de 1");
		assertTrue(AbrigoDoNether.cabe(1.3965, 1.4, 2, 2), "o hoglin no vão de 2");
		assertFalse(AbrigoDoNether.cabe(0.7, 2.4, 1, 2), "o wither não cabe no vão de 2 de altura");
		assertTrue(AbrigoDoNether.cabe(0.7, 2.4, 1, 3));
	}

	@Test
	void aColunaTemNoMaximo17Celulas() {
		int[] f = AbrigoDoNether.faixa(64, 200, -64);
		assertEquals(72, f[0]);
		assertEquals(56, f[1]);
		assertEquals(17, f[0] - f[1] + 1);
		// o mapa baixo corta em cima; o fundo do mundo corta embaixo
		int[] g = AbrigoDoNether.faixa(64, 66, -64);
		assertEquals(65, g[0]);
		int[] h = AbrigoDoNether.faixa(-60, 200, -64);
		assertEquals(-63, h[1]);
		for (int y = -64; y < 320; y += 7) {
			int[] k = AbrigoDoNether.faixa(y, y + 100, -64);
			assertTrue(k[0] - k[1] + 1 <= 17, "a coluna em " + y);
		}
	}

	@Test
	void aVelocidadeEOSomPorMob() {
		int tocam = 0;
		double min = 9;
		double max = 0;
		java.util.Set<Float> distintas = new java.util.HashSet<>();
		for (int h = -5000; h < 5000; h++) {
			float v = FugaDoNether.velocidade(h * 7919);
			assertTrue(v >= 1.15F - 1e-6 && v <= 1.40F + 1e-6, "a velocidade " + v);
			min = Math.min(min, v);
			max = Math.max(max, v);
			distintas.add(v);
			if (FugaDoNether.tocaOSom(h * 7919)) {
				tocam++;
			}
		}
		assertTrue(min < 1.17 && max > 1.38, "a faixa inteira: " + min + " a " + max);
		assertTrue(distintas.size() > 500, "nada com cara de padrão: " + distintas.size() + " velocidades");
		assertTrue(tocam > 6500 && tocam < 7500, "70% tocam o som: " + tocam + " de 10.000");
	}
}
