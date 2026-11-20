package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * NENHUM BAÚ DO JOGO (a Alpha jogável, a frente L0, 19/11/2026; o pedido do dono: "eu quero remover todo o baú de madeira padrão do
 * Minecraft do jogo. Não existem mais esses baús no mapa", docs/design/03-alpha-jogavel.md:58-60). A Terra reescreve dados do jogo:
 * <ul>
 * <li>o baú bônus vira a feature que não faz nada ({@code minecraft:no_op}, Feature.java:58): o servidor o põe no nascimento se a opção da
 * criação do mundo estiver ligada (MinecraftServer.java:446-456). O roteiro do dev cria o mundo com o baú bônus desligado
 * (ExecutorRoteiro.java:205): a prova é este teste, sobre o JSON;</li>
 * <li>as receitas do baú, do barril e do baú com armadilha, e os avanços que as mostram no livro, com o {@code fabric:load_conditions} que
 * nunca vale (o {@code fabric:not} do {@code fabric:any_mod_loaded} de "minecraft"): a Fabric API tira o arquivo do jogo antes de ler
 * (JsonDataLoaderMixin), e o nosso esconde o do jogo (o mesmo caminho).</li>
 * </ul>
 */
class SemBauTest {
	private static final Path DADOS = Path.of("src/main/resources/data/minecraft");

	private static JsonObject ler(String caminho) throws IOException {
		Path p = DADOS.resolve(caminho);
		assertTrue(Files.exists(p), "falta " + p);
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	@Test
	void oBauBonusNaoFazNada() throws IOException {
		JsonObject feature = ler("worldgen/configured_feature/bonus_chest.json");
		assertEquals("minecraft:no_op", feature.get("type").getAsString());
		assertTrue(feature.getAsJsonObject("config").entrySet().isEmpty(), "o no_op não tem configuração");
	}

	@Test
	void asReceitasEOsAvancosDoBauSaem() throws IOException {
		for (String caminho : List.of("recipes/chest.json", "recipes/barrel.json", "recipes/trapped_chest.json",
				"advancements/recipes/decorations/chest.json", "advancements/recipes/decorations/barrel.json",
				"advancements/recipes/redstone/trapped_chest.json")) {
			JsonObject json = ler(caminho);
			JsonArray condicoes = json.getAsJsonArray("fabric:load_conditions");
			assertEquals(1, condicoes.size(), caminho);
			JsonObject nao = condicoes.get(0).getAsJsonObject();
			assertEquals("fabric:not", nao.get("condition").getAsString(), caminho);
			JsonObject dentro = nao.getAsJsonObject("value");
			assertEquals("fabric:any_mod_loaded", dentro.get("condition").getAsString(), caminho);
			JsonArray mods = dentro.getAsJsonArray("values");
			assertEquals(1, mods.size(), caminho);
			// "minecraft" está sempre carregado: o "não" dele é sempre falso, e a Fabric API tira o arquivo
			assertEquals("minecraft", mods.get(0).getAsString(), caminho);
			// nada de receita nova no lugar: o arquivo só tem a condição (e a nota)
			assertTrue(json.keySet().stream().allMatch(k -> k.equals("fabric:load_conditions") || k.equals("_devilsden")), caminho + ": " + json.keySet());
		}
	}
}
