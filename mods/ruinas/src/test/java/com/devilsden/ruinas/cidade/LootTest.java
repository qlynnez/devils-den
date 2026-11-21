package com.devilsden.ruinas.cidade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.cidade.Predio.Frente;
import com.devilsden.ruinas.cidade.Predio.Tipo;
import com.devilsden.ruinas.loot.TabelasDoLoot;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.resources.ResourceLocation;

/**
 * O loot: os guardados do desenho (o M3d, pedido do dono de 04/10/2026: "baús com itens comuns do jogo por tipo de prédio") e as tabelas da
 * Alpha (a frente L0, 19/11/2026: "A gente vai puramente trabalhar com espadas, armadura e comida", docs/design/03-alpha-jogavel.md:77-79;
 * a lista em docs/design/estudos/alpha-jogavel/lista-l0.md). As tabelas saem do lab/gera_loot.py; este teste as lê como o jogo lê (o JSON
 * da 1.20.1) e confere por conta própria: os ids, os itens, o gasto, o encanto, as pilhas e as faixas (a conta exata pelos pesos).
 */
class LootTest {
	private static final Path TABELAS = Path.of("src/main/resources/data/devilsden_ruinas/loot_tables");
	private static final Path ALVOS = Path.of("src/test/resources/loot-alvos.json");
	private static final String NS = "devilsden_ruinas:";

	/** A comida do jogo (Foods.java da 1.20.1): a fome e o modificador da saturação. Os pontos = fome + fome × modificador × 2. */
	private static final Map<String, double[]> COMIDA = new HashMap<>();

	static {
		Object[][] c = {{"apple", 4, 0.3}, {"baked_potato", 5, 0.6}, {"beef", 3, 0.3}, {"beetroot", 1, 0.6}, {"beetroot_soup", 6, 0.6},
				{"bread", 5, 0.6}, {"carrot", 3, 0.6}, {"chicken", 2, 0.3}, {"cod", 2, 0.1}, {"cooked_beef", 8, 0.8}, {"cooked_chicken", 6, 0.6},
				{"cooked_cod", 5, 0.6}, {"cooked_mutton", 6, 0.8}, {"cooked_porkchop", 8, 0.8}, {"cooked_rabbit", 5, 0.6},
				{"cooked_salmon", 6, 0.8}, {"cookie", 2, 0.1}, {"dried_kelp", 1, 0.3}, {"golden_apple", 4, 1.2}, {"golden_carrot", 6, 1.2},
				{"honey_bottle", 6, 0.1}, {"melon_slice", 2, 0.3}, {"mushroom_stew", 6, 0.6}, {"mutton", 2, 0.3}, {"poisonous_potato", 2, 0.3},
				{"porkchop", 3, 0.3}, {"potato", 1, 0.3}, {"pumpkin_pie", 8, 0.3}, {"rabbit", 3, 0.3}, {"rabbit_stew", 10, 0.6},
				{"rotten_flesh", 4, 0.1}, {"salmon", 2, 0.1}, {"sweet_berries", 2, 0.1}, {"glow_berries", 2, 0.1}, {"tropical_fish", 1, 0.1}};
		for (Object[] i : c) {
			COMIDA.put((String) i[0], new double[] {((Number) i[1]).doubleValue(), ((Number) i[2]).doubleValue()});
		}
	}

	private static final List<String> PECAS = List.of("helmet", "chestplate", "leggings", "boots");
	/** A base da Alpha além da comida: as espadas, as armaduras e o escudo (o pedido do dono). */
	private static final Set<String> ARMAS_E_ROUPAS = new HashSet<>(List.of("wooden_sword", "stone_sword", "iron_sword", "shield"));

	static {
		for (String m : List.of("leather", "chainmail", "iron")) {
			for (String p : PECAS) {
				ARMAS_E_ROUPAS.add(m + "_" + p);
			}
		}
	}

