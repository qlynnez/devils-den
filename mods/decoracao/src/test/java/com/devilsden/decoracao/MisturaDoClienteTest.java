package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;

/**
 * O MEDIDOR DA MISTURA PELO CLIENTE (a F1 da rota nova, 27/11/2026; serve depois à F2, o papel, e à F3, as caixas). A lista de modelos do
 * blockstate, com o peso, é sorteada pelo CLIENTE, posição a posição, ao desenhar o bloco: a conta do mundo não a vê, e só este medidor
 * garante a mistura. A regra, conferida no código do jogo 1.20.1 (o {@code lab/fonte_mc.py}) e não de memória:
 * <ul>
 * <li>a semente da posição é o {@code BlockState.getSeed(pos)} = {@code Mth.getSeed(x, y, z)} (o {@code BlockBehaviour.getSeed}; os nossos
 * blocos não o trocam);</li>
 * <li>o {@code ModelBlockRenderer} (o vanilla, com o {@code LegacyRandomSource} do {@code ChunkRenderDispatcher}) e o {@code BlockRenderer}
 * do Sodium 0.5.13 (com o {@code SingleThreadedRandomSource(42)}, conferido pelo javap do jar do pacote) fazem o {@code setSeed(semente)} antes
 * de cada {@code getQuads}: o mesmo gerador (a conta de 48 bits), o mesmo modelo nas sete chamadas;</li>
 * <li>o {@code WeightedBakedModel.getQuads} escolhe {@code WeightedRandom.getWeightedItem(lista, Math.abs((int) random.nextLong()) % total)},
 * na ordem da lista.</li>
 * </ul>
 * Aqui a semente e o gerador são as classes do próprio jogo (comuns ao servidor: o teste as roda); a linha do {@code WeightedBakedModel}, que
 * é só do cliente, vai copiada. O medidor lê os blockstates de verdade e, numa amostra de posições, confere: a FAIXA DO INTEIRO em cada chave
 * (a fração medida perto do peso da lista); que cada DESGASTE e cada modelo da lista aparecem ao menos uma vez (um zero é defeito); e que
 * nenhum visual passa de 50% da FAMÍLIA (o inteiro e o gasto juntos). O número medido vale sobre o da lista, e se anota (o doc 14).
 */
class MisturaDoClienteTest {
	/** As posições da amostra (um sorteio fixo num quadrado de 8.000 blocos, nas alturas dos prédios). */
	private static final int AMOSTRA = 20000;
	private static final Path DECORACAO = Path.of("src/main/resources/assets/devilsden_decoracao/blockstates");
	private static final Path RUINAS = Path.of("../ruinas/src/main/resources/assets/devilsden_ruinas/blockstates");
	private static final Path CARROS = Path.of("../carros/src/main/resources/assets/devilsden_carros/blockstates");

	/** Uma entrada da lista do blockstate: o modelo e o peso. */
	record Entrada(String modelo, int peso) {
	}

	/** O gerador do cliente (o do Sodium) ou o do vanilla, a cada posição. */
	private static final RandomSource SODIUM = new SingleThreadedRandomSource(42L);
	private static final RandomSource VANILLA = new LegacyRandomSource(42L);

	/** O índice que o cliente sorteia na posição (a linha do WeightedBakedModel.getQuads), com o gerador dado. */
	static int sorteio(RandomSource r, int x, int y, int z, int total) {
		r.setSeed(Mth.getSeed(x, y, z));
		return Math.abs((int) r.nextLong()) % total;
	}

	/** O modelo que o cliente desenha na posição (o WeightedRandom.getWeightedItem do jogo, na ordem da lista). */
	static String escolhido(List<Entrada> lista, int x, int y, int z) {
		List<WeightedEntry.Wrapper<String>> l = new ArrayList<>();
		int total = 0;
		for (Entrada e : lista) {
			l.add(WeightedEntry.wrap(e.modelo(), e.peso()));
			total += e.peso();
		}
		int i = sorteio(SODIUM, x, y, z, total);
		return WeightedRandom.getWeightedItem(l, i).map(WeightedEntry.Wrapper::getData).orElseThrow();
	}

