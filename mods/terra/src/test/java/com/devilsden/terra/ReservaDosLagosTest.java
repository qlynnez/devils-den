package com.devilsden.terra;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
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
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.util.RandomSource;

/**
 * A RESERVA DOS LAGOS DA ROTA NOVA (a B4, 28/11/2026): a lista TerrenoReservado.RESERVAS_DA_ROTA_NOVA, o filtro ForaDaReserva e os lugares
 * dos lagos que o lab/gera_terra.py escreve. A prova de que o mundo de hoje fica igual com a lista vazia é o ANTES e o DEPOIS da rodada da B4
 * (o doc 06); aqui, as peças: a caixa inteira do lago, a lista vazia que não barra, a reserva que barra, as cópias dos lugares do jogo no
 * MESMO lugar das listas dos biomas (o índice no passo dá a semente da feature) e o filtro no fim de todo lugar de lago.
 */
class ReservaDosLagosTest {
	static final Path MUNDO = Path.of("src/main/resources/data/devilsden_terra/worldgen");
	/** Os lugares de lago e a caixa de cada um, como o lab/gera_terra.py escreve (o LAGOS_DO_JOGO e os nossos). */
	static final Map<String, int[]> LAGOS = Map.of(
			"lago_de_lava_da_superficie", new int[] {0, 0, 15, 15},
			"lago_de_lava_subterraneo", new int[] {0, 0, 15, 15},
			"fonte_de_lava", new int[] {-8, -8, 8, 8},
			"lago_contaminado_floresta", new int[] {0, 0, 15, 15},
			"lago_radioativo_floresta", new int[] {0, 0, 15, 15},
			"lago_magma_radioativo_ermo", new int[] {0, 0, 15, 15},
			"lago_magma_radioativo_vulcao", new int[] {0, 0, 15, 15},
			"lago_lava_vulcao", new int[] {0, 0, 15, 15});

	@Test
	void aListaVaziaNaoBarraEAReservaBarraACaixaInteira() {
		assertTrue(TerrenoReservado.RESERVAS_DA_ROTA_NOVA.isEmpty(), "a lista da rota nova nasce vazia (só a 8.4a e a 9.1 se inscrevem, com a chave)");
		assertFalse(TerrenoReservado.reservadoNaRotaNova(null, -100, -100, 100, 100));
		// uma reserva de mentira: o quadrado [0, 99] × [0, 99]
		TerrenoReservado.Reserva quadrado = (level, x0, z0, x1, z1) -> x1 >= 0 && x0 <= 99 && z1 >= 0 && z0 <= 99;
		TerrenoReservado.RESERVAS_DA_ROTA_NOVA.add(quadrado);
		try {
			// a caixa do lago na origem (-15, -15), de 0 a 15 (o ForaDaReserva do JSON; criar um aqui pede o Bootstrap do jogo), encosta no
			// canto (0, 0): o lago inteiro some, nunca meio; na origem (-16, -16), não encosta
			assertTrue(TerrenoReservado.reservadoNaRotaNova(null, -15, -15, -15 + 15, -15 + 15));
			assertFalse(TerrenoReservado.reservadoNaRotaNova(null, -16, -16, -16 + 15, -16 + 15));
			// as reservas de hoje (a cratera, o espinho) não leem a lista da rota nova
			assertFalse(TerrenoReservado.reservado(null, 10, 10, 20, 20), "a lista de hoje não muda");
		} finally {
			TerrenoReservado.RESERVAS_DA_ROTA_NOVA.remove(quadrado);
		}
	}

	/**
	 * A decisão do filtro (o TerrenoReservado.lagoForaDaReserva, a mesma que o ForaDaReserva.shouldPlace chama), com a caixa de cada lugar
	 * lida do JSON: o lago cuja caixa encosta na reserva some inteiro, o do lado nasce, a lista vazia deixa todos, e o sorteio que o jogo
	 * passa ao filtro sai intocado (o lugar do lago segue com o mesmo sorteio).
	 */
	@Test
	void aDecisaoDoFiltroComAsCaixasDoJsonENenhumSorteioGasto() throws IOException {
		TerrenoReservado.Reserva quadrado = (level, x0, z0, x1, z1) -> x1 >= 0 && x0 <= 99 && z1 >= 0 && z0 <= 99;
		RandomSource sorte = RandomSource.create(20261003L);
		for (String lugar : LAGOS.keySet()) {
			int[] c = caixaDoJson(lugar);
			// o ponto em que a borda leste da caixa encosta na reserva (x + x1 = 0), e o ponto um bloco a oeste (x + x1 = −1)
			int encosta = -c[2];
			int fora = -c[2] - 1;
			assertTrue(TerrenoReservado.lagoForaDaReserva(null, sorte, encosta, 50, c[0], c[1], c[2], c[3]), "a lista vazia barrou " + lugar);
			TerrenoReservado.RESERVAS_DA_ROTA_NOVA.add(quadrado);
			try {
				assertFalse(TerrenoReservado.lagoForaDaReserva(null, sorte, encosta, 50, c[0], c[1], c[2], c[3]), "a caixa encosta: " + lugar);
				assertTrue(TerrenoReservado.lagoForaDaReserva(null, sorte, fora, 50, c[0], c[1], c[2], c[3]), "a caixa não encosta: " + lugar);
				// a caixa inteira: o canto de baixo (z + z1 = 0) encosta, um bloco acima não
				assertFalse(TerrenoReservado.lagoForaDaReserva(null, sorte, 50, -c[3], c[0], c[1], c[2], c[3]), "o canto de cima: " + lugar);
				assertTrue(TerrenoReservado.lagoForaDaReserva(null, sorte, 50, -c[3] - 1, c[0], c[1], c[2], c[3]), "acima da caixa: " + lugar);
			} finally {
				TerrenoReservado.RESERVAS_DA_ROTA_NOVA.remove(quadrado);
			}
		}
		assertEquals(RandomSource.create(20261003L).nextLong(), sorte.nextLong(), "o filtro gastou o sorteio do lugar");
	}

