package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O PISO DO FACTOR DO RELEVO (a frente B1 dos ajustes da Alpha, 22/11/2026; o dono: "mostra alguns blocos do solo flutuando e isso precisa
 * ser ajustado"; o doc 06, "O relevo"; a lição o-factor-baixo-solta-o-chao). O factor do jogo vale 0,625 nas zonas "estilhaçadas" e solta
 * ilhas de chão no céu; o {@code density_function/ermo/factor.json} é {@code max(3,5, minecraft:overworld/factor)}, e o terreno (o
 * {@code sloped_cheese} do mod) e a superfície preliminar do roteador leem ele.
 * <p>
 * O JSON sai do {@code lab/gera_terra.py}, que confere o mesmo antes de gravar; este teste trava o que está no mod, no build (desde a revisão
 * da junção 30: a volta do relevo do jogo pelo {@code sloped_cheese} ou pelo {@code depth} do jogo passava pela trava que só procurava o
 * texto do factor). Cada função do relevo do jogo só pode aparecer num JSON de mundo do mod (a tabela {@link #RELEVO_DO_JOGO}, a mesma do
 * gerador): citar o {@code depth} ou o {@code sloped_cheese} do jogo traz de volta o factor sem o piso e o relevo sem o achatamento.
 */
class RelevoDoErmoTest {
	private static final Path MUNDO = Path.of("src/main/resources/data/devilsden_terra/worldgen");
	/** O piso medido (o FATOR_MINIMO do lab/gera_terra.py): mudar pede a medida de novo (o doc 06, "O relevo") e este número. */
	private static final double PISO = 3.5;
	private static final String NOSSO_FACTOR = "\"devilsden_terra:ermo/factor\"";
	private static final String NOSSO_QUEIJO = "\"devilsden_terra:ermo/sloped_cheese\"";
	/** As funções do relevo do jogo e o ÚNICO JSON de mundo do mod onde cada uma pode aparecer ("" = em nenhum). */
	static final Map<String, String> RELEVO_DO_JOGO = Map.of(
			"minecraft:overworld/factor", "density_function/ermo/factor.json",
			"minecraft:overworld/offset", "density_function/ermo/offset.json",
			"minecraft:overworld/jaggedness", "density_function/ermo/jaggedness.json",
			"minecraft:overworld/depth", "",
			"minecraft:overworld/sloped_cheese", "");

	/** Todos os JSON de mundo do mod: o caminho relativo (com /) e o texto. */
	static Map<String, String> textos() throws IOException {
		Map<String, String> textos = new TreeMap<>();
		try (Stream<Path> l = Files.walk(MUNDO)) {
			for (Path p : l.filter(p -> p.toString().endsWith(".json")).toList()) {
				textos.put(MUNDO.relativize(p).toString().replace('\\', '/'), Files.readString(p, StandardCharsets.UTF_8));
			}
		}
		return textos;
	}

	/** Os erros do relevo nestes JSON: a função do jogo fora do lugar, e o terreno ou a superfície preliminar sem o nosso factor. */
	static List<String> erros(Map<String, String> textos) {
		List<String> erros = new ArrayList<>();
		textos.forEach((caminho, texto) -> RELEVO_DO_JOGO.forEach((funcao, lugar) -> {
			if (texto.contains("\"" + funcao + "\"") && !caminho.equals(lugar)) {
				erros.add(caminho + " cita " + funcao);
			}
		}));
		JsonObject roteador = JsonParser.parseString(textos.getOrDefault("noise_settings/ermo.json", "{}")).getAsJsonObject()
				.getAsJsonObject("noise_router");
		if (!texto(roteador, "final_density").contains(NOSSO_QUEIJO)) {
			erros.add("o final_density do noise_settings/ermo.json não lê o ermo/sloped_cheese");
		}
		if (!texto(roteador, "initial_density_without_jaggedness").contains(NOSSO_FACTOR)) {
			erros.add("o initial_density_without_jaggedness do noise_settings/ermo.json não lê o ermo/factor");
		}
		if (!textos.getOrDefault("density_function/ermo/sloped_cheese.json", "").contains(NOSSO_FACTOR)) {
			erros.add("o density_function/ermo/sloped_cheese.json não lê o ermo/factor");
		}
		return erros;
	}

	private static String texto(JsonObject roteador, String chave) {
		JsonElement e = roteador == null ? null : roteador.get(chave);
		return e == null ? "" : e.toString();
	}

	@Test
	void oFactorDoErmoTemOPiso() throws IOException {
		JsonObject factor = JsonParser.parseString(Files.readString(MUNDO.resolve("density_function/ermo/factor.json"), StandardCharsets.UTF_8))
				.getAsJsonObject();
		assertEquals("minecraft:max", factor.get("type").getAsString());
		assertEquals(PISO, factor.get("argument1").getAsDouble(), "o piso medido (o FATOR_MINIMO do lab/gera_terra.py)");
		assertEquals("minecraft:overworld/factor", factor.get("argument2").getAsString());
	}

	@Test
	void oRelevoDoJogoSoNoLugarDele() throws IOException {
		Map<String, String> textos = textos();
		assertTrue(textos.size() >= 30, "poucos JSON de mundo: " + textos.size());
		assertEquals(List.of(), erros(textos));
	}

	/** A prova: as voltas do relevo do jogo que a trava de antes (só o texto do factor) deixava passar, e as que ela já via. */
	@Test
	void aTravaPegaAVoltaDoRelevoDoJogo() throws IOException {
		Map<String, String> hoje = textos();
		String roteador = hoje.get("noise_settings/ermo.json");
		String queijo = hoje.get("density_function/ermo/sloped_cheese.json");
		Map<String, Map<String, String>> casos = new TreeMap<>();
		casos.put("o roteador com o sloped_cheese do jogo", com(hoje, "noise_settings/ermo.json",
				roteador.replace(NOSSO_QUEIJO, "\"minecraft:overworld/sloped_cheese\"")));
		casos.put("a superfície preliminar com o factor do jogo", com(hoje, "noise_settings/ermo.json",
				roteador.replace(NOSSO_FACTOR, "\"minecraft:overworld/factor\"")));
		casos.put("o sloped_cheese do mod com o factor do jogo", com(hoje, "density_function/ermo/sloped_cheese.json",
				queijo.replace(NOSSO_FACTOR, "\"minecraft:overworld/factor\"")));
		casos.put("uma função nova com o depth do jogo", com(hoje, "density_function/ermo/nova.json",
				"{\"type\": \"minecraft:add\", \"argument1\": 1.0, \"argument2\": \"minecraft:overworld/depth\"}"));
		casos.forEach((nome, textos) -> assertFalse(erros(textos).isEmpty(), nome + " passou pela trava"));
	}

	private static Map<String, String> com(Map<String, String> hoje, String caminho, String texto) {
		Map<String, String> copia = new TreeMap<>(hoje);
		copia.put(caminho, texto);
		return copia;
	}
}
