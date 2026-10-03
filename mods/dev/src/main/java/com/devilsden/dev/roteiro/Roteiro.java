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
 * sair                                fecha o mundo e o jogo
 * </pre>
 *
 * ⛑ 03/10/2026 — "comando" só ENVIA: o servidor executa depois, no tempo dele. Uma busca que gera
 * chunks (/dd ir_fluido) levou mais que o "esperar" seguinte, e a foto saiu antes de a câmera se
 * mover. Depois de comando demorado, use "sincronizar" antes do "esperar".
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
			"sair", 0);

	private Roteiro() {
	}

	public static List<Passo> ler(List<String> linhas) {
		List<Passo> passos = new ArrayList<>();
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
			passos.add(passo);
		}
		return passos;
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
