package com.devilsden.decoracao;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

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
	 * desenho do blockstate, passa de 16 px é Mobilia.passaDoBloco; e os de parede cabem no bloco deles (de 0 a 16). Desde a B4 dos ajustes
	 * da Alpha (22/11/2026), pela CAIXA REAL (o giro dos elementos: o teste de antes lia só o "to" em y e não viu o carrinho de compras v5,
	 * 2,45 px acima). A exceção declarada: o carrinho de compras (a variante 5 vem no pós-passe da 4D, DEPOIS do de parede da parte 2, que só
	 * via a 0; pôr o carrinho no passaDoBloco mudaria cômodos sem briga): o passe final da B4 (Interiores.nadaDentroDeNada) tira o de parede
	 * em cima dele.
	 */
	@Test
	void oQuePassaDoBlocoEstaNaLista() throws IOException {
		java.util.Set<Mobilia> doPasseFinal = java.util.Set.of(Mobilia.CARRINHO_DE_COMPRAS);
		// os de parede que descem para o bloco do piso pelo giro (o teste de antes não via): o quadro da investigação torto (as variantes 3 e
		// 5, até 5,1 px) e o espelho falso caído (a 12, 3,5 px); o passe final da B4 tira o de parede que entra no móvel de baixo
		java.util.Set<Mobilia> descemPeloGiro = java.util.Set.of(Mobilia.QUADRO_DE_INVESTIGACAO, Mobilia.ESPELHO_FALSO);
		Map<String, Map<String, List<double[]>>> tabela = tabelaDosJson();
		int vistoODoCarrinho = 0;
		for (Mobilia m : Mobilia.values()) {
			double topo = 0;
			double base = 99;
			for (List<double[]> geo : tabela.get(m.id()).values()) {
				for (double[] c : geo) {
					// a caixa sem a máscara (o último número)
					double[] mm = minMax(java.util.Arrays.copyOf(c, c.length - 1));
					topo = Math.max(topo, mm[4]);
					base = Math.min(base, mm[1]);
				}
			}
			if (topo > 16.05) {
				if (doPasseFinal.contains(m)) {
					vistoODoCarrinho++;
				} else {
					assertTrue(m.passaDoBloco(), m + ": o modelo vai a " + topo + " px e o Mobilia.passaDoBloco não sabe");
				}
			}
			if (m.naParede()) {
				assertTrue((base >= -0.05 || descemPeloGiro.contains(m) && base >= -5.2) && topo <= 16.05, m + ": o de parede sai do bloco dele (" + base + " a "
						+ topo + ")");
			}
		}
		assertTrue(vistoODoCarrinho == 1, "a conta com o giro não viu o carrinho de compras v5 (2,45 px acima)");
	}

	/** Os nomes dos móveis do conjunto (o id). */
	private static java.util.Set<String> nomes(java.util.Set<Mobilia> ms) {
		java.util.Set<String> l = new java.util.TreeSet<>();
		for (Mobilia m : ms) {
			l.add(m.id());
		}
		return l;
	}

	/** O trecho do texto entre o começo dado e o fim seguinte. */
	private static String trecho(String texto, String de, String ate) {
		int i = texto.indexOf(de);
		assertTrue(i >= 0, "o lab sem o " + de);
		return texto.substring(i + de.length(), texto.indexOf(ate, i + de.length()));
	}

	/** Os nomes entre aspas do conjunto do lab. */
	private static java.util.Set<String> conjunto(String texto, String de, String ate) {
		java.util.Set<String> l = new java.util.TreeSet<>();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"([a-z_]+)\"").matcher(trecho(texto, de, ate));
		while (m.find()) {
			l.add(m.group(1));
		}
		return l;
	}

	/**
	 * As DUAS CÓPIAS das exceções da B4 (a revisão da junção 30, 22/11/2026): o EMENDAM, o FORA_DA_REGRA e os COMPOSTOS (com o teto) do
	 * lab/caixas_reais.py (a recontagem num save) são os do CaixasDaMobilia. A camada é a mesma conta nas duas (só pelo desenho).
	 */
	@Test
	void asExcecoesDoLabSaoAsDoJava() throws IOException {
		String lab = Files.readString(Path.of("../../lab/caixas_reais.py"), StandardCharsets.UTF_8).replace("\r\n", "\n"); // o git do Windows (autocrlf) põe CRLF
		org.junit.jupiter.api.Assertions.assertEquals(nomes(CaixasDaMobilia.EMENDAM), conjunto(lab, "EMENDAM = {", "}"), "o EMENDAM do lab");
		org.junit.jupiter.api.Assertions.assertEquals(nomes(CaixasDaMobilia.FORA_DA_REGRA), conjunto(lab, "FORA_DA_REGRA = {", "}"),
				"o FORA_DA_REGRA do lab");
		java.util.Set<String> doJava = new java.util.TreeSet<>();
		for (CaixasDaMobilia.Composto c : CaixasDaMobilia.COMPOSTOS) {
			doJava.add(c.a().id() + "," + c.b().id() + "," + c.teto());
		}
		java.util.Set<String> py = new java.util.TreeSet<>();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\(\"([a-z_]+)\", \"([a-z_]+)\", ([0-9.]+)\\)")
				.matcher(trecho(lab, "COMPOSTOS = [", "]\n"));
		while (m.find()) {
			py.add(m.group(1) + "," + m.group(2) + "," + Double.parseDouble(m.group(3)));
		}
		org.junit.jupiter.api.Assertions.assertEquals(doJava, py, "os COMPOSTOS do lab");
		assertTrue(doJava.size() == 5 && CaixasDaMobilia.EMENDAM.size() > 10, "as listas da B4 vazias");
	}

	// ======================================================================= a tabela das caixas reais (a B4 dos ajustes da Alpha, 22/11/2026)

	/** A TOLERÂNCIA da tabela (a do lab/caixas_reais.py e do CaixasDaMobilia). */
	private static final double TOL = 0.05;

	/** O giro à mão direita em volta do eixo (o FaceBakery: de i = eixo + 1 para j = eixo + 2), graus. */
	private static double[] gira(double[] v, int eixo, double graus) {
		double a = Math.toRadians(graus);
		int i = (eixo + 1) % 3;
		int j = (eixo + 2) % 3;
		double[] p = v.clone();
		p[i] = v[i] * Math.cos(a) - v[j] * Math.sin(a);
		p[j] = v[i] * Math.sin(a) + v[j] * Math.cos(a);
		return p;
	}

	/** O giro do blockstate (primeiro o x, depois o y, negativos: o rotationYXZ do BlockModelRotation), no vetor relativo ao meio. */
	private static double[] giraBs(double[] v, double gx, double gy) {
		double[] p = v;
		if (gx != 0) {
			p = gira(p, 0, -gx);
		}
		if (gy != 0) {
			p = gira(p, 1, -gy);
		}
		return p;
	}

	/**
	 * A caixa do elemento com os giros, como o lab escreve (sem a máscara): a alinhada [x0, y0, z0, x1, y1, z1] ou a orientada [cx, cy, cz, os
	 * 3 eixos, as 3 meias medidas].
	 */
	private static double[] caixa(JsonObject e, double gx, double gy) {
		double[] de = new double[3];
		double[] ate = new double[3];
		for (int k = 0; k < 3; k++) {
			de[k] = e.getAsJsonArray("from").get(k).getAsDouble();
			ate[k] = e.getAsJsonArray("to").get(k).getAsDouble();
		}
		double[] meio = {(de[0] + ate[0]) / 2, (de[1] + ate[1]) / 2, (de[2] + ate[2]) / 2};
		double[][] eixos = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		double ang = 0;
		if (e.has("rotation")) {
			JsonObject r = e.getAsJsonObject("rotation");
			ang = r.get("angle").getAsDouble();
			int ex = "xyz".indexOf(r.get("axis").getAsString());
			double[] o = new double[3];
			for (int k = 0; k < 3; k++) {
				o[k] = r.getAsJsonArray("origin").get(k).getAsDouble();
			}
			if (ang != 0) {
				double[] q = gira(new double[] {meio[0] - o[0], meio[1] - o[1], meio[2] - o[2]}, ex, ang);
				meio = new double[] {q[0] + o[0], q[1] + o[1], q[2] + o[2]};
				for (int i = 0; i < 3; i++) {
					eixos[i] = gira(eixos[i], ex, ang);
				}
			}
		}
		double[] q = giraBs(new double[] {meio[0] - 8, meio[1] - 8, meio[2] - 8}, gx, gy);
		meio = new double[] {q[0] + 8, q[1] + 8, q[2] + 8};
		for (int i = 0; i < 3; i++) {
			eixos[i] = giraBs(eixos[i], gx, gy);
		}
		double[] meias = {Math.abs(ate[0] - de[0]) / 2, Math.abs(ate[1] - de[1]) / 2, Math.abs(ate[2] - de[2]) / 2};
		boolean girada = ang != 0 || gx % 90 != 0 || gy % 90 != 0;
		if (!girada) {
			double[] c = new double[6];
			for (int k = 0; k < 3; k++) {
				double rr = 0;
				for (int i = 0; i < 3; i++) {
					rr += meias[i] * Math.abs(eixos[i][k]);
				}
				c[k] = meio[k] - rr;
				c[k + 3] = meio[k] + rr;
			}
			return c;
		}
		double[] c = new double[15];
		System.arraycopy(meio, 0, c, 0, 3);
		for (int i = 0; i < 3; i++) {
			System.arraycopy(eixos[i], 0, c, 3 + 3 * i, 3);
		}
		System.arraycopy(meias, 0, c, 12, 3);
		return c;
	}

	/** A caixa (6 números a alinhada, 15 a orientada) cabe inteira numa das já postas (com a máscara no fim)? Os 8 cantos dentro: convexas. */
	private static boolean contidaEmAlguma(double[] a, List<double[]> postas) {
		double[][] cs = new double[8][3];
		for (int i = 0; i < 8; i++) {
			for (int q = 0; q < 3; q++) {
				if (a.length == 6) {
					cs[i][q] = ((i >> q) & 1) == 0 ? a[q] : a[q + 3];
				} else {
					double v = a[q];
					for (int k = 0; k < 3; k++) {
						v += (((i >> k) & 1) == 0 ? -1 : 1) * a[12 + k] * a[3 + 3 * k + q];
					}
					cs[i][q] = v;
				}
			}
		}
		for (double[] b : postas) {
			boolean todos = true;
			for (double[] p : cs) {
				todos &= dentroDa(p, b);
			}
			if (todos) {
				return true;
			}
		}
		return false;
	}

	private static boolean dentroDa(double[] p, double[] b) {
		double tol = 1e-6;
		if (b.length == 7) {
			for (int q = 0; q < 3; q++) {
				if (p[q] < b[q] - tol || p[q] > b[q + 3] + tol) {
					return false;
				}
			}
			return true;
		}
		for (int k = 0; k < 3; k++) {
			double d = 0;
			for (int q = 0; q < 3; q++) {
				d += (p[q] - b[q]) * b[3 + 3 * k + q];
			}
			if (Math.abs(d) > b[12 + k] + tol) {
				return false;
			}
		}
		return true;
	}

	/** O envelope da caixa (sem a máscara): {x0, y0, z0, x1, y1, z1}. */
	private static double[] minMax(double[] c) {
		if (c.length == 6) {
			return c;
		}
		double[] r = new double[6];
		for (int k = 0; k < 3; k++) {
			double rr = 0;
			for (int i = 0; i < 3; i++) {
				rr += c[12 + i] * Math.abs(c[3 + 3 * i + k]);
			}
			r[k] = c[k] - rr;
			r[k + 3] = c[k] + rr;
		}
		return r;
	}

	/** A caixa entra na célula (dx, dy, dz) mais que a tolerância (o eixo separador contra a caixa da célula)? */
	private static boolean entra(double[] c, int dx, int dy, int dz) {
		double[] lo = {16.0 * dx, 16.0 * dy, 16.0 * dz};
		double[] hi = {16.0 * dx + 16, 16.0 * dy + 16, 16.0 * dz + 16};
		double[] mm = minMax(c);
		double menor = Double.MAX_VALUE;
		for (int k = 0; k < 3; k++) {
			menor = Math.min(menor, Math.min(mm[k + 3] - lo[k], hi[k] - mm[k]));
		}
		if (c.length == 6 || menor <= TOL) {
			return menor > TOL;
		}
		double[][] eixos = {{c[3], c[4], c[5]}, {c[6], c[7], c[8]}, {c[9], c[10], c[11]}};
		double[][] base = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		List<double[]> candidatos = new ArrayList<>(List.of(base));
		candidatos.addAll(List.of(eixos));
		for (double[] u : base) {
			for (double[] v : eixos) {
				double[] w = {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
				double n = Math.sqrt(w[0] * w[0] + w[1] * w[1] + w[2] * w[2]);
				if (n > 1e-9) {
					candidatos.add(new double[] {w[0] / n, w[1] / n, w[2] / n});
				}
			}
		}
		double[] cc = {(lo[0] + hi[0]) / 2, (lo[1] + hi[1]) / 2, (lo[2] + hi[2]) / 2};
		for (double[] n : candidatos) {
			double pa = c[0] * n[0] + c[1] * n[1] + c[2] * n[2];
			double ra = 0;
			for (int i = 0; i < 3; i++) {
				ra += c[12 + i] * Math.abs(eixos[i][0] * n[0] + eixos[i][1] * n[1] + eixos[i][2] * n[2]);
			}
			double pb = cc[0] * n[0] + cc[1] * n[1] + cc[2] * n[2];
			double rb = 8 * (Math.abs(n[0]) + Math.abs(n[1]) + Math.abs(n[2]));
			menor = Math.min(menor, Math.min(pa + ra - (pb - rb), pb + rb - (pa - ra)));
			if (menor <= TOL) {
				return false;
			}
		}
		return true;
	}

	/** A máscara das 27 células da caixa (o bit (dy + 1) * 9 + (dz + 1) * 3 + (dx + 1)). */
	private static int mascara(double[] c) {
		int m = 0;
		for (int dy = -1; dy <= 1; dy++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dx = -1; dx <= 1; dx++) {
					if (entra(c, dx, dy, dz)) {
						m |= 1 << ((dy + 1) * 9 + (dz + 1) * 3 + (dx + 1));
					}
				}
			}
		}
		return m;
	}

	/** Os elementos do modelo (o pai do mesmo mod, se ele só troca as texturas). */
	private static JsonArray elementos(String nome) throws IOException {
		JsonObject j = JsonParser.parseString(Files.readString(ASSETS.resolve("models/block/" + nome + ".json"), StandardCharsets.UTF_8)).getAsJsonObject();
		if (j.has("elements")) {
			return j.getAsJsonArray("elements");
		}
		String pai = j.get("parent").getAsString();
		assertTrue(pai.startsWith("devilsden_decoracao:block/"), nome + ": sem elementos e sem o pai da decoração");
		return elementos(pai.substring("devilsden_decoracao:block/".length()));
	}

	/**
	 * A TABELA REFEITA DOS JSON (a conta do lab/caixas_reais.py em Java): por bloco, a chave "estado/variante/parte" do norte -> as caixas de
	 * cada elemento com a máscara no fim ([..., máscara]). As outras facings têm de ser o norte girado de 90 em 90 graus.
	 */
	static Map<String, Map<String, List<double[]>>> tabelaDosJson() throws IOException {
		Map<String, Map<String, List<double[]>>> t = new TreeMap<>();
		try (java.util.stream.Stream<Path> arquivos = Files.list(ASSETS.resolve("blockstates"))) {
			for (Path f : arquivos.sorted().toList()) {
				String bloco = f.getFileName().toString().replace(".json", "");
				JsonObject variants = JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("variants");
				// cada estado: a lista dos modelos que o jogo sorteia pela posição (o "_b" espelhado), ou um só
				Map<String, Map<String, List<JsonObject>>> porFacing = new HashMap<>();
				for (Map.Entry<String, JsonElement> v : variants.entrySet()) {
					Map<String, String> props = new HashMap<>();
					for (String par : v.getKey().split(",")) {
						props.put(par.split("=")[0], par.split("=")[1]);
					}
					String chave = props.get("estado") + "/" + props.getOrDefault("variante", "0") + "/" + props.getOrDefault("parte", "-");
					List<JsonObject> alts = new ArrayList<>();
					if (v.getValue().isJsonArray()) {
						for (JsonElement x : v.getValue().getAsJsonArray()) {
							alts.add(x.getAsJsonObject());
						}
					} else {
						alts.add(v.getValue().getAsJsonObject());
					}
					porFacing.computeIfAbsent(props.get("facing"), k -> new HashMap<>()).put(chave, alts);
				}
				String[] facings = {"north", "east", "south", "west"};
				Map<String, List<JsonObject>> norte = porFacing.get("north");
				for (int q = 0; q < 4; q++) {
					for (Map.Entry<String, List<JsonObject>> e : porFacing.get(facings[q]).entrySet()) {
						List<JsonObject> n = norte.get(e.getKey());
						assertTrue(n != null && n.size() == e.getValue().size(), bloco + " " + facings[q] + " " + e.getKey() + ": os modelos sorteados não são os do norte");
						for (int k = 0; k < n.size(); k++) {
							JsonObject a = e.getValue().get(k);
							int y = a.has("y") ? a.get("y").getAsInt() : 0;
							int yn = n.get(k).has("y") ? n.get(k).get("y").getAsInt() : 0;
							assertTrue(n.get(k).get("model").equals(a.get("model")) && Math.floorMod(y - yn - 90 * q, 360) == 0,
									bloco + " " + facings[q] + " " + e.getKey() + ": não é o norte girado (a conta gira pelo rumo)");
						}
					}
				}
				Map<String, List<double[]>> dele = new TreeMap<>();
				for (Map.Entry<String, List<JsonObject>> e : norte.entrySet()) {
					// a UNIÃO dos modelos sorteados (o lado seguro, como o lab): as caixas do 1º e, dos outros, as que ele ainda não tem e que não
					// cabem inteiras numa já posta (a revisão da F1, 28/11/2026: as alternativas da lista são exclusivas; a contida só inflava o volume)
					List<double[]> caixas = new ArrayList<>();
					java.util.Set<String> vistas = new java.util.HashSet<>();
					for (int k = 0; k < e.getValue().size(); k++) {
						JsonObject v = e.getValue().get(k);
						double gx = v.has("x") ? v.get("x").getAsDouble() : 0;
						double gy = v.has("y") ? v.get("y").getAsDouble() : 0;
						for (JsonElement el : elementos(v.get("model").getAsString().substring("devilsden_decoracao:block/".length()))) {
							double[] c = caixa(el.getAsJsonObject(), gx, gy);
							double[] comMascara = java.util.Arrays.copyOf(c, c.length + 1);
							comMascara[c.length] = mascara(c);
							StringBuilder id = new StringBuilder();
							for (double d : comMascara) {
								id.append(Math.round(d * 1e4)).append(',');
							}
							boolean nova = vistas.add(id.toString());
							if (k == 0 || nova && !contidaEmAlguma(c, caixas)) {
								caixas.add(comMascara);
							}
						}
					}
					dele.put(e.getKey(), caixas);
				}
				t.put(bloco, dele);
			}
		}
		return t;
	}

	/**
	 * A TABELA DAS CAIXAS REAIS ESTÁ EM DIA (a B4: o data/devilsden_decoracao/caixas_reais.json do lab/caixas_reais.py): refeita dos JSON
	 * em Java, cada caixa de cada estado de cada bloco é a da tabela (a máscara exata, as medidas até 0,001 px). O modelo novo, ou mudado,
	 * sem rodar o lab reprova aqui, e não no extintor dentro da cadeira.
	 */
	@Test
	void aTabelaDasCaixasEstaEmDia() throws IOException {
		Map<String, Map<String, List<double[]>>> refeita = tabelaDosJson();
		JsonObject gravada = JsonParser.parseString(Files.readString(RECURSOS.resolve("data/devilsden_decoracao/caixas_reais.json"), StandardCharsets.UTF_8))
				.getAsJsonObject();
		assertTrue(Math.abs(gravada.get("tolerancia").getAsDouble() - TOL) < 1e-12 && Math.abs(CaixasDaMobilia.toleranciaDaTabela() - TOL) < 1e-12,
				"a tolerância da tabela, do teste e do CaixasDaMobilia divergem");
		JsonArray geos = gravada.getAsJsonArray("geometrias");
		JsonObject blocos = gravada.getAsJsonObject("blocos");
		String rode = " (rode python lab/caixas_reais.py)";
		assertTrue(blocos.keySet().equals(refeita.keySet()), "os blocos da tabela não são os dos blockstates" + rode);
		int caixas = 0;
		for (Map.Entry<String, Map<String, List<double[]>>> b : refeita.entrySet()) {
			JsonObject dele = blocos.getAsJsonObject(b.getKey());
			assertTrue(dele.keySet().equals(b.getValue().keySet()), b.getKey() + ": as chaves da tabela não são as do blockstate" + rode);
			for (Map.Entry<String, List<double[]>> e : b.getValue().entrySet()) {
				JsonArray geo = geos.get(dele.get(e.getKey()).getAsInt()).getAsJsonArray();
				assertTrue(geo.size() == e.getValue().size(), b.getKey() + " " + e.getKey() + ": o número de caixas mudou" + rode);
				for (int k = 0; k < geo.size(); k++) {
					JsonArray g = geo.get(k).getAsJsonArray();
					double[] c = e.getValue().get(k);
					assertTrue(g.size() == c.length, b.getKey() + " " + e.getKey() + " caixa " + k + ": o giro mudou" + rode);
					assertTrue(g.get(0).getAsInt() == (int) c[c.length - 1], b.getKey() + " " + e.getKey() + " caixa " + k + ": a máscara mudou" + rode);
					for (int q = 1; q < g.size(); q++) {
						assertTrue(Math.abs(g.get(q).getAsDouble() - c[q - 1]) < 1e-3, b.getKey() + " " + e.getKey() + " caixa " + k + ": a medida mudou" + rode);
					}
					caixas++;
				}
			}
		}
		// o par do print: a cadeira de pressão passa 1 px para o bloco de cima (o extintor) e o carrinho v5 passa 2,45 (girado)
		assertTrue(CaixasDaMobilia.geometria(Mobilia.CADEIRA_DE_PRESSAO, Mobilia.Estado.INTEIRO, 0, false, 0).entraEm(0, 1, 0), "a cadeira de pressão");
		assertTrue(CaixasDaMobilia.geometria(Mobilia.CARRINHO_DE_COMPRAS, Mobilia.Estado.INTEIRO, 5, false, 2).entraEm(0, 1, 0), "o carrinho de compras v5");
		assertTrue(caixas > 10_000, "poucas caixas: " + caixas);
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
