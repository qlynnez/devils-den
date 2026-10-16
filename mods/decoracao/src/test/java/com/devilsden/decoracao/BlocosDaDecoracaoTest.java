package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

/**
 * Todo móvel (Mobilia) tem o blockstate com os três estados nas quatro facings, o modelo inteiro, o gasto (e o tombado, se tomba), o modelo
 * de item, o loot do bloco, a tag de uma ferramenta e o nome nos dois idiomas: o móvel novo no enum sem os JSON do lab/gera_decoracao.py
 * reprova aqui, e não no cubo roxo do jogo.
 */
class BlocosDaDecoracaoTest {
	private static final Path RECURSOS = Path.of("src/main/resources");
	private static final Path ASSETS = RECURSOS.resolve("assets/devilsden_decoracao");

	@Test
	void todoMovelTemOsArquivos() throws IOException {
		String ptBr = Files.readString(ASSETS.resolve("lang/pt_br.json"), StandardCharsets.UTF_8);
		String enUs = Files.readString(ASSETS.resolve("lang/en_us.json"), StandardCharsets.UTF_8);
		String machado = Files.readString(RECURSOS.resolve("data/minecraft/tags/blocks/mineable/axe.json"), StandardCharsets.UTF_8);
		String tags = Files.readString(RECURSOS.resolve("data/minecraft/tags/blocks/mineable/pickaxe.json"), StandardCharsets.UTF_8) + machado;
		for (Mobilia m : Mobilia.values()) {
			String id = m.id();
			Path bs = ASSETS.resolve("blockstates/" + id + ".json");
			assertTrue(Files.exists(bs), id + ": sem blockstate");
			String estados = Files.readString(bs, StandardCharsets.UTF_8);
			for (String e : new String[] {"inteiro", "gasto", "tombado"}) {
				for (String f : new String[] {"north", "east", "south", "west"}) {
					assertTrue(estados.contains("\"estado=" + e + ",facing=" + f), id + ": falta o estado " + e + " " + f);
				}
			}
			String modelo = m.duplo() ? id + "_cabeceira" : id;
			assertTrue(Files.exists(ASSETS.resolve("models/block/" + modelo + ".json")), id + ": sem o modelo");
			assertTrue(Files.exists(ASSETS.resolve("models/block/" + modelo + "_gasto.json")), id + ": sem o modelo gasto");
			if (m.duplo()) {
				assertTrue(Files.exists(ASSETS.resolve("models/block/" + id + "_pes.json")), id + ": duplo sem os pés");
				assertTrue(estados.contains(",parte=pes\""), id + ": duplo sem a parte dos pés no blockstate");
			}
			if (m.tomba) {
				assertTrue(Files.exists(ASSETS.resolve("models/block/" + id + "_tombado.json")), id + ": tomba sem o modelo tombado");
			}
			assertTrue(Files.exists(ASSETS.resolve("models/item/" + id + ".json")), id + ": sem o modelo de item");
			assertTrue(Files.exists(RECURSOS.resolve("data/devilsden_decoracao/loot_tables/blocks/" + id + ".json")), id + ": sem o loot");
			assertTrue(tags.contains("\"devilsden_decoracao:" + id + "\""), id + ": sem a tag da ferramenta");
			// o de madeira (o som e a dureza do Java) é o do machado (a tag do lab/gera_decoracao.py)
			assertTrue(m.madeira() == machado.contains("\"devilsden_decoracao:" + id + "\""), id + ": a madeira do Java e a tag do machado divergem");
			assertTrue(ptBr.contains("\"block.devilsden_decoracao." + id + "\"") && enUs.contains("\"block.devilsden_decoracao." + id + "\""),
					id + ": sem o nome");
		}
	}
}