	/** As listas de um blockstate, por chave (a entrada solta vira a lista de um). */
	static Map<String, List<Entrada>> listas(Path arquivo) throws IOException {
		JsonObject vs = JsonParser.parseString(Files.readString(arquivo, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("variants");
		Map<String, List<Entrada>> m = new LinkedHashMap<>();
		for (Map.Entry<String, JsonElement> e : vs.entrySet()) {
			List<Entrada> l = new ArrayList<>();
			for (JsonElement v : e.getValue().isJsonArray() ? e.getValue().getAsJsonArray() : List.of(e.getValue())) {
				JsonObject o = v.getAsJsonObject();
				l.add(new Entrada(o.get("model").getAsString(), o.has("weight") ? o.get("weight").getAsInt() : 1));
			}
			m.put(e.getKey(), l);
		}
		return m;
	}

	/** As posições da amostra (sempre as mesmas). */
	static int[][] posicoes() {
		java.util.Random r = new java.util.Random(0xF1_2026L);
		int[][] p = new int[AMOSTRA][];
		for (int i = 0; i < AMOSTRA; i++) {
			p[i] = new int[] {r.nextInt(8000) - 4000, 40 + r.nextInt(80), r.nextInt(8000) - 4000};
		}
		return p;
	}

	/** O visual de um modelo do relógio (o desgaste pelo nome: a forma vem antes do vidro). */
	static String visual(String modelo) {
		String n = modelo.substring(modelo.indexOf("block/") + 6);
		if (n.contains("_torto")) {
			return "torto";
		}
		if (n.contains("_sem_vidro")) {
			return "sem vidro";
		}
		if (n.contains("_quebrado") || n.contains("_estilhacado")) {
			return "quebrado";
		}
		if (n.contains("_rachado")) {
			return "rachado";
		}
		return "inteiro";
	}

	/** A medida de uma família: por chave, a fração de cada visual na amostra, e o que a lista promete. */
	record Medida(Map<String, Map<String, Double>> medido, Map<String, Map<String, Double>> prometido, Map<String, Integer> zeros,
			Map<String, Double> familia) {
	}

	static Medida medir(Map<String, List<Entrada>> listas, List<String> chaves, Function<String, String> visual) {
		int[][] pos = posicoes();
		int comLista = (int) chaves.stream().filter(c -> listas.get(c).size() > 1).count();
		Map<String, Map<String, Double>> medido = new TreeMap<>();
		Map<String, Map<String, Double>> prometido = new TreeMap<>();
		Map<String, Integer> zeros = new TreeMap<>();
		Map<String, Double> familia = new TreeMap<>();
		for (String chave : chaves) {
			List<Entrada> l = listas.get(chave);
			assertTrue(l != null, "a chave não existe: " + chave);
			int total = l.stream().mapToInt(Entrada::peso).sum();
			Map<String, Double> p = new TreeMap<>();
			for (Entrada e : l) {
				p.merge(visual.apply(e.modelo()), e.peso() / (double) total, Double::sum);
			}
			prometido.put(chave, p);
			Map<String, Integer> porModelo = new TreeMap<>();
			Map<String, Double> m = new TreeMap<>();
			List<WeightedEntry.Wrapper<String>> pesados = new ArrayList<>();
			for (Entrada e : l) {
				pesados.add(WeightedEntry.wrap(e.modelo(), e.peso()));
			}
			for (int[] q : pos) {
				String esc = WeightedRandom.getWeightedItem(pesados, sorteio(SODIUM, q[0], q[1], q[2], total)).map(WeightedEntry.Wrapper::getData).orElseThrow();
				porModelo.merge(esc, 1, Integer::sum);
				m.merge(visual.apply(esc), 1.0 / pos.length, Double::sum);
			}
			for (Entrada e : l) {
				if (!porModelo.containsKey(e.modelo())) {
					zeros.merge(chave, 1, Integer::sum);
				}
			}
			medido.put(chave, m);
			// a família: as chaves com lista (a de um modelo só, o sem vidro e o arrancado do ponto, não mistura nada)
			if (l.size() > 1) {
				m.forEach((k, v) -> familia.merge(k, v / comLista, Double::sum));
			}
		}
		return new Medida(medido, prometido, zeros, familia);
	}

	/** As conferências do medidor numa família: a faixa do inteiro por chave, nenhum zero, nenhum visual acima de 50% da família. */
	static void conferir(String nome, Medida m, double faixa) {
		System.out.printf(Locale.ROOT, "[medida] a mistura de %s (%d posições): medido %s; prometido %s; a família %s%n", nome, AMOSTRA,
				arredondar(m.medido()), arredondar(m.prometido()), arredondar(Map.of("família", m.familia())));
		assertTrue(m.zeros().isEmpty(), nome + ": modelos da lista que o cliente nunca escolheu na amostra (um zero é defeito): " + m.zeros());
		for (Map.Entry<String, Map<String, Double>> e : m.prometido().entrySet()) {
			Map<String, Double> medido = m.medido().get(e.getKey());
			for (Map.Entry<String, Double> v : e.getValue().entrySet()) {
				assertTrue(medido.getOrDefault(v.getKey(), 0.0) > 0, nome + " " + e.getKey() + ": o desgaste " + v.getKey() + " nunca aparece");
			}
			double inteiro = medido.getOrDefault("inteiro", 0.0);
			double alvo = e.getValue().getOrDefault("inteiro", 0.0);
			assertTrue(Math.abs(inteiro - alvo) <= faixa, String.format(Locale.ROOT, "%s %s: o inteiro em %.3f, fora da faixa de %.3f ± %.2f", nome,
					e.getKey(), inteiro, alvo, faixa));
		}
		for (Map.Entry<String, Double> v : m.familia().entrySet()) {
			assertTrue(v.getValue() <= 0.5, nome + ": o visual " + v.getKey() + " passa de 50% da família: " + v.getValue());
		}
	}

	private static Map<String, Object> arredondar(Map<String, ? extends Map<String, Double>> m) {
		Map<String, Object> s = new TreeMap<>();
		m.forEach((k, v) -> {
			Map<String, String> r = new TreeMap<>();
			v.forEach((a, b) -> r.put(a, String.format(Locale.ROOT, "%.3f", b)));
			s.put(k, r);
		});
		return s;
	}

	/** O gerador do Sodium e o do vanilla dão o mesmo sorteio (a mesma conta de 48 bits): a mistura não depende de quem desenha. */
	@Test
	void oSodiumEOVanillaSorteiamIgual() {
		int iguais = 0;
		for (int[] q : posicoes()) {
			iguais += sorteio(SODIUM, q[0], q[1], q[2], 97) == sorteio(VANILLA, q[0], q[1], q[2], 97) ? 1 : 0;
		}
		assertEquals(AMOSTRA, iguais, "o Sodium e o vanilla sorteiam diferente");
	}

	/**
	 * As 4 facings de cada estado têm a MESMA lista (a revisão da F1): o mesmo modelo, o mesmo peso, na mesma ordem, e o y do blockstate girando
	 * 90 graus por facing. O caixas_reais.py confere o modelo e o giro, não o peso: um peso errado numa facing passaria em tudo.
	 */
	static void asFacingsIguais(String nome, Path arquivo) throws IOException {
		JsonObject vs = JsonParser.parseString(Files.readString(arquivo, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("variants");
		Map<String, Map<String, JsonElement>> porResto = new TreeMap<>();
		for (Map.Entry<String, JsonElement> e : vs.entrySet()) {
			List<String> props = new ArrayList<>(List.of(e.getKey().split(",")));
			String facing = props.stream().filter(p -> p.startsWith("facing=")).findFirst().orElseThrow();
			props.remove(facing);
			porResto.computeIfAbsent(String.join(",", props), k -> new TreeMap<>()).put(facing.substring(7), e.getValue());
		}
		String[] facings = {"north", "east", "south", "west"};
		for (Map.Entry<String, Map<String, JsonElement>> g : porResto.entrySet()) {
			assertEquals(4, g.getValue().size(), nome + " " + g.getKey() + ": sem as 4 facings");
			List<JsonElement> norte = lista(g.getValue().get("north"));
			for (int q = 1; q < 4; q++) {
				List<JsonElement> outra = lista(g.getValue().get(facings[q]));
				assertEquals(norte.size(), outra.size(), nome + " " + g.getKey() + " " + facings[q] + ": outra lista");
				for (int i = 0; i < norte.size(); i++) {
					JsonObject a = norte.get(i).getAsJsonObject();
					JsonObject b = outra.get(i).getAsJsonObject();
					int ya = a.has("y") ? a.get("y").getAsInt() : 0;
					int yb = b.has("y") ? b.get("y").getAsInt() : 0;
					int pa = a.has("weight") ? a.get("weight").getAsInt() : 1;
					int pb = b.has("weight") ? b.get("weight").getAsInt() : 1;
					assertTrue(a.get("model").equals(b.get("model")) && pa == pb && Math.floorMod(yb - ya - 90 * q, 360) == 0,
							nome + " " + g.getKey() + " " + facings[q] + ": a entrada " + i + " não é a do norte girada (o modelo, o peso, o giro)");
				}
			}
		}
	}

	private static List<JsonElement> lista(JsonElement v) {
		List<JsonElement> l = new ArrayList<>();
		(v.isJsonArray() ? v.getAsJsonArray() : List.of(v)).forEach(l::add);
		return l;
	}

	@Test
	void asQuatroFacingsDeCadaEstadoTemAMesmaLista() throws IOException {
		asFacingsIguais("o relógio de parede", DECORACAO.resolve("relogio_de_parede.json"));
		asFacingsIguais("o relógio de ponto", DECORACAO.resolve("relogio_de_ponto.json"));
		asFacingsIguais("o relógio das Ruínas", RUINAS.resolve("relogio.json"));
	}

	@Test
	void oRelogioDeParedeMisturaAsFacesEAsFormas() throws IOException {
		Map<String, List<Entrada>> l = listas(DECORACAO.resolve("relogio_de_parede.json"));
		// TODAS as chaves (a revisão da F1): os 5 estados nas 4 facings
		Medida m = medir(l, new ArrayList<>(l.keySet()), MisturaDoClienteTest::visual);
		conferir("o relógio de parede", m, 0.04);
		for (String chave : List.of("estado=inteiro,facing=north", "estado=gasto,facing=north")) {
			assertTrue(m.prometido().get(chave).size() == 4, "o relógio de parede " + chave + " sem os quatro visuais: " + m.prometido().get(chave));
		}
		// o aberto usa a lista do inteiro; o tombado e o quebrado, a do gasto
		assertEquals(l.get("estado=inteiro,facing=south"), l.get("estado=aberto,facing=south"));
		assertEquals(l.get("estado=gasto,facing=west"), l.get("estado=tombado,facing=west"));
		assertEquals(l.get("estado=gasto,facing=west"), l.get("estado=quebrado,facing=west"));
	}

	@Test
	void oRelogioDePontoMisturaAsFacesDoVidro() throws IOException {
		Map<String, List<Entrada>> l = listas(DECORACAO.resolve("relogio_de_ponto.json"));
		// TODAS as chaves (a revisão da F1): o de vidro (0 a 3 e as que repetem a 0: 12 a 15), o caído (10 e 11) e as de um modelo só
		List<String> vidro = new ArrayList<>();
		List<String> caido = new ArrayList<>();
		List<String> resto = new ArrayList<>();
		for (String k : l.keySet()) {
			int v = Integer.parseInt(k.substring(k.indexOf("variante=") + 9));
			(v == 10 || v == 11 ? caido : v <= 3 || v >= 12 ? vidro : resto).add(k);
		}
		conferir("o relógio de ponto (o de vidro)", medir(l, vidro, MisturaDoClienteTest::visual), 0.04);
		conferir("o relógio de ponto (o caído)", medir(l, caido, MisturaDoClienteTest::visual), 0.04);
		// a face sorteia a hora também: as 4 horas na lista de cada chave de vidro
		for (String k : vidro) {
			assertEquals(4, l.get(k).stream().map(e -> e.modelo().replaceAll("_(rachado|estilhacado)", "")).distinct().count(),
					"o relógio de ponto " + k + " sem as 4 horas na lista");
		}
		// o sem vidro (4 e 5) e o arrancado (6 e 7) ficam: uma entrada só
		for (int v : new int[] {4, 5, 6, 7}) {
			assertEquals(1, l.get("estado=gasto,facing=north,variante=" + v).size(), "a variante " + v + " do ponto ganhou lista");
		}
	}

	@Test
	void oRelogioDasRuinasMisturaAsFaces() throws IOException {
		Map<String, List<Entrada>> l = listas(RUINAS.resolve("relogio.json"));
		Medida m = medir(l, new ArrayList<>(l.keySet()), MisturaDoClienteTest::visual);
		conferir("o relógio das Ruínas", m, 0.04);
	}

	// ======================================================================================================= as caixas (a F3 da rota nova)

	/**
	 * AS CAIXAS NA MISTURA (a F3 da rota nova, 28/11/2026; o dono: "o mesmo princípio às caixas de papelão e a qualquer tipo de caixa"; a P3:
	 * só os desgastes do mesmo volume). O {@code lab/mistura_das_caixas.py} troca o modelo de cada chave pela lista com o peso: o de antes (o
	 * inteiro) e os desgastes, cada um com o nome {@code <modelo>__<desgaste><n>}. As caixas dos três mods, na ordem da tabela do lab (o
	 * {@code CAIXAS_NA_MISTURA} do {@code gera_decoracao.py} e os ganchos das Ruínas e do Carros).
	 */
	static final Map<String, Path> CAIXAS = new LinkedHashMap<>();
	static {
		for (String b : List.of("caixa_de_papelao", "caixa_na_laje", "caixas_de_arquivo", "prateleira_porta_pallet", "esteira_de_roletes",
				"embalagem_de_comida", "gondola", "prateleira_de_parede", "prateleiras_caidas", "produtos_no_chao", "carrinho_de_compras",
				"banca_de_caixotes", "bau_de_pe_de_cama", "bau_de_brinquedos", "engradados")) {
			CAIXAS.put(b, DECORACAO.resolve(b + ".json"));
		}
		for (String b : List.of("pallet", "banca_da_feira", "caixa_militar", "dentes_soltos")) {
			CAIXAS.put("ruinas:" + b, RUINAS.resolve(b + ".json"));
		}
		CAIXAS.put("carros:caixa_de_isopor", CARROS.resolve("caixa_de_isopor.json"));
	}
	private static final Pattern DESGASTE = Pattern.compile("__([a-z_]+?)\\d+$");
	private static final Map<String, Path> MODELOS = Map.of("devilsden_decoracao", Path.of("src/main/resources/assets/devilsden_decoracao/models"),
			"devilsden_ruinas", Path.of("../ruinas/src/main/resources/assets/devilsden_ruinas/models"), "devilsden_carros",
			Path.of("../carros/src/main/resources/assets/devilsden_carros/models"));

	/** O desgaste de um modelo da lista das caixas (o nome depois do "__"; o de antes é o inteiro). */
	static String visualDaCaixa(String modelo) {
		Matcher m = DESGASTE.matcher(modelo);
		return m.find() ? m.group(1) : "inteiro";
	}

	/** O material da lista, pelos desgastes dela (o papelão rasga e desmancha; a madeira apodrece; o plástico desbota; o isopor só racha). */
	static String materialDaLista(List<Entrada> l) {
		java.util.Set<String> v = new java.util.TreeSet<>();
		l.forEach(e -> v.add(visualDaCaixa(e.modelo())));
		if (v.contains("umido") || v.contains("rasgado") || v.contains("desmanchando")) {
			return "papelão";
		}
		if (v.contains("podre") || v.contains("cinza") || v.contains("lascado")) {
			return "madeira";
		}
		return v.contains("desbotado") ? "plástico" : "isopor";
	}

	/** As chaves com lista (a caixa que não mostra o material, como a de papelão embrulhada no filme, fica com um modelo só). */
	static List<String> comLista(Map<String, List<Entrada>> l) {
		return l.keySet().stream().filter(k -> l.get(k).size() > 1).toList();
	}

	/**
	 * Cada caixa está na mistura, e em cada chave com lista: a FAIXA DO INTEIRO (± 4 pontos do peso), nenhum desgaste nem modelo com zero nas
	 * 20.000 posições, e nenhum visual acima de 50% da família (a média das chaves com lista). O número medido vai para o doc 14, por material.
	 */
	@Test
	void asCaixasMisturamOsDesgastes() throws IOException {
		Map<String, Map<String, Double>> porMaterial = new TreeMap<>();
		Map<String, Integer> blocosPorMaterial = new TreeMap<>();
		int chaves = 0;
		for (Map.Entry<String, Path> c : CAIXAS.entrySet()) {
			Map<String, List<Entrada>> l = listas(c.getValue());
			List<String> com = comLista(l);
			assertTrue(!com.isEmpty(), c.getKey() + ": a caixa não está na mistura (nenhuma chave com lista: rodar o gerador sem o --sem-mistura)");
			chaves += com.size();
			Map<String, List<String>> porMat = new TreeMap<>();
			for (String k : com) {
				porMat.computeIfAbsent(materialDaLista(l.get(k)), x -> new ArrayList<>()).add(k);
			}
			for (Map.Entry<String, List<String>> g : porMat.entrySet()) {
				Medida m = medir(l, g.getValue(), MisturaDoClienteTest::visualDaCaixa);
				String nome = c.getKey() + " (" + g.getKey() + ")";
				assertTrue(m.zeros().isEmpty(), nome + ": modelos da lista que o cliente nunca escolheu (um zero é defeito): " + m.zeros());
				double inteiroMin = 1;
				double inteiroMax = 0;
				for (Map.Entry<String, Map<String, Double>> e : m.prometido().entrySet()) {
					Map<String, Double> medido = m.medido().get(e.getKey());
					for (String v : e.getValue().keySet()) {
						assertTrue(medido.getOrDefault(v, 0.0) > 0, nome + " " + e.getKey() + ": o desgaste " + v + " nunca aparece");
					}
					double inteiro = medido.getOrDefault("inteiro", 0.0);
					double alvo = e.getValue().getOrDefault("inteiro", 0.0);
					assertTrue(Math.abs(inteiro - alvo) <= 0.04, String.format(Locale.ROOT, "%s %s: o inteiro em %.3f, fora da faixa de %.3f ± 0.04",
							nome, e.getKey(), inteiro, alvo));
					inteiroMin = Math.min(inteiroMin, inteiro);
					inteiroMax = Math.max(inteiroMax, inteiro);
				}
				for (Map.Entry<String, Double> v : m.familia().entrySet()) {
					assertTrue(v.getValue() <= 0.5, nome + ": o visual " + v.getKey() + " passa de 50% da família: " + v.getValue());
				}
				System.out.printf(Locale.ROOT, "[medida] a mistura de %s: %d chaves com lista; o inteiro de %.3f a %.3f por chave; a família %s%n", nome,
						g.getValue().size(), inteiroMin, inteiroMax, arredondar(Map.of("família", m.familia())));
				Map<String, Double> soma = porMaterial.computeIfAbsent(g.getKey(), x -> new TreeMap<>());
				m.familia().forEach((v, f) -> soma.merge(v, f, Double::sum));
				blocosPorMaterial.merge(g.getKey(), 1, Integer::sum);
			}
		}
		Map<String, Map<String, Double>> media = new TreeMap<>();
		porMaterial.forEach((mat, s) -> {
			Map<String, Double> mm = new TreeMap<>();
			s.forEach((v, f) -> mm.put(v, f / blocosPorMaterial.get(mat)));
			media.put(mat + " (" + blocosPorMaterial.get(mat) + " caixas)", mm);
		});
		System.out.printf(Locale.ROOT, "[medida] as caixas (%d blocos, %d chaves com lista, %d posições): a média por material %s%n", CAIXAS.size(),
				chaves, AMOSTRA, arredondar(media));
		assertEquals(4, porMaterial.size(), "as três famílias (o papelão, a madeira, o plástico) e o isopor na mistura: " + porMaterial.keySet());
	}

	/** As 4 facings de cada estado de cada caixa têm a mesma lista (o modelo, o peso, o giro). */
	@Test
	void asFacingsDasCaixasTemAMesmaLista() throws IOException {
		for (Map.Entry<String, Path> c : CAIXAS.entrySet()) {
			asFacingsIguais(c.getKey(), c.getValue());
		}
	}

	/**
	 * A CAIXA NÃO TROCA DE DESGASTE AO ABRIR (o pedido da F3). Em cada caixa, as listas do mesmo material têm a MESMA ORDEM, os MESMOS PESOS e o
	 * MESMO DESGASTE em cada índice, em todos os estados e variantes: a mesma posição sorteia o mesmo índice. E nos pares de abrir: o
	 * {@code abre()} (o INTEIRO e o GASTO viram o ABERTO: o baú de pé de cama), as formas abertas do {@link GuardaDaMobilia} (a caixa de
	 * papelão 1 vira a 5, a pizza fechada vira a aberta) e as das Ruínas ({@code CandidatosDasRuinas}: a caixa militar 0 vira a 1, a banca
	 * seca vira a vazia): nas 20.000 posições, o desgaste do fechado e o do aberto são o mesmo.
	 */
	@Test
	void aCaixaNaoTrocaDeDesgasteAoAbrir() throws IOException {
		for (Map.Entry<String, Path> c : CAIXAS.entrySet()) {
			Map<String, List<Entrada>> l = listas(c.getValue());
			Map<String, String> molde = new TreeMap<>();
			Map<String, String> chaveDoMolde = new TreeMap<>();
			for (String k : comLista(l)) {
				List<Entrada> lista = l.get(k);
				String mat = materialDaLista(lista);
				StringBuilder sb = new StringBuilder();
				lista.forEach(e -> sb.append(visualDaCaixa(e.modelo())).append(':').append(e.peso()).append(' '));
				String antes = molde.putIfAbsent(mat, sb.toString());
				chaveDoMolde.putIfAbsent(mat, k);
				assertTrue(antes == null || antes.equals(sb.toString()), c.getKey() + " " + k + ": a lista (" + sb + ") não é a de " + chaveDoMolde.get(mat)
						+ " (" + antes + "): a caixa trocaria de desgaste ao mudar de estado");
			}
		}
		List<String[]> pares = new ArrayList<>();
		for (Mobilia m : Mobilia.values()) {
			if (!CAIXAS.containsKey(m.id())) {
				continue;
			}
			for (String k : listas(CAIXAS.get(m.id())).keySet()) {
				if (m.abre() && (k.contains("estado=inteiro,") || k.contains("estado=gasto,"))) {
					pares.add(new String[] {m.id(), k, k.replaceFirst("estado=(inteiro|gasto),", "estado=aberto,")});
				}
				for (Map.Entry<Integer, Integer> a : GuardaDaMobilia.formasAbertas(m).entrySet()) {
					if (k.endsWith(",variante=" + a.getKey())) {
						pares.add(new String[] {m.id(), k, k.substring(0, k.lastIndexOf('=') + 1) + a.getValue()});
					}
				}
			}
		}
		for (String f : List.of("north", "east", "south", "west")) {
			pares.add(new String[] {"ruinas:caixa_militar", "facing=" + f + ",forma=0", "facing=" + f + ",forma=1"});
			pares.add(new String[] {"ruinas:banca_da_feira", "facing=" + f + ",forma=seca", "facing=" + f + ",forma=vazia"});
		}
		int conferidos = 0;
		int soUmLado = 0;
		int[][] pos = posicoes();
		for (String[] p : pares) {
			Map<String, List<Entrada>> l = listas(CAIXAS.get(p[0]));
			List<Entrada> fechado = l.get(p[1]);
			List<Entrada> aberto = l.get(p[2]);
			assertTrue(fechado != null && aberto != null, p[0] + ": o par de abrir sem a chave: " + p[1] + " -> " + p[2]);
			if (fechado.size() == 1 || aberto.size() == 1) {
				// a forma aberta sem a caixa desenhada (o carrinho de compras esvaziado: os pacotes saíram com o loot), ou o contrário
				soUmLado++;
				continue;
			}
			int trocas = 0;
			for (int[] q : pos) {
				trocas += visualDaCaixa(escolhido(fechado, q[0], q[1], q[2])).equals(visualDaCaixa(escolhido(aberto, q[0], q[1], q[2]))) ? 0 : 1;
			}
			assertEquals(0, trocas, p[0] + ": " + p[1] + " -> " + p[2] + ": a caixa troca de desgaste ao abrir em " + trocas + " posições");
			conferidos++;
		}
		System.out.printf(Locale.ROOT, "[medida] o abrir das caixas: %d pares conferidos em %d posições (nenhuma troca de desgaste); %d pares com a lista"
				+ " só de um lado (a forma aberta sem a caixa desenhada)%n", conferidos, AMOSTRA, soUmLado);
		assertTrue(conferidos >= 24, "poucos pares de abrir conferidos: " + conferidos);
	}

	/** Os elementos do modelo (o do mais perto na cadeia dos pais do nosso namespace). */
	static JsonArray elementos(String ref) throws IOException {
		String ns = ref.substring(0, ref.indexOf(':'));
		Path p = MODELOS.get(ns).resolve(ref.substring(ref.indexOf(':') + 1) + ".json");
		JsonObject o = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
		if (o.has("elements")) {
			return o.getAsJsonArray("elements");
		}
		String pai = o.has("parent") ? o.get("parent").getAsString() : "";
		return pai.contains(":") && MODELOS.containsKey(pai.substring(0, pai.indexOf(':'))) ? elementos(pai) : new JsonArray();
	}

	/** A caixa que envolve os elementos do modelo (o "from" e o "to"; o giro do elemento não muda entre os desgastes). */
	static double[] envelope(String ref) throws IOException {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (JsonElement e : elementos(ref)) {
			JsonArray de = e.getAsJsonObject().getAsJsonArray("from");
			JsonArray ate = e.getAsJsonObject().getAsJsonArray("to");
			for (int i = 0; i < 3; i++) {
				c[i] = Math.min(c[i], de.get(i).getAsDouble());
				c[i + 3] = Math.max(c[i + 3], ate.get(i).getAsDouble());
			}
		}
		return c;
	}

	/**
	 * A COLISÃO (a P3: o desgaste não baixa a peça). Nenhum modelo da lista passa da caixa do de antes (o 1º da lista, o reto) nem tem o topo
	 * mais baixo que ele: a colisão do bloco é a do móvel (a Mobilia.altura), e a peça não pode flutuar nem afundar.
	 */
	@Test
	void nenhumDesgasteMudaAColisao() throws IOException {
		int modelos = 0;
		for (Map.Entry<String, Path> c : CAIXAS.entrySet()) {
			Map<String, List<Entrada>> l = listas(c.getValue());
			Map<String, Boolean> vistos = new TreeMap<>();
			for (String k : comLista(l)) {
				List<Entrada> lista = l.get(k);
				String base = lista.get(0).modelo();
				assertEquals("inteiro", visualDaCaixa(base), c.getKey() + " " + k + ": o 1º da lista não é o de antes");
				double[] b = envelope(base);
				for (Entrada e : lista.subList(1, lista.size())) {
					if (vistos.put(e.modelo(), true) != null) {
						continue;
					}
					double[] d = envelope(e.modelo());
					for (int i = 0; i < 3; i++) {
						assertTrue(d[i] >= b[i] - 1e-3 && d[i + 3] <= b[i + 3] + 1e-3, c.getKey() + ": " + e.modelo() + " passa da caixa de " + base);
					}
					assertEquals(b[4], d[4], 1e-3, c.getKey() + ": " + e.modelo() + " tem o topo em " + d[4] + ", e o de antes em " + b[4]);
					modelos++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a colisão das caixas: %d modelos de desgaste dentro da caixa do de antes, com o mesmo topo%n", modelos);
		assertTrue(modelos > 500, "poucos modelos de desgaste: " + modelos);
	}
}
