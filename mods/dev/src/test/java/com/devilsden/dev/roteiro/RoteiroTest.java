package com.devilsden.dev.roteiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RoteiroTest {
	@Test
	void ignoraComentariosELinhasVazias() {
		List<Passo> passos = Roteiro.ler(List.of("# comentário", "", "   ", "sair"));
		assertEquals(1, passos.size());
		assertEquals("sair", passos.get(0).acao());
	}

	@Test
	void leTodasAsAcoes() {
		List<Passo> passos = Roteiro.ler(List.of(
				"mundo teste 12345",
				"esperar 100",
				"comando time set noon",
				"aguardar_arquivo saida/m0/PRONTO 6000",
				"foto centro",
				"sair"));
		assertEquals(6, passos.size());
		assertEquals(12345L, passos.get(0).longo(1));
		assertEquals(100, passos.get(1).inteiro(0));
		assertEquals("time set noon", passos.get(2).resto(0));
		assertEquals("saida/m0/PRONTO", passos.get(3).texto(0));
		assertEquals(5, passos.get(4).linha());
	}

	@Test
	void sincronizarPedeUmLimiteEmTicks() {
		assertEquals(6000, Roteiro.ler(List.of("sincronizar 6000")).get(0).inteiro(0));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("sincronizar")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("sincronizar logo")));
	}

	@Test
	void distanciaVaiDeDoisATrintaEDoisChunks() {
		assertEquals(32, Roteiro.ler(List.of("distancia 32")).get(0).inteiro(0));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("distancia 64")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("distancia 1")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("distancia longe")));
	}

	@Test
	void sementeNegativaFunciona() {
		assertEquals(-42L, Roteiro.ler(List.of("mundo x -42")).get(0).longo(1));
	}

	@Test
	void acaoDesconhecidaDizALinha() {
		IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
				() -> Roteiro.ler(List.of("sair", "voar alto")));
		assertTrue(e.getMessage().startsWith("linha 2"), e.getMessage());
	}

	@Test
	void faltaArgumento() {
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo so_o_nome")));
	}

	@Test
	void numeroInvalido() {
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("esperar muito")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo x semente_errada")));
	}
}
