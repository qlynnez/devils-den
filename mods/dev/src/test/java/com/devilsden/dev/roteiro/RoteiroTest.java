package com.devilsden.dev.roteiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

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

	/**
	 * O PASSO "chave" (M4A2h-e, 10/10/2026; a crítica do plano do M4A2h, 9): "chave queda_em_toda_metropole" liga a chave "todas" da queda na
	 * metrópole só no mundo NOVO, então vem antes do "mundo". A prova, pela mesma conta do Roteiro: a chave depois do "mundo", sem o "mundo"
	 * depois dela, com o nome errado ou sem o nome reprova.
	 */
	@Test
	void aChaveVemAntesDoMundo() {
		List<Passo> passos = Roteiro.ler(List.of("chave queda_em_toda_metropole", "mundo teste_m4a2h_todas 20261003", "sair"));
		assertEquals(3, passos.size());
		assertEquals("chave", passos.get(0).acao());
		assertEquals(Roteiro.QUEDA_EM_TODA_METROPOLE, passos.get(0).texto(0));
		assertEquals("mundo", passos.get(1).acao());
		IllegalArgumentException depois = assertThrows(IllegalArgumentException.class,
				() -> Roteiro.ler(List.of("mundo teste 20261003", "chave queda_em_toda_metropole", "sair")));
		assertTrue(depois.getMessage().startsWith("linha 2"), depois.getMessage());
		IllegalArgumentException semMundo = assertThrows(IllegalArgumentException.class,
				() -> Roteiro.ler(List.of("# a variedade", "chave queda_em_toda_metropole", "sair")));
		assertTrue(semMundo.getMessage().startsWith("linha 2"), semMundo.getMessage());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("chave queda_em_toda_vila", "mundo teste 20261003")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("chave", "mundo teste 20261003")));
	}

	/**
	 * OS ROTEIROS PRONTOS SE LEEM (desde o M4A2h-e, 10/10/2026): todo arquivo de mods/dev/roteiros passa pelo Roteiro.ler (um passo errado vira
	 * roteiro.erro.txt e a rodada nem começa); os da variedade do M4A2h (m4a2h-variedade*.txt) ligam a chave antes do "mundo", e o da
	 * metrópole (m4a2h-metropole.txt, o mundo de 1 em 20, a caixa do teste) não. A prova: o roteiro da variedade com a chave tirada, e um
	 * dos prontos com uma linha errada no fim.
	 */
	@Test
	void osRoteirosProntosSeLeem() throws IOException {
		List<Path> arquivos;
		try (Stream<Path> l = Files.list(Path.of("roteiros"))) {
			arquivos = l.filter(p -> p.toString().endsWith(".txt")).sorted().toList();
		}
		assertTrue(arquivos.size() >= 57, "poucos roteiros: " + arquivos.size());
		int variedade = 0;
		for (Path a : arquivos) {
			List<Passo> passos = Roteiro.ler(Files.readAllLines(a, StandardCharsets.UTF_8));
			String nome = a.getFileName().toString();
			if (nome.startsWith("m4a2h-variedade")) {
				variedade++;
				assertTrue(ligaAChave(passos), nome + " sem a chave queda_em_toda_metropole antes do mundo");
			}
			if (nome.equals("m4a2h-metropole.txt")) {
				assertFalse(ligaAChave(passos), nome + " liga a chave: a caixa do teste é a do mundo de 1 em 20");
			}
		}
		assertTrue(variedade >= 1, "nenhum roteiro da variedade do M4A2h");
		// a prova: sem a chave, o da variedade não liga; uma linha errada no fim reprova
		List<String> semChave = new ArrayList<>(Files.readAllLines(Path.of("roteiros", "m4a2h-variedade.txt"), StandardCharsets.UTF_8));
		semChave.removeIf(linha -> linha.strip().startsWith("chave"));
		assertFalse(ligaAChave(Roteiro.ler(semChave)));
		List<String> errado = new ArrayList<>(Files.readAllLines(arquivos.get(0), StandardCharsets.UTF_8));
		errado.add("foto");
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(errado));
	}

	/** O roteiro liga a chave da queda em toda metrópole antes do primeiro "mundo"? */
	static boolean ligaAChave(List<Passo> passos) {
		for (Passo p : passos) {
			if (p.acao().equals("mundo")) {
				return false;
			}
			if (p.acao().equals("chave") && p.texto(0).equals(Roteiro.QUEDA_EM_TODA_METROPOLE)) {
				return true;
			}
		}
		return false;
	}
}
