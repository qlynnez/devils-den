package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * AS LÍNGUAS DAS CRIATURAS (a revisão independente, 21/11/2026, o achado das mensagens fixas em português; a proposta da V4-p1, aceita pelo
 * integrador: o teste do módulo inteiro vai com o conserto do abrigo, que tinha as únicas chaves faltando). Toda chave de tradução que o
 * código do mod usa existe no {@code en_us.json} e no {@code pt_br.json}, os dois arquivos têm as mesmas chaves, e nenhum texto fixo
 * ({@code Component.literal}) vai ao jogador. As chaves do código: todo texto entre aspas no espaço {@code devilsden_criaturas.} (as
 * constantes do {@code KitDaPrimeiraNoite}, do {@code Sono} e dos {@code TitulosDaNoite}) e o 1º argumento literal de todo
 * {@code Component.translatable}. O {@code /dd criatura abrigo} ({@code ComandosDoAbrigo}), só com o mod de teste, que nunca vai ao pack, fica
 * de fora. O molde: o {@code KitDaPrimeiraNoite} (a chave nas duas línguas; os textos são PROPOSTA).
 */
class LinguasDasCriaturasTest {
	private static final List<Path> CODIGO = List.of(Path.of("src/main/java"), Path.of("src/client/java"));
	private static final Path LINGUAS = Path.of("src/main/resources/assets/devilsden_criaturas/lang");
	/** Os arquivos que podem ter texto fixo: só os do mod de teste (o /dd). */
	private static final Set<String> SO_DO_MOD_DE_TESTE = Set.of("ComandosDoAbrigo.java");

	@Test
	void todaChaveDoCodigoExisteNasDuasLinguas() throws IOException {
		List<Path> fontes = new ArrayList<>();
		for (Path raiz : CODIGO) {
			if (Files.isDirectory(raiz)) {
				try (Stream<Path> s = Files.walk(raiz)) {
					s.filter(p -> p.toString().endsWith(".java")).forEach(fontes::add);
				}
			}
		}
		assertTrue(fontes.size() >= 50, "o código do mod não foi achado (a pasta de trabalho é o módulo?): " + fontes.size() + " arquivos");
		Pattern doMod = Pattern.compile("\"(devilsden_criaturas\\.[a-z0-9_.]+)\"");
		Pattern traduzida = Pattern.compile("Component\\.translatable(?:WithFallback)?\\(\\s*\"([^\"]+)\"");
		Pattern fixo = Pattern.compile("Component\\.literal\\(");
		Map<String, String> chaves = new TreeMap<>();
		List<String> comTextoFixo = new ArrayList<>();
		for (Path f : fontes) {
			String texto = Files.readString(f, StandardCharsets.UTF_8);
			String nome = f.getFileName().toString();
			for (Pattern p : List.of(doMod, traduzida)) {
				Matcher m = p.matcher(texto);
				while (m.find()) {
					chaves.putIfAbsent(m.group(1), nome);
				}
			}
			if (!SO_DO_MOD_DE_TESTE.contains(nome) && fixo.matcher(texto).find()) {
				comTextoFixo.add(nome);
			}
		}
		assertTrue(comTextoFixo.isEmpty(), "texto fixo ao jogador (use o Component.translatable, com a chave nas duas línguas): " + comTextoFixo);
		JsonObject en = ler("en_us");
		JsonObject pt = ler("pt_br");
		assertEquals(en.keySet(), pt.keySet(), "o en_us.json e o pt_br.json não têm as mesmas chaves");
		List<String> faltam = new ArrayList<>();
		for (Map.Entry<String, String> e : chaves.entrySet()) {
			for (String lingua : List.of("en_us", "pt_br")) {
				JsonObject json = lingua.equals("en_us") ? en : pt;
				if (!json.has(e.getKey()) || json.get(e.getKey()).getAsString().isBlank()) {
					faltam.add(e.getKey() + " (" + e.getValue() + ") no " + lingua + ".json");
				}
			}
		}
		assertTrue(faltam.isEmpty(), "chaves do código que faltam nas línguas: " + faltam);
		assertTrue(chaves.size() >= 7, "poucas chaves achadas no código: " + chaves.keySet());
		System.out.printf(Locale.ROOT, "[medida] as línguas das criaturas: %d chaves no código (%s), todas no en_us e no pt_br (%d chaves cada)%n",
				chaves.size(), chaves.keySet(), en.size());
	}

	private static JsonObject ler(String lingua) throws IOException {
		return JsonParser.parseString(Files.readString(LINGUAS.resolve(lingua + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
	}
}
