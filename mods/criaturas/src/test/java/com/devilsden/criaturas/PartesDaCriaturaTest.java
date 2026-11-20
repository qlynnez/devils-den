package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import com.devilsden.criaturas.corpo.LeitorDePecas;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Montagem.CuboDoPlano;
import com.devilsden.criaturas.corpo.Montagem.ParteDoPlano;
import com.devilsden.criaturas.corpo.Montagem.Plano;
import com.devilsden.criaturas.corpo.MontagemDoFenotipo;
import com.devilsden.criaturas.corpo.MontagemDoFenotipo.No;
import com.devilsden.criaturas.corpo.Peca;
import com.devilsden.criaturas.corpo.Receitas;
import com.devilsden.criaturas.genoma.Fenotipo;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.google.gson.JsonParser;

import net.minecraft.nbt.CompoundTag;

import org.junit.jupiter.api.Test;

/**
 * As PEÇAS DAS FAMÍLIAS e a POSE DE PARTIDA da V2 (o pacote 2, 20/11/2026): a biblioteca inteira (o corpo do trailer e as 63 peças do lab)
 * bate com a tabela da {@link MontagemDoFenotipo}; os fenótipos de verdade montam com as peças (nenhuma recusa, nenhum nome repetido, toda
 * parte e todo segmento na árvore); o tamanho das árvores (o orçamento do desenho de perto: ≤ ~4.800 vértices por passada); a frequência de
 * cada variante (nada em 100%); a pose de partida assenta no chão e as pernas o alcançam. Com {@code -Ddevilsden.prancha=<pasta>} (ou a
 * variável DD_PRANCHA), escreve o despejo das árvores postas para a prancha de silhuetas do lab ({@code lab/criaturas/partes_prancha.py}).
 */
class PartesDaCriaturaTest {
	static final String PASTA = "/assets/devilsden_criaturas/models/criatura/";

	/** Todas as peças da pasta da biblioteca (o que o {@code BibliotecaDePecas} lê no jogo). */
	static Map<String, Peca> biblioteca() throws Exception {
		Path dir = Paths.get(PartesDaCriaturaTest.class.getResource(PASTA + "corpo_trailer.bbmodel").toURI()).getParent();
		Map<String, Peca> bib = new TreeMap<>();
		try (Stream<Path> s = Files.list(dir)) {
			for (Path p : (Iterable<Path>) s.filter(x -> x.toString().endsWith(".bbmodel")).sorted()::iterator) {
				String arquivo = p.getFileName().toString().replace(".bbmodel", "");
				try (Reader r = Files.newBufferedReader(p, StandardCharsets.UTF_8)) {
					Peca peca = LeitorDePecas.ler(JsonParser.parseReader(r).getAsJsonObject(), arquivo);
					assertTrue(bib.put(peca.nome(), peca) == null, "a peça " + peca.nome() + " em dois arquivos");
				}
			}
		}
		return bib;
	}

	static long semente(int i) {
		return i * 0x9E37_79B9_7F4A_7C15L + 20261120L;
	}

	static CompoundTag volta(Genoma g, int i) {
		CompoundTag volta = Marcas.voltaVazia();
		if (i % 4 == 3) {
			for (int k = 0; k < 3; k++) {
				volta = Marcas.aoAtordoar(volta, g, k % 2 == 0 ? Marcas.Causa.GRANDE : Marcas.Causa.FOGO);
				volta = Marcas.aoLevantar(volta, g);
			}
		}
		return volta;
	}

