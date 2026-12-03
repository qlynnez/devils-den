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
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A obsidiana dos bosses nos dados (o Topo do Nether, etapa 5, 03/12/2026; a especificação 05-etapa5, 2.2, 7 e 8.1):
 * <ul>
 * <li>os arquivos do bloco existem (o blockstate, os 2 modelos, a textura, os nomes, a tabela do próprio bloco, a tag mineable/pickaxe);</li>
 * <li>NENHUMA tabela de loot dos mods dá o bloco, fora a do próprio bloco: hoje a única fonte é o /give dos testes (os bosses vêm depois; o
 * desenho da tabela de cada boss é da etapa dos bosses, a correção do crítico);</li>
 * <li>os mixins da etapa: entram o da moldura, o do fogo, o do piglin zumbi, o da vitória, o acessor e o do dedicado; sai o NetherDesligado.</li>
 * </ul>
 */
class ObsidianaDosBossesNosDadosTest {
	private static final Path RECURSOS = Path.of("src/main/resources");
	private static final Path MODS = Path.of("..");
	private static final String ID = "obsidiana_dos_bosses";

	private static JsonObject ler(Path p) throws IOException {
		assertTrue(Files.exists(p), "falta " + p);
		return JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
	}

	@Test
	void osArquivosDoBlocoExistem() throws IOException {
		Path a = RECURSOS.resolve("assets/devilsden_terra");
		assertTrue(ler(a.resolve("blockstates/" + ID + ".json")).getAsJsonObject("variants").get("").getAsJsonArray().size() == 4);
		assertEquals("devilsden_terra:block/" + ID,
				ler(a.resolve("models/block/" + ID + ".json")).getAsJsonObject("textures").get("all").getAsString());
		assertEquals("devilsden_terra:block/" + ID, ler(a.resolve("models/item/" + ID + ".json")).get("parent").getAsString());
		assertTrue(Files.exists(a.resolve("textures/block/" + ID + ".png")));
		assertEquals("Obsidiana dos Bosses", ler(a.resolve("lang/pt_br.json")).get("block.devilsden_terra." + ID).getAsString());
		assertTrue(ler(a.resolve("lang/en_us.json")).has("block.devilsden_terra." + ID));
		for (String chave : List.of("titulo", "subtitulo", "dia", "continuar")) {
			assertTrue(ler(a.resolve("lang/pt_br.json")).has("devilsden_terra.vitoria." + chave), chave);
			assertTrue(ler(a.resolve("lang/en_us.json")).has("devilsden_terra.vitoria." + chave), chave);
		}
		JsonObject tabela = ler(RECURSOS.resolve("data/devilsden_terra/loot_tables/blocks/" + ID + ".json"));
		JsonArray pools = tabela.getAsJsonArray("pools");
		assertEquals(1, pools.size());
		assertEquals("devilsden_terra:" + ID, pools.get(0).getAsJsonObject().getAsJsonArray("entries").get(0).getAsJsonObject().get("name")
				.getAsString());
		JsonArray picareta = ler(RECURSOS.resolve("data/minecraft/tags/blocks/mineable/pickaxe.json")).getAsJsonArray("values");
		assertTrue(picareta.toString().contains("devilsden_terra:" + ID), "o bloco fora da tag da picareta");
		assertFalse(Files.exists(RECURSOS.resolve("data/minecraft/tags/blocks/needs_diamond_tool.json"))
				&& Files.readString(RECURSOS.resolve("data/minecraft/tags/blocks/needs_diamond_tool.json")).contains(ID),
				"a picareta de diamante não existe no jogo hoje (a decisão 4)");
	}

	@Test
	void nenhumLootDaOBlocoForaODoProprioBloco() throws IOException {
		List<Path> achados = new ArrayList<>();
		List<Path> pastas = new ArrayList<>();
		try (Stream<Path> mods = Files.list(MODS)) {
			mods.map(m -> m.resolve("src/main/resources/data")).filter(Files::isDirectory).forEach(pastas::add);
		}
		assertTrue(pastas.size() >= 5, "os mods não foram achados: " + pastas);
		for (Path dados : pastas) {
			try (Stream<Path> todos = Files.walk(dados)) {
				todos.filter(p -> p.toString().replace('\\', '/').contains("/loot_tables/") && p.toString().endsWith(".json")).forEach(p -> {
					try {
						if (Files.readString(p, StandardCharsets.UTF_8).contains(ID)) {
							achados.add(p);
						}
					} catch (IOException e) {
						throw new RuntimeException(e);
					}
				});
			}
		}
		assertEquals(1, achados.size(), "o bloco nas tabelas: " + achados);
		assertTrue(achados.get(0).toString().replace('\\', '/').endsWith("terra/src/main/resources/data/devilsden_terra/loot_tables/blocks/" + ID
				+ ".json"), "a única tabela é a do próprio bloco: " + achados);
	}

	@Test
	void osMixinsDaEtapa() throws IOException {
		JsonArray mixins = ler(RECURSOS.resolve("devilsden_terra.mixins.json")).getAsJsonArray("mixins");
		List<String> nomes = new ArrayList<>();
		mixins.forEach(e -> nomes.add(e.getAsString()));
		for (String m : List.of("PortalDosBossesMixin", "PortalPeloFogoMixin", "PortalSemPiglinZumbiMixin", "PortalDaVitoriaMixin",
				"JogadorMudandoDeDimensaoAcessor", "DedicadoSemNetherMixin", "ServidorSemNetherMixin")) {
			assertTrue(nomes.contains(m), "falta o " + m);
		}
		assertFalse(nomes.contains("NetherDesligadoMixin"), "o NetherDesligadoMixin voltou");
	}
}
