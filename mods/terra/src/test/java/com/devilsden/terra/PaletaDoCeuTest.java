package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A PALETA DO CÉU DO TOPO DO NETHER (a etapa 1, 02/12/2026; docs/design/estudos/topo-do-nether/01-etapa1-especificacao.md, 2.1 e 2.2).
 * O dono é daltônico: as cores se conferem por números, nunca a olho. Sobre o RGB 0-255 do {@code sky_color} e do {@code fog_color} de
 * cada bioma gerado (lab/gera_terra.py):
 * <ul>
 * <li>vermelho (o ermo, o leito, a floresta): R >= 1,6 G e R >= 1,6 B;</li>
 * <li>amarelado (o deserto): 0,75 R <= G <= 0,95 R e B <= 0,5 G;</li>
 * <li>roxo (o vulcão): R >= 1,6 G, B >= 1,6 G e 0,8 <= B/R <= 1,25; e o céu dele mais carregado (a luma abaixo da dos outros 4).</li>
 * </ul>
 * E o tipo de dimensão do ermo: existe, com o effects do overworld e sem fixed_time, e o preset do Devils Den aponta o overworld para ele.
 */
class PaletaDoCeuTest {
	private static final Path DADOS = Path.of("src/main/resources/data");
	private static final List<String> VERMELHOS = List.of("ermo_de_pedra", "leito_seco", "floresta_morta");

	private static JsonObject ler(String caminho) throws IOException {
		Path p = DADOS.resolve(caminho);
		assertTrue(Files.exists(p), "falta " + p);
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	private static int[] cor(String bioma, String campo) throws IOException {
		int c = ler("devilsden_terra/worldgen/biome/" + bioma + ".json").getAsJsonObject("effects").get(campo).getAsInt();
		return new int[] {c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF};
	}

	static boolean vermelho(double r, double g, double b) {
		return r >= 1.6 * g && r >= 1.6 * b;
	}

	static boolean amarelado(double r, double g, double b) {
		return g >= 0.75 * r && g <= 0.95 * r && b <= 0.5 * g;
	}

	static boolean roxo(double r, double g, double b) {
		return r >= 1.6 * g && b >= 1.6 * g && b / r >= 0.8 && b / r <= 1.25;
	}

	static double luma(int[] c) {
		return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2];
	}

	@Test
	void osVermelhos() throws IOException {
		for (String bioma : VERMELHOS) {
			for (String campo : List.of("sky_color", "fog_color")) {
				int[] c = cor(bioma, campo);
				assertTrue(vermelho(c[0], c[1], c[2]), bioma + " " + campo + " " + c[0] + "," + c[1] + "," + c[2]);
			}
		}
	}

	@Test
	void oDesertoAmarelado() throws IOException {
		for (String campo : List.of("sky_color", "fog_color")) {
			int[] c = cor("deserto_queimado", campo);
			assertTrue(amarelado(c[0], c[1], c[2]), campo + " " + c[0] + "," + c[1] + "," + c[2]);
			assertFalse(vermelho(c[0], c[1], c[2]), "o deserto não é o vermelho dos outros");
		}
	}

	@Test
	void oVulcaoRoxoEMaisCarregado() throws IOException {
		for (String campo : List.of("sky_color", "fog_color")) {
			int[] c = cor("terras_vulcanicas", campo);
			assertTrue(roxo(c[0], c[1], c[2]), campo + " " + c[0] + "," + c[1] + "," + c[2]);
		}
		double vulcao = luma(cor("terras_vulcanicas", "sky_color"));
		for (String bioma : List.of("ermo_de_pedra", "leito_seco", "floresta_morta", "deserto_queimado")) {
			assertTrue(vulcao < luma(cor(bioma, "sky_color")), "a luma do vulcão " + vulcao + " não está abaixo da de " + bioma);
		}
	}

	@Test
	void aPaletaDaEspecificacao() throws IOException {
		assertEquals(0x8C4A3F, ler("devilsden_terra/worldgen/biome/ermo_de_pedra.json").getAsJsonObject("effects").get("sky_color").getAsInt());
		assertEquals(0x5C2E60, ler("devilsden_terra/worldgen/biome/terras_vulcanicas.json").getAsJsonObject("effects").get("sky_color").getAsInt());
		assertEquals(0xB8963F, ler("devilsden_terra/worldgen/biome/deserto_queimado.json").getAsJsonObject("effects").get("sky_color").getAsInt());
	}

	@Test
	void oTipoDoErmo() throws IOException {
		JsonObject tipo = ler("devilsden_terra/dimension_type/ermo.json");
		assertEquals("minecraft:overworld", tipo.get("effects").getAsString(), "o Iris e o jogo seguem tratando o mundo como overworld");
		assertFalse(tipo.has("fixed_time"), "com o fixed_time, a cama e o isDay morrem");
		assertTrue(tipo.get("has_skylight").getAsBoolean());
		assertTrue(tipo.get("bed_works").getAsBoolean());
		assertEquals(-64, tipo.get("min_y").getAsInt());
		assertEquals(384, tipo.get("height").getAsInt());
		JsonObject preset = ler("minecraft/worldgen/world_preset/normal.json");
		JsonObject overworld = preset.getAsJsonObject("dimensions").getAsJsonObject("minecraft:overworld");
		assertEquals("devilsden_terra:ermo", overworld.get("type").getAsString());
		assertEquals("devilsden_terra:ermo", overworld.getAsJsonObject("generator").get("settings").getAsString());
		assertEquals("minecraft:the_nether", preset.getAsJsonObject("dimensions").getAsJsonObject("minecraft:the_nether").get("type").getAsString(),
				"o Nether real não muda");
	}
}
