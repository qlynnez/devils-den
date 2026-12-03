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
 * crua", "carvão" e "gravetos", e nunca a obsidiana). Lê o {@code entities/piglin.json}, escrito à mão (NÃO pelo lab/gera_loot.py): os 4
 * pools esperados (a etapa 3, 02/12/2026, acrescentou o 4º, o lampião: a chance de 8% mais 2% por Saque na ENTRADA, para o pool seguir só
 * com o any_of dos biomas); nenhuma obsidiana nem obsidiana chorona; os 5 biomas do Devils Den em toda pool (no Nether real a tabela fica
 * vazia, como a do jogo); todo item do jogo existe no código do 1.20.1 (o campo da classe Items, lido sem iniciar a classe), e todo item
 * nosso tem o modelo de item e a tabela de loot do bloco nos recursos; os pesos da carne somam 100.
 */
class PiglinLootTest {
	private static final Path TABELA = Path.of("src/main/resources/data/minecraft/loot_tables/entities/piglin.json");
	private static final Set<String> BIOMAS = Set.of("devilsden_terra:floresta_morta", "devilsden_terra:leito_seco",
			"devilsden_terra:deserto_queimado", "devilsden_terra:ermo_de_pedra", "devilsden_terra:terras_vulcanicas");
	/** Os pools esperados, na ordem. O 4º é o lampião (a etapa 3; aceso e cheio, a decisão 1 do agente). */
	private static final List<Set<String>> POOLS = List.of(
			Set.of("minecraft:porkchop", "minecraft:beef", "minecraft:mutton", "minecraft:chicken", "minecraft:rabbit"),
			Set.of("minecraft:coal"), Set.of("minecraft:stick"), Set.of("devilsden_criaturas:lampiao"));
	private static final Path RECURSOS = Path.of("src/main/resources");

	private static JsonObject ler() throws IOException {
		return JsonParser.parseString(Files.readString(TABELA, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	@Test
	void osQuatroPoolsSemObsidianaESoNoDevilsDen() throws IOException {
		JsonObject t = ler();
		assertEquals("minecraft:entity", t.get("type").getAsString());
		JsonArray pools = t.getAsJsonArray("pools");
		assertEquals(POOLS.size(), pools.size(), "os pools da etapa 2 e o do lampião (a etapa 3)");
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
				if (!id.startsWith("minecraft:")) {
					continue;
				}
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

	/** O 4º pool: o lampião, com a chance de 8% e mais 2% por Saque na ENTRADA (o pool segue só com o any_of dos biomas). */
	@Test
	void oQuartoPoolEOLampiaoComAChanceNaEntrada() throws IOException {
		JsonObject pool = ler().getAsJsonArray("pools").get(3).getAsJsonObject();
		assertEquals(1, pool.get("rolls").getAsInt());
		JsonArray entradas = pool.getAsJsonArray("entries");
		assertEquals(1, entradas.size(), "uma só entrada");
		JsonObject e = entradas.get(0).getAsJsonObject();
		JsonArray conds = e.getAsJsonArray("conditions");
		assertEquals(1, conds.size(), "a chance é a única condição da entrada");
		JsonObject c = conds.get(0).getAsJsonObject();
		assertEquals("minecraft:random_chance_with_looting", c.get("condition").getAsString());
		assertEquals(0.08, c.get("chance").getAsDouble(), 1e-9, "8% por piglin");
		assertEquals(0.02, c.get("looting_multiplier").getAsDouble(), 1e-9, "mais 2% por nível de Saque");
	}

	/** Todo item nosso no drop tem o modelo de item e a tabela de loot do bloco (o item existe de verdade no mod). */
	@Test
	void todoItemNossoTemModeloETabela() {
		List<String> faltam = new ArrayList<>();
		for (Set<String> pool : POOLS) {
			for (String id : pool) {
				if (!id.startsWith("devilsden_criaturas:")) {
					continue;
				}
				String nome = id.substring("devilsden_criaturas:".length());
				for (Path p : List.of(RECURSOS.resolve("assets/devilsden_criaturas/models/item/" + nome + ".json"),
						RECURSOS.resolve("data/devilsden_criaturas/loot_tables/blocks/" + nome + ".json"))) {
					if (!Files.isRegularFile(p)) {
						faltam.add(p.toString());
					}
				}
			}
		}
		assertTrue(faltam.isEmpty(), "faltam: " + faltam);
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
