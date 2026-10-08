package com.devilsden.ruinas.bloco;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Todo bloco do mod Ruínas tem nome nos dois idiomas (a revisão das juntas do poste, 07/10/2026: o peca_do_poste nasceu
 * sem as linhas, e o jogo mostrava a chave crua). Cada blockstate do mod é um bloco; o pt_br.json e o en_us.json têm de ter
 * o "block.devilsden_ruinas.NOME" de cada um, mesmo dos que só a geração põe (sem item). Só os arquivos: nenhum registro do
 * jogo é tocado.
 */
class NomesDosBlocosTest {
	private static final Path RECURSOS = Path.of("src/main/resources/assets/devilsden_ruinas");

	private static JsonObject ler(Path arquivo) {
		try (Reader r = Files.newBufferedReader(arquivo, StandardCharsets.UTF_8)) {
			return JsonParser.parseReader(r).getAsJsonObject();
		} catch (IOException e) {
			throw new AssertionError("não leu " + arquivo, e);
		}
	}

	@Test
	void todoBlocoTemNomeNosDoisIdiomas() throws IOException {
		List<String> blocos = new ArrayList<>();
		try (Stream<Path> s = Files.list(RECURSOS.resolve("blockstates"))) {
			s.map(p -> p.getFileName().toString()).filter(n -> n.endsWith(".json")).forEach(n -> blocos.add(n.substring(0, n.length() - 5)));
		}
		assertTrue(blocos.size() > 50, "poucos blockstates: " + blocos.size());
		for (String idioma : new String[] {"pt_br", "en_us"}) {
			JsonObject nomes = ler(RECURSOS.resolve("lang/" + idioma + ".json"));
			List<String> semNome = blocos.stream().filter(b -> !nomes.has("block.devilsden_ruinas." + b)).sorted().toList();
			System.out.printf("[medida] %s: %d blocos, %d sem nome %s%n", idioma, blocos.size(), semNome.size(), semNome);
			assertTrue(semNome.isEmpty(), idioma + ": blocos sem nome " + semNome);
		}
	}
}
