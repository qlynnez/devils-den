package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A ORDEM DAS FEATURES E A SEMENTE DE CADA UMA (a B4 da rota nova, 28/11/2026; a lição o-indice-da-feature-no-passo-e-a-semente-dela). No
 * 1.20.1, cada feature de um chunk nasce com a semente setFeatureSeed(semente da decoração, índice, passo) (o applyBiomeDecoration do
 * ChunkGenerator), e o índice é o lugar dela na lista do passo, recortada de UMA ordem só, que o FeatureSorter.buildFeaturesPerStep monta com
 * as listas inteiras de todos os biomas da fonte, na ordem do preset (as arestas ligam cada feature à seguinte da lista achatada do bioma,
 * de um passo para o outro também). Aqui, o mesmo algoritmo (o buildFeaturesPerStep e o Graph.depthFirstSearch do 1.20.1, copiados sobre os
 * ids: o PlacedFeature do jogo pede o Bootstrap), sobre os JSON dos biomas e a estrada das Ruínas, que a Fabric põe no fim do passo 10 dos
 * biomas da tag tem_estradas.
 * <p>
 * A PROVA ESTÁTICA DO MUNDO IGUAL: as listas do ramo, com as cópias dos lugares de lago do jogo trocadas pelos originais, são as do main
 * (c9b05fd5, guardadas em features-dos-biomas-c9b05fd5.json), e a ordem dos 11 passos sai a mesma: as sementes das features não mudam.
 * Cobre os 8 lugares de lago, inclusive os que a rodada não exercitou (o da superfície, o magma do ermo, o contaminado e o radioativo).
 * Quem mexer nas listas dos biomas (a 10.1, o bioma Fundo do Oceano) vê este teste quebrar e faz a prova do ANTES e do DEPOIS.
 */
class OrdemDasFeaturesTest {
	static final Path MUNDO = Path.of("src/main/resources/data");
	static final Path TAG_DAS_ESTRADAS = Path.of("../ruinas/src/main/resources/data/devilsden_ruinas/tags/worldgen/biome/tem_estradas.json");
	/** A feature das Ruínas que a Fabric acrescenta no fim do passo TOP_LAYER_MODIFICATION (10) dos biomas da tag (DevilsDenRuinas). */
	static final String ESTRADA = "devilsden_ruinas:estrada";
	static final int PASSO_DA_ESTRADA = 10;
	/** As cópias da B4 e o lugar do jogo de cada uma (o LAGOS_DO_JOGO do lab/gera_terra.py). */
	static final Map<String, String> COPIAS = Map.of(
			"devilsden_terra:lago_de_lava_da_superficie", "minecraft:lake_lava_surface",
			"devilsden_terra:lago_de_lava_subterraneo", "minecraft:lake_lava_underground",
			"devilsden_terra:fonte_de_lava", "minecraft:spring_lava");

	@Test
	void asListasEAOrdemDoRamoSaoAsDoMainComAsCopias() throws IOException {
		Map<String, List<List<String>>> ramo = trocarAsCopias(listasDoRamo());
		Map<String, List<List<String>>> main = comAEstrada(listasDoMain());
		assertEquals(main, ramo, "as listas dos biomas do ramo, com as cópias trocadas pelos lugares do jogo, não são as do main");
		List<List<String>> ordemDoMain = ordem(new ArrayList<>(main.values()));
		List<List<String>> ordemDoRamo = ordem(new ArrayList<>(ramo.values()));
		assertEquals(ordemDoMain, ordemDoRamo, "a ordem dos passos mudou: as sementes das features mudam");
		System.out.println("[medida] a ordem do passo 1 (LAKES), a mesma no main e no ramo: " + ordemDoRamo.get(1));
		System.out.println("[medida] a ordem do passo 2 (LOCAL_MODIFICATIONS): " + ordemDoRamo.get(2));
	}

	/**
	 * O exemplo da lição: pôr uma feature nova no FIM do passo 1 (LAKES) muda a ordem do passo 2 (as crateras, o espinho e o vulcão), num
	 * bioma só e em todos. A ordem é uma só para todos os passos; só a troca de uma feature pela cópia no mesmo lugar de todas as listas é
	 * segura.
	 */
	@Test
	void umaFeatureNovaNoFimDoPasso1MudaOPasso2() throws IOException {
		Map<String, List<List<String>>> base = listasDoRamo();
		List<List<String>> antes = ordem(new ArrayList<>(base.values()));
		Map<String, List<List<String>>> soNoLeito = copia(base);
		soNoLeito.get("devilsden_terra:leito_seco").get(1).add("teste:lagoa_nova");
		Map<String, List<List<String>>> emTodos = copia(base);
		emTodos.values().forEach(b -> b.get(1).add("teste:lagoa_nova"));
		for (Map<String, List<List<String>>> mexida : List.of(soNoLeito, emTodos)) {
			List<List<String>> depois = ordem(new ArrayList<>(mexida.values()));
			assertNotEquals(antes.get(2), depois.get(2), "a lagoa no fim do passo 1 não mexeu no passo 2: a lição precisa de outro exemplo");
			System.out.println("[medida] uma lagoa no fim do passo 1 (" + (mexida == soNoLeito ? "só no leito" : "em todos") + "): o passo 2 era "
					+ antes.get(2) + " e fica " + depois.get(2));
		}
	}

	// ============================================================================================== o algoritmo do 1.20.1

	/** Um nó do grafo: o índice da feature (a 1ª vez que aparece, nos biomas em ordem), o passo e o id. */
	record Dado(int indice, int passo, String id) {
	}

