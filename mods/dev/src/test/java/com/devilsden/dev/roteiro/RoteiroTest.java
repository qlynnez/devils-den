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

	/**
	 * OS PASSOS DA E1 (a Alpha, 19/11/2026): o medir_fps, o brilho, o sobrevivencia, o limite, o andar, o correr e o olhar se leem com os
	 * números certos; os que pedem o mundo aberto vêm depois do "mundo".
	 */
	@Test
	void osPassosDaE1SeLeem() {
		List<Passo> passos = Roteiro.ler(List.of(
				"limite 45",
				"brilho 0.25",
				"mundo teste_alpha_e1 20261003",
				"medir_fps 60 base_ermo",
				"medir_fps 10 corrida jogador fundo",
				"sobrevivencia",
				"andar 5 frente",
				"correr 2.5 ~20 ~-3",
				"olhar 0 -90 0",
				"olhar 2 ~90 ~0",
				"olhar 1 100 64.5 -20",
				"sair"));
		assertEquals(12, passos.size());
		assertEquals(45 * 60_000L, Roteiro.limiteMs(passos));
		assertEquals(0.25, passos.get(1).decimal(0));
		assertEquals(60, passos.get(3).inteiro(0));
		assertEquals("base_ermo", passos.get(3).texto(1));
		assertFalse(Roteiro.temOpcao(passos.get(3), "fundo"));
		assertTrue(Roteiro.temOpcao(passos.get(4), "jogador"));
		assertTrue(Roteiro.temOpcao(passos.get(4), "fundo"));
		assertEquals(2.5, passos.get(7).decimal(0));
		Passo.Coordenada x = passos.get(7).coordenada(1);
		assertTrue(x.relativa());
		assertEquals(120.0, x.resolver(100));
		assertEquals(-3.0, passos.get(7).coordenada(2).valor());
		assertFalse(passos.get(8).coordenada(1).relativa());
		assertEquals(30.0, passos.get(9).coordenada(1).resolver(-60));
		assertEquals(0.0, passos.get(9).coordenada(2).resolver(0));
		assertEquals(64.5, passos.get(10).coordenada(2).valor());
	}

	/** Sem o passo "limite", os 20 min de sempre (os roteiros de antes rodam iguais); o limite vale de onde estiver, um só, de 1 a 85. */
	@Test
	void oLimiteTrocaOsVinteMinutos() {
		assertEquals(Roteiro.TEMPO_MAXIMO_MS, Roteiro.limiteMs(Roteiro.ler(List.of("mundo x 1", "sair"))));
		assertEquals(85 * 60_000L, Roteiro.limiteMs(Roteiro.ler(List.of("mundo x 1", "esperar 20", "limite 85", "sair"))));
		assertEquals(60_000L, Roteiro.limiteMs(Roteiro.ler(List.of("limite 1"))));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("limite 0")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("limite 86")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("limite muito")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("limite 30 min")));
		IllegalArgumentException dois = assertThrows(IllegalArgumentException.class,
				() -> Roteiro.ler(List.of("limite 30", "mundo x 1", "limite 40")));
		assertTrue(dois.getMessage().startsWith("linha 3"), dois.getMessage());
	}

	/** O medir_fps: de 1 a 3.600 s, o nome que vira pasta, as opções livre, jogador e fundo (sem repetir, livre ou jogador), com o mundo aberto. */
	@Test
	void oMedirFpsConfereAsOpcoes() {
		assertTrue(Roteiro.temOpcao(Roteiro.ler(List.of("mundo x 1", "medir_fps 1 a livre")).get(1), "livre"));
		Roteiro.ler(List.of("mundo x 1", "medir_fps 3600 Base-1_b fundo jogador"));
		assertTrue(Roteiro.temOpcao(Roteiro.ler(List.of("mundo x 1", "medir_fps 10 a interface fundo")).get(1), "interface"));
		Roteiro.ler(List.of("mundo x 1", "medir_fps 10 a livre interface"));
		for (String errado : List.of("medir_fps 0 a", "medir_fps 3601 a", "medir_fps 10 a/b", "medir_fps 10 ../a", "medir_fps 10 a rapido",
				"medir_fps 10 a fundo fundo", "medir_fps 10 a livre jogador", "medir_fps 10 a jogador interface", "medir_fps dez a", "medir_fps 10")) {
			IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo x 1", errado)), errado);
			assertTrue(e.getMessage().startsWith("linha 2"), e.getMessage());
		}
		IllegalArgumentException semMundo = assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("medir_fps 10 a")));
		assertTrue(semMundo.getMessage().contains("mundo"), semMundo.getMessage());
	}

	/** O brilho vai de 0 a 1 (o gamma do jogo; fora disso o jogo voltaria ao padrão calado) e pode vir antes do mundo. */
	@Test
	void oBrilhoVaiDeZeroAUm() {
		assertEquals(0.0, Roteiro.ler(List.of("brilho 0")).get(0).decimal(0));
		assertEquals(1.0, Roteiro.ler(List.of("brilho 1")).get(0).decimal(0));
		for (String errado : List.of("brilho -0.1", "brilho 1.01", "brilho claro", "brilho NaN", "brilho 0,5", "brilho 0.5 1")) {
			assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of(errado)), errado);
		}
	}

	/** O sobrevivencia não leva argumento e vem depois do mundo. */
	@Test
	void oSobrevivenciaVemDepoisDoMundo() {
		assertEquals("sobrevivencia", Roteiro.ler(List.of("mundo x 1", "sobrevivencia")).get(1).acao());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("sobrevivencia", "mundo x 1")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo x 1", "sobrevivencia agora")));
	}

	/** O andar, o correr e o olhar: a direção da tecla ou um ponto (com ~), os segundos na faixa, o pitch de -90 a 90, depois do mundo. */
	@Test
	void andarCorrerEOlharLeemDirecaoOuPonto() {
		for (String certo : List.of("andar 0.05 tras", "correr 600 direita", "andar 1 ~ ~", "correr 3 -120.5 300", "olhar 0 180 -90",
				"olhar 600 ~-45 ~10", "olhar 0 ~ ~1.62 ~")) {
			Roteiro.ler(List.of("mundo x 1", certo));
		}
		for (String errado : List.of("andar 5 cima", "andar 0 frente", "correr 601 frente", "andar 5", "andar 5 1 2 3", "correr 5 ~a ~0",
				"olhar 2 0 91", "olhar 2 0 -90.5", "olhar -1 0 0", "olhar 2 0", "olhar 2 1 2 3 4", "andar cinco frente")) {
			IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo x 1", errado)), errado);
			assertTrue(e.getMessage().startsWith("linha 2"), e.getMessage());
		}
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("andar 5 frente", "mundo x 1")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("olhar 0 0 0")));
	}

	/**
	 * A CONTA DO MEDIR_FPS (o Quadros): 99 quadros de 10 ms e um de 50 ms dão a mediana, o p95 e o p99 de 10 ms, o 1% mais lento e o pior
	 * de 50 ms, e o FPS médio de 100 / 1,04 s; o par tira a média dos dois do meio; o vazio é o zero (o defeito que o executor acusa).
	 */
	@Test
	void osQuadrosDaoAMedianaOP95EO1PorCentoMaisLento() {
		long[] cem = new long[100];
		java.util.Arrays.fill(cem, 10_000_000L);
		cem[37] = 50_000_000L;
		Quadros.Resumo r = Quadros.resumir(cem, 100);
		assertEquals(100, r.quadros());
		assertEquals(1.04, r.segundos(), 1e-9);
		assertEquals(100 / 1.04, r.fpsMedio(), 1e-9);
		assertEquals(10.0, r.medianaMs(), 1e-9);
		assertEquals(10.0, r.p95Ms(), 1e-9);
		assertEquals(10.0, r.p99Ms(), 1e-9);
		assertEquals(50.0, r.lento1Ms(), 1e-9);
		assertEquals(20.0, r.fpsLento1(), 1e-9);
		assertEquals(50.0, r.piorMs(), 1e-9);
		assertEquals(50_000_000L, cem[37], "o vetor não muda");
		// 1 a 4 ms: a mediana do par é a média dos dois do meio; o p95 do posto mais perto é o último; 1% de 4 quadros é 1 quadro
		Quadros.Resumo par = Quadros.resumir(new long[] {4_000_000L, 1_000_000L, 3_000_000L, 2_000_000L, 99L}, 4);
		assertEquals(2.5, par.medianaMs(), 1e-9);
		assertEquals(4.0, par.p95Ms(), 1e-9);
		assertEquals(4.0, par.lento1Ms(), 1e-9);
		assertEquals(2.0, Quadros.resumir(new long[] {3_000_000L, 1_000_000L, 2_000_000L}, 2).medianaMs(), 1e-9, "só os 2 primeiros");
		// 1.000 quadros: o 1% mais lento é a média dos 10 maiores
		long[] mil = new long[1000];
		for (int i = 0; i < mil.length; i++) {
			mil[i] = (i + 1) * 1_000L;
		}
		Quadros.Resumo m = Quadros.resumir(mil, 1000);
		assertEquals(0.9955, m.lento1Ms(), 1e-9);
		assertEquals(0.950, m.p95Ms(), 1e-9);
		assertEquals(0.990, m.p99Ms(), 1e-9);
		assertTrue(Quadros.resumir(new long[0], 0).vazio());
		assertTrue(Quadros.resumir(cem, 0).vazio());
	}

	/** AS CONTAS DE DIREÇÃO (o Rumo), contra as do jogo: o leste é -90, o sul 0; o giro pelo caminho mais curto; a fuga começa pelo longe. */
	@Test
	void oRumoDaAsContasDoJogo() {
		assertEquals(-90.0F, Rumo.yawPara(1, 0), 1e-4);
		assertEquals(0.0F, Rumo.yawPara(0, 1), 1e-4);
		assertEquals(90.0F, Rumo.yawPara(-1, 0), 1e-4);
		assertEquals(-180.0F, Rumo.yawPara(0, -1), 1e-4);
		assertEquals(-45.0F, Rumo.pitchPara(1, 1, 0), 1e-4);
		assertEquals(90.0F, Rumo.pitchPara(0, -1, 0), 1e-4);
		assertEquals(-180.0F, Rumo.girarYaw(170, -170, 0.5F), 1e-4);
		assertEquals(175.0F, Rumo.girarYaw(170, -170, 0.25F), 1e-4);
		assertEquals(-90.0F, Rumo.girarYaw(0, -90, 1), 1e-4);
		assertEquals(0.0F, Rumo.girarPitch(-90, 90, 0.5F), 1e-4);
		assertEquals(-90.0F, Rumo.pitchValido(-120), 1e-4);
		assertEquals(10.0F, Rumo.embrulhar(370), 1e-4);
		assertEquals(-170.0F, Rumo.embrulhar(190), 1e-4);
		float[] fuga = Rumo.fuga(1, 0);
		assertEquals(90.0F, fuga[0], 1e-4, "a hostil a leste: foge para oeste");
		assertEquals(120.0F, fuga[1], 1e-4);
		assertEquals(60.0F, fuga[2], 1e-4);
		assertEquals(9, fuga.length);
		double[] leste = Rumo.adiante(-90);
		assertEquals(1.0, leste[0], 1e-9);
		assertEquals(0.0, leste[1], 1e-9);
		assertEquals(1.0F, Rumo.tecla("frente")[0]);
		assertEquals(1.0F, Rumo.tecla("esquerda")[1]);
		assertEquals(-1.0F, Rumo.tecla("direita")[1]);
		assertThrows(IllegalArgumentException.class, () -> Rumo.tecla("cima"));
	}

	/**
	 * A ESCOLHA DA FUGA (o Rumo.escolherFuga, pelas casas livres de cada direção; os ensaios de 19 e 20/11/2026: no canto da arena, a fuga
	 * que olhava 2 casas alternava entre as duas diagonais e ficava ~10 s parada). A hostil a leste: o "para longe" é o oeste (90). Tudo
	 * livre: o longe; a teima mantém a de antes com as 4 casas e a até 120 graus do longe; a mais de 120, ou sem as 4 casas, refaz; preso,
	 * pula a de antes e as a menos de 45 graus dela; nenhuma com as 4: a de mais casas (a primeira no empate); nada livre: o longe.
	 */
	@Test
	void aFugaPrefereOCaminhoMaisLongoESaiDoCanto() {
		float[] ordem = Rumo.fuga(1, 0); // 90, 120, 60, 150, 30, -180, 0, -150, -30
		assertEquals(-180.0F, ordem[5], 1e-4);
		assertEquals(90.0F, Rumo.escolherFuga(ordem, Float.NaN, false, y -> 4, 4), 1e-4);
		assertEquals(120.0F, Rumo.escolherFuga(ordem, Float.NaN, false, y -> Math.abs(y - 90) > 1 ? 4 : 0, 4), 1e-4);
		assertEquals(0.0F, Rumo.escolherFuga(ordem, 0, false, y -> 4, 4), 1e-4, "a teima: 90 graus do longe ainda vale");
		assertEquals(-30.0F, Rumo.escolherFuga(ordem, -30, false, y -> 4, 4), 1e-4, "a teima: 120 graus do longe ainda vale");
		assertEquals(90.0F, Rumo.escolherFuga(ordem, -60, false, y -> 4, 4), 1e-4, "a 150 graus do longe, refaz");
		assertEquals(90.0F, Rumo.escolherFuga(ordem, 0, false, y -> Math.abs(y) > 1 ? 4 : 3, 4), 1e-4, "a de antes sem as 4 casas, refaz");
		float preso = Rumo.escolherFuga(ordem, 90, true, y -> 4, 4);
		assertTrue(Math.abs(Rumo.embrulhar(preso - 90)) >= 45, "preso, nenhuma a menos de 45 graus da de antes: " + preso);
		assertEquals(150.0F, preso, 1e-4);
		// o canto do ensaio: as diagonais com 1 e 2 casas, a que corre ao longo da parede com as 4
		java.util.Map<Float, Integer> canto = java.util.Map.of(90F, 1, 120F, 2, 60F, 1, 150F, 0, 30F, 2, -180F, 0, 0F, 1, -150F, 4, -30F, 1);
		assertEquals(-150.0F, Rumo.escolherFuga(ordem, Float.NaN, false, canto::get, 4), 1e-4, "o canto: o caminho mais longo");
		assertEquals(-150.0F, Rumo.escolherFuga(ordem, 120, false, canto::get, 4), 1e-4, "o canto: a diagonal de antes sem as 4 casas sai");
		// nenhuma com as 4: a de mais casas, a primeira no empate
		assertEquals(120.0F, Rumo.escolherFuga(ordem, Float.NaN, false, y -> y == 120F || y == 30F ? 3 : 1, 4), 1e-4);
		assertEquals(90.0F, Rumo.escolherFuga(ordem, 0, false, y -> 0, 4), 1e-4, "nada livre: o longe");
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
