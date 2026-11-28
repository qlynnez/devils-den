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

import org.junit.jupiter.api.Test;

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
			for (int[] q : pos) {
				String esc = escolhido(l, q[0], q[1], q[2]);
				porModelo.merge(esc, 1, Integer::sum);
				m.merge(visual.apply(esc), 1.0 / pos.length, Double::sum);
			}
			for (Entrada e : l) {
				if (!porModelo.containsKey(e.modelo())) {
					zeros.merge(chave, 1, Integer::sum);
				}
			}
			medido.put(chave, m);
			m.forEach((k, v) -> familia.merge(k, v / chaves.size(), Double::sum));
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

	@Test
	void oRelogioDeParedeMisturaAsFacesEAsFormas() throws IOException {
		Map<String, List<Entrada>> l = listas(DECORACAO.resolve("relogio_de_parede.json"));
		// as quatro facings sorteiam igual (a posição é a mesma; o y do blockstate só gira): a medida em duas
		Medida m = medir(l, List.of("estado=inteiro,facing=north", "estado=gasto,facing=north", "estado=inteiro,facing=east",
				"estado=gasto,facing=east"), MisturaDoClienteTest::visual);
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
		Medida vidro = medir(l, List.of("estado=inteiro,facing=north,variante=0", "estado=gasto,facing=north,variante=0",
				"estado=inteiro,facing=north,variante=2", "estado=gasto,facing=north,variante=3"), MisturaDoClienteTest::visual);
		conferir("o relógio de ponto (o de vidro)", vidro, 0.04);
		Medida caido = medir(l, List.of("estado=inteiro,facing=north,variante=10", "estado=gasto,facing=north,variante=11"),
				MisturaDoClienteTest::visual);
		conferir("o relógio de ponto (o caído)", caido, 0.04);
		// o sem vidro (4 e 5) e o arrancado (6 e 7) ficam: uma entrada só
		for (int v : new int[] {4, 5, 6, 7}) {
			assertEquals(1, l.get("estado=gasto,facing=north,variante=" + v).size(), "a variante " + v + " do ponto ganhou lista");
		}
	}

	@Test
	void oRelogioDasRuinasMisturaAsFaces() throws IOException {
		Map<String, List<Entrada>> l = listas(RUINAS.resolve("relogio.json"));
		Medida m = medir(l, List.of("facing=north,hora=0", "facing=north,hora=1", "facing=east,hora=2", "facing=south,hora=3"),
				MisturaDoClienteTest::visual);
		conferir("o relógio das Ruínas", m, 0.04);
	}
}
