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

	/**
	 * O FORMATO acompanha o modelo (a 4ª leva, 16/10/2026: o guarda-roupa, a geladeira e o manequim seguravam só 1 bloco): o móvel cujo
	 * modelo passa de 20 px tem a altura (a colisão) até 2 px do topo dele. Ficam de fora a bancada de ferramentas e a do espelho (o painel
	 * e o espelho na parede, em cima do tampo) e os sem colisão (o quadro, a cortina).
	 */
	@Test
	void osAltosSeguramAteOTopoDoModelo() throws IOException {
		java.util.regex.Pattern ate = java.util.regex.Pattern.compile("\"to\":\\s*\\[\\s*[-0-9.]+,\\s*([-0-9.]+),");
		java.util.Set<Mobilia> fora = java.util.Set.of(Mobilia.BANCADA_DE_FERRAMENTAS, Mobilia.BANCADA_COM_ESPELHO);
		int altos = 0;
		for (Mobilia m : Mobilia.values()) {
			if (m.duplo() || m.semColisao() || fora.contains(m)) {
				continue;
			}
			String modelo = Files.readString(ASSETS.resolve("models/block/" + m.id() + ".json"), StandardCharsets.UTF_8);
			double topo = 0;
			java.util.regex.Matcher k = ate.matcher(modelo);
			while (k.find()) {
				topo = Math.max(topo, Double.parseDouble(k.group(1)));
			}
			if (topo > 20) {
				altos++;
				assertTrue(m.altura >= topo - 2, m + ": o modelo vai a " + topo + " px e o formato só a " + m.altura);
			}
		}
		assertTrue(altos >= 8, "poucos altos: " + altos);
	}

	/**
	 * O que passa de 1 bloco pede o bloco de CIMA livre no mundo (a revisão da 4ª leva, 16/10/2026: o Mobiliar só põe o alto onde o bloco
	 * de cima tem ar, senão ele atravessava o teto baixo): todo modelo que passa de 20 px é precisaDoDeCima (ou vai no bloco de cima, o
	 * quadro); e o quadro cabe no bloco dele (de 0 a 16), na altura da parede.
	 */
	@Test
	void oQuePassaDeUmBlocoPedeOBlocoDeCima() throws IOException {
		java.util.regex.Pattern de = java.util.regex.Pattern.compile("\"from\":\\s*\\[\\s*[-0-9.]+,\\s*([-0-9.]+),");
		java.util.regex.Pattern ate = java.util.regex.Pattern.compile("\"to\":\\s*\\[\\s*[-0-9.]+,\\s*([-0-9.]+),");
		for (Mobilia m : Mobilia.values()) {
			if (m.duplo()) {
				continue;
			}
			String modelo = Files.readString(ASSETS.resolve("models/block/" + m.id() + ".json"), StandardCharsets.UTF_8);
			double topo = -99;
			double base = 99;
			java.util.regex.Matcher k = ate.matcher(modelo);
			while (k.find()) {
				topo = Math.max(topo, Double.parseDouble(k.group(1)));
			}
			java.util.regex.Matcher b = de.matcher(modelo);
			while (b.find()) {
				base = Math.min(base, Double.parseDouble(b.group(1)));
			}
			if (topo > 20) {
				assertTrue(m.precisaDoDeCima(), m + ": o modelo vai a " + topo + " px e o Mobiliar não confere o bloco de cima");
			}
			if (m.noBlocoDeCima()) {
				assertTrue(base >= 0 && topo <= 16, m + ": vai no bloco de cima e o modelo sai do bloco (" + base + " a " + topo + ")");
			}
		}
	}
}