	static int[] caixaDoJson(String lugar) throws IOException {
		JsonArray passos = ler(MUNDO.resolve("placed_feature/" + lugar + ".json")).getAsJsonArray("placement");
		JsonObject f = passos.get(passos.size() - 1).getAsJsonObject();
		return new int[] {f.get("x0").getAsInt(), f.get("z0").getAsInt(), f.get("x1").getAsInt(), f.get("z1").getAsInt()};
	}

	@Test
	void todoLugarDeLagoTemOFiltroNoFim() throws IOException {
		for (Map.Entry<String, int[]> e : LAGOS.entrySet()) {
			JsonObject lugar = ler(MUNDO.resolve("placed_feature/" + e.getKey() + ".json"));
			JsonArray passos = lugar.getAsJsonArray("placement");
			JsonObject ultimo = passos.get(passos.size() - 1).getAsJsonObject();
			assertEquals("devilsden_terra:fora_da_reserva", ultimo.get("type").getAsString(), e.getKey());
			int[] caixa = {ultimo.get("x0").getAsInt(), ultimo.get("z0").getAsInt(), ultimo.get("x1").getAsInt(), ultimo.get("z1").getAsInt()};
			assertArrayEquals(e.getValue(), caixa, e.getKey());
			for (int i = 0; i < passos.size() - 1; i++) {
				assertFalse(passos.get(i).toString().contains("fora_da_reserva"), "o filtro só no fim: " + e.getKey());
			}
		}
		// nenhum outro lugar com lago de fora do filtro: todo placed_feature cuja feature é um lago está na lista
		try (Stream<Path> l = Files.list(MUNDO.resolve("placed_feature"))) {
			for (Path p : l.toList()) {
				String feature = ler(p).get("feature").getAsString();
				boolean lago = feature.contains("lake") || feature.contains("lago") || feature.contains("spring");
				String nome = p.getFileName().toString().replace(".json", "");
				assertEquals(lago, LAGOS.containsKey(nome), "o lugar " + nome + " (a feature " + feature + ")");
			}
		}
	}

	@Test
	void osBiomasUsamAsCopiasNoMesmoLugar() throws IOException {
		List<String> biomas = List.of("ermo_de_pedra", "deserto_queimado", "terras_vulcanicas", "leito_seco", "floresta_morta");
		for (String b : biomas) {
			JsonArray passos = ler(MUNDO.resolve("biome/" + b + ".json")).getAsJsonArray("features");
			assertEquals(11, passos.size(), b);
			String texto = passos.toString();
			assertFalse(texto.contains("minecraft:lake_lava") || texto.contains("minecraft:spring_lava"), "um lugar de lago do jogo sobrou em " + b);
			// o 1º do passo 1 (LAKES) era o lake_lava_underground; o passo 8 (FLUID_SPRINGS) era só o spring_lava
			assertEquals("devilsden_terra:lago_de_lava_subterraneo", passos.get(1).getAsJsonArray().get(0).getAsString(), b);
			JsonArray fontes = passos.get(8).getAsJsonArray();
			assertEquals(1, fontes.size(), b);
			assertEquals("devilsden_terra:fonte_de_lava", fontes.get(0).getAsString(), b);
		}
		List<String> lagosDoErmo = new ArrayList<>();
		for (JsonElement e : ler(MUNDO.resolve("biome/ermo_de_pedra.json")).getAsJsonArray("features").get(1).getAsJsonArray()) {
			lagosDoErmo.add(e.getAsString());
		}
		assertEquals(List.of("devilsden_terra:lago_de_lava_subterraneo", "devilsden_terra:lago_de_lava_da_superficie",
				"devilsden_terra:lago_magma_radioativo_ermo"), lagosDoErmo, "o lago da superfície no lugar do lake_lava_surface");
	}

	static JsonObject ler(Path p) throws IOException {
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}
}
