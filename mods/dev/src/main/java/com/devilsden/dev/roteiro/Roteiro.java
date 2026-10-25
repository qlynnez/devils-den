package com.devilsden.dev.roteiro;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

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
	private static final Map<String, Integer> MINIMO = Map.of(
			"mundo", 2,
			"esperar", 1,
			"comando", 1,
			"aguardar_arquivo", 2,
			"foto", 1,
			"sincronizar", 1,
			"distancia", 1,
			"chave", 1,
			"sair", 0,
			"entregar", 0);

	/** O limite de uma rodada: depois disso o executor fecha o jogo ("TEMPO ESGOTADO"). */
	public static final long TEMPO_MAXIMO_MS = 20 * 60 * 1000L;

	/** A chave da queda de avião em toda metrópole (M4A2h: a ChaveDaQuedaNaMetropole das Ruínas). */
	public static final String QUEDA_EM_TODA_METROPOLE = "queda_em_toda_metropole";
	/** As chaves que o passo "chave" sabe ligar. */
	public static final List<String> CHAVES = List.of(QUEDA_EM_TODA_METROPOLE);

	private Roteiro() {
	}

	public static List<Passo> ler(List<String> linhas) {
		List<Passo> passos = new ArrayList<>();
		Passo chaveSemMundo = null;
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
}