	/** O que as respostas do dono podem liberar (o gerador diz o que liberou; nada fora disto passa). */
	private static final Set<String> PELAS_RESPOSTAS = Set.of("water_bucket", "wheat_seeds", "beetroot_seeds", "pumpkin_seeds", "melon_seeds",
			"paper", "string", "candle", "torch", "flint_and_steel", "iron_nugget", "bow", "crossbow", "arrow", "diamond_sword", "diamond_helmet",
			"diamond_chestplate", "diamond_leggings", "diamond_boots");
	/** A pilha máxima de quem não é 64. */
	private static final Map<String, Integer> PILHA = Map.of("honey_bottle", 16, "beetroot_soup", 1, "mushroom_stew", 1, "rabbit_stew", 1,
			"water_bucket", 1);

	// ------------------------------------------------------------------------------------------------ o desenho (o M3d)
	private static Predio predio(Tipo tipo, int largura, int profundidade, int andares, double estado, Frente frente, long semente) {
		return new Predio(tipo, 100, 200, 100 + largura - 1, 200 + profundidade - 1, andares, 70, Estilo.values()[(int) (semente & 3)],
				frente, estado, semente);
	}

	private static boolean guardado(Peca peca) {
		return peca == Peca.BAU || peca == Peca.BARRIL || peca == Peca.BARRIL_DEITADO;
	}

