package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * A TAMPA PRESA NA DOBRADIÇA (a frente B5 dos ajustes da Alpha, 22/11/2026; o dono: "o porta-malas do carro fica literalmente levitando").
 * A tampa do hatch se ligava à dobradiça só pelo vidro, um plano de espessura 0; sem o vidro, aberta, a chapa de baixo boiava a 9 px dela.
 * <p>
 * Em todo tipo com o bit TAMPA e a abertura diferente de 0, em cada vidro (o inteiro, o trincado, o sem) e, nas zonas que o grupo porta_malas
 * tem, em toda combinação das formas que o tipo tem e que deixam a tampa aberta (a forma sem peça no porta_malas também: as peças da zona
 * somem; a traseira até o grau 1: a pesada fecha, o Amassado.coerente; o resto pelo TipoDeCarro.aberturaDaTampa), as peças SÓLIDAS (as três medidas de 1 px ou mais) e VISÍVEIS (um texel opaco numa camada que o jogo
 * sempre desenha: a pintura, a pintura 2, os detalhes daquele vidro):
 * <ul>
 * <li>encostam no EIXO da dobradiça (a reta pelo pivô do porta_malas, em X; em Y na tampa de lado): a menor distância da projeção dos cantos
 * girados no plano do giro até 0,05 px. O giro da tampa é em volta do eixo, então a distância e o toque são os da tampa fechada;</li>
 * <li>formam UMA ILHA presa no eixo: cada peça toca outra (os eixos separadores das caixas giradas, com a folga de 0,05 px) até a que
 * encosta. Nada sólido fica solto.</li>
 * </ul>
 * O plano (o vidro, o decalque) some de lado e não segura nada (a lição o-pendurado-preso-de-verdade); a tampa feita só de planos (a porta
 * do contêiner) vale pela beira deles no eixo. Os números vão no [medida] (o -i do gradle).
 */
class TampaPresaNaDobradicaTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final Pattern FORMA = Pattern.compile("__(frente|traseira|teto|lado_e|lado_d)_(\\d)$");
	private static final String[] VIDROS = {"inteiro", "trincado", "sem"};
	/** O "encosta" e o "toca": 0,05 px (o deslize de 0,02 px da ponta batida, lab/amassados.py, ponta, fica dentro). */
	private static final double FOLGA = 0.05;
	/**
	 * A TAMPA SOLTA CONHECIDA fora da família da B5 (o tipo e as formas da traseira): a picape dupla com a traseira leve (a 1 e a "b", a 5).
	 * A tampa de pé desliza 1 px para a frente com a ponta batida (lab/amassados.py, ponta) e o pivô dela fica na face de fora (z 39): aberta,
	 * ela fica 1 px solta da dobradiça. Achada por este teste em 22/11/2026; o conserto (o desenho da picape dupla ou o amassados) é do
	 * integrador. O teste confere que ela continua de no máximo 1 px; quando consertarem, ele pede para tirar a linha daqui.
	 */
	private static final Map<TipoDeCarro, int[]> SOLTA_CONHECIDA = Map.of(TipoDeCarro.PICAPE_DUPLA, new int[] {1, 5});
	private static final double SOLTA_CONHECIDA_PX = 1.0;

	/** Uma peça do porta_malas: o nome, os 8 cantos girados (px, no espaço do gerador), sólida, as formas das zonas e as regiões de UV. */
	private record Peca(String nome, double[][] cantos, boolean solida, Map<Amassado.Zona, Integer> formas, List<double[]> uv) {
	}

	/** O porta_malas de um tipo: o pivô e as peças. */
	private record Tampa(double[] pivo, List<Peca> pecas) {
	}

	@Test
	void aTampaAbertaFicaPresaNaDobradicaEmTodoTipo() throws IOException {
		List<String> falhas = new ArrayList<>();
		Map<String, String> medida = new TreeMap<>();
		int tipos = 0;
		int estados = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if ((t.portas & TipoDeCarro.TAMPA) == 0 || t.abertura == 0) {
				continue;
			}
			Tampa tampa = tampa(t);
			if (tampa == null) {
				continue;
			}
			tipos++;
			List<List<BufferedImage>> camadas = new ArrayList<>();
			for (int v = 0; v < 3; v++) {
				camadas.add(camadas(t, v));
			}
			double pior = 0;
			for (int a : amassadosQueAbrem(t, tampa)) {
				for (int v = 0; v < 3; v++) {
					estados++;
					Resultado r = medir(t, tampa, camadas.get(v), a);
					String onde = t.nome() + " vidro " + VIDROS[v] + " " + formas(a);
					int[] conhecida = SOLTA_CONHECIDA.get(t);
					if (conhecida != null && Arrays.stream(conhecida).anyMatch(f -> f == Amassado.forma(a, Amassado.Zona.TRASEIRA))) {
						assertTrue(r.vao() > FOLGA, onde + ": a tampa solta conhecida foi consertada; tire a linha do SOLTA_CONHECIDA");
						assertTrue(r.vao() <= SOLTA_CONHECIDA_PX + FOLGA, onde + ": a tampa solta conhecida piorou: " + fmt(r.vao()) + " px");
						continue;
					}
					pior = Math.max(pior, r.vao());
					if (r.vao() > FOLGA) {
						falhas.add(onde + ": a parte sólida visível mais perto fica a " + fmt(r.vao()) + " px do eixo da dobradiça");
					}
					if (!r.soltas().isEmpty()) {
						falhas.add(onde + ": peças sólidas soltas da dobradiça: " + r.soltas());
					}
				}
			}
			medida.put(t.nome(), fmt(pior));
		}
		System.out.println("[medida] a tampa presa na dobradiça: " + tipos + " tipos, " + estados + " estados (o vidro e as formas que abrem); o pior vão por tipo: "
				+ medida);
		assertTrue(tipos >= 20, "os tipos com a tampa que abre: " + tipos);
		assertTrue(falhas.isEmpty(), falhas.size() + " estados com a tampa solta:\n" + String.join("\n", falhas.subList(0, Math.min(40, falhas.size()))));
	}

	/** O hatch do teto cortado: a meia tampa não levanta (a dobradiça foi com o teto); o porta-malas abre só pela tela. */
	@Test
	void oHatchDoTetoCortadoNaoLevantaAMeiaTampa() {
		assertEquals(0F, TipoDeCarro.HATCH_SEM_TETO.abertura, "a abertura do sem teto");
		assertTrue((TipoDeCarro.HATCH_SEM_TETO.portas & TipoDeCarro.TAMPA) != 0, "o porta-malas continua (abre pela tela)");
		for (int teto = 0; teto < Amassado.formas(Amassado.Zona.TETO); teto++) {
			assertEquals(0F, TipoDeCarro.HATCH_SEM_TETO.aberturaDaTampa(Amassado.com(0, Amassado.Zona.TETO, teto)), "o sem teto, o teto " + teto);
		}
	}

	/**
	 * PROPOSTA do agente (a B5): o teto pesado (o afundado e o torto) EMPERRA a tampa do hatch, cuja dobradiça fica no alto do teto (a moldura
	 * e o vidro descem com ele: aberta, a tampa ficaria de 1 a 3 px solta). Os outros tipos e as outras formas abrem como antes.
	 */
	@Test
	void oTetoPesadoEmperraATampaDoHatch() {
		for (int teto = 0; teto < Amassado.formas(Amassado.Zona.TETO); teto++) {
			int a = Amassado.com(0, Amassado.Zona.TETO, teto);
			boolean pesado = Amassado.grau(Amassado.Zona.TETO, teto) == 2;
			assertEquals(pesado ? 0F : TipoDeCarro.HATCH.abertura, TipoDeCarro.HATCH.aberturaDaTampa(a), "o hatch, o teto " + teto);
			for (TipoDeCarro t : TipoDeCarro.values()) {
				if (t != TipoDeCarro.HATCH) {
					assertEquals(t.abertura, t.aberturaDaTampa(a), t.nome() + ", o teto " + teto);
				}
			}
		}
		assertTrue(TipoDeCarro.HATCH.abertura > 0);
	}

	// ============================================================================================ a medida

	private record Resultado(double vao, List<List<String>> soltas) {
	}

	/** O vão (a menor distância do eixo a uma peça sólida visível, ou a um plano visível se não há sólida) e as ilhas soltas. */
	private static Resultado medir(TipoDeCarro t, Tampa tampa, List<BufferedImage> camadas, int amassado) {
		List<Peca> visiveis = new ArrayList<>();
		for (Peca p : tampa.pecas()) {
			boolean naForma = true;
			for (Map.Entry<Amassado.Zona, Integer> e : p.formas().entrySet()) {
				naForma &= Amassado.forma(amassado, e.getKey()) == e.getValue();
			}
			if (naForma && visivel(p, camadas)) {
				visiveis.add(p);
			}
		}
		List<Peca> solidas = visiveis.stream().filter(Peca::solida).toList();
		List<Peca> conta = solidas.isEmpty() ? visiveis : solidas;
		if (conta.isEmpty()) {
			return new Resultado(Double.POSITIVE_INFINITY, List.of());
		}
		double[] d = new double[conta.size()];
		double vao = Double.POSITIVE_INFINITY;
		for (int i = 0; i < conta.size(); i++) {
			d[i] = distanciaAoEixo(conta.get(i).cantos(), tampa.pivo(), t.tampaDeLado);
			vao = Math.min(vao, d[i]);
		}
		// as ilhas das sólidas: a união das que se tocam
		int[] pai = new int[solidas.size()];
		for (int i = 0; i < pai.length; i++) {
			pai[i] = i;
		}
		for (int i = 0; i < solidas.size(); i++) {
			for (int j = i + 1; j < solidas.size(); j++) {
				if (raiz(pai, i) != raiz(pai, j) && tocam(solidas.get(i).cantos(), solidas.get(j).cantos())) {
					pai[raiz(pai, i)] = raiz(pai, j);
				}
			}
		}
		Map<Integer, List<Integer>> ilhas = new HashMap<>();
		for (int i = 0; i < solidas.size(); i++) {
			ilhas.computeIfAbsent(raiz(pai, i), k -> new ArrayList<>()).add(i);
		}
		List<List<String>> soltas = new ArrayList<>();
		for (List<Integer> ilha : ilhas.values()) {
			if (ilha.stream().noneMatch(i -> d[i] <= FOLGA)) {
				soltas.add(ilha.stream().map(i -> solidas.get(i).nome()).sorted().toList());
			}
		}
		return new Resultado(vao, soltas);
	}

	private static int raiz(int[] pai, int i) {
		while (pai[i] != i) {
			pai[i] = pai[pai[i]];
			i = pai[i];
		}
		return i;
	}

	/**
	 * Os amassados com a tampa aberta: em cada zona que o porta_malas tem, toda forma que o TIPO tem (e não só as que têm peça no
	 * porta_malas: na forma sem peça, as da zona somem todas, e o que sobra tem de continuar preso), em toda combinação.
	 */
	private static List<Integer> amassadosQueAbrem(TipoDeCarro t, Tampa tampa) {
		Map<Amassado.Zona, TreeSet<Integer>> opcoes = new TreeMap<>();
		for (Peca p : tampa.pecas()) {
			for (Amassado.Zona z : p.formas().keySet()) {
				for (int f = 0; f < Amassado.formas(z); f++) {
					if (t.temForma(z, f)) {
						opcoes.computeIfAbsent(z, k -> new TreeSet<>()).add(f);
					}
				}
			}
		}
		List<Integer> l = new ArrayList<>(List.of(0));
		for (Map.Entry<Amassado.Zona, TreeSet<Integer>> e : opcoes.entrySet()) {
			List<Integer> mais = new ArrayList<>();
			for (int a : l) {
				for (int f : e.getValue()) {
					mais.add(Amassado.com(a, e.getKey(), f));
				}
			}
			l = mais;
		}
		return l.stream().filter(a -> !Amassado.pesado(a, Amassado.Zona.TRASEIRA) && t.aberturaDaTampa(a) != 0).toList();
	}

	private static String formas(int a) {
		StringBuilder s = new StringBuilder();
		for (Amassado.Zona z : Amassado.Zona.values()) {
			if (Amassado.forma(a, z) != 0) {
				s.append(z.nome()).append(' ').append(Amassado.forma(a, z)).append(' ');
			}
		}
		return s.length() == 0 ? "(as formas normais)" : s.toString().trim();
	}

	private static String fmt(double v) {
		return Double.isInfinite(v) ? "nada visível" : String.format(Locale.ROOT, "%.2f", v);
	}

	// ============================================================================================ o .bbmodel e as texturas

	/** O porta_malas do .bbmodel do tipo (os cubos de dentro, com os grupos girados de dentro dele), ou null: o tipo não tem. */
	private static Tampa tampa(TipoDeCarro t) throws IOException {
		Path arq = MODELOS.resolve(t.nome() + ".bbmodel");
		if (!Files.exists(arq)) {
			return null;
		}
		JsonObject json = JsonParser.parseString(Files.readString(arq, StandardCharsets.UTF_8)).getAsJsonObject();
		Map<String, JsonObject> elementos = new HashMap<>();
		for (JsonElement e : json.getAsJsonArray("elements")) {
			elementos.put(e.getAsJsonObject().get("uuid").getAsString(), e.getAsJsonObject());
		}
		JsonObject grupo = null;
		for (JsonElement e : json.getAsJsonArray("outliner")) {
			if (e.isJsonObject() && grupo == null) {
				grupo = achar(e.getAsJsonObject(), "porta_malas");
			}
		}
		if (grupo == null) {
			return null;
		}
		JsonObject res = json.getAsJsonObject("resolution");
		double escalaU = 1;
		double escalaV = 1;
		BufferedImage pintura = ImageIO.read(TEXTURAS.resolve(t.nome() + "_pintura.png").toFile());
		if (res != null && pintura != null) {
			escalaU = pintura.getWidth() / res.get("width").getAsDouble();
			escalaV = pintura.getHeight() / res.get("height").getAsDouble();
		}
		List<Peca> pecas = new ArrayList<>();
		juntar(grupo, new ArrayList<>(), elementos, pecas, escalaU, escalaV);
		return new Tampa(numeros(grupo, "origin"), pecas);
	}

	private static JsonObject achar(JsonObject g, String nome) {
		if (g.get("name").getAsString().equals(nome)) {
			return g;
		}
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonObject()) {
				JsonObject r = achar(f.getAsJsonObject(), nome);
				if (r != null) {
					return r;
				}
			}
		}
		return null;
	}

	/** As peças do grupo e dos de dentro; 'cadeia' são os grupos de dentro do porta_malas até o do cubo (sem ele). */
	private static void juntar(JsonObject g, List<JsonObject> cadeia, Map<String, JsonObject> elementos, List<Peca> pecas, double eu, double ev) {
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonObject()) {
				List<JsonObject> mais = new ArrayList<>(cadeia);
				mais.add(f.getAsJsonObject());
				juntar(f.getAsJsonObject(), mais, elementos, pecas, eu, ev);
				continue;
			}
			JsonObject el = elementos.get(f.getAsString());
			if (el == null) {
				continue;
			}
			Map<Amassado.Zona, Integer> formas = new HashMap<>();
			boolean deAcessorio = false;
			for (JsonObject c : cadeia) {
				String nome = c.get("name").getAsString();
				deAcessorio |= nome.startsWith("extra_");
				Matcher m = FORMA.matcher(nome);
				if (m.find()) {
					formas.put(Amassado.Zona.valueOf(m.group(1).toUpperCase(Locale.ROOT)), Integer.parseInt(m.group(2)));
				}
			}
			if (deAcessorio) {
				// o acessório aparece pelo bit dele: a tampa tem de estar presa sem ele
				continue;
			}
			double[] de = numeros(el, "from");
			double[] ate = numeros(el, "to");
			double[][] cantos = new double[8][3];
			for (int i = 0; i < 8; i++) {
				for (int k = 0; k < 3; k++) {
					cantos[i][k] = (i >> k & 1) == 0 ? de[k] : ate[k];
				}
			}
			if (el.has("rotation")) {
				girar(cantos, numeros(el, "rotation"), numeros(el, "origin"));
			}
			for (int i = cadeia.size() - 1; i >= 0; i--) {
				if (cadeia.get(i).has("rotation")) {
					girar(cantos, numeros(cadeia.get(i), "rotation"), numeros(cadeia.get(i), "origin"));
				}
			}
			boolean solida = Math.abs(ate[0] - de[0]) >= 1 - 1e-6 && Math.abs(ate[1] - de[1]) >= 1 - 1e-6 && Math.abs(ate[2] - de[2]) >= 1 - 1e-6;
			List<double[]> uv = new ArrayList<>();
			JsonObject faces = el.getAsJsonObject("faces");
			for (String face : faces.keySet()) {
				JsonObject fo = faces.getAsJsonObject(face);
				if (!fo.has("uv") || fo.has("texture") && fo.get("texture").isJsonNull()) {
					continue;
				}
				JsonArray r = fo.getAsJsonArray("uv");
				uv.add(new double[] {r.get(0).getAsDouble() * eu, r.get(1).getAsDouble() * ev, r.get(2).getAsDouble() * eu, r.get(3).getAsDouble() * ev});
			}
			pecas.add(new Peca(el.get("name").getAsString(), cantos, solida, formas, uv));
		}
	}

	private static double[] numeros(JsonObject o, String chave) {
		JsonArray a = o.getAsJsonArray(chave);
		return new double[] {a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()};
	}

	/** O giro do Blockbench (graus, mão direita, Rz·Ry·Rx em volta do pivô; o lab/amassados.py, cantos). */
	private static void girar(double[][] pts, double[] graus, double[] pivo) {
		if (Math.abs(graus[0]) < 1e-9 && Math.abs(graus[1]) < 1e-9 && Math.abs(graus[2]) < 1e-9) {
			return;
		}
		double ax = Math.toRadians(graus[0]);
		double ay = Math.toRadians(graus[1]);
		double az = Math.toRadians(graus[2]);
		double[][] rx = {{1, 0, 0}, {0, Math.cos(ax), -Math.sin(ax)}, {0, Math.sin(ax), Math.cos(ax)}};
		double[][] ry = {{Math.cos(ay), 0, Math.sin(ay)}, {0, 1, 0}, {-Math.sin(ay), 0, Math.cos(ay)}};
		double[][] rz = {{Math.cos(az), -Math.sin(az), 0}, {Math.sin(az), Math.cos(az), 0}, {0, 0, 1}};
		double[][] r = vezes(rz, vezes(ry, rx));
		for (double[] p : pts) {
			double x = p[0] - pivo[0];
			double y = p[1] - pivo[1];
			double z = p[2] - pivo[2];
			for (int k = 0; k < 3; k++) {
				p[k] = r[k][0] * x + r[k][1] * y + r[k][2] * z + pivo[k];
			}
		}
	}

	private static double[][] vezes(double[][] a, double[][] b) {
		double[][] c = new double[3][3];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				for (int k = 0; k < 3; k++) {
					c[i][j] += a[i][k] * b[k][j];
				}
			}
		}
		return c;
	}

	/** As camadas que o jogo sempre desenha no vidro v (o CarroRenderer.passadas): a pintura, a pintura 2 (se o tipo tem) e os detalhes. */
	private static List<BufferedImage> camadas(TipoDeCarro t, int v) throws IOException {
		List<BufferedImage> l = new ArrayList<>();
		for (String s : new String[] {"_pintura", "_pintura2"}) {
			Path p = TEXTURAS.resolve(t.nome() + s + ".png");
			if (Files.exists(p)) {
				l.add(ImageIO.read(p.toFile()));
			}
		}
		// o tipo sem os detalhes daquele vidro usa os do inteiro (ModelosDosCarros: os três apontam para o mesmo PNG)
		Path p = TEXTURAS.resolve(t.nome() + "_detalhes_" + VIDROS[v] + ".png");
		if (!Files.exists(p)) {
			p = TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png");
		}
		if (Files.exists(p)) {
			l.add(ImageIO.read(p.toFile()));
		}
		return l;
	}

	/** Um texel opaco (o recorte do jogo: o alfa abaixo de 0,1 some) numa região de UV da peça, em alguma camada. */
	private static boolean visivel(Peca p, List<BufferedImage> camadas) {
		for (double[] r : p.uv()) {
			int u0 = (int) Math.floor(Math.min(r[0], r[2]) + 1e-6);
			int u1 = (int) Math.ceil(Math.max(r[0], r[2]) - 1e-6);
			int v0 = (int) Math.floor(Math.min(r[1], r[3]) + 1e-6);
			int v1 = (int) Math.ceil(Math.max(r[1], r[3]) - 1e-6);
			for (BufferedImage im : camadas) {
				for (int v = Math.max(0, v0); v < Math.min(v1, im.getHeight()); v++) {
					for (int u = Math.max(0, u0); u < Math.min(u1, im.getWidth()); u++) {
						if ((im.getRGB(u, v) >>> 24) > 25) {
							return true;
						}
					}
				}
			}
		}
		return false;
	}

	// ============================================================================================ a geometria

	/** A distância do eixo da dobradiça (a reta pelo pivô, em X; em Y de lado) ao sólido: a do pivô à envoltória da projeção dos cantos. */
	static double distanciaAoEixo(double[][] cantos, double[] pivo, boolean deLado) {
		int i = deLado ? 0 : 1;
		int j = 2;
		List<double[]> pts = new ArrayList<>();
		for (double[] c : cantos) {
			pts.add(new double[] {c[i], c[j]});
		}
		List<double[]> h = envoltoria(pts);
		double[] q = {pivo[i], pivo[j]};
		if (h.size() == 1) {
			return Math.hypot(q[0] - h.get(0)[0], q[1] - h.get(0)[1]);
		}
		if (h.size() == 2) {
			return aoSegmento(q, h.get(0), h.get(1));
		}
		boolean dentro = true;
		double menor = Double.POSITIVE_INFINITY;
		for (int k = 0; k < h.size(); k++) {
			double[] a = h.get(k);
			double[] b = h.get((k + 1) % h.size());
			dentro &= (b[0] - a[0]) * (q[1] - a[1]) - (b[1] - a[1]) * (q[0] - a[0]) >= -1e-9;
			menor = Math.min(menor, aoSegmento(q, a, b));
		}
		return dentro ? 0 : menor;
	}

	/** A envoltória convexa (a cadeia monótona), no sentido anti-horário, sem os pontos repetidos. */
	private static List<double[]> envoltoria(List<double[]> pts) {
		List<double[]> p = new ArrayList<>();
		for (double[] a : pts) {
			if (p.stream().noneMatch(b -> Math.abs(a[0] - b[0]) < 1e-7 && Math.abs(a[1] - b[1]) < 1e-7)) {
				p.add(a);
			}
		}
		p.sort((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
		if (p.size() <= 2) {
			return p;
		}
		List<double[]> baixo = new ArrayList<>();
		for (double[] a : p) {
			while (baixo.size() >= 2 && vira(baixo.get(baixo.size() - 2), baixo.get(baixo.size() - 1), a) <= 1e-12) {
				baixo.remove(baixo.size() - 1);
			}
			baixo.add(a);
		}
		List<double[]> cima = new ArrayList<>();
		for (int k = p.size() - 1; k >= 0; k--) {
			double[] a = p.get(k);
			while (cima.size() >= 2 && vira(cima.get(cima.size() - 2), cima.get(cima.size() - 1), a) <= 1e-12) {
				cima.remove(cima.size() - 1);
			}
			cima.add(a);
		}
		baixo.remove(baixo.size() - 1);
		cima.remove(cima.size() - 1);
		baixo.addAll(cima);
		return baixo;
	}

	private static double vira(double[] o, double[] a, double[] b) {
		return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
	}

	private static double aoSegmento(double[] p, double[] a, double[] b) {
		double ax = b[0] - a[0];
		double ay = b[1] - a[1];
		double l = ax * ax + ay * ay;
		double t = l == 0 ? 0 : Math.max(0, Math.min(1, ((p[0] - a[0]) * ax + (p[1] - a[1]) * ay) / l));
		return Math.hypot(p[0] - a[0] - t * ax, p[1] - a[1] - t * ay);
	}

	/** Duas caixas (giradas) se tocam: nenhum dos eixos separadores (as faces das duas e os produtos das arestas) as separa por mais da folga. */
	static boolean tocam(double[][] a, double[][] b) {
		List<double[]> ea = arestas(a);
		List<double[]> eb = arestas(b);
		List<double[]> eixos = new ArrayList<>();
		for (List<double[]> e : List.of(ea, eb)) {
			eixos.addAll(e);
			for (int i = 0; i < e.size(); i++) {
				for (int j = i + 1; j < e.size(); j++) {
					eixos.add(vetorial(e.get(i), e.get(j)));
				}
			}
		}
		for (double[] u : ea) {
			for (double[] v : eb) {
				eixos.add(vetorial(u, v));
			}
		}
		for (double[] n : eixos) {
			double norma = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
			if (norma < 1e-9) {
				continue;
			}
			double[] pa = projecao(a, n, norma);
			double[] pb = projecao(b, n, norma);
			if (pa[0] > pb[1] + FOLGA || pb[0] > pa[1] + FOLGA) {
				return false;
			}
		}
		return true;
	}

	/** As arestas da caixa (do canto 0 aos cantos 1, 2 e 4), menos as de comprimento 0 (o plano). */
	private static List<double[]> arestas(double[][] c) {
		List<double[]> l = new ArrayList<>();
		for (int k : new int[] {1, 2, 4}) {
			double[] e = {c[k][0] - c[0][0], c[k][1] - c[0][1], c[k][2] - c[0][2]};
			if (Math.abs(e[0]) + Math.abs(e[1]) + Math.abs(e[2]) > 1e-9) {
				l.add(e);
			}
		}
		return l;
	}

	private static double[] vetorial(double[] u, double[] v) {
		return new double[] {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
	}

	private static double[] projecao(double[][] c, double[] n, double norma) {
		double lo = Double.POSITIVE_INFINITY;
		double hi = Double.NEGATIVE_INFINITY;
		for (double[] p : c) {
			double s = (p[0] * n[0] + p[1] * n[1] + p[2] * n[2]) / norma;
			lo = Math.min(lo, s);
			hi = Math.max(hi, s);
		}
		return new double[] {lo, hi};
	}
}
