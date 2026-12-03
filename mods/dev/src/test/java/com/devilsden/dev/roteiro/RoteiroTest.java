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

	/** O passo "ceu NOME" (o Topo do Nether, etapa 1, 02/12/2026): depois do mundo, um nome que vira arquivo em saida/. */
	@Test
	void oCeuDepoisDoMundo() {
		List<Passo> passos = Roteiro.ler(List.of("mundo teste_nether_e1 20261003", "ceu e1_ermo_de_pedra", "sair"));
		assertEquals("e1_ermo_de_pedra", passos.get(1).texto(0));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("ceu e1", "sair")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "ceu a/b")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "ceu")));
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

	@Test
	void oMundoComADificuldade() {
		// a J1 (26/11/2026): o 3º argumento do "mundo" escolhe onde se nasce; sem ele, o mundo de antes (o nascer do jogo)
		List<Passo> passos = Roteiro.ler(List.of("mundo teste_j1 20261003 hardcore", "sair"));
		assertEquals("hardcore", Roteiro.dificuldade(passos.get(0)));
		for (String d : Roteiro.DIFICULDADES) {
			assertEquals(d, Roteiro.dificuldade(Roteiro.ler(List.of("mundo teste_j1 20261003 " + d)).get(0)));
		}
		assertEquals(null, Roteiro.dificuldade(Roteiro.ler(List.of("mundo teste 20261003")).get(0)));
		IllegalArgumentException errada = assertThrows(IllegalArgumentException.class,
				() -> Roteiro.ler(List.of("mundo teste 20261003 medio")));
		assertTrue(errada.getMessage().startsWith("linha 1") && errada.getMessage().contains("dificuldade desconhecida"), errada.getMessage());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo teste 20261003 normal sobra")));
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

	/**
	 * OS PASSOS DO PACOTE 2 DA E1 (20/11/2026): o gravar (os segundos, o nome, os quadros por segundo entre os divisores de 20, a interface
	 * e o fundo em qualquer ordem, até 2.400 quadros), o gravar_som (até 3.600 s, o fundo) e o volume (a categoria em português ou no nome
	 * do jogo, de 0 a 1, antes ou depois do mundo); o gravar e o gravar_som vêm depois do mundo.
	 */
	@Test
	void osPassosDoPacote2SeLeem() {
		List<Passo> passos = Roteiro.ler(List.of(
				"volume musica 0",
				"mundo teste_alpha_e1p2 20261003",
				"gravar 20 caca",
				"gravar 120 noite 5 fundo interface",
				"gravar_som 600 vento fundo",
				"gravar_som 5 passos",
				"volume ambient 0.25",
				"sair"));
		assertEquals(8, passos.size());
		assertEquals("music", Roteiro.categoriaDeSom(passos.get(0)));
		assertEquals(20, Roteiro.qpsDoGravar(passos.get(2)));
		assertFalse(Roteiro.temOpcao(passos.get(2), "fundo"));
		assertFalse(Roteiro.temOpcao(passos.get(2), "interface"));
		assertEquals(5, Roteiro.qpsDoGravar(passos.get(3)));
		assertTrue(Roteiro.temOpcao(passos.get(3), "fundo"));
		assertTrue(Roteiro.temOpcao(passos.get(3), "interface"));
		assertTrue(Roteiro.temOpcao(passos.get(4), "fundo"));
		assertEquals(5, passos.get(5).inteiro(0));
		assertEquals("ambient", Roteiro.categoriaDeSom(passos.get(6)));
		assertEquals(0.25, passos.get(6).decimal(1));
		Roteiro.ler(List.of("mundo x 1", "gravar 600 a 4", "gravar 120 b 20", "gravar 1 c 1 fundo", "gravar_som 3600 d"));
		for (String errado : List.of("gravar 0 a", "gravar 601 a 1", "gravar 10 a/b", "gravar 10 a 3", "gravar 10 a 30", "gravar 10 a 020",
				"gravar 10 a 5 10", "gravar 10 a fundo fundo", "gravar 10 a rapido", "gravar 121 a", "gravar 10", "gravar dez a",
				"gravar_som 0 a", "gravar_som 3601 a", "gravar_som 10 a jogador", "gravar_som 10 a fundo fundo", "gravar_som 10 ../a",
				"volume vento 1", "volume musica 1.5", "volume musica -0.1", "volume musica", "volume musica 1 2", "volume musica alto")) {
			IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo x 1", errado)), errado);
			assertTrue(e.getMessage().startsWith("linha 2"), e.getMessage());
		}
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("gravar 10 a", "mundo x 1")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("gravar_som 10 a", "mundo x 1")));
		for (String categoria : List.of("mestre", "musica", "discos", "clima", "blocos", "hostis", "neutros", "jogadores", "ambiente", "vozes")) {
			assertTrue(Roteiro.CATEGORIAS_DE_SOM.containsKey(categoria), categoria);
			assertTrue(Roteiro.CATEGORIAS_DE_SOM.containsKey(Roteiro.CATEGORIAS_DE_SOM.get(categoria)), "o nome do jogo também vale: " + categoria);
		}
	}

	/**
	 * O WAV DO ESCRITOR "WAVE" DO OPENAL SOFT (o pacote 2 da E1): o cabeçalho de 68 bytes que ele põe (o WAVE_FORMAT_EXTENSIBLE com os
	 * tamanhos em 0xFFFFFFFF, de 48 kHz, 2 canais, 16 bits) se lê; a posição se alinha ao quadro de amostras e nunca cai antes dos dados; o
	 * cabeçalho do trecho tem os tamanhos certos e se lê igual; o alsoft.ini dá o arquivo da seção [wave] e os drivers.
	 */
	@Test
	void oWavDoEscritorSeLeEOTrechoSeCorta() {
		java.nio.ByteBuffer b = java.nio.ByteBuffer.allocate(Wav.CABECALHO_DO_ESCRITOR).order(java.nio.ByteOrder.LITTLE_ENDIAN);
		b.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(-1).put("WAVE".getBytes(StandardCharsets.US_ASCII));
		b.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(40).putShort((short) 0xFFFE).putShort((short) 2).putInt(48000)
				.putInt(48000 * 4).putShort((short) 4).putShort((short) 16).putShort((short) 22).putShort((short) 16).putInt(3)
				.putShort((short) 1).putShort((short) 0).putInt(0x00100000).putInt(0xAA000080).putInt(0x719B3800);
		b.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(-1);
		Wav.Formato f = Wav.ler(b.array());
		assertEquals(1, f.codigo(), "o subformato PCM do extensível");
		assertEquals(2, f.canais());
		assertEquals(48000, f.taxa());
		assertEquals(16, f.bits());
		assertEquals(4, f.bloco());
		assertEquals(68, f.inicioDosDados());
		assertEquals(192_000, f.bytesPorSegundo());
		assertEquals(68 + 4 * 100, Wav.alinhar(f, 68 + 4 * 100 + 3), "para trás, no começo do quadro de amostras");
		assertEquals(68, Wav.alinhar(f, 10), "nunca antes dos dados");
		assertEquals(20 * 192_000, Wav.bytesDe(f, 20));
		assertEquals(4, Wav.bytesDe(f, 1 / 48000.0));
		assertEquals(1.5, f.segundos(288_000), 1e-12);
		byte[] cab = Wav.cabecalho(f, 192_000);
		assertEquals(68, cab.length);
		Wav.Formato de = Wav.ler(cab);
		assertEquals(f, de, "o trecho tem o mesmo fmt");
		java.nio.ByteBuffer c = java.nio.ByteBuffer.wrap(cab).order(java.nio.ByteOrder.LITTLE_ENDIAN);
		assertEquals(68 - 8 + 192_000, c.getInt(4), "o tamanho do RIFF");
		assertEquals(192_000, c.getInt(64), "o tamanho dos dados");
		// o PCM simples (o fmt de 16 bytes) também
		java.nio.ByteBuffer pcm = java.nio.ByteBuffer.allocate(44).order(java.nio.ByteOrder.LITTLE_ENDIAN);
		pcm.put("RIFF".getBytes(StandardCharsets.US_ASCII)).putInt(36).put("WAVE".getBytes(StandardCharsets.US_ASCII));
		pcm.put("fmt ".getBytes(StandardCharsets.US_ASCII)).putInt(16).putShort((short) 3).putShort((short) 1).putInt(44100).putInt(44100 * 4)
				.putShort((short) 4).putShort((short) 32);
		pcm.put("data".getBytes(StandardCharsets.US_ASCII)).putInt(0);
		Wav.Formato flt = Wav.ler(pcm.array());
		assertEquals(3, flt.codigo());
		assertEquals(44, flt.inicioDosDados());
		assertTrue(flt.descricao().contains("float"), flt.descricao());
		assertThrows(IllegalArgumentException.class, () -> Wav.ler("RIFX0000WAVE".getBytes(StandardCharsets.US_ASCII)));
		assertThrows(IllegalArgumentException.class, () -> Wav.ler(java.util.Arrays.copyOf(b.array(), 40)), "cortado antes do data");
		// o alsoft.ini
		List<String> ini = List.of("# o escritor", "[general]", "drivers = wave", "", "[wave]", "file = C:/a b/jogo.wav  # o WAV",
				"[outra]", "file = nao.wav");
		assertEquals("C:/a b/jogo.wav", Wav.arquivoDoIni(ini));
		assertEquals("wave", Wav.valorDoIni(ini, "general", "drivers"));
		assertEquals("C:/x.wav", Wav.arquivoDoIni(List.of("[WAVE]", "File=\"C:/x.wav\"")));
		assertEquals(null, Wav.arquivoDoIni(List.of("file = solto.wav", "[wave]", "bformat = false")));
		assertTrue(Wav.pedeWave("wave"));
		assertTrue(Wav.pedeWave("wasapi, wave,"));
		assertFalse(Wav.pedeWave("-wave"));
		assertFalse(Wav.pedeWave(null));
		assertFalse(Wav.pedeWave("wasapi"));
	}

	/**
	 * A CAPTURA DO GRAVAR (o pacote 2 da E1): o fator da redução pela largura da janela (a tela cheia de 1.920 vira 960); a redução tira a
	 * média de cada bloco, espelha de baixo para cima (o OpenGL entrega a linha de baixo primeiro) e passa de ABGR para RGB; o tique de cada
	 * quadro pela hora.
	 */
	@Test
	void aCapturaReduzEspelhaEMarcaAHora() {
		assertEquals(2, Captura.fator(1920));
		assertEquals(1, Captura.fator(854));
		assertEquals(1, Captura.fator(1439));
		assertEquals(2, Captura.fator(1440));
		assertEquals(3, Captura.fator(2560));
		assertEquals(1, Captura.fator(100));
		// 4 x 2 em ABGR: a linha de BAIXO primeiro (y = 0 é a de baixo da tela)
		int vermelho = 0xFF0000FF;
		int verde = 0xFF00FF00;
		int azul = 0xFFFF0000;
		int[] abgr = {
				vermelho, vermelho, azul, azul, // a linha de baixo
				vermelho, verde, azul, 0xFF000000}; // a linha de cima
		int[] igual = Captura.reduzir(abgr, 4, 2, 1);
		assertEquals(8, igual.length);
		assertEquals(0x00FF00, igual[1], "a linha de cima vem primeiro, e o verde ABGR vira 0x00FF00");
		assertEquals(0xFF0000, igual[4], "o vermelho ABGR vira 0xFF0000");
		assertEquals(0x0000FF, igual[6], "o azul ABGR vira 0x0000FF");
		int[] metade = Captura.reduzir(abgr, 4, 2, 2);
		assertEquals(2, metade.length);
		assertEquals((255 * 3 + 2) / 4 << 16 | (255 + 2) / 4 << 8, metade[0], "a média do bloco: 3 vermelhos e 1 verde");
		assertEquals((255 * 3 + 2) / 4, metade[1], "3 azuis e 1 preto");
		assertEquals(2, Captura.reduzir(new int[15], 5, 3, 2).length, "5 x 3 vira 2 x 1: a sobra da borda fica de fora");
		// um quadro a cada 20 / QPS tiques: 20 s dão 400 quadros a 20 por segundo e 100 a 5
		for (int qps : Roteiro.QPS_DO_GRAVAR) {
			int n = 0;
			for (long t = 0; t < 400; t++) {
				n += Captura.tiraNoTique(t, qps) ? 1 : 0;
			}
			assertEquals(20 * qps, n, "20 s a " + qps + " por segundo");
		}
		assertTrue(Captura.tiraNoTique(0, 1));
		assertFalse(Captura.tiraNoTique(19, 1));
		assertTrue(Captura.tiraNoTique(20, 1));
		assertTrue(Captura.tiraNoTique(8, 5));
		assertFalse(Captura.tiraNoTique(-4, 5));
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

	/** O passo "entidades NOME" (o Topo do Nether, etapa 2, a revisão de 02/12/2026): depois do mundo, um nome que vira arquivo em saida/. */
	@Test
	void oPassoEntidades() {
		List<Passo> passos = Roteiro.ler(List.of("mundo teste_e2 20261003", "entidades e2_do_ponto", "sair"));
		assertEquals("entidades", passos.get(1).acao());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("entidades e2", "sair")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "entidades a/b")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "entidades")));
	}

	/** O passo "usar X Y Z FACE [secundaria]" (o Topo do Nether, etapa 3, 02/12/2026): depois do mundo; a face do jogo; a mão secundária. */
	@Test
	void oPassoUsar() {
		List<Passo> passos = Roteiro.ler(List.of("mundo teste_e3 20261003", "usar 3 200 4 up", "usar ~1 ~-1 ~ north secundaria", "sair"));
		assertEquals("usar", passos.get(1).acao());
		assertEquals(5, passos.get(2).args().size());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("usar 1 2 3 up", "sair")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "usar 1 2 3 cima")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "usar 1 2 up")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "usar 1 2 3 up esquerda")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "usar x 2 3 up")));
	}

	/** Os passos "tela NOME" e "fechar_tela" (o Topo do Nether, etapa 5, 03/12/2026): depois do mundo; o nome vira texto no log. */
	@Test
	void osPassosDaTela() {
		List<Passo> passos = Roteiro.ler(List.of("mundo teste_e5 20261003", "tela e5_tela", "fechar_tela", "sair"));
		assertEquals("tela", passos.get(1).acao());
		assertEquals("fechar_tela", passos.get(2).acao());
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("tela e5", "sair")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("fechar_tela", "sair")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "tela")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "tela a/b")));
		assertThrows(IllegalArgumentException.class, () -> Roteiro.ler(List.of("mundo t 1", "fechar_tela agora")));
	}
}
