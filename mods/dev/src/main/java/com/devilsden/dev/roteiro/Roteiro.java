package com.devilsden.dev.roteiro;

import static java.util.Map.entry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Lê o roteiro de teste ({@code run/roteiro.txt}): um passo por linha, {@code #} comenta.
 *
 * <pre>
 * mundo &lt;nome&gt; &lt;semente&gt; [dificuldade]  cria (ou abre, se já existir) um mundo e espera ele carregar; a dificuldade
 *                                     (pacifico, facil, normal, dificil ou hardcore, desde a J1, 26/11/2026) escolhe onde se nasce;
 *                                     sem ela, o mundo de sempre (Criativo, Normal) e o nascer do jogo, perto da origem
 * esperar &lt;ticks&gt;                      espera (20 ticks = 1 segundo)
 * comando &lt;texto...&gt;                   roda um comando, sem a barra (ex.: time set noon)
 * aguardar_arquivo &lt;caminho&gt; &lt;ticks&gt;  espera um arquivo aparecer (ex.: saida/m0/PRONTO)
 * foto &lt;nome&gt;                         tira uma foto sem a interface, em screenshots/&lt;nome&gt;.png
 * sincronizar &lt;ticks&gt;                  espera o servidor terminar TODOS os comandos já enviados
 * distancia &lt;chunks&gt;                  a distância de visão do jogo de teste (2 a 32; foto de longe pede 32)
 * chave &lt;nome&gt;                        liga uma chave do mundo de teste NOVO; vem antes do "mundo" (desde o M4A2h-e)
 * sair                                fecha o mundo e o jogo
 * entregar                            termina o roteiro SEM fechar: o teclado e o mouse voltam ao dono (a rodada de jogo à mão); o
 *                                     jogador de teste desliga, o brilho e os volumes ficam (desde 21/11/2026)
 * </pre>
 *
 * Os passos da E1 da Alpha (19/11/2026; a sintaxe e as saídas no doc 05, a tabela dos passos):
 *
 * <pre>
 * medir_fps &lt;segundos&gt; &lt;nome&gt; [jogador|interface] [fundo]   o tempo de cada quadro em saida/&lt;nome&gt;/ (livre: sem VSync e sem teto)
 * brilho &lt;0 a 1&gt;                                    o brilho (gamma) do jogo; o sair devolve o de antes
 * sobrevivencia                                    o jogador no modo sobrevivência (depois do "mundo")
 * limite &lt;minutos&gt;                                 o limite da rodada no lugar dos 20 min (1 a 85; um só, vale de onde estiver)
 * andar &lt;segundos&gt; &lt;frente|tras|esquerda|direita&gt;   a tecla segurada; ou andar &lt;segundos&gt; &lt;x&gt; &lt;z&gt; (para um ponto; ~ relativo)
 * correr ...                                       o mesmo, com a tecla de correr
 * olhar &lt;segundos&gt; &lt;yaw&gt; &lt;pitch&gt;                   gira a câmera em segundos (0 = na hora); ou olhar &lt;segundos&gt; &lt;x&gt; &lt;y&gt; &lt;z&gt;
 * </pre>
 *
 * Os passos do pacote 2 da E1 (20/11/2026; o doc 05):
 *
 * <pre>
 * gravar &lt;segundos&gt; &lt;nome&gt; [1|2|4|5|10|20] [interface] [fundo]   os quadros em saida/&lt;nome&gt;/quadros (20 por segundo sem dizer), e o
 *                                                       som do trecho quando o jogo grava o WAV; o lab/captura.py junta o vídeo
 * gravar_som &lt;segundos&gt; &lt;nome&gt; [fundo]                   o trecho do WAV do jogo em saida/&lt;nome&gt;/som.wav (o escritor wave)
 * tela &lt;nome&gt;                                            a linha "tela NOME: classe" no log (a tela aberta, ou "nenhuma"; a etapa 5)
 * fechar_tela                                            o onClose() da tela aberta, no fio do cliente (sem tela: ERRO no log; a etapa 5)
 * volume &lt;categoria&gt; &lt;0 a 1&gt;                              o volume de uma categoria de som; o sair devolve o de antes
 * </pre>
 *
 * ⛑ 03/10/2026 — "comando" só ENVIA: o servidor executa depois, no tempo dele. Uma busca que gera
 * chunks (/dd ir_fluido) levou mais que o "esperar" seguinte, e a foto saiu antes de a câmera se
 * mover. Depois de comando demorado, use "sincronizar" antes do "esperar".
 * <p>
 * A CHAVE (M4A2h-e, 10/10/2026; a crítica do plano do M4A2h, 9): "chave queda_em_toda_metropole" liga a chave "todas" da queda de avião
 * na metrópole (a ChaveDaQuedaNaMetropole das Ruínas, salva no mundo: toda metrópole com a queda, para fotografar a variedade). Ela só
 * liga no mundo NOVO, antes de qualquer chunk, então o passo vem ANTES do "mundo" (o executor pede, o LOAD do mundo principal liga, e o
 * executor confere depois que o mundo abriu: no mundo reaberto com a chave já ligada, segue; no mundo velho sem ela, para). Só o mod dev
 * liga a chave, e o mod dev nunca entra no pack.
 *
 * Lógica pura, sem Minecraft: testada por {@code RoteiroTest}.
 */
public final class Roteiro {
	/** Ação → número mínimo de argumentos. */
	private static final Map<String, Integer> MINIMO = Map.ofEntries(
			entry("mundo", 2),
			entry("esperar", 1),
			entry("comando", 1),
			entry("aguardar_arquivo", 2),
			entry("foto", 1),
			entry("sincronizar", 1),
			entry("distancia", 1),
			entry("chave", 1),
			entry("sair", 0),
			entry("entregar", 0),
			// a E1 da Alpha (19/11/2026)
			entry("medir_fps", 2),
			entry("brilho", 1),
			entry("sobrevivencia", 0),
			entry("limite", 1),
			entry("andar", 2),
			entry("correr", 2),
			entry("olhar", 3),
			// o pacote 2 da E1 (20/11/2026)
			entry("gravar", 2),
			entry("gravar_som", 2),
			entry("volume", 2),
			// a B1 da rota nova (28/11/2026): o mundo de antes preso ao trocar de mundo (o Rodovias.POR_MUNDO)
			entry("titulo", 0),
			entry("histograma", 1),
			// o Topo do Nether, etapa 1 (02/12/2026): os números do céu e do ciclo lidos no cliente e no servidor integrado
			entry("ceu", 1),
			// o Topo do Nether, etapa 2, a revisão (02/12/2026): o que o cliente conhece e desenha, por tipo
			entry("entidades", 1),
			// o Topo do Nether, etapa 3 (02/12/2026): o clique direito de verdade, pelo cliente, num bloco
			entry("usar", 4),
			// o Topo do Nether, etapa 5 (03/12/2026): a tela aberta no cliente (a da vitória) e o fechar dela pelo caminho da própria tela
			entry("tela", 1),
			entry("fechar_tela", 0));

	/** Os passos que só fazem sentido com o mundo aberto: vêm depois de um "mundo" (a E1). */
	private static final Set<String> DEPOIS_DO_MUNDO = Set.of("titulo", "medir_fps", "sobrevivencia", "andar", "correr", "olhar", "gravar",
			"gravar_som", "ceu", "entidades", "usar", "tela", "fechar_tela");
	/** As faces do passo "usar" (os nomes do Direction do jogo). */
	public static final List<String> FACES = List.of("down", "up", "north", "south", "west", "east");

	/** O limite de uma rodada: depois disso o executor fecha o jogo ("TEMPO ESGOTADO"). O passo "limite" troca (a E1). */
	public static final long TEMPO_MAXIMO_MS = 20 * 60 * 1000L;
	/**
	 * O maior "limite" (a E1, 19/11/2026): cada chamada do rodada_em.sh fica abaixo de 90 min (o plano da Alpha, 3.0 item 10), e abrir o
	 * jogo leva ~1 a 2 min antes do roteiro começar a contar (o Gradle, o menu).
	 */
	public static final int LIMITE_MAXIMO_MIN = 85;
	/** O maior medir_fps, em segundos (uma hora; a medida longa usa o limite junto). */
	public static final int MEDIDA_MAXIMA_S = 3600;
	/** O maior movimento de um passo (andar, correr, olhar), em segundos. */
	public static final double MOVIMENTO_MAXIMO_S = 600;
	/**
	 * As opções do medir_fps: livre (o padrão: sem VSync, sem teto, sem a interface e com a amostra da placa), interface (o livre com a
	 * interface à vista e sem a amostra), jogador (as opções como estão) e fundo (o roteiro segue).
	 */
	public static final List<String> OPCOES_DO_FPS = List.of("livre", "interface", "jogador", "fundo");
	/**
	 * O gravar (o pacote 2 da E1): até 10 min e até 2.400 quadros (os PNG, de ~1 MB, ficam fora do OneDrive até o lab/captura.py juntar o
	 * vídeo e apagá-los: ~2,4 GB no pior caso, o disco de um pacote).
	 */
	public static final int GRAVACAO_MAXIMA_S = 600;
	public static final int QUADROS_MAXIMOS = 2400;
	/** Os quadros por segundo do gravar: os divisores dos 20 tiques do jogo (o quadro sai num tique); 20 sem dizer. */
	public static final List<Integer> QPS_DO_GRAVAR = List.of(1, 2, 4, 5, 10, 20);
	public static final int QPS_PADRAO = 20;
	/** As opções do gravar, além dos quadros por segundo: a interface à vista (sem ela, escondida) e o fundo. */
	public static final List<String> OPCOES_DO_GRAVAR = List.of("interface", "fundo");
	/** O maior gravar_som, em segundos (uma hora, como o medir_fps: o vento de 10 min cabe com folga). */
	public static final int SOM_MAXIMO_S = 3600;
	/**
	 * As categorias de som do passo volume: o nome em português e o do jogo (o {@code SoundSource.getName()}, o das opções), os dois
	 * valem; o valor é o nome do jogo.
	 */
	public static final Map<String, String> CATEGORIAS_DE_SOM = Map.ofEntries(
			entry("mestre", "master"), entry("master", "master"),
			entry("musica", "music"), entry("music", "music"),
			entry("discos", "record"), entry("record", "record"),
			entry("clima", "weather"), entry("weather", "weather"),
			entry("blocos", "block"), entry("block", "block"),
			entry("hostis", "hostile"), entry("hostile", "hostile"),
			entry("neutros", "neutral"), entry("neutral", "neutral"),
			entry("jogadores", "player"), entry("player", "player"),
			entry("ambiente", "ambient"), entry("ambient", "ambient"),
			entry("vozes", "voice"), entry("voice", "voice"));
	/** O nome de uma medida vira a pasta saida/NOME. */
	private static final Pattern NOME_DA_MEDIDA = Pattern.compile("[A-Za-z0-9_-]{1,64}");

	/** A chave da queda de avião em toda metrópole (M4A2h: a ChaveDaQuedaNaMetropole das Ruínas). */
	public static final String QUEDA_EM_TODA_METROPOLE = "queda_em_toda_metropole";
	/** As chaves que o passo "chave" sabe ligar. */
	public static final List<String> CHAVES = List.of(QUEDA_EM_TODA_METROPOLE);
	/**
	 * As dificuldades do passo "mundo" (a J1, 26/11/2026): o 3º argumento, que escolhe onde se nasce (o hardcore é a Sobrevivência no
	 * Difícil com o hardcore). Sem ele, o passo é o de antes: o Criativo no Normal, com o nascer do jogo pedido ao mod dev.
	 */
	public static final List<String> DIFICULDADES = List.of("pacifico", "facil", "normal", "dificil", "hardcore");

	private Roteiro() {
	}

	public static List<Passo> ler(List<String> linhas) {
		List<Passo> passos = new ArrayList<>();
		Passo chaveSemMundo = null;
		Passo limite = null;
		boolean mundo = false;
		for (int n = 0; n < linhas.size(); n++) {
			String linha = linhas.get(n).strip();
			if (linha.isEmpty() || linha.startsWith("#")) {
				continue;
			}
			String[] partes = linha.split("\\s+");
			String acao = partes[0];
			List<String> args = List.copyOf(Arrays.asList(partes).subList(1, partes.length));
			Integer minimo = MINIMO.get(acao);
			if (minimo == null) {
				throw new IllegalArgumentException("linha " + (n + 1) + ": ação desconhecida '" + acao + "'");
			}
			if (args.size() < minimo) {
				throw new IllegalArgumentException("linha " + (n + 1) + ": '" + acao + "' precisa de " + minimo + " argumento(s)");
			}
			Passo passo = new Passo(acao, args, n + 1);
			validarNumeros(passo);
			validarPassoDaE1(passo);
			if (DEPOIS_DO_MUNDO.contains(acao) && !mundo) {
				throw erro(passo, "o '" + acao + "' precisa do mundo aberto: vem depois de um passo 'mundo'");
			}
			if (acao.equals("limite")) {
				if (limite != null) {
					throw erro(passo, "um só 'limite' por roteiro (o outro está na linha " + limite.linha() + ")");
				}
				limite = passo;
			}
			if (acao.equals("chave")) {
				validarChave(passo, mundo);
				chaveSemMundo = passo;
			} else if (acao.equals("mundo")) {
				mundo = true;
				chaveSemMundo = null;
			}
			passos.add(passo);
		}
		if (chaveSemMundo != null) {
			throw new IllegalArgumentException("linha " + chaveSemMundo.linha() + ": a chave '" + chaveSemMundo.texto(0)
					+ "' precisa do passo 'mundo' depois dela (ela só liga no mundo novo)");
		}
		return passos;
	}

	/** A dificuldade do passo "mundo" (a J1), ou null: o mundo de antes, com o nascer do jogo. */
	public static String dificuldade(Passo mundo) {
		return mundo.args().size() >= 3 ? mundo.texto(2) : null;
	}

	/** O limite da rodada deste roteiro, em ms: o do passo "limite" (a E1), ou os 20 min de sempre. */
	public static long limiteMs(List<Passo> passos) {
		for (Passo p : passos) {
			if (p.acao().equals("limite")) {
				return p.inteiro(0) * 60_000L;
			}
		}
		return TEMPO_MAXIMO_MS;
	}

	/** O medir_fps (ou o gravar, ou o gravar_som) tem a opção? (livre, jogador, interface, fundo: o que vem depois do nome) */
	public static boolean temOpcao(Passo medirFps, String opcao) {
		return medirFps.args().subList(2, medirFps.args().size()).contains(opcao);
	}

	/** Os quadros por segundo do gravar: o número entre as opções, ou 20. */
	public static int qpsDoGravar(Passo gravar) {
		for (String opcao : gravar.args().subList(2, gravar.args().size())) {
			if (!opcao.isEmpty() && Character.isDigit(opcao.charAt(0))) {
				return Integer.parseInt(opcao);
			}
		}
		return QPS_PADRAO;
	}

	/** A categoria do passo volume, no nome do jogo (o {@code SoundSource.getName()}: master, music, ambient...). */
	public static String categoriaDeSom(Passo volume) {
		return CATEGORIAS_DE_SOM.get(volume.texto(0));
	}

	/**
	 * A chave existe e vem antes de todo "mundo" (ela só liga no mundo NOVO, antes de qualquer chunk: depois do "mundo" o mundo já está
	 * aberto, e a cidade sairia cortada pela metade na divisa do que já foi gerado).
	 */
	private static void validarChave(Passo passo, boolean depoisDoMundo) {
		if (!CHAVES.contains(passo.texto(0))) {
			throw new IllegalArgumentException("linha " + passo.linha() + ": chave desconhecida '" + passo.texto(0) + "' (as chaves: "
					+ String.join(", ", CHAVES) + ")");
		}
		if (depoisDoMundo) {
			throw new IllegalArgumentException("linha " + passo.linha() + ": a chave '" + passo.texto(0)
					+ "' vem ANTES do passo 'mundo' (ela só liga no mundo novo)");
		}
	}

	private static void validarNumeros(Passo passo) {
		try {
			switch (passo.acao()) {
				case "mundo" -> {
					passo.longo(1);
					if (passo.args().size() > 3) {
						throw erro(passo, "'mundo NOME SEMENTE [dificuldade]'");
					}
					if (passo.args().size() == 3 && !DIFICULDADES.contains(passo.texto(2))) {
						throw erro(passo, "dificuldade desconhecida '" + passo.texto(2) + "' (as dificuldades: " + String.join(", ", DIFICULDADES) + ")");
					}
				}
				case "esperar" -> passo.inteiro(0);
				case "aguardar_arquivo" -> passo.inteiro(1);
				case "sincronizar" -> passo.inteiro(0);
				case "distancia" -> {
					int chunks = passo.inteiro(0);
					if (chunks < 2 || chunks > 32) {
						throw new IllegalArgumentException("linha " + passo.linha() + ": a distância vai de 2 a 32 chunks");
					}
				}
				default -> {
				}
			}
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("linha " + passo.linha() + ": número inválido em '" + passo.acao() + "'", e);
		}
	}

	/** Os passos da E1 (19/11/2026): os números, as faixas, os nomes e as opções. */
	private static void validarPassoDaE1(Passo passo) {
		try {
			switch (passo.acao()) {
				case "medir_fps" -> validarMedirFps(passo);
				case "brilho" -> {
					exatos(passo, 1);
					double v = passo.decimal(0);
					if (v < 0 || v > 1) {
						throw erro(passo, "o brilho vai de 0 a 1 (0.5 é o padrão do jogo)");
					}
				}
				case "sobrevivencia", "titulo" -> exatos(passo, 0);
				case "histograma" -> {
					exatos(passo, 1);
					if (!passo.texto(0).matches("[A-Za-z0-9_.-]+")) {
						throw erro(passo, "o nome do histograma vira arquivo em saida/: só letras, números, '_', '.' e '-'");
					}
				}
				case "fechar_tela" -> exatos(passo, 0);
				case "ceu", "entidades", "tela" -> {
					exatos(passo, 1);
					if (!passo.texto(0).matches("[A-Za-z0-9_.-]+")) {
						throw erro(passo, "o nome do céu vira arquivo em saida/: só letras, números, '_', '.' e '-'");
					}
				}
				case "usar" -> {
					if (passo.args().size() != 4 && passo.args().size() != 5) {
						throw erro(passo, "'usar X Y Z FACE [secundaria]'");
					}
					passo.coordenada(0);
					passo.coordenada(1);
					passo.coordenada(2);
					if (!FACES.contains(passo.texto(3))) {
						throw erro(passo, "face desconhecida '" + passo.texto(3) + "' (as faces: " + String.join(", ", FACES) + ")");
					}
					if (passo.args().size() == 5 && !passo.texto(4).equals("secundaria")) {
						throw erro(passo, "o 5º argumento do 'usar' só pode ser 'secundaria' (a mão secundária)");
					}
				}
				case "limite" -> {
					exatos(passo, 1);
					int min = passo.inteiro(0);
					if (min < 1 || min > LIMITE_MAXIMO_MIN) {
						throw erro(passo, "o limite vai de 1 a " + LIMITE_MAXIMO_MIN + " min (a chamada do rodada_em.sh fica abaixo de 90 min)");
					}
				}
				case "andar", "correr" -> {
					segundos(passo, 0.05);
					if (passo.args().size() == 2) {
						if (!Rumo.DIRECOES.contains(passo.texto(1))) {
							throw erro(passo, "direção desconhecida '" + passo.texto(1) + "' (as direções: " + String.join(", ", Rumo.DIRECOES)
									+ "; ou um ponto: X Z)");
						}
					} else if (passo.args().size() == 3) {
						passo.coordenada(1);
						passo.coordenada(2);
					} else {
						throw erro(passo, "'" + passo.acao() + " SEGUNDOS DIREÇÃO' ou '" + passo.acao() + " SEGUNDOS X Z'");
					}
				}
				case "gravar" -> validarGravar(passo);
				case "gravar_som" -> {
					int s = passo.inteiro(0);
					if (s < 1 || s > SOM_MAXIMO_S) {
						throw erro(passo, "o gravar_som grava de 1 a " + SOM_MAXIMO_S + " segundos");
					}
					nomeDaMedida(passo);
					for (String opcao : passo.args().subList(2, passo.args().size())) {
						if (!opcao.equals("fundo")) {
							throw erro(passo, "opção desconhecida '" + opcao + "' (a opção: fundo)");
						}
					}
					if (passo.args().size() > 3) {
						throw erro(passo, "a opção 'fundo' repetida");
					}
				}
				case "volume" -> {
					exatos(passo, 2);
					if (!CATEGORIAS_DE_SOM.containsKey(passo.texto(0))) {
						throw erro(passo, "categoria de som desconhecida '" + passo.texto(0) + "' (as categorias: mestre, musica, discos, clima, "
								+ "blocos, hostis, neutros, jogadores, ambiente, vozes; ou o nome do jogo: master, music, record...)");
					}
					double v = passo.decimal(1);
					if (v < 0 || v > 1) {
						throw erro(passo, "o volume vai de 0 a 1");
					}
				}
				case "olhar" -> {
					segundos(passo, 0);
					if (passo.args().size() == 3) {
						passo.coordenada(1);
						Passo.Coordenada pitch = passo.coordenada(2);
						if (!pitch.relativa() && (pitch.valor() < -90 || pitch.valor() > 90)) {
							throw erro(passo, "o pitch vai de -90 (o céu) a 90 (o chão)");
						}
					} else if (passo.args().size() == 4) {
						passo.coordenada(1);
						passo.coordenada(2);
						passo.coordenada(3);
					} else {
						throw erro(passo, "'olhar SEGUNDOS YAW PITCH' ou 'olhar SEGUNDOS X Y Z'");
					}
				}
				default -> {
				}
			}
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException("linha " + passo.linha() + ": número inválido em '" + passo.acao() + "'", e);
		}
	}

	private static void validarMedirFps(Passo passo) {
		int s = passo.inteiro(0);
		if (s < 1 || s > MEDIDA_MAXIMA_S) {
			throw erro(passo, "o medir_fps mede de 1 a " + MEDIDA_MAXIMA_S + " segundos");
		}
		nomeDaMedida(passo);
		Set<String> vistas = new HashSet<>();
		for (String opcao : passo.args().subList(2, passo.args().size())) {
			if (!OPCOES_DO_FPS.contains(opcao)) {
				throw erro(passo, "opção desconhecida '" + opcao + "' (as opções: " + String.join(", ", OPCOES_DO_FPS) + ")");
			}
			if (!vistas.add(opcao)) {
				throw erro(passo, "a opção '" + opcao + "' repetida");
			}
		}
		if (vistas.contains("livre") && vistas.contains("jogador")) {
			throw erro(passo, "livre ou jogador, não os dois");
		}
		if (vistas.contains("interface") && vistas.contains("jogador")) {
			throw erro(passo, "a interface já fica à vista no jogador: a opção interface é do livre");
		}
	}

	/**
	 * O gravar (o pacote 2 da E1): os segundos (1 a 600), o nome, e as opções em qualquer ordem: os quadros por segundo (1, 2, 4, 5, 10 ou
	 * 20), {@code interface} e {@code fundo}, cada uma uma vez; os quadros (os segundos vezes os por segundo) até 2.400.
	 */
	private static void validarGravar(Passo passo) {
		int s = passo.inteiro(0);
		if (s < 1 || s > GRAVACAO_MAXIMA_S) {
			throw erro(passo, "o gravar grava de 1 a " + GRAVACAO_MAXIMA_S + " segundos");
		}
		nomeDaMedida(passo);
		Set<String> vistas = new HashSet<>();
		boolean numero = false;
		for (String opcao : passo.args().subList(2, passo.args().size())) {
			if (!opcao.isEmpty() && Character.isDigit(opcao.charAt(0))) {
				if (numero) {
					throw erro(passo, "os quadros por segundo repetidos");
				}
				numero = true;
				int qps = Integer.parseInt(opcao);
				if (!QPS_DO_GRAVAR.contains(qps) || !opcao.equals(String.valueOf(qps))) {
					throw erro(passo, "os quadros por segundo do gravar: 1, 2, 4, 5, 10 ou 20 (os divisores dos 20 tiques do jogo)");
				}
			} else if (!OPCOES_DO_GRAVAR.contains(opcao)) {
				throw erro(passo, "opção desconhecida '" + opcao + "' (as opções: os quadros por segundo, interface, fundo)");
			} else if (!vistas.add(opcao)) {
				throw erro(passo, "a opção '" + opcao + "' repetida");
			}
		}
		if ((long) s * qpsDoGravar(passo) > QUADROS_MAXIMOS) {
			throw erro(passo, "o gravar passa de " + QUADROS_MAXIMOS + " quadros (os segundos vezes os quadros por segundo): "
					+ "menos segundos, ou menos quadros por segundo");
		}
	}

	private static void nomeDaMedida(Passo passo) {
		if (!NOME_DA_MEDIDA.matcher(passo.texto(1)).matches()) {
			throw erro(passo, "o nome da medida é de letras, números, _ e - (vira a pasta saida/NOME)");
		}
	}

	private static void segundos(Passo passo, double minimo) {
		double s = passo.decimal(0);
		if (s < minimo || s > MOVIMENTO_MAXIMO_S) {
			throw erro(passo, "os segundos do '" + passo.acao() + "' vão de " + (minimo == 0 ? "0" : minimo) + " a " + (int) MOVIMENTO_MAXIMO_S);
		}
	}

	private static void exatos(Passo passo, int n) {
		if (passo.args().size() != n) {
			throw erro(passo, "'" + passo.acao() + "' leva " + n + " argumento(s)");
		}
	}

	private static IllegalArgumentException erro(Passo passo, String mensagem) {
		return new IllegalArgumentException("linha " + passo.linha() + ": " + mensagem);
	}
}
