package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.devilsden.decoracao.bloco.UsoDaMobilia;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * AS CHAVES DE TRADUÇÃO DA DECORAÇÃO (a revisão independente da Alpha, 21/11/2026: as mensagens ao jogador não ficam fixas em português no
 * código). Lê o código do mod (o src/main/java, sem os comentários) e os dois arquivos de língua (o pt_br e o en_us, que o
 * lab/gera_decoracao.py escreve): toda chave do mod que o código cita existe nas duas línguas, as duas línguas têm as mesmas chaves, e nenhum
 * Component.literal leva um texto fixo. Sem o jogo.
 */
class ChavesDeTraducaoTest {
	static final Path CODIGO = Paths.get("src", "main", "java");
	static final Path LINGUAS = Paths.get("src", "main", "resources", "assets", DevilsDenDecoracao.MOD_ID, "lang");
	/** Uma chave do mod escrita no código ("devilsden_decoracao.alguma.coisa"). */
	static final Pattern CHAVE = Pattern.compile("\"(" + DevilsDenDecoracao.MOD_ID + "\\.[a-z0-9_.]+)\"");
	/** O texto fixo dado ao jogador (o Component.literal com um texto entre aspas). */
	static final Pattern LITERAL = Pattern.compile("Component\\.literal\\(\\s*\"");

	static JsonObject lingua(String nome) throws IOException {
		return JsonParser.parseString(Files.readString(LINGUAS.resolve(nome + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** Por arquivo do código (sem os comentários): as chaves do mod citadas e os textos fixos. */
	static TreeMap<String, List<String>> doCodigo(Pattern p) throws IOException {
		TreeMap<String, List<String>> achados = new TreeMap<>();
		try (Stream<Path> s = Files.walk(CODIGO)) {
			for (Path arq : s.filter(x -> x.toString().endsWith(".java")).sorted().toList()) {
				String codigo = semComentarios(Files.readString(arq, StandardCharsets.UTF_8));
				Matcher m = p.matcher(codigo);
				while (m.find()) {
					achados.computeIfAbsent(arq.getFileName().toString(), k -> new ArrayList<>()).add(m.groupCount() > 0 ? m.group(1) : m.group());
				}
			}
		}
		return achados;
	}

	@Test
	void todaChaveDoCodigoExisteNasDuasLinguas() throws IOException {
		JsonObject pt = lingua("pt_br");
		JsonObject en = lingua("en_us");
		TreeMap<String, List<String>> chaves = doCodigo(CHAVE);
		Set<String> faltam = new TreeSet<>();
		int n = 0;
		for (List<String> l : chaves.values()) {
			for (String c : l) {
				n++;
				if (!pt.has(c) || !en.has(c)) {
					faltam.add(c + (pt.has(c) ? "" : " (sem o pt_br)") + (en.has(c) ? "" : " (sem o en_us)"));
				}
			}
		}
		System.out.println("[ChavesDeTraducaoTest] " + n + " chaves do mod no código: " + chaves);
		assertTrue(faltam.isEmpty(), "chaves do código sem o texto nas duas línguas: " + faltam);
		// as duas da cama (a L1, o pacote 2), as mensagens que o jogador lê
		for (String c : new String[] {UsoDaMobilia.VAI_ACORDAR_AQUI, UsoDaMobilia.SEM_LUGAR_LIVRE, "itemGroup." + DevilsDenDecoracao.MOD_ID}) {
			assertTrue(pt.has(c) && en.has(c), "a chave sem as duas línguas: " + c);
			assertTrue(!pt.get(c).getAsString().equals(en.get(c).getAsString()), "o en_us é o pt_br copiado: " + c);
		}
	}

	@Test
	void asDuasLinguasTemAsMesmasChaves() throws IOException {
		Set<String> pt = new TreeSet<>(lingua("pt_br").keySet());
		Set<String> en = new TreeSet<>(lingua("en_us").keySet());
		Set<String> soPt = new TreeSet<>(pt);
		soPt.removeAll(en);
		Set<String> soEn = new TreeSet<>(en);
		soEn.removeAll(pt);
		assertTrue(soPt.isEmpty() && soEn.isEmpty(), "só no pt_br: " + soPt + "; só no en_us: " + soEn);
		assertEquals(pt.size(), en.size());
	}

	@Test
	void nenhumTextoFixoAoJogador() throws IOException {
		TreeMap<String, List<String>> fixos = doCodigo(LITERAL);
		assertTrue(fixos.isEmpty(), "Component.literal com o texto fixo (use a chave nas duas línguas): " + fixos.keySet());
	}

	/** O texto sem os comentários (os de bloco e os de linha), com as aspas respeitadas. */
	static String semComentarios(String s) {
		StringBuilder out = new StringBuilder(s.length());
		int i = 0;
		boolean texto = false;
		while (i < s.length()) {
			char c = s.charAt(i);
			if (texto) {
				out.append(c);
				if (c == '\\' && i + 1 < s.length()) {
					out.append(s.charAt(++i));
				} else if (c == '"') {
					texto = false;
				}
				i++;
			} else if (c == '"') {
				texto = true;
				out.append(c);
				i++;
			} else if (s.startsWith("//", i)) {
				while (i < s.length() && s.charAt(i) != '\n') {
					i++;
				}
			} else if (s.startsWith("/*", i)) {
				int fim = s.indexOf("*/", i + 2);
				i = fim < 0 ? s.length() : fim + 2;
			} else {
				out.append(c);
				i++;
			}
		}
		return out.toString();
	}
}