	@Test
	void osGuardadosFicamEmLugarDeGuardarEVariamPorPredio() {
		SplittableRandom r = new SplittableRandom(31);
		Tipo[] tipos = {Tipo.CASA, Tipo.SOBRADO, Tipo.EDIFICIO, Tipo.TORRE, Tipo.LOJA, Tipo.FARMACIA, Tipo.CONVENIENCIA, Tipo.MERCADO,
				Tipo.HOSPITAL, Tipo.DELEGACIA, Tipo.ESCOLA, Tipo.SHOPPING, Tipo.IGREJA, Tipo.BOMBEIROS, Tipo.GALPAO, Tipo.POSTO, Tipo.ESQUELETO,
				Tipo.MURO};
		Map<Tipo, int[]> porTipo = new TreeMap<>();
		int conferidos = 0;
		for (int i = 0; i < 18 * 40; i++) {
			Tipo tipo = tipos[i % tipos.length];
			int andares = switch (tipo) {
				case CASA -> 1 + r.nextInt(2);
				case SOBRADO -> 2 + r.nextInt(3);
				case EDIFICIO -> 4 + r.nextInt(8);
				case TORRE -> 8 + r.nextInt(12);
				case ESQUELETO -> 2 + r.nextInt(6);
				case MURO -> 0;
				case HOSPITAL -> 4 + r.nextInt(4);
				case ESCOLA, SHOPPING, DELEGACIA, BOMBEIROS -> 1 + r.nextInt(3);
				default -> 1;
			};
			int lado = tipo == Tipo.SHOPPING || tipo == Tipo.ESCOLA || tipo == Tipo.HOSPITAL || tipo == Tipo.MERCADO || tipo == Tipo.GALPAO
					|| tipo == Tipo.TORRE ? 24 + r.nextInt(8) : 12 + r.nextInt(8);
			Predio p = predio(tipo, lado, lado, andares, 0.9, Frente.values()[r.nextInt(4)], r.nextLong());
			Volume v = Arquiteto.projetar(p, List.of());
			int n = 0;
			for (int y = 1; y < v.altura; y++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int x = 0; x < v.largura; x++) {
						Peca peca = v.em(x, y, z);
						if (!guardado(peca)) {
							continue;
						}
						n++;
						conferidos++;
						Peca embaixo = v.em(x, y - 1, z);
						assertTrue(embaixo == Peca.PISO || embaixo == Peca.LAJE || embaixo == Peca.LAJE_VIGA_X || embaixo == Peca.LAJE_VIGA_Z,
								"guardado sem piso embaixo em " + p + ": " + embaixo);
						assertFalse(v.em(x, y + 1, z).solida(), "guardado sem espaço em cima em " + p);
						for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
							assertFalse(guardado(v.em(x + d[0], y, z + d[1])), "dois guardados colados em " + p);
						}
						// a tampa abre para longe da parede: atrás dela (o contrário do rumo) há parede
						int rumo = v.rumo(x, y, z);
						int[][] passo = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
						int[] atras = passo[(rumo + 2) & 3];
						assertTrue(v.em(x + atras[0], y, z + atras[1]).solida(), "guardado de costas para o vazio em " + p);
					}
				}
			}
			int[] conta = porTipo.computeIfAbsent(tipo, k -> new int[] {0, Integer.MAX_VALUE, 0, 0});
			conta[0] += n;
			conta[1] = Math.min(conta[1], n);
			conta[2] = Math.max(conta[2], n);
			conta[3]++;
		}
		StringBuilder medida = new StringBuilder();
		porTipo.forEach((tipo, c) -> medida.append(String.format(java.util.Locale.ROOT, " %s %.1f (%d a %d);", tipo.name().toLowerCase(),
				(double) c[0] / c[3], c[1], c[2])));
		System.out.printf("[medida] guardados por prédio quase inteiro (estado 0,9), a média e de quanto a quanto:%s%n", medida);
		assertTrue(conferidos > 500, "guardados conferidos: " + conferidos);
		// nem todo prédio do mesmo tipo tem o mesmo número; as casas às vezes não têm nenhum
		assertEquals(0, porTipo.get(Tipo.CASA)[1]);
		assertTrue(porTipo.get(Tipo.CASA)[2] >= 1);
		for (Tipo tipo : new Tipo[] {Tipo.EDIFICIO, Tipo.TORRE, Tipo.MERCADO, Tipo.SHOPPING, Tipo.HOSPITAL}) {
			int[] c = porTipo.get(tipo);
			assertTrue(c[2] > c[1], tipo + " sempre com " + c[1]);
			assertTrue((double) c[0] / c[3] >= 1.5, tipo + " com poucos guardados: " + (double) c[0] / c[3]);
		}
	}

	@Test
	void oPredioMaisDestruidoGuardaMenos() {
		int inteiros = 0;
		int destruidos = 0;
		for (long semente = 1; semente <= 80; semente++) {
			inteiros += contar(Arquiteto.projetar(predio(Tipo.EDIFICIO, 16, 16, 10, 0.95, Frente.NORTE, semente * 101), List.of()));
			destruidos += contar(Arquiteto.projetar(predio(Tipo.EDIFICIO, 16, 16, 10, 0.15, Frente.NORTE, semente * 101), List.of()));
		}
		System.out.printf("[medida] 80 edifícios de 10 andares: %d guardados quase inteiros (estado 0,95), %d destruídos (estado 0,15)%n",
				inteiros, destruidos);
		assertTrue(destruidos < inteiros * 0.85, inteiros + " contra " + destruidos);
	}

	private static int contar(Volume v) {
		return v.contar(Peca.BAU) + v.contar(Peca.BARRIL) + v.contar(Peca.BARRIL_DEITADO);
	}

	// ------------------------------------------------------------------------------------------------ as tabelas da Alpha (a L0)
	/** As tabelas do loot como estão no disco (só as pastas do loot: a blocks/ é o drop dos blocos): o id (devilsden_ruinas:caminho) e o JSON. */
	private static Map<String, JsonObject> tabelas() throws IOException {
		Map<String, JsonObject> todas = new TreeMap<>();
		for (String pasta : TabelasDoLoot.PASTAS) {
			if (!Files.isDirectory(TABELAS.resolve(pasta))) {
				continue;
			}
			try (Stream<Path> s = Files.walk(TABELAS.resolve(pasta))) {
				for (Path p : s.filter(f -> f.toString().endsWith(".json")).toList()) {
					String caminho = TABELAS.relativize(p).toString().replace('\\', '/').replace(".json", "");
					todas.put(NS + caminho, JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject());
				}
			}
		}
		return todas;
	}

	/** Os blocos das Ruínas que não soltam nada, de propósito (o noLootTable ou sem item): sem a tabela blocks/ID.json. */
	private static final Map<String, String> SEM_TABELA = Map.of(
			"trilho", "o Trilho.propriedades() é noLootTable (o trilho da ferrovia não se colhe)",
			"para_choque", "o Trilho.propriedades() é noLootTable",
			"trilho_solto", "noLootTable no registro",
			"trilho_na_passagem", "noLootTable no registro (o asfalto da passagem de nível)",
			"trilho_na_curva", "sem item: o trilho da curva",
			"no_dos_fios", "noLootTable no registro (a célula de ar que guarda os fios)",
			// a revisão independente de 21/11/2026: o registro direto pelo Registry.register escapava da trava
			"peca_da_cancela", "sem item: a peça que só o desenho da cancela usa");
	/** O registro pelos auxiliares de cada Blocos*.java: o registrar("id", ...) e o registrarSemItem("id", ...). */
	private static final Pattern REGISTRO = Pattern.compile("registrar(?:SemItem)?\\(\"([a-z0-9_]+)\"");
	/** O registro direto, com o id literal: Registry.register(BuiltInRegistries.BLOCK, DevilsDenRuinas.id("id"), ...) (a peca_da_cancela). */
	private static final Pattern REGISTRO_DIRETO = Pattern.compile(
			"Registry\\.register\\(\\s*BuiltInRegistries\\.BLOCK\\s*,\\s*DevilsDenRuinas\\.id\\(\\s*\"([a-z0-9_]+)\"");

	/**
	 * A trava contra o defeito de 20/11/2026 (o rmtree do gerador do loot apagou as 244 tabelas do drop dos blocos; a L3 achou): todo bloco
	 * registrado nas Ruínas (o registrar e o registrarSemItem dos Blocos*.java e, desde a revisão de 21/11/2026, o Registry.register direto
	 * com o id literal) tem a tabela blocks/ID.json, salvo os que não soltam nada de propósito (o SEM_TABELA, com a razão), e nenhuma tabela
	 * sobra sem bloco.
	 */
	@Test
	void asTabelasDosBlocosDasRuinasNaoSomem() throws IOException {
		Set<String> registrados = new TreeSet<>();
		Set<String> diretos = new TreeSet<>();
		try (Stream<Path> s = Files.walk(Path.of("src/main/java"))) {
			for (Path p : s.filter(f -> f.toString().endsWith(".java")).toList()) {
				String codigo = Files.readString(p, StandardCharsets.UTF_8);
				Matcher m = REGISTRO.matcher(codigo);
				while (m.find()) {
					registrados.add(m.group(1));
				}
				Matcher d = REGISTRO_DIRETO.matcher(codigo);
				while (d.find()) {
					diretos.add(d.group(1));
				}
			}
		}
		// o padrão do registro direto acha o que o dos auxiliares não acha (sem ele, a peca_da_cancela passava sem a tabela e sem aviso)
		assertTrue(diretos.contains("peca_da_cancela"), "o padrão do Registry.register direto não achou a peca_da_cancela: " + diretos);
		registrados.addAll(diretos);
		Set<String> tabelas = new TreeSet<>();
		try (Stream<Path> s = Files.list(TABELAS.resolve("blocks"))) {
			s.filter(f -> f.toString().endsWith(".json")).forEach(f -> tabelas.add(f.getFileName().toString().replace(".json", "")));
		}
		assertTrue(registrados.containsAll(SEM_TABELA.keySet()), "o SEM_TABELA tem bloco que não existe mais: tire a linha");
		Set<String> esperadas = new TreeSet<>(registrados);
		esperadas.removeAll(SEM_TABELA.keySet());
		Set<String> faltam = new TreeSet<>(esperadas);
		faltam.removeAll(tabelas);
		Set<String> sobram = new TreeSet<>(tabelas);
		sobram.removeAll(esperadas);
		System.out.printf(Locale.ROOT, "[medida] %d blocos registrados nas Ruínas, %d tabelas de drop em blocks/ (%d sem tabela de propósito)%n",
				registrados.size(), tabelas.size(), SEM_TABELA.size());
		assertTrue(registrados.size() > 200, "poucos blocos achados no código (o registro mudou de nome?): " + registrados.size());
		assertTrue(faltam.isEmpty(), "blocos das Ruínas sem a tabela de drop (gere a tabela ou ponha o bloco no SEM_TABELA com a razão): " + faltam);
		assertTrue(sobram.isEmpty(), "tabelas de drop sem bloco: " + sobram);
	}

	private static JsonObject alvos() throws IOException {
		return JsonParser.parseString(Files.readString(ALVOS, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	/** Os inteiros de um número da 1.20.1 (o constante, ou o uniform com as duas pontas). */
	private static int[] faixa(JsonElement n) {
		if (n.isJsonPrimitive()) {
			int v = (int) Math.floor(n.getAsDouble());
			return new int[] {v, v};
		}
		JsonObject o = n.getAsJsonObject();
		assertTrue(!o.has("type") || o.get("type").getAsString().equals("minecraft:uniform"), "número que não é o uniform: " + o);
		return new int[] {(int) Math.floor(o.get("min").getAsDouble()), (int) Math.floor(o.get("max").getAsDouble())};
	}

	private static String nome(JsonObject entrada) {
		return entrada.get("name").getAsString().replace("minecraft:", "");
	}

	private static String tipo(JsonObject entrada) {
		return entrada.get("type").getAsString();
	}

	private static int peso(JsonObject entrada) {
		return entrada.has("weight") ? entrada.get("weight").getAsInt() : 1;
	}

	private static List<JsonObject> funcoes(JsonObject entrada) {
		List<JsonObject> saida = new ArrayList<>();
		if (entrada.has("functions")) {
			for (JsonElement f : entrada.getAsJsonArray("functions")) {
				saida.add(f.getAsJsonObject());
			}
		}
		return saida;
	}

	private static JsonObject funcao(JsonObject entrada, String qual) {
		for (JsonObject f : funcoes(entrada)) {
			if (f.get("function").getAsString().equals("minecraft:" + qual)) {
				return f;
			}
		}
		return null;
	}

	private static int[] quantidade(JsonObject entrada) {
		JsonObject f = funcao(entrada, "set_count");
		return f == null ? new int[] {1, 1} : faixa(f.get("count"));
	}

	private static List<JsonObject> entradas(JsonObject pool) {
		List<JsonObject> saida = new ArrayList<>();
		for (JsonElement e : pool.getAsJsonArray("entries")) {
			saida.add(e.getAsJsonObject());
		}
		return saida;
	}

	private static List<JsonObject> pools(JsonObject tabela) {
		List<JsonObject> saida = new ArrayList<>();
		JsonArray pools = tabela.getAsJsonArray("pools");
		for (JsonElement p : pools) {
			JsonObject pool = p.getAsJsonObject();
			assertFalse(pool.has("conditions"), "a condição na pool muda a conta");
			assertTrue(!pool.has("bonus_rolls") || pool.get("bonus_rolls").getAsDouble() == 0.0, "bonus_rolls");
			saida.add(pool);
		}
		return saida;
	}

	/** A média, por guardado aberto, de f (o valor de uma entrada de item), descendo nas sub-tabelas. */
	private static double esperado(Map<String, JsonObject> todas, String id, java.util.function.ToDoubleFunction<JsonObject> f) {
		double total = 0;
		for (JsonObject pool : pools(todas.get(id))) {
			int[] rolls = faixa(pool.get("rolls"));
			double w = entradas(pool).stream().mapToInt(LootTest::peso).sum();
			double por = 0;
			for (JsonObject e : entradas(pool)) {
				if (tipo(e).equals("minecraft:item")) {
					por += peso(e) / w * f.applyAsDouble(e);
				} else if (tipo(e).equals("minecraft:loot_table")) {
					por += peso(e) / w * esperado(todas, e.get("name").getAsString(), f);
				}
			}
			total += (rolls[0] + rolls[1]) / 2.0 * por;
		}
		return total;
	}

	/** A chance de o guardado ter ao menos uma pilha que passa no filtro. */
	private static double chance(Map<String, JsonObject> todas, String id, Predicate<JsonObject> eh) {
		double nada = 1;
		for (JsonObject pool : pools(todas.get(id))) {
			int[] rolls = faixa(pool.get("rolls"));
			double w = entradas(pool).stream().mapToInt(LootTest::peso).sum();
			double q = 0;
			for (JsonObject e : entradas(pool)) {
				if (tipo(e).equals("minecraft:item") && eh.test(e)) {
					q += peso(e) / w;
				} else if (tipo(e).equals("minecraft:loot_table")) {
					q += peso(e) / w * chance(todas, e.get("name").getAsString(), eh);
				}
			}
			double soma = 0;
			for (int r = rolls[0]; r <= rolls[1]; r++) {
				soma += Math.pow(1 - q, r);
			}
			nada *= soma / (rolls[1] - rolls[0] + 1);
		}
		return 1 - nada;
	}

	/** O máximo de pilhas da tabela (cada entrada de item é uma pilha: a quantidade nunca passa da pilha do item). */
	private static int pilhas(Map<String, JsonObject> todas, String id) {
		int n = 0;
		for (JsonObject pool : pools(todas.get(id))) {
			int maior = 0;
			for (JsonObject e : entradas(pool)) {
				if (tipo(e).equals("minecraft:item")) {
					maior = Math.max(maior, 1);
				} else if (tipo(e).equals("minecraft:loot_table")) {
					maior = Math.max(maior, pilhas(todas, e.get("name").getAsString()));
				}
			}
			n += faixa(pool.get("rolls"))[1] * maior;
		}
		return n;
	}

	private static double pontos(JsonObject e) {
		double[] c = COMIDA.get(nome(e));
		if (c == null) {
			return 0;
		}
		int[] q = quantidade(e);
		return (c[0] + c[0] * c[1] * 2) * (q[0] + q[1]) / 2.0;
	}

	private static boolean temEncanto(JsonObject e, String encanto) {
		JsonObject f = funcao(e, "set_enchantments");
		return f != null && f.getAsJsonObject("enchantments").has("minecraft:" + encanto);
	}

	/** Toda entrada de item de todas as tabelas, com o id da tabela. */
	private static List<Object[]> itens(Map<String, JsonObject> todas) {
		List<Object[]> saida = new ArrayList<>();
		todas.forEach((id, t) -> {
			for (JsonObject pool : pools(t)) {
				for (JsonObject e : entradas(pool)) {
					String tipo = tipo(e);
					assertTrue(tipo.equals("minecraft:item") || tipo.equals("minecraft:empty") || tipo.equals("minecraft:loot_table"),
							id + ": entrada " + tipo);
					if (tipo.equals("minecraft:item")) {
						saida.add(new Object[] {id, e});
					}
				}
			}
		});
		return saida;
	}

	@Test
	void todoIdDaTabelasDoLootTemArquivoENenhumArquivoSobra() throws IOException {
		Map<String, JsonObject> todas = tabelas();
		Set<String> doCatalogo = new TreeSet<>();
		TabelasDoLoot.todas().keySet().forEach(id -> doCatalogo.add(id.toString()));
		assertEquals(doCatalogo, todas.keySet(), "os ids da TabelasDoLoot e os arquivos (lab/gera_loot.py)");
		// os 14 de hoje: as categorias do Arquiteto são as da TabelasDoLoot, com o mesmo id
		Set<String> categorias = new TreeSet<>();
		for (Tipo tipo : Tipo.values()) {
			String c = Arquiteto.categoriaDoLoot(tipo);
			if (c != null) {
				categorias.add(c);
				assertEquals(new ResourceLocation(NS + "chests/" + c), TabelasDoLoot.doPredio(tipo));
			}
		}
		assertEquals(new TreeSet<>(TabelasDoLoot.CATEGORIAS), categorias, "as categorias do Arquiteto");
		assertEquals(14, categorias.size(), "os 14 ids de hoje");
		// os alvos do gerador: os mesmos ids, o mesmo menor contêiner
		JsonObject alvos = alvos().getAsJsonObject("tabelas");
		assertEquals(doCatalogo, new TreeSet<>(alvos.keySet()), "os alvos do gerador");
		for (String id : doCatalogo) {
			assertEquals(TabelasDoLoot.menor(new ResourceLocation(id)), alvos.getAsJsonObject(id).get("menor").getAsInt(), id + ": o menor");
		}
		// toda sub-tabela chamada existe
		for (Map.Entry<String, JsonObject> t : todas.entrySet()) {
			for (JsonObject pool : pools(t.getValue())) {
				for (JsonObject e : entradas(pool)) {
					if (tipo(e).equals("minecraft:loot_table")) {
						assertTrue(todas.containsKey(e.get("name").getAsString()), t.getKey() + " chama " + e.get("name"));
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] %d tabelas de loot (os 14 de hoje e %d novas)%n", todas.size(), todas.size() - 14);
	}

	@Test
	void asMisturasDos14ChamamOsPapeisDoNivelDoLugar() throws IOException {
		Map<String, JsonObject> todas = tabelas();
		for (String categoria : TabelasDoLoot.CATEGORIAS) {
			TabelasDoLoot.Nivel nivel = TabelasDoLoot.nivel(categoria);
			assertNotNull(nivel, categoria);
			assertEquals(nivel, TabelasDoLoot.nivel(TabelasDoLoot.doPredio(categoria)));
			for (JsonObject pool : pools(todas.get(NS + "chests/" + categoria))) {
				for (JsonObject e : entradas(pool)) {
					assertEquals("minecraft:loot_table", tipo(e), categoria + ": a mistura só chama os papéis");
					String chamada = e.get("name").getAsString();
					assertTrue(chamada.startsWith(NS + "chests/") && chamada.endsWith("_" + nivel.nome()), categoria + " chama " + chamada);
				}
			}
		}
	}

	@Test
	void soOsItensDaAlphaSempreGastosEOEncantadoSoComALista() throws IOException {
		Map<String, JsonObject> todas = tabelas();
		JsonObject alvos = alvos();
		Set<String> liberados = new TreeSet<>();
		alvos.getAsJsonArray("liberados").forEach(i -> liberados.add(i.getAsString()));
		assertTrue(PELAS_RESPOSTAS.containsAll(liberados), "o gerador liberou o que nenhuma resposta libera: " + liberados);
		boolean q10 = alvos.getAsJsonObject("respostas").get("Q10").getAsBoolean();
		int encantados = 0;
		Map<String, Integer> porItem = new TreeMap<>();
		for (Object[] par : itens(todas)) {
			String id = (String) par[0];
			JsonObject e = (JsonObject) par[1];
			String item = nome(e);
			porItem.merge(item, 1, Integer::sum);
			assertTrue(e.get("name").getAsString().startsWith("minecraft:"), id + ": item que não é do jogo: " + e.get("name"));
			assertTrue(COMIDA.containsKey(item) && !item.equals("enchanted_golden_apple") || ARMAS_E_ROUPAS.contains(item) || liberados.contains(item)
					|| q10 && (item.equals("water_bucket") || item.endsWith("_seeds")), id + ": fora do loot da Alpha: " + item);
			// o balde de água e as sementes só nas tabelas de comida (Q10)
			if (item.equals("water_bucket") || item.endsWith("_seeds")) {
				assertTrue(id.contains("comida"), id + ": " + item + " fora da comida");
			}
			// a pilha nunca passa da do item
			int[] q = quantidade(e);
			boolean gasta = ARMAS_E_ROUPAS.contains(item) || item.startsWith("diamond_") || item.equals("bow") || item.equals("crossbow");
			assertTrue(q[1] <= (gasta ? 1 : PILHA.getOrDefault(item, 64)) && q[0] >= 1, id + ": a pilha de " + item);
			// sempre gasto (~200 anos): o set_damage entre 0,15 e 0,65 da durabilidade que sobra
			if (gasta) {
				JsonObject dano = funcao(e, "set_damage");
				assertNotNull(dano, id + ": " + item + " sem o gasto");
				JsonObject d = dano.getAsJsonObject("damage");
				assertTrue(d.get("min").getAsDouble() >= 0.15 && d.get("max").getAsDouble() <= 0.65, id + ": o gasto de " + item + " " + d);
			}
			for (JsonObject f : funcoes(e)) {
				String qual = f.get("function").getAsString();
				assertTrue(List.of("minecraft:set_count", "minecraft:set_damage", "minecraft:set_enchantments", "minecraft:set_nbt").contains(qual),
						id + ": a função " + qual + " (nunca o enchant_randomly: a maldição)");
				assertFalse(f.has("conditions"), id + ": a condição na função muda a conta");
				if (qual.equals("minecraft:set_nbt")) {
					assertTrue(item.startsWith("leather_") && f.get("tag").getAsString().matches("\\{display:\\{color:\\d+}}"),
							id + ": o set_nbt só pinta o couro: " + f);
				}
				if (qual.equals("minecraft:set_enchantments")) {
					encantados++;
					for (Map.Entry<String, JsonElement> enc : f.getAsJsonObject("enchantments").entrySet()) {
						int[] nivel = faixa(enc.getValue());
						switch (enc.getKey()) {
							case "minecraft:fire_aspect" -> assertTrue(item.equals("iron_sword") && nivel[0] == 1 && nivel[1] == 1, id + ": o fogo");
							case "minecraft:sharpness" -> assertTrue(item.endsWith("_sword") && nivel[0] >= 1 && nivel[1] <= 2, id + ": a afiação");
							case "minecraft:protection" -> assertTrue(PECAS.stream().anyMatch(p -> item.endsWith("_" + p)) && nivel[0] >= 1
									&& nivel[1] <= 2, id + ": a proteção");
							case "minecraft:unbreaking" -> assertTrue(gasta && nivel[0] >= 1 && nivel[1] <= 2, id + ": o inquebrável");
							default -> throw new AssertionError(id + ": encanto fora da lista: " + enc.getKey());
						}
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] as entradas por item: %s; %d entradas encantadas%n", porItem, encantados);
		assertTrue(encantados > 0, "nenhum encantado (a lista: Afiação, Proteção, Inquebrável, o fogo)");
	}

	@Test
	void nenhumaTabelaComMaisPilhasQueOMenorConteinerEAsFaixasEOFogo() throws IOException {
		Map<String, JsonObject> todas = tabelas();
		JsonObject alvos = alvos().getAsJsonObject("tabelas");
		List<String> falhas = new ArrayList<>();
		StringBuilder medida = new StringBuilder();
		for (String id : todas.keySet()) {
			JsonObject alvo = alvos.getAsJsonObject(id);
			int menor = TabelasDoLoot.menor(new ResourceLocation(id));
			int n = pilhas(todas, id);
			if (n > menor) {
				falhas.add(id + ": " + n + " pilhas no contêiner de " + menor);
			}
			double comida = esperado(todas, id, LootTest::pontos);
			double arma = chance(todas, id, e -> nome(e).endsWith("_sword"));
			double armadura = chance(todas, id, e -> PECAS.stream().anyMatch(p -> nome(e).endsWith("_" + p)));
			double ferro = esperado(todas, id, e -> nome(e).equals("iron_sword") ? 1 : 0);
			double fogo = ferro == 0 ? 0 : esperado(todas, id, e -> nome(e).equals("iron_sword") && temEncanto(e, "fire_aspect") ? 1 : 0) / ferro;
			if (alvo.get("conferir").getAsBoolean()) {
				for (Object[] c : new Object[][] {{"comida", comida, 0.5}, {"arma", arma, 0.02}, {"armadura", armadura, 0.02}}) {
					double a = alvo.get((String) c[0]).getAsDouble();
					double medido = (Double) c[1];
					if (Math.abs(medido - a) > Math.max(0.2 * a, (Double) c[2])) {
						falhas.add(String.format(Locale.ROOT, "%s: %s %.3f, o alvo %.3f", id, c[0], medido, a));
					}
				}
			}
			// o Aspecto Flamejante I em 1 a 3% das espadas de ferro de T3, de T4 e do cofre fechado; em nenhuma outra
			boolean comFogo = alvo.get("fogo").getAsBoolean();
			if (comFogo ? fogo < 0.01 || fogo > 0.03 : fogo != 0) {
				falhas.add(String.format(Locale.ROOT, "%s: o fogo em %.4f das espadas de ferro (esperado %s)", id, fogo, comFogo ? "1 a 3%" : "0"));
			}
			if (id.contains("chests/") && !id.contains("_t")) {
				medida.append(String.format(Locale.ROOT, " %s %.1f pontos, arma %.0f%%, armadura %.0f%%;", id.substring(id.indexOf('/') + 1), comida,
						100 * arma, 100 * armadura));
			}
		}
		System.out.printf(Locale.ROOT, "[medida] os 14 de hoje, por guardado aberto:%s%n", medida);
		assertTrue(falhas.isEmpty(), String.join("\n", falhas));
	}
}