	/** O FeatureSorter.buildFeaturesPerStep do 1.20.1 sobre os ids: a lista de cada passo, na ordem das sementes. */
	static List<List<String>> ordem(List<List<List<String>>> biomas) {
		Map<String, Integer> indices = new HashMap<>();
		Comparator<Dado> comparador = Comparator.comparingInt(Dado::passo).thenComparingInt(Dado::indice);
		Map<Dado, Set<Dado>> grafo = new TreeMap<>(comparador);
		int passos = 0;
		for (List<List<String>> bioma : biomas) {
			List<Dado> plana = new ArrayList<>();
			passos = Math.max(passos, bioma.size());
			for (int j = 0; j < bioma.size(); j++) {
				for (String id : bioma.get(j)) {
					plana.add(new Dado(indices.computeIfAbsent(id, k -> indices.size()), j, id));
				}
			}
			for (int j = 0; j < plana.size(); j++) {
				Set<Dado> seguintes = grafo.computeIfAbsent(plana.get(j), k -> new TreeSet<>(comparador));
				if (j < plana.size() - 1) {
					seguintes.add(plana.get(j + 1));
				}
			}
		}
		Set<Dado> feitos = new TreeSet<>(comparador);
		Set<Dado> emCurso = new TreeSet<>(comparador);
		List<Dado> saida = new ArrayList<>();
		for (Dado d : grafo.keySet()) {
			if (!feitos.contains(d) && busca(grafo, feitos, emCurso, saida, d)) {
				throw new IllegalStateException("um ciclo na ordem das features");
			}
		}
		Collections.reverse(saida);
		List<List<String>> porPasso = new ArrayList<>();
		for (int j = 0; j < passos; j++) {
			int passo = j;
			porPasso.add(saida.stream().filter(d -> d.passo() == passo).map(Dado::id).toList());
		}
		return porPasso;
	}

	/** O Graph.depthFirstSearch do 1.20.1. */
	static boolean busca(Map<Dado, Set<Dado>> grafo, Set<Dado> feitos, Set<Dado> emCurso, List<Dado> saida, Dado d) {
		if (feitos.contains(d)) {
			return false;
		}
		if (emCurso.contains(d)) {
			return true;
		}
		emCurso.add(d);
		for (Dado s : grafo.getOrDefault(d, Set.of())) {
			if (busca(grafo, feitos, emCurso, saida, s)) {
				return true;
			}
		}
		emCurso.remove(d);
		feitos.add(d);
		saida.add(d);
		return false;
	}

	// ============================================================================================== as listas

	/** As listas do ramo: os biomas na ordem do preset (a ordem da fonte de biomas do jogo), os passos dos JSON e a estrada. */
	static Map<String, List<List<String>>> listasDoRamo() throws IOException {
		Map<String, List<List<String>>> listas = new LinkedHashMap<>();
		for (JsonElement e : ler(MUNDO.resolve("minecraft/worldgen/world_preset/normal.json")).getAsJsonObject("dimensions")
				.getAsJsonObject("minecraft:overworld").getAsJsonObject("generator").getAsJsonObject("biome_source").getAsJsonArray("biomes")) {
			String id = e.getAsJsonObject().get("biome").getAsString();
			JsonArray passos = ler(MUNDO.resolve(id.replace(":", "/worldgen/biome/") + ".json")).getAsJsonArray("features");
			listas.put(id, passosDe(passos));
		}
		return comAEstrada(listas);
	}

	/** As listas do main (o arquivo guardado), na ordem do preset do ramo (o preset não mudou). */
	static Map<String, List<List<String>>> listasDoMain() throws IOException {
		JsonObject main;
		try (var in = OrdemDasFeaturesTest.class.getResourceAsStream("/features-dos-biomas-c9b05fd5.json")) {
			main = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("biomas");
		}
		Map<String, List<List<String>>> listas = new LinkedHashMap<>();
		for (String id : listasDoRamo().keySet()) {
			listas.put(id, passosDe(main.getAsJsonArray(id)));
		}
		return listas;
	}

	static List<List<String>> passosDe(JsonArray passos) {
		List<List<String>> lista = new ArrayList<>();
		for (JsonElement p : passos) {
			List<String> passo = new ArrayList<>();
			for (JsonElement f : p.getAsJsonArray()) {
				passo.add(f.getAsString());
			}
			lista.add(passo);
		}
		return lista;
	}

	/** A estrada das Ruínas no fim do passo 10 dos biomas da tag tem_estradas (a Fabric a acrescenta no jogo), uma vez só. */
	static Map<String, List<List<String>>> comAEstrada(Map<String, List<List<String>>> listas) throws IOException {
		for (JsonElement e : ler(TAG_DAS_ESTRADAS).getAsJsonArray("values")) {
			String id = e.isJsonObject() ? e.getAsJsonObject().get("id").getAsString() : e.getAsString();
			List<List<String>> bioma = listas.get(id);
			if (bioma != null && !bioma.get(PASSO_DA_ESTRADA).contains(ESTRADA)) {
				bioma.get(PASSO_DA_ESTRADA).add(ESTRADA);
			}
		}
		return listas;
	}

	static Map<String, List<List<String>>> trocarAsCopias(Map<String, List<List<String>>> listas) {
		Map<String, List<List<String>>> trocadas = new LinkedHashMap<>();
		listas.forEach((b, passos) -> trocadas.put(b, passos.stream().map(p -> p.stream().map(f -> COPIAS.getOrDefault(f, f)).toList()).toList()));
		return trocadas;
	}

	static Map<String, List<List<String>>> copia(Map<String, List<List<String>>> listas) {
		Map<String, List<List<String>>> c = new LinkedHashMap<>();
		listas.forEach((b, passos) -> c.put(b, new ArrayList<>(passos.stream().map(p -> (List<String>) new ArrayList<>(p)).toList())));
		return c;
	}

	static JsonObject ler(Path p) throws IOException {
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}
}