	@Test
	void asPecasBatemComOLab() throws Exception {
		Map<String, Peca> bib = biblioteca();
		Map<String, Integer> contadas = new HashMap<>();
		for (Peca p : bib.values()) {
			if (p.nome().equals(Receitas.CORPO)) {
				continue;
			}
			int i = p.nome().lastIndexOf("_v");
			String base = p.nome().substring(0, i);
			assertTrue(MontagemDoFenotipo.VARIANTES.containsKey(base), "a peça " + p.nome() + " não tem base na tabela");
			assertTrue(Fenotipo.FAMILIAS.contains(p.familia()), "a família " + p.familia() + " da peça " + p.nome());
			assertEquals(1, p.grupos().size(), "a peça " + p.nome() + " tem um grupo de cima");
			Peca.Grupo g = p.grupos().get(0);
			assertTrue(Math.abs(g.origem()[0]) + Math.abs(g.origem()[1]) + Math.abs(g.origem()[2]) < 1e-4, "o pivô da " + p.nome() + " na base");
			float[] mn = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE};
			float[] mx = {-Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
			medir(g, mn, mx);
			float maior = Math.max(mx[0] - mn[0], Math.max(mx[1] - mn[1], mx[2] - mn[2]));
			assertEquals(MontagemDoFenotipo.MEDIDAS.get(base), maior, 0.02F, "a maior medida da " + p.nome());
			assertEquals(MontagemDoFenotipo.CUBOS.get(base), cubos(g), "os cubos da " + p.nome() + " (o orçamento conta pela base)");
			contadas.merge(base, 1, Integer::sum);
		}
		assertEquals(MontagemDoFenotipo.VARIANTES, contadas, "as variantes de cada base, a tabela contra a biblioteca");
		for (Map.Entry<String, Integer> e : MontagemDoFenotipo.VARIANTES.entrySet()) {
			for (int k = 0; k < e.getValue(); k++) {
				assertTrue(bib.containsKey(e.getKey() + "_v" + k), "falta a " + e.getKey() + "_v" + k);
			}
		}
		System.out.printf("[V2-p2] a biblioteca: %d peças (o corpo e %d das famílias), %d bases%n", bib.size(), bib.size() - 1, contadas.size());
	}

	private static int cubos(Peca.Grupo g) {
		int n = g.cubos().size();
		for (Peca.Grupo f : g.filhos()) {
			n += cubos(f);
		}
		return n;
	}

	private static void medir(Peca.Grupo g, float[] mn, float[] mx) {
		for (Peca.Cubo c : g.cubos()) {
			for (int i = 0; i < 3; i++) {
				mn[i] = Math.min(mn[i], c.de()[i]);
				mx[i] = Math.max(mx[i], c.ate()[i]);
			}
		}
		for (Peca.Grupo f : g.filhos()) {
			medir(f, mn, mx);
		}
	}

	/** O corpo POSTO do plano (o que o cliente lê do ModelPart): o reinício, a pose da biblioteca e o desconto da quebra e do giro. */
	static Map<String, No> corpo(Plano p, String pose) {
		Peca.Estado e = p.estados().get(pose);
		Map<String, No> c = new HashMap<>();
		for (ParteDoPlano q : p.partes()) {
			float[] pos = {q.x(), q.y(), q.z()};
			float[] rot = {q.xRot(), q.yRot(), q.zRot()};
			float[] esc = q.escala() == null ? new float[] {1, 1, 1} : q.escala().clone();
			boolean vis = q.visivel();
			Peca.Canais k = e == null || !q.daBiblioteca() ? null : e.porParte().get(q.nome());
			if (k != null) {
				if (k.posicao() != null) {
					pos[0] += k.posicao()[0];
					pos[1] -= k.posicao()[1];
					pos[2] += k.posicao()[2];
				}
				if (k.rotacao() != null) {
					float[] r = {(float) Math.toRadians(k.rotacao()[0]), (float) Math.toRadians(k.rotacao()[1]), (float) Math.toRadians(k.rotacao()[2])};
					float[] d = MontagemDoFenotipo.desconto(q.nome(), r);
					for (int i = 0; i < 3; i++) {
						rot[i] += r[i] - (d == null ? 0 : d[i]);
					}
				}
				if (k.escala() != null) {
					for (int i = 0; i < 3; i++) {
						esc[i] += k.escala()[i] - 1.0F;
					}
					vis &= Math.abs(esc[0]) > 1e-6F && Math.abs(esc[1]) > 1e-6F && Math.abs(esc[2]) > 1e-6F;
				}
			}
			List<float[]> caixas = new ArrayList<>();
			for (CuboDoPlano cb : q.cubos()) {
				caixas.add(new float[] {cb.x(), cb.y(), cb.z(), cb.x() + cb.w(), cb.y() + cb.h(), cb.z() + cb.d()});
			}
			c.put(q.nome(), new No(q.pai(), pos[0], pos[1], pos[2], rot[0], rot[1], rot[2], esc[0], esc[1], esc[2], vis, false, caixas));
		}
		return c;
	}

