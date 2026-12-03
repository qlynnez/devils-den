package com.devilsden.ruinas.nether;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * O ALCANCE DE RASTREIO E QUEM PODE SAIR, sem {@code Level} (o Topo do Nether, etapa 4, 02/12/2026; a especificação 04-etapa4, 5 e 8.1, com
 * as correções: o clamp de 2 a 32 do {@code ChunkMap.setViewDistance}; o nomeado, o amarrado, o montado e o que carrega ficam).
 */
class DespawnDaNoiteTest {
	@Test
	void oAlcance() {
		assertEquals(128, DespawnDaNoite.alcance(128, 12, 1.0), "o piglin, a distância 12, a escala 100%");
		assertEquals(80, DespawnDaNoite.alcance(128, 5, 1.0), "a distância 5: 80");
		assertEquals(64, DespawnDaNoite.alcance(128, 12, 0.5), "a escala 50%: 64");
		assertEquals(160, DespawnDaNoite.alcance(160, 12, 1.0), "o ghast: 160");
		assertEquals(128, DespawnDaNoite.alcance(128, 8, 1.0), "a distância 8: 128 = 128");
		assertEquals(160, DespawnDaNoite.alcance(160, 40, 1.0), "a distância 40 vira 32 (o clamp): 512, e o tipo manda");
		assertEquals(512, DespawnDaNoite.alcanceRastreio(5000, 40), "o clamp de 32 × 16");
		assertEquals(32, DespawnDaNoite.alcanceRastreio(128, 1), "o clamp de 2 × 16");
	}

	@Test
	void noPlano() {
		assertFalse(DespawnDaNoite.foraDoAlcance(128.0, 0.0, 128), "na borda, ainda dentro");
		assertTrue(DespawnDaNoite.foraDoAlcance(128.1, 0.0, 128));
		assertFalse(DespawnDaNoite.foraDoAlcance(90.0, 90.0, 128), "a 127,3 na diagonal");
		assertTrue(DespawnDaNoite.foraDoAlcance(91.0, 91.0, 128), "a 128,7 na diagonal");
	}

	@Test
	void quemPodeSair() {
		assertTrue(DespawnDaNoite.podeSair(false, false, false, false), "o comum e o persistente por item");
		assertFalse(DespawnDaNoite.podeSair(true, false, false, false), "o nomeado fica");
		assertFalse(DespawnDaNoite.podeSair(false, true, false, false), "o amarrado fica");
		assertFalse(DespawnDaNoite.podeSair(false, false, true, false), "o montado fica");
		assertFalse(DespawnDaNoite.podeSair(false, false, false, true), "o que carrega alguém fica");
	}
}
