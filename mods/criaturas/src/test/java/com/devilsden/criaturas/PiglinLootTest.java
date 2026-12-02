package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O DROP DO PIGLIN (o Topo do Nether, etapa 2, 02/12/2026; a especificação, seções 6 e 7.1; o pedido do dono: "diferentes tipos de carne
 * crua", "carvão" e "gravetos", e nunca a obsidiana). Lê o {@code entities/piglin.json}, escrito à mão (NÃO pelo lab/gera_loot.py): os 3
 * pools esperados (a etapa 3 acrescenta o 4º, o lampião, aqui na lista); nenhuma obsidiana nem obsidiana chorona; os 5 biomas do Devils
 * Den em toda pool (no Nether real a tabela fica vazia, como a do jogo); todo item existe no código do 1.20.1 (o campo da classe Items,
 * lido sem iniciar a classe); os pesos da carne somam 100.
 */
class PiglinLootTest {
	private static final Path TABELA = Path.of("src/main/resources/data/minecraft/loot_tables/entities/piglin.json");
	private static final Set<String> BIOMAS = Set.of("devilsden_terra:floresta_morta", "devilsden_terra:leito_seco",
			"devilsden_terra:deserto_queimado", "devilsden_terra:ermo_de_pedra", "devilsden_terra:terras_vulcanicas");
	/** Os pools esperados, na ordem (o 1º item de cada um). A etapa 3 acrescenta o do lampião. */
	private static final List<Set<String>> POOLS = List.of(
			Set.of("minecraft:porkchop", "minecraft:beef", "minecraft:mutton", "minecraft:chicken", "minecraft:rabbit"),
			Set.of("minecraft:coal"), Set.of("minecraft:stick"));

	private static JsonObject ler() throws IOException {
		return JsonParser.parseString(Files.readString(TABELA, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	@Test
	void osTresPoolsSemObsidianaESoNoDevilsDen() throws IOException {
		JsonObject t = ler();
		assertEquals("minecraft:entity", t.get("type").getAsString());
		JsonArray pools = t.getAsJsonArray("pools");
		assertEquals(POOLS.size(), pools.size(), "os pools da etapa 2");
		assertFalse(t.toString().contains("obsidian"), "nunca obsidiana (nem a chorona)");
		for (int i = 0; i < pools.size(); i++) {
			JsonObject pool = pools.get(i).getAsJsonObject();
			Set<String> itens = new TreeSet<>();
			for (JsonElement e : pool.getAsJsonArray("entries")) {
				itens.add(e.getAsJsonObject().get("name").getAsString());
			}
			assertEquals(new TreeSet<>(POOLS.get(i)), itens, "o pool " + (i + 1));
			assertEquals(BIOMAS, biomas(pool), "os 5 biomas do Devils Den no pool " + (i + 1));
			assertFalse(pool.toString().contains("killed_by_player"), "a carne cai também na morte por outro mob");
		}
	}

	@Test
	void osPesosDaCarneSomam100() throws IOException {
		int soma = 0;
		for (JsonElement e : ler().getAsJsonArray("pools").get(0).getAsJsonObject().getAsJsonArray("entries")) {
			soma += e.getAsJsonObject().get("weight").getAsInt();
		}
		assertEquals(100, soma);
	}

	@Test
	void todoItemExisteNo1201() throws IOException, ClassNotFoundException {
		Class<?> items = Class.forName("net.minecraft.world.item.Items", false, getClass().getClassLoader());
		List<String> faltam = new ArrayList<>();
		for (Set<String> pool : POOLS) {
			for (String id : pool) {
				String campo = id.substring("minecraft:".length()).toUpperCase(Locale.ROOT);
				try {
					items.getDeclaredField(campo);
				} catch (NoSuchFieldException e) {
					faltam.add(id);
				}
			}
		}
		assertTrue(faltam.isEmpty(), "itens fora do 1.20.1: " + faltam);
	}

	/** Os biomas do any_of de location_check da condição do pool. */
	private static Set<String> biomas(JsonObject pool) {
		Set<String> b = new TreeSet<>();
		for (JsonElement c : pool.getAsJsonArray("conditions")) {
			JsonObject cond = c.getAsJsonObject();
			assertEquals("minecraft:any_of", cond.get("condition").getAsString());
			for (JsonElement termo : cond.getAsJsonArray("terms")) {
				JsonObject o = termo.getAsJsonObject();
				assertEquals("minecraft:location_check", o.get("condition").getAsString());
				b.add(o.getAsJsonObject("predicate").get("biome").getAsString());
			}
		}
		return b;
	}
}
