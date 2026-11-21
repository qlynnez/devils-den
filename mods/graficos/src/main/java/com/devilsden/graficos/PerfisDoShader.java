package com.devilsden.graficos;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Os PERFIS do shader (a G3, 21/11/2026): a linha {@code profile.NOME = ...} do {@code shaders/shaders.properties} do "Devils Den Shaders" (a
 * G1) vira as opções que o Iris grava no {@code DevilsDenShaders.zip.txt}. A sintaxe (a da documentação de shaders do OptiFine, que o Iris
 * segue; a pesquisa dos shaders, 5.1): {@code OPCAO} liga, {@code !OPCAO} desliga, {@code OPCAO=valor} ou {@code OPCAO:valor},
 * {@code profile.OUTRO} copia outro perfil; {@code program.*} (ligar e desligar programas) não é opção do jogador e fica de fora. Os booleanos
 * viram "true" e "false", como o Iris os escreve.
 * <p>
 * Por que pelo arquivo e não pela tela do Iris: a API pública do Iris não troca o perfil (só liga e desliga o shader e recarrega); o
 * {@code setShadersEnabledAndApply} recarrega o pacote e lê o {@code .zip.txt} (a pesquisa dos shaders, 6.1). Conta pura.
 */
public final class PerfisDoShader {
	private PerfisDoShader() {
	}

	/** Todos os perfis do arquivo, na ordem, cada um com as opções já resolvidas (o profile.OUTRO copiado). */
	public static Map<String, Map<String, String>> ler(String shadersProperties) {
		Map<String, List<String>> crus = new LinkedHashMap<>();
		for (String linha : linhasLogicas(shadersProperties)) {
			String t = linha.strip();
			if (!t.startsWith("profile.")) {
				continue;
			}
			int igual = t.indexOf('=');
			int doisPontos = t.indexOf(':');
			int corte = igual < 0 ? doisPontos : doisPontos < 0 ? igual : Math.min(igual, doisPontos);
			if (corte < 0) {
				continue;
			}
			String nome = t.substring("profile.".length(), corte).strip();
			List<String> fichas = new ArrayList<>();
			for (String f : t.substring(corte + 1).strip().split("\\s+")) {
				if (!f.isEmpty()) {
					fichas.add(f);
				}
			}
			crus.put(nome, fichas);
		}
		Map<String, Map<String, String>> saida = new LinkedHashMap<>();
		for (String nome : crus.keySet()) {
			saida.put(nome, resolver(nome, crus, new LinkedHashSet<>()));
		}
		return saida;
	}

	private static Map<String, String> resolver(String nome, Map<String, List<String>> crus, Set<String> caminho) {
		Map<String, String> opcoes = new LinkedHashMap<>();
		if (!caminho.add(nome) || !crus.containsKey(nome)) {
			return opcoes;
		}
		for (String f : crus.get(nome)) {
			if (f.startsWith("profile.")) {
				opcoes.putAll(resolver(f.substring("profile.".length()), crus, caminho));
			} else if (f.startsWith("!program.") || f.startsWith("program.")) {
				continue;
			} else if (f.startsWith("!")) {
				opcoes.put(f.substring(1), "false");
			} else {
				int igual = f.indexOf('=');
				int doisPontos = f.indexOf(':');
				int corte = igual < 0 ? doisPontos : doisPontos < 0 ? igual : Math.min(igual, doisPontos);
				if (corte < 0) {
					opcoes.put(f, "true");
				} else {
					opcoes.put(f.substring(0, corte), f.substring(corte + 1));
				}
			}
		}
		caminho.remove(nome);
		return opcoes;
	}

	/** As linhas do arquivo de propriedades, com as continuações ("\" no fim) juntas. */
	static List<String> linhasLogicas(String texto) {
		List<String> saida = new ArrayList<>();
		StringBuilder atual = new StringBuilder();
		for (String l : texto.split("\\R", -1)) {
			String s = l;
			boolean continua = s.endsWith("\\") && !s.endsWith("\\\\");
			if (continua) {
				s = s.substring(0, s.length() - 1);
			}
			atual.append(atual.length() == 0 ? s : " " + s.strip());
			if (!continua) {
				saida.add(atual.toString());
				atual.setLength(0);
			}
		}
		if (atual.length() > 0) {
			saida.add(atual.toString());
		}
		return saida;
	}

	/**
	 * As opções do {@code .zip.txt} depois de escolher o perfil: as que o jogador tinha e o perfil não cita ficam; as do perfil entram com o
	 * valor dele.
	 */
	public static Map<String, String> aplicar(Map<String, String> doJogador, Map<String, String> doPerfil) {
		Map<String, String> saida = new LinkedHashMap<>(doJogador);
		saida.putAll(doPerfil);
		return saida;
	}
}
