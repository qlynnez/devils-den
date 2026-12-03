package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/**
 * A conta do tempo dentro do portal dos bosses e o registro das vitórias (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5,
 * 5.1, 5.2 e 8.1). O espelho do {@code Entity.handleNetherPortal} do 1.20.1 (l. 2011-2031): o {@code portalTime++ >= espera}.
 */
class VitoriaDoDevilsDenTest {
	/** Quantos tiques DENTRO o jogador fica até vencer, a partir do tempo 0. */
	private static int tiquesAteVencer(int espera) {
		int tempo = 0;
		for (int t = 1; t <= 10_000; t++) {
			VitoriaDoDevilsDen.Passo p = VitoriaDoDevilsDen.passo(true, false, true, tempo, espera);
			tempo = p.tempo();
			if (p.vence()) {
				assertEquals(espera, tempo, "o tempo ao vencer é a espera (o jogo: portalTime = i)");
				return t;
			}
		}
		return -1;
	}

	@Test
	void oJogadorVenceNoTiqueDoJogo() {
		// 0 -> 80 sem vencer (80 tiques), e no 81º vence
		assertEquals(81, tiquesAteVencer(80));
		// o criativo (a espera 1): 0 -> 1, e no 2º vence
		assertEquals(2, tiquesAteVencer(1));
	}

	@Test
	void oPassageiroNaoConta() {
		VitoriaDoDevilsDen.Passo p = VitoriaDoDevilsDen.passo(true, true, true, 30, 80);
		assertEquals(30, p.tempo());
		assertFalse(p.vence());
		p = VitoriaDoDevilsDen.passo(true, true, true, 80, 80);
		assertFalse(p.vence(), "o passageiro venceu");
	}

	@Test
	void quemNaoEJogadorNuncaViaja() {
		for (int tempo : new int[] {0, 1, 79, 80, 300}) {
			VitoriaDoDevilsDen.Passo p = VitoriaDoDevilsDen.passo(true, false, false, tempo, 0);
			assertEquals(0, p.tempo());
			assertFalse(p.vence());
		}
	}

	@Test
	void foraDesceQuatroAteZero() {
		int tempo = 82;
		int[] esperado = {78, 74, 70, 66, 62, 58, 54, 50, 46, 42, 38, 34, 30, 26, 22, 18, 14, 10, 6, 2, 0, 0};
		for (int e : esperado) {
			VitoriaDoDevilsDen.Passo p = VitoriaDoDevilsDen.passo(false, false, true, tempo, 80);
			assertFalse(p.vence());
			tempo = p.tempo();
			assertEquals(e, tempo);
		}
	}

	@Test
	void oDiaComecaEm1() {
		assertEquals(1, VitoriaDoDevilsDen.dia(0));
		assertEquals(1, VitoriaDoDevilsDen.dia(23_999));
		assertEquals(2, VitoriaDoDevilsDen.dia(24_000));
	}

	@Test
	void asVitoriasVaoEVoltamDoDisco() {
		VitoriasDoMundo m = new VitoriasDoMundo();
		UUID a = UUID.randomUUID();
		UUID b = UUID.randomUUID();
		m.registrar(a, "ana", 1000L, 1L, new BlockPos(10, 70, -5));
		m.registrar(b, "bia", 2000L, 2L, new BlockPos(-3, 64, 8));
		m.registrar(a, "ana", 3000L, 3L, new BlockPos(10, 70, -5));
		assertTrue(m.isDirty());
		VitoriasDoMundo lido = VitoriasDoMundo.carregar(m.save(new CompoundTag()));
		assertEquals(3, lido.todas().size());
		assertEquals(2, lido.doJogador(a));
		assertEquals(1, lido.doJogador(b));
		VitoriasDoMundo.Vitoria v = lido.todas().get(1);
		assertEquals(b, v.jogador());
		assertEquals("bia", v.nome());
		assertEquals(2000L, v.tique());
		assertEquals(2L, v.dia());
		assertEquals(new BlockPos(-3, 64, 8), v.portal());
		assertEquals(2, v.ordem());
	}
}
