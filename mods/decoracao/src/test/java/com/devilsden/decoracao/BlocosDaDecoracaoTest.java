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
			// a parte 3 (a 1D, 18/10/2026): o aberto e o quebrado em todo móvel (o desenhado, ou o inteiro e o gasto)
			for (String e : new String[] {"inteiro", "gasto", "tombado", "aberto", "quebrado"}) {
				for (String f : new String[] {"north", "east", "south", "west"}) {
					assertTrue(estados.contains("\"estado=" + e + ",facing=" + f), id + ": falta o estado " + e + " " + f);
				}
			}
			String modelo = m.duplo() ? id + "_cabeceira" : id;
			assertTrue(Files.exists(ASSETS.resolve("models/block/" + modelo + ".json")), id + ": sem o modelo");
			assertTrue(Files.exists(ASSETS.resolve("models/block/" + modelo + "_gasto.json")), id + ": sem o modelo gasto");
			if (m.duplo()) {
				assertTrue(Files.exists(ASSETS.resolve("models/block/" + id + "_pes.json")), id + ": duplo sem os pés");
				// a base 6 (a 2A): o de dois blocos com a variante tem a chave depois da parte
				assertTrue(estados.contains(",parte=pes\"") || estados.contains(",parte=pes,variante=0\""), id + ": duplo sem a parte dos pés no blockstate");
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
	 * As VARIANTES desenhadas (a parte 2, 17/10/2026; o BlocoMovelComVariante): o blockstate tem a chave "variante" de 0 a 5 em cada estado
	 * e cada facing, e cada variante que o móvel tem (Mobilia.variantes) tem o modelo inteiro e o gasto (e o tombado, se tomba).
	 */
	@Test
	void asVariantesTemOsModelos() throws IOException {
		int comVariante = 0;
		for (Mobilia m : Mobilia.values()) {
			if (m.variantes() <= 1) {
				continue;
			}
			comVariante++;
			String estados = Files.readString(ASSETS.resolve("blockstates/" + m.id() + ".json"), StandardCharsets.UTF_8);
			for (int v = 0; v <= com.devilsden.decoracao.bloco.BlocoMovelComVariante.MAXIMO; v++) {
				assertTrue(estados.contains(",variante=" + v + "\""), m + ": falta a variante " + v + " no blockstate");
			}
			for (int v = 1; v < m.variantes(); v++) {
				// a base 6 (a 2A): no de dois blocos, cada variante tem as duas partes (a cabeceira e os pés)
				String nome = m.duplo() ? m.id() + "_cabeceira_v" + v : m.id() + "_v" + v;
				assertTrue(!m.duplo() || Files.exists(ASSETS.resolve("models/block/" + m.id() + "_pes_v" + v + ".json")), m + ": sem os pés da variante " + v);
				assertTrue(Files.exists(ASSETS.resolve("models/block/" + nome + ".json")), m + ": sem o modelo da variante " + v);
				assertTrue(Files.exists(ASSETS.resolve("models/block/" + nome + "_gasto.json")), m + ": sem o gasto da variante " + v);
				assertTrue(!m.tomba || Files.exists(ASSETS.resolve("models/block/" + nome + "_tombado.json")), m + ": sem o tombado da variante " + v);
				assertTrue(estados.contains("block/" + nome + "\""), m + ": o blockstate não usa a variante " + v);
			}
		}
		// a parte 3 (o commit de reserva da onda 1 da decoração parte 3, 18/10/2026): ">= 4", para as fichas das frentes não disputarem esta linha
		assertTrue(comVariante >= 4, "a parte 2 tem 4 móveis com variante (a mesa, a giratória, o balcão, a mesa de bar): " + comVariante);
	}

	/**
	 * Os ESTADOS NOVOS da parte 3 (a 1D, 18/10/2026): todo móvel que abre (Mobilia.abre) tem o modelo do aberto no blockstate (o armário de
	 * armas é da 1F: até o desenho dela, o aberto é o fechado) e todo que quebra (Mobilia.quebra), o do quebrado (o de dois blocos, nas duas
	 * partes); os outros usam o inteiro no aberto e o gasto no quebrado (nenhum modelo "_aberto" nem "_quebrado" fora da lista).
	 */
	@Test
	void osEstadosAbertoEQuebradoTemOsModelos() throws IOException {
		int abrem = 0;
		int quebram = 0;
		for (Mobilia m : Mobilia.values()) {
			String estados = Files.readString(ASSETS.resolve("blockstates/" + m.id() + ".json"), StandardCharsets.UTF_8);
			boolean aberto = estados.contains("block/" + m.id() + "_aberto\"");
			boolean quebrado = estados.contains("_quebrado\"");
			if (m.abre() && m != Mobilia.ARMARIO_DE_ARMAS) {
				abrem++;
				assertTrue(aberto && Files.exists(ASSETS.resolve("models/block/" + m.id() + "_aberto.json")), m + ": abre e não tem o modelo do aberto");
			} else if (m != Mobilia.ARMARIO_DE_ARMAS) {
				assertTrue(!aberto, m + ": não abre e tem o modelo do aberto");
			}
			if (m.quebra()) {
				quebram++;
				for (String parte : m.duplo() ? new String[] {"_cabeceira", "_pes"} : new String[] {""}) {
					assertTrue(Files.exists(ASSETS.resolve("models/block/" + m.id() + parte + "_quebrado.json")), m + parte + ": quebra e não tem o modelo");
					assertTrue(estados.contains("block/" + m.id() + parte + "_quebrado\""), m + parte + ": o blockstate não usa o quebrado");
				}
			} else {
				assertTrue(!quebrado, m + ": não quebra e tem o modelo do quebrado");
			}
		}
		// a onda 2 (a 2S, 30/10/2026): mais o baú de pé de cama (o arrombado) e a mesa cirúrgica (o braço caído), que quebram
		assertTrue(abrem >= 11 && quebram == 11 + 2, "os da lista da 1D e da 2S: " + abrem + " abrem, " + quebram + " quebram");
	}

	/**
	 * O que PASSA DO BLOCO (a parte 2: o extintor, o espelho e o varal não vão em cima): todo móvel cujo modelo, em qualquer variante ou
	 * desenho do blockstate, passa de 16 px é Mobilia.passaDoBloco; e os de parede cabem no bloco deles (de 0 a 16).
	 */
	@Test
	void oQuePassaDoBlocoEstaNaLista() throws IOException {
		java.util.regex.Pattern modelo = java.util.regex.Pattern.compile("\"devilsden_decoracao:block/([a-z0-9_]+)\"");
		for (Mobilia m : Mobilia.values()) {
			String estados = Files.readString(ASSETS.resolve("blockstates/" + m.id() + ".json"), StandardCharsets.UTF_8);
			java.util.regex.Matcher k = modelo.matcher(estados);
			double topo = 0;
			double base = 99;
			while (k.find()) {
				double[] t = alturas(k.group(1));
				topo = Math.max(topo, t[1]);
				base = Math.min(base, t[0]);
			}
			if (topo > 16.0001) {
				assertTrue(m.passaDoBloco(), m + ": o modelo vai a " + topo + " px e o Mobilia.passaDoBloco não sabe");
			}
			if (m.naParede()) {
				assertTrue(base >= 0 && topo <= 16, m + ": o de parede sai do bloco dele (" + base + " a " + topo + ")");
			}
		}
	}

	/** O menor "from" e o maior "to" em y do modelo (seguindo o pai, quando o modelo só troca as texturas). */
	private static double[] alturas(String nome) throws IOException {
		String json = Files.readString(ASSETS.resolve("models/block/" + nome + ".json"), StandardCharsets.UTF_8);
		java.util.regex.Matcher de = java.util.regex.Pattern.compile("\"from\":\\s*\\[\\s*[-0-9.]+,\\s*([-0-9.]+),").matcher(json);
		java.util.regex.Matcher ate = java.util.regex.Pattern.compile("\"to\":\\s*\\[\\s*[-0-9.]+,\\s*([-0-9.]+),").matcher(json);
		double base = 99;
		double topo = -99;
		boolean achou = false;
		while (de.find()) {
			base = Math.min(base, Double.parseDouble(de.group(1)));
			achou = true;
		}
		while (ate.find()) {
			topo = Math.max(topo, Double.parseDouble(ate.group(1)));
		}
		if (!achou) {
			java.util.regex.Matcher pai = java.util.regex.Pattern.compile("\"parent\":\\s*\"devilsden_decoracao:block/([a-z0-9_]+)\"").matcher(json);
			if (pai.find()) {
				return alturas(pai.group(1));
			}
			return new double[] {0, 0};
		}
		return new double[] {base, topo};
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