	@Test
	void osFenotiposMontamComAsPecas() throws Exception {
		Map<String, Peca> bib = biblioteca();
		int n = 4000;
		int[][] caixas = new int[3][n];
		int[] vertices = new int[n];
		int[] cubos = new int[n];
		long[] memoria = new long[n];
		Map<String, int[]> variantes = new TreeMap<>();
		Map<String, Integer> comFamilia = new TreeMap<>();
		int acima = 0;
		int cortadas = 0;
		int estimativaAbaixo = 0;
		int[] cortes = new int[n];
		int[] enfeites = new int[3];
		for (int i = 0; i < n; i++) {
			long s = semente(i);
			Genoma g = Genomas.sortear(s);
			CompoundTag volta = volta(g, i);
			Fenotipo f = Fenotipo.de(g, volta);
			Plano p = Montagem.montar(bib, Receitas.de(g, volta), r -> MontagemDoFenotipo.montar(r, g, volta));
			MontagemDoFenotipo.Orcamento o = MontagemDoFenotipo.orcamento(f);
			Set<String> nomes = new HashSet<>();
			for (ParteDoPlano parte : p.partes()) {
				assertTrue(nomes.add(parte.nome()), "o nome repetido " + parte.nome());
			}
			if (!o.fora().isEmpty() || !o.dedos().isEmpty()) {
				cortadas++;
			}
			cortes[i] = o.inteiro() - o.caixas();
			enfeites[0] += o.garras().size();
			enfeites[1] += o.nos().size();
			enfeites[2] += o.esporas().size();
			if (o.caixas() < p.caixas(0)) {
				estimativaAbaixo++;
			}
			for (Fenotipo.Braco b : f.bracos()) {
				if (b.estado() == Fenotipo.Estado.INTEIRO) {
					for (Fenotipo.Segmento seg : b.segmentos()) {
						assertTrue(nomes.contains(seg.nome()), "o segmento " + seg.nome() + " da semente " + s);
					}
					assertTrue(nomes.contains(b.mao().nome()), "a mão " + b.mao().nome() + " da semente " + s);
				}
			}
			Set<String> desta = new HashSet<>();
			Set<String> familias = new HashSet<>();
			for (Fenotipo.Parte parte : f.partes()) {
				assertTrue(nomes.contains(parte.nome()) || o.fora().contains(parte.nome()),
						"a parte " + parte.nome() + " (" + parte.familia() + ") da semente " + s);
				desta.add(parte.peca() + "_v" + MontagemDoFenotipo.variante(s, parte));
				familias.add(parte.peca());
			}
			for (String v : desta) {
				variantes.computeIfAbsent(v, k -> new int[1])[0]++;
			}
			for (String fam : familias) {
				comFamilia.merge(fam, 1, Integer::sum);
			}
			cubos[i] = p.cubos();
			for (int nivel = 0; nivel < 3; nivel++) {
				caixas[nivel][i] = p.caixas(nivel);
			}
			vertices[i] = 4 * p.faces(0);
			memoria[i] = p.memoriaEstimada();
			if (vertices[i] > 4800) {
				acima++;
			}
		}
		System.out.printf(Locale.ROOT, "[V2-p2] o orçamento (%d caixas no nível 0): %d criaturas cortadas (%.1f%%); o que saiu (caixas): %s; a "
				+ "estimativa abaixo do desenho em %d; os enfeites que couberam: %d mãos com garra, %d nós, %d esporas%n", MontagemDoFenotipo.ORCAMENTO,
				cortadas, 100.0 * cortadas / n, MontagemDoFenotipoTest.faixa(cortes), estimativaAbaixo, enfeites[0], enfeites[1], enfeites[2]);
		System.out.printf("[V2-p2] %d fenótipos montados com as peças: os cubos %s; as caixas no nível 0: %s, 1: %s, 2: %s; os vértices de uma passada "
				+ "no nível 0: %s (acima de 4.800: %d, %.2f%%); a memória (KB): %s%n", n, MontagemDoFenotipoTest.faixa(cubos),
				MontagemDoFenotipoTest.faixa(caixas[0]), MontagemDoFenotipoTest.faixa(caixas[1]), MontagemDoFenotipoTest.faixa(caixas[2]),
				MontagemDoFenotipoTest.faixa(vertices), acima, 100.0 * acima / n, MontagemDoFenotipoTest.faixaKb(memoria));
		assertEquals(0, estimativaAbaixo, "a estimativa do orçamento por cima do desenho");
		assertTrue(acima == 0, "nenhuma árvore acima de 4.800 vértices por passada no nível 0: " + acima);
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, int[]> e : variantes.entrySet()) {
			String base = e.getKey().substring(0, e.getKey().lastIndexOf("_v"));
			int com = comFamilia.getOrDefault(base, 0);
			sb.append(String.format(Locale.ROOT, " %s %.1f%%", e.getKey(), 100.0 * e.getValue()[0] / Math.max(1, com)));
			assertTrue(e.getValue()[0] < com || com < 20, "a variante " + e.getKey() + " em todas as criaturas da base " + base);
		}
		System.out.println("[V2-p2] cada variante entre as criaturas que têm a peça-base:" + sb);
		for (Map.Entry<String, Integer> e : MontagemDoFenotipo.VARIANTES.entrySet()) {
			if (comFamilia.getOrDefault(e.getKey(), 0) >= 40) {
				for (int k = 0; k < e.getValue(); k++) {
					assertTrue(variantes.containsKey(e.getKey() + "_v" + k), "a variante " + e.getKey() + "_v" + k + " nunca saiu");
				}
			}
		}
	}

	@Test
	void aPoseDePartidaAssenta() throws Exception {
		Map<String, Peca> bib = biblioteca();
		int n = 1500;
		int enterradas = 0;
		int flutuando = 0;
		List<Double> pernas = new ArrayList<>();
		Map<MontagemDoFenotipo.Jeito, Integer> jeitos = new TreeMap<>();
		List<Double> largura = new ArrayList<>();
		List<Double> razao = new ArrayList<>();
		int[] estilos = new int[4];
		for (int i = 0; i < n; i++) {
			long s = semente(i);
			Genoma g = Genomas.sortear(s);
			CompoundTag volta = volta(g, i);
			Fenotipo f = Fenotipo.de(g, volta);
			Plano p = Montagem.montar(bib, Receitas.de(g, volta), r -> MontagemDoFenotipo.montar(r, g, volta));
			Map<String, No> corpo = corpo(p, "pose_rastejar");
			Map<String, float[]> d = MontagemDoFenotipo.postura(corpo, g, f, false);
			for (float[] v : d.values()) {
				for (float x : v) {
					assertTrue(Float.isFinite(x), "o delta da semente " + s);
				}
			}
			Map<String, No> posto = MontagemDoFenotipo.aplicar(corpo, d);
			estilos[MontagemDoFenotipo.estiloDaCriatura(s)]++;
			double[] caixa = caixaNoModelo(posto);
			if (caixa[4] > Montagem.CHAO + 0.15) {
				enterradas++;
			}
			if (caixa[4] < Montagem.CHAO - 0.15) {
				flutuando++;
			}
			double larguraM = (caixa[3] - caixa[0]) / 16.0 * 0.9375 * g.escala();
			largura.add(larguraM);
			razao.add(larguraM / g.pegada());
			for (Fenotipo.Braco b : f.bracos()) {
				if (b.estado() != Fenotipo.Estado.INTEIRO) {
					continue;
				}
				MontagemDoFenotipo.Jeito j = MontagemDoFenotipo.jeito(s, b, false);
				jeitos.merge(j, 1, Integer::sum);
				if (j == MontagemDoFenotipo.Jeito.PERNA && posto.containsKey(b.mao().nome())) {
					pernas.add(Montagem.CHAO - pontoMaisBaixo(posto, b.mao().nome()));
				}
			}
		}
		double[] dp = pernas.stream().mapToDouble(Double::doubleValue).sorted().toArray();
		double[] lg = largura.stream().mapToDouble(Double::doubleValue).sorted().toArray();
		double[] rz = razao.stream().mapToDouble(Double::doubleValue).sorted().toArray();
		System.out.printf(Locale.ROOT, "[V2-p2] a pose de partida em %d: enterradas %d, flutuando %d; os jeitos %s; a mão da PERNA acima do chão (px): "
				+ "a mediana %.2f, o p90 %.2f, o máximo %.2f (%d pernas); a largura do desenho (m): %.2f / %.2f / %.2f (o p5, a mediana, o p95); "
				+ "a largura ÷ a pegada do genoma: %.2f / %.2f / %.2f%n", n, enterradas, flutuando, jeitos, dp[dp.length / 2], dp[(int) (dp.length * 0.9)],
				dp[dp.length - 1], dp.length, lg[(int) (lg.length * 0.05)], lg[lg.length / 2], lg[(int) (lg.length * 0.95)], rz[(int) (rz.length * 0.05)],
				rz[rz.length / 2], rz[(int) (rz.length * 0.95)]);
		System.out.printf(Locale.ROOT, "[V2-p2] os estilos da perna (as criaturas): alta %d, baixa %d, dobrada %d, torta %d%n", estilos[0], estilos[1],
				estilos[2], estilos[3]);
		assertEquals(0, enterradas, "nenhuma criatura enterrada");
		assertTrue(flutuando <= n / 50, "flutuando: " + flutuando);
		escreverPrancha(bib);
	}

	/** A caixa das caixas visíveis no espaço do modelo (px): x0, y0, z0, x1, y1, z1. */
	static double[] caixaNoModelo(Map<String, No> corpo) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] p : cantos(corpo, null)) {
			for (int i = 0; i < 3; i++) {
				c[i] = Math.min(c[i], p[i]);
				c[3 + i] = Math.max(c[3 + i], p[i]);
			}
		}
		return c;
	}

	static double pontoMaisBaixo(Map<String, No> corpo, String sob) {
		double y = -Double.MAX_VALUE;
		for (double[] p : cantos(corpo, sob)) {
			y = Math.max(y, p[1]);
		}
		return y;
	}

	/** Os cantos das caixas visíveis (px, no modelo); {@code sob} só as que pendem dessa parte. A conta do ModelPart, em double. */
	static List<double[]> cantos(Map<String, No> corpo, String sob) {
		Map<String, double[][]> m = new HashMap<>();
		Map<String, Boolean> vis = new HashMap<>();
		List<double[]> saida = new ArrayList<>();
		for (Map.Entry<String, No> e : corpo.entrySet()) {
			double[][] l = matriz(e.getKey(), corpo, m, vis);
			if (!vis.get(e.getKey()) || (sob != null && !pende(e.getKey(), sob, corpo))) {
				continue;
			}
			for (float[] c : e.getValue().caixas()) {
				for (int i = 0; i < 8; i++) {
					double x = (i & 1) == 0 ? c[0] : c[3];
					double y = (i & 2) == 0 ? c[1] : c[4];
					double z = (i & 4) == 0 ? c[2] : c[5];
					saida.add(new double[] {l[0][0] * x + l[0][1] * y + l[0][2] * z + l[0][3], l[1][0] * x + l[1][1] * y + l[1][2] * z + l[1][3],
							l[2][0] * x + l[2][1] * y + l[2][2] * z + l[2][3]});
				}
			}
		}
		return saida;
	}

	static boolean pende(String nome, String de, Map<String, No> corpo) {
		String n = nome;
		while (n != null) {
			if (n.equals(de)) {
				return true;
			}
			No no = corpo.get(n);
			n = no == null ? null : no.pai();
		}
		return false;
	}

	/** A matriz 3 x 4 da parte (px), como o ModelPart: translate(x, y, z), rotationZYX(z, y, x), scale. Conta à parte da montagem. */
	static double[][] matriz(String nome, Map<String, No> corpo, Map<String, double[][]> m, Map<String, Boolean> vis) {
		if (m.containsKey(nome)) {
			return m.get(nome);
		}
		No n = corpo.get(nome);
		double[][] pai = {{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}};
		boolean v = true;
		if (n.pai() != null && corpo.containsKey(n.pai())) {
			pai = matriz(n.pai(), corpo, m, vis);
			v = vis.get(n.pai());
		}
		double cx = Math.cos(n.xr());
		double sx = Math.sin(n.xr());
		double cy = Math.cos(n.yr());
		double sy = Math.sin(n.yr());
		double cz = Math.cos(n.zr());
		double sz = Math.sin(n.zr());
		// Rz·Ry·Rx
		double[][] r = {{cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx}, {sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx},
				{-sy, cy * sx, cy * cx}};
		double[] e = {n.sx(), n.sy(), n.sz()};
		double[][] l = new double[3][4];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				l[i][j] = (pai[i][0] * r[0][j] + pai[i][1] * r[1][j] + pai[i][2] * r[2][j]) * e[j];
			}
			l[i][3] = pai[i][0] * n.x() + pai[i][1] * n.y() + pai[i][2] * n.z() + pai[i][3];
		}
		m.put(nome, l);
		vis.put(nome, v && n.visivel());
		return l;
	}

	/** O despejo das árvores postas para a prancha do lab (só com a pasta dita). */
	static void escreverPrancha(Map<String, Peca> bib) throws Exception {
		String pasta = System.getProperty("devilsden.prancha", System.getenv("DD_PRANCHA"));
		if (pasta == null || pasta.isBlank()) {
			return;
		}
		int n = Integer.parseInt(System.getProperty("devilsden.prancha.n", "100"));
		StringBuilder sb = new StringBuilder("{\"criaturas\": [\n");
		for (int i = 0; i < n; i++) {
			long s = semente(i);
			Genoma g = Genomas.sortear(s);
			CompoundTag volta = volta(g, i);
			Fenotipo f = Fenotipo.de(g, volta);
			Plano p = Montagem.montar(bib, Receitas.de(g, volta), r -> MontagemDoFenotipo.montar(r, g, volta));
			Map<String, ParteDoPlano> porNome = new HashMap<>();
			for (ParteDoPlano q : p.partes()) {
				porNome.put(q.nome(), q);
			}
			sb.append(i == 0 ? "" : ",\n");
			sb.append(String.format(Locale.ROOT, "{\"semente\": %d, \"escala\": %.4f, \"plano\": \"%s\", \"forma\": \"%s\", \"bracos\": %d, \"volta\": %s, "
					+ "\"assinatura\": %d, \"snbt\": \"%s\", \"poses\": {", s, g.escala(), g.plano(), g.letraDaForma(), g.bracos().size(), i % 4 == 3,
					Genomas.assinatura(s), volta.toString().replace("\\", "\\\\").replace("\"", "\\\"")));
			boolean primeira = true;
			for (String pose : List.of("pose_rastejar", "pose_de_pe")) {
				Map<String, No> corpo = corpo(p, pose);
				Map<String, No> posto = MontagemDoFenotipo.aplicar(corpo, MontagemDoFenotipo.postura(corpo, g, f, pose.equals("pose_de_pe")));
				sb.append(primeira ? "" : ", ").append('"').append(pose).append("\": [");
				primeira = false;
				boolean pp = true;
				for (Map.Entry<String, No> e : posto.entrySet()) {
					No q = e.getValue();
					ParteDoPlano pl = porNome.get(e.getKey());
					sb.append(pp ? "" : ", ");
					pp = false;
					sb.append(String.format(Locale.ROOT, "{\"n\": \"%s\", \"p\": %s, \"t\": [%.4f, %.4f, %.4f, %.5f, %.5f, %.5f, %.4f, %.4f, %.4f], \"v\": %b, "
							+ "\"nv\": \"%s\", \"c\": [", e.getKey(), q.pai() == null ? "null" : "\"" + q.pai() + "\"", q.x(), q.y(), q.z(), q.xr(), q.yr(),
							q.zr(), q.sx(), q.sy(), q.sz(), q.visivel(), pl.nivel()));
					for (int k = 0; k < pl.cubos().size(); k++) {
						CuboDoPlano cb = pl.cubos().get(k);
						sb.append(k == 0 ? "" : ", ").append(String.format(Locale.ROOT, "[%.3f, %.3f, %.3f, %.3f, %.3f, %.3f, \"%s\"]", cb.x(), cb.y(), cb.z(),
								cb.x() + cb.w(), cb.y() + cb.h(), cb.z() + cb.d(), cb.nivel()));
					}
					sb.append("]}");
				}
				sb.append(']');
			}
			sb.append("}}");
		}
		sb.append("\n]}\n");
		Path saida = Paths.get(pasta, "arvores_v2p2.json");
		Files.createDirectories(saida.getParent());
		Files.writeString(saida, sb.toString(), StandardCharsets.UTF_8);
		System.out.println("[V2-p2] o despejo da prancha: " + saida + " (" + n + " criaturas)");
	}
}
