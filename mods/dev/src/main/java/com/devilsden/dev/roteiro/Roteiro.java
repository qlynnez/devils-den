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
 * mundo &lt;nome&gt; &lt;semente&gt;             cria (ou abre, se já existir) um mundo e espera ele carregar
 * esperar &lt;ticks&gt;                      espera (20 ticks = 1 segundo)
 * comando &lt;texto...&gt;                   roda um comando, sem a barra (ex.: time set noon)
 * aguardar_arquivo &lt;caminho&gt; &lt;ticks&gt;  espera um arquivo aparecer (ex.: saida/m0/PRONTO)
 * foto &lt;nome&gt;                         tira uma foto sem a interface, em screenshots/&lt;nome&gt;.png
 * sincronizar &lt;ticks&gt;                  espera o servidor terminar TODOS os comandos já enviados
 * distancia &lt;chunks&gt;                  a distância de visão do jogo de teste (2 a 32; foto de longe pede 32)
 * chave &lt;nome&gt;                        liga uma chave do mundo de teste NOVO; vem antes do "mundo" (desde o M4A2h-e)
 * sair                                fecha o mundo e o jogo
 * entregar                            termina o roteiro SEM fechar: o teclado e o mouse voltam ao dono (a rodada de jogo à mão)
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
			entry("olhar", 3));

	/** Os passos que só fazem sentido com o mundo aberto: vêm depois de um "mundo" (a E1). */
	private static final Set<String> DEPOIS_DO_MUNDO = Set.of("medir_fps", "sobrevivencia", "andar", "correr", "olhar");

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
	/** O nome de uma medida vira a pasta saida/NOME. */
	private static final Pattern NOME_DA_MEDIDA = Pattern.compile("[A-Za-z0-9_-]{1,64}");

	/** A chave da queda de avião em toda metrópole (M4A2h: a ChaveDaQuedaNaMetropole das Ruínas). */
	public static final String QUEDA_EM_TODA_METROPOLE = "queda_em_toda_metropole";
	/** As chaves que o passo "chave" sabe ligar. */
	public static final List<String> CHAVES = List.of(QUEDA_EM_TODA_METROPOLE);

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

	/** O limite da rodada deste roteiro, em ms: o do passo "limite" (a E1), ou os 20 min de sempre. */
	public static long limiteMs(List<Passo> passos) {
		for (Passo p : passos) {
			if (p.acao().equals("limite")) {
				return p.inteiro(0) * 60_000L;
			}
		}
		return TEMPO_MAXIMO_MS;
	}

	/** O medir_fps tem a opção? (livre, jogador, fundo) */
	public static boolean temOpcao(Passo medirFps, String opcao) {
		return medirFps.args().subList(2, medirFps.args().size()).contains(opcao);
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
				case "mundo" -> passo.longo(1);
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
				case "sobrevivencia" -> exatos(passo, 0);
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
		if (!NOME_DA_MEDIDA.matcher(passo.texto(1)).matches()) {
			throw erro(passo, "o nome da medida é de letras, números, _ e - (vira a pasta saida/NOME)");
		}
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
