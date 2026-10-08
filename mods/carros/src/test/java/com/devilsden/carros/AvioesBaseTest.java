package com.devilsden.carros;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;

import com.devilsden.carros.FamiliaDeAviao.Papel;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.core.Direction;

/**
 * A BASE DOS AVIÕES (M4A2a, 08/10/2026; o plano do M4A2, 8.3, e a crítica do plano): as seções de avião (Categoria.AVIAO) e a família
 * jato_medio, na conta do jogo. As medidas e as formas contra os .bbmodel (o equivalente dos testes dos carros que ficaram só para as
 * outras categorias: a crítica, 1), o raio de 10 m e o ALCANCE, as células e o bloco do meio em toda pose, as juntas da fuselagem (a
 * menos de 0,01 px, pela rotação do ModelPart: S·R·S), o espelho das asas, as faces pintadas de seções vizinhas no mesmo plano, as
 * caixas vizinhas, o assento, o mapa das faces contra o Cube do jogo, a escada na porta, o DONO de cada célula (a crítica, 4), a
 * espessura e as colunas debaixo da asa (5), a arte igual nas duas faces da peça plana (11), os tonéis vizinhos iguais (12), a cinta
 * por dentro da casca (13), as chances dos detalhes (18), os nomes (22), as variantes da pintura 2, a pose pelos 3 apoios e a caixa com
 * a altura.
 * <p>
 * TODO TESTE TEM DE PODER FALHAR (a crítica): cada conferência é uma função que devolve a lista dos problemas; o teste confere os dados
 * de verdade (a lista vazia) e, uma vez, um dado estragado de propósito (a lista com o problema).
 */
class AvioesBaseTest {
	private static final Path MODELOS = Path.of("src/main/resources/assets/devilsden_carros/models/carro");
	private static final Path TEXTURAS = Path.of("src/main/resources/assets/devilsden_carros/textures/carro");
	private static final Path AMASSADOS_PY = Path.of("../../lab/amassados.py");
	private static final FamiliaDeAviao JM = FamiliasDeAviao.porId("jato_medio");
	private static final Pattern FORMA = Pattern.compile(".*__(frente|traseira|teto|lado_e|lado_d)_([0-9])$");
	/** O raio de fora da casca da fuselagem (px: lab/veiculos/_aviao.py, R) e a espessura das placas (T). */
	private static final double CASCA = 31.5;
	private static final double ESPESSURA = 2;
	private static final double EIXO = 62;

	// ============================================================================================ a leitura, na conta do jogo

	/** Um grupo do .bbmodel: o nome, a origem e a rotação (graus, como o Blockbench guarda). */
	private record Grupo(String nome, float[] origem, float[] rot) {
	}

	/** Um cubo do .bbmodel: o nome, os grupos (de fora para dentro), o de, o até, a rotação e o pivô, as faces e o uv_offset. */
	private record Cubo(String nome, List<Grupo> grupos, float[] de, float[] ate, float[] rot, float[] pivo, JsonObject faces, float[] uv) {
		boolean em(String grupo) {
			for (Grupo g : this.grupos) {
				if (g.nome().equals(grupo)) {
					return true;
				}
			}
			return false;
		}

		boolean emPrefixo(String prefixo) {
			for (Grupo g : this.grupos) {
				if (g.nome().startsWith(prefixo)) {
					return true;
				}
			}
			return false;
		}

		boolean emSufixo(String sufixo) {
			for (Grupo g : this.grupos) {
				if (g.nome().endsWith(sufixo)) {
					return true;
				}
			}
			return false;
		}

		/** A forma da zona do grupo (0 a normal), ou -1 fora das zonas. */
		int forma() {
			for (Grupo g : this.grupos) {
				Matcher m = FORMA.matcher(g.nome());
				if (m.matches()) {
					return Integer.parseInt(m.group(2));
				}
			}
			return -1;
		}

		/** O grupo do acessório (extra_*), ou null. */
		String extra() {
			for (Grupo g : this.grupos) {
				if (g.nome().startsWith("extra_")) {
					return g.nome();
				}
			}
			return null;
		}

		/** Da geometria de sempre: nem as formas amassadas, nem os acessórios, nem o vidro trincado, nem o de perto. */
		boolean normal() {
			return this.forma() <= 0 && this.extra() == null && !this.em("vidro_trincado") && !this.emPrefixo("perto_");
		}

		boolean nula(String face) {
			JsonObject f = this.faces.getAsJsonObject(face);
			return f == null || f.has("texture") && f.get("texture").isJsonNull();
		}

		/** O ponto do cubo (px, o espaço do gerador) na conta do jogo: a rotação dele no pivô e a dos grupos, de dentro para fora. */
		double[] conta(double x, double y, double z) {
			float[] p = {(float) x, (float) y, (float) z};
			p = girar(p, this.pivo, this.rot);
			for (int i = this.grupos.size() - 1; i >= 0; i--) {
				p = girar(p, this.grupos.get(i).origem(), this.grupos.get(i).rot());
			}
			return new double[] {p[0], p[1], p[2]};
		}

		double[][] cantos() {
			double[][] c = new double[8][];
			for (int i = 0; i < 8; i++) {
				c[i] = this.conta((i & 1) == 0 ? this.de[0] : this.ate[0], (i & 2) == 0 ? this.de[1] : this.ate[1], (i & 4) == 0 ? this.de[2] : this.ate[2]);
			}
			return c;
		}

		/** Os 4 cantos da face (o nome do Blockbench), em volta, na conta do jogo. */
		double[][] face(String nome) {
			int eixo = switch (nome) {
				case "east", "west" -> 0;
				case "up", "down" -> 1;
				default -> 2;
			};
			float fixo = switch (nome) {
				case "east" -> this.ate[0];
				case "west" -> this.de[0];
				case "up" -> this.ate[1];
				case "down" -> this.de[1];
				case "south" -> this.ate[2];
				default -> this.de[2];
			};
			int a = (eixo + 1) % 3;
			int b = (eixo + 2) % 3;
			float[][] q = {{this.de[a], this.de[b]}, {this.ate[a], this.de[b]}, {this.ate[a], this.ate[b]}, {this.de[a], this.ate[b]}};
			double[][] c = new double[4][];
			for (int i = 0; i < 4; i++) {
				double[] p = new double[3];
				p[eixo] = fixo;
				p[a] = q[i][0];
				p[b] = q[i][1];
				c[i] = this.conta(p[0], p[1], p[2]);
			}
			return c;
		}
	}

	/** A rotação do ModelPart (o Quaternionf.rotationZYX do translateAndRotate) no modelo de X e Y trocados: S·R·S. */
	private static float[] girar(float[] p, float[] pivo, float[] r) {
		if (r == null || r[0] == 0 && r[1] == 0 && r[2] == 0) {
			return p;
		}
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX((float) Math.toRadians(r[2]), (float) Math.toRadians(-r[1]), (float) Math.toRadians(-r[0])).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	private static final Map<TipoDeCarro, JsonObject> JSONS = new EnumMap<>(TipoDeCarro.class);
	private static final Map<TipoDeCarro, List<Cubo>> CUBOS = new EnumMap<>(TipoDeCarro.class);

	private static JsonObject json(TipoDeCarro t) throws IOException {
		JsonObject j = JSONS.get(t);
		if (j == null) {
			// get, calcular fora, putIfAbsent; só os aviões ficam guardados (os 31 de antes são lidos uma vez, no teste das
			// variantes: guardar todos passaria da memória do processo dos testes, e os testes que vêm depois caíam)
			JsonObject novo = JsonParser.parseString(Files.readString(MODELOS.resolve(t.nome() + ".bbmodel"), StandardCharsets.UTF_8)).getAsJsonObject();
			if (!t.aviao()) {
				return novo;
			}
			JSONS.putIfAbsent(t, novo);
			j = JSONS.get(t);
		}
		return j;
	}

	/** Solta os modelos guardados no fim (a classe fica carregada até o fim dos testes do mod). */
	@AfterAll
	static void soltar() {
		JSONS.clear();
		CUBOS.clear();
	}

	private static List<Cubo> cubos(TipoDeCarro t) throws IOException {
		List<Cubo> c = CUBOS.get(t);
		if (c == null) {
			JsonObject j = json(t);
			Map<String, JsonObject> porUuid = new HashMap<>();
			for (JsonElement e : j.getAsJsonArray("elements")) {
				porUuid.put(e.getAsJsonObject().get("uuid").getAsString(), e.getAsJsonObject());
			}
			List<Cubo> novos = new ArrayList<>();
			for (JsonElement g : j.getAsJsonArray("outliner")) {
				percorrer(g.getAsJsonObject(), new ArrayList<>(), porUuid, novos);
			}
			CUBOS.putIfAbsent(t, List.copyOf(novos));
			c = CUBOS.get(t);
		}
		return c;
	}

	private static void percorrer(JsonObject g, List<Grupo> cima, Map<String, JsonObject> porUuid, List<Cubo> saida) {
		List<Grupo> estes = new ArrayList<>(cima);
		estes.add(new Grupo(g.get("name").getAsString(), numeros(g, "origin"), g.has("rotation") ? numeros(g, "rotation") : null));
		for (JsonElement f : g.getAsJsonArray("children")) {
			if (f.isJsonPrimitive()) {
				JsonObject el = porUuid.get(f.getAsString());
				saida.add(new Cubo(el.get("name").getAsString(), List.copyOf(estes), numeros(el, "from"), numeros(el, "to"),
						el.has("rotation") ? numeros(el, "rotation") : null, el.has("origin") ? numeros(el, "origin") : new float[3],
						el.getAsJsonObject("faces"), numeros(el, "uv_offset")));
			} else {
				percorrer(f.getAsJsonObject(), estes, porUuid, saida);
			}
		}
	}

	private static float[] numeros(JsonObject o, String chave) {
		JsonArray a = o.getAsJsonArray(chave);
		float[] n = new float[a.size()];
		for (int i = 0; i < n.length; i++) {
			n[i] = a.get(i).getAsFloat();
		}
		return n;
	}

	private static List<TipoDeCarro> avioes() {
		List<TipoDeCarro> a = new ArrayList<>();
		for (TipoDeCarro t : TipoDeCarro.values()) {
			if (t.aviao()) {
				a.add(t);
			}
		}
		return a;
	}

	/** Os nomes dos acessórios do tipo (os grupos extra_* de cima do modelo). */
	private static List<String> extras(TipoDeCarro t) throws IOException {
		List<String> n = new ArrayList<>();
		for (JsonElement g : json(t).getAsJsonArray("outliner").get(0).getAsJsonObject().getAsJsonArray("children")) {
			if (g.isJsonObject() && g.getAsJsonObject().get("name").getAsString().startsWith("extra_")) {
				n.add(g.getAsJsonObject().get("name").getAsString().substring(6));
			}
		}
		return n;
	}

	/** O acessório do cubo está ligado nesses bits? (o cubo sem acessório, sempre) */
	private static boolean ligado(TipoDeCarro t, Cubo c, int extras) {
		String e = c.extra();
		return e == null || (extras & t.bit(e.substring(6))) != 0;
	}

	/** O papel de cada tipo de avião na família (o tonel em degraus é um tonel). */
	private static Papel papel(TipoDeCarro t) {
		if (JM.toneis().contains(t) || t.name().contains("_TONEL_DEGRAUS")) {
			return Papel.TONEL;
		}
		for (int n : JM.comprimentos()) {
			for (FamiliaDeAviao.Secao s : JM.secoes(n)) {
				if (s.tipo() == t) {
					return s.papel();
				}
			}
		}
		throw new IllegalArgumentException(t + " sem papel na família");
	}

	private static Montagem.Acabamento acabamento() {
		return Montagem.Acabamento.simples(0xD8D6CE, 0x2E4262, 1, 1, 0);
	}

	/** O avião montado: as partes e os Carros, na mesma ordem. */
	private record Aviao(List<Montagem.Parte> partes, List<Carro> secoes) {
		int[] ordens() {
			int[] o = new int[this.partes.size()];
			for (int i = 0; i < o.length; i++) {
				o[i] = this.partes.get(i).ordem();
			}
			return o;
		}
	}

	private static Aviao montar(int n, long semente, Montagem.Pose pose) {
		List<Montagem.Parte> partes = Montagem.partes(JM, n, true, semente);
		List<Carro> c = new ArrayList<>();
		for (Montagem.Parte p : partes) {
			c.add(Montagem.carro(p, pose, acabamento(), semente));
		}
		return new Aviao(partes, c);
	}

	/** O ponto do modelo da seção (px, o espaço do gerador) no mundo (blocos): o desenho do CarroRenderer (a pose, a escala). */
	private static double[] noMundo(Carro c, double[] p) {
		double e = c.tipo().escala;
		double[] w = Postura.matriz(c).noMundo(p[0] * e / 16, p[1] * e / 16, p[2] * e / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	private static double dist(double[] a, double[] b) {
		return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
	}

	private static final Montagem.Pose[] POSES = {new Montagem.Pose(1000.3, 70.1, -500.7, 37, -4, 8), new Montagem.Pose(12.5, 64, 7.25, 180, 0, 0),
		new Montagem.Pose(-333.9, 90.4, 51.1, 251, 12, -170)};

	// ============================================================================================ as medidas (a crítica, 1)

	@Test
	void asMedidasEOsGruposBatemComOModelo() throws IOException {
		// o equivalente do CarrosTest.asMedidasBatemComOsModelosDoBlockbench: a largura e o comprimento da geometria normal girada
		// (na conta do jogo, vezes a escala), a altura das caixas, os grupos que o desenho usa
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
			double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
			for (Cubo c : cubos(t)) {
				if (!c.normal() || c.emPrefixo("vidro_") || c.em("rodas") || c.em("aros") || Arrays.equals(c.de(), c.ate())) {
					continue;
				}
				for (double[] p : c.cantos()) {
					for (int i = 0; i < 3; i++) {
						min[i] = Math.min(min[i], p[i] * t.escala);
						max[i] = Math.max(max[i], p[i] * t.escala);
					}
				}
			}
			if (t.largura != (int) Math.ceil(max[0] - min[0] - 1e-6)) {
				problemas.add(t + ": a largura " + t.largura + " e o modelo " + (max[0] - min[0]));
			}
			if (t.comprimento != (int) Math.ceil(max[2] - min[2] - 1e-6)) {
				problemas.add(t + ": o comprimento " + t.comprimento + " e o modelo " + (max[2] - min[2]));
			}
			int alto = Integer.MIN_VALUE;
			for (int[] k : t.caixasDoAviao()) {
				alto = Math.max(alto, k[4]);
			}
			assertEquals(alto, t.alturaMaxima(), t + ": a altura é a da caixa mais alta");
			// os grupos de cima que o desenho lê (o CarroRenderer tolera os dos carros faltando; o gerador escreve vazios)
			Set<String> grupos = new HashSet<>();
			for (Cubo c : cubos(t)) {
				for (Grupo g : c.grupos()) {
					grupos.add(g.nome());
				}
			}
			for (String e : extras(t)) {
				assertTrue(t.bit(e) != 0, t + ": o acessório " + e + " do modelo não está na ficha");
			}
			assertTrue(grupos.contains("carro"), t + ": o grupo carro");
			// a seção não tem as rodas dos carros (as do trem são acessórios): o grupo das rodas fica vazio
			for (Cubo c : cubos(t)) {
				assertFalse(c.em("rodas") || c.em("aros"), t + ": uma peça nas rodas dos carros");
			}
		}
		assertEquals(List.of(), problemas);
	}

	@Test
	void oAviaoOcupaOsBlocosDasCaixas() {
		// o equivalente do CarrosTest.oCarroOcupaOsBlocosDeleComACabineMaisAlta: parada, a seção tem o bloco do meio e as células
		// vão do fundo ao topo das caixas (a origem é o meio da seção, não o chão)
		for (TipoDeCarro t : avioes()) {
			for (float rumo : new float[] {0, 90, 180, 270, 37}) {
				Carro c = new Carro(t, 100.5, 200.5, 70.25, rumo, 0, 0, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
				List<Pegada.Celula> celulas = Pegada.celulas(c);
				assertTrue(Pegada.temMeio(c), t + " " + rumo + ": sem o bloco do meio");
				double topo = -Double.MAX_VALUE;
				double fundo = Double.MAX_VALUE;
				for (Pegada.Celula cel : celulas) {
					topo = Math.max(topo, cel.y() + cel.altura() / 8.0);
					fundo = Math.min(fundo, cel.y());
				}
				double alto = Double.NEGATIVE_INFINITY;
				double baixo = Double.POSITIVE_INFINITY;
				for (int[] k : t.caixasDoAviao()) {
					if (k.length < 7) {
						alto = Math.max(alto, k[4] / 16.0);
						baixo = Math.min(baixo, k[1] / 16.0);
					}
				}
				assertEquals(70.25 + alto, topo, 0.13, t + " " + rumo + ": o topo das células");
				assertTrue(fundo <= 70.25 + baixo + 0.5 && fundo >= 70.25 + baixo - 0.5, t + " " + rumo + ": o fundo das células");
			}
		}
	}

	@Test
	void cadaSecaoCabeNosDezMetrosEOAlcanceFica11() throws IOException {
		assertEquals(11, TipoDeCarro.ALCANCE, "o alcance");
		for (TipoDeCarro t : avioes()) {
			List<double[]> pontos = new ArrayList<>();
			for (Cubo c : cubos(t)) {
				for (double[] p : c.cantos()) {
					pontos.add(new double[] {p[0] * t.escala, p[1] * t.escala, p[2] * t.escala});
				}
			}
			for (int[] k : t.caixasDoAviao()) {
				for (int i = 0; i < 8; i++) {
					pontos.add(new double[] {k[(i & 1) == 0 ? 0 : 3], k[(i & 2) == 0 ? 1 : 4], k[(i & 4) == 0 ? 2 : 5]});
				}
			}
			assertEquals(List.of(), foraDoRaio(t + "", pontos, t.raio));
			assertTrue(t.raio <= 160, t + ": o raio passa de 10 m (" + t.raio + ")");
		}
		// a prova: um canto a 1 px além do raio
		assertEquals(1, foraDoRaio("prova", List.of(new double[] {0, 104, 0}), 103).size());
	}

	private static List<String> foraDoRaio(String quem, List<double[]> pontos, int raio) {
		List<String> p = new ArrayList<>();
		for (double[] q : pontos) {
			double r = Math.sqrt(q[0] * q[0] + q[1] * q[1] + q[2] * q[2]);
			if (r > raio + 1e-6) {
				p.add(quem + ": o canto " + Arrays.toString(q) + " a " + r + " px");
				break;
			}
		}
		return p;
	}

	@Test
	void asCelulasFicamNoAlcanceETemOBlocoDoMeioEmTodaPose() throws IOException {
		// 24 rumos, a rolagem de 0, ±8, ±90 e 180, a inclinação de -10, 0 e 15, com todos os acessórios (o maior alcance)
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			int extras = 0;
			for (String e : extras(t)) {
				extras |= t.bit(e);
			}
			for (int r = 0; r < 24; r++) {
				for (float rol : new float[] {0, 8, -8, 90, -90, 180}) {
					for (float incl : new float[] {-10, 0, 15}) {
						Carro c = new Carro(t, 100.37, 200.81, 70.2, r * 15, incl, rol, Postura.Apoio.CHAO, 0xA8AAAC, -1, 1, 0, 0, -1, -1, 0, extras, 0, 1);
						problemas.addAll(celulas(c, TipoDeCarro.ALCANCE));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: com o alcance de 3, a asa de fora passa dele
		Carro asa = new Carro(TipoDeCarro.AVIAO_JM_ASA_EXT, 100.37, 200.81, 70.2, 0, 0, 0, Postura.Apoio.CHAO, 0, -1, 1, 0, 0, -1, -1, 0, 0, 0, 1);
		assertFalse(celulas(asa, 3).isEmpty(), "a prova do alcance");
	}

	private static List<String> celulas(Carro c, int alcance) {
		List<String> p = new ArrayList<>();
		if (!Pegada.temMeio(c)) {
			p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": sem o bloco do meio");
		}
		for (Pegada.Celula cel : Pegada.celulas(c)) {
			if (Math.abs(cel.x() - c.mestreX()) > alcance || Math.abs(cel.z() - c.mestreZ()) > alcance) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": a célula " + cel + " fora do alcance");
				break;
			}
		}
		return p;
	}

	// ============================================================================================ as juntas e o espelho

	@Test
	void asJuntasDaFuselagemSeEncontramNaContaDoJogo() throws IOException {
		// os cantos da casca (a 31 px ou mais do eixo) no plano da junta, das duas seções, na pose do avião (a inclinação de -4 e a
		// rolagem de 8, a de 180 e a torta): cada canto tem o par a menos de 0,01 px (o meio de cada seção no passo de 1/4096)
		List<String> problemas = new ArrayList<>();
		int juntas = 0;
		double pior = 0;
		for (int n : JM.comprimentos()) {
			for (long semente = 1; semente <= 4; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					for (int i = 0; i + 1 < a.partes().size(); i++) {
						Montagem.Parte pa = a.partes().get(i);
						Montagem.Parte pb = a.partes().get(i + 1);
						if (!pa.secao().papel().daFuselagem() || !pb.secao().papel().daFuselagem()) {
							continue;
						}
						problemas.addAll(junta(pa, a.secoes().get(i), pb, a.secoes().get(i + 1)));
						List<double[]> ca = pontaDaCasca(pa, a.secoes().get(i), true);
						List<double[]> cb = pontaDaCasca(pb, a.secoes().get(i + 1), false);
						pior = Math.max(pior, Math.max(pior(ca, cb), pior(cb, ca)));
						juntas++;
					}
				}
			}
		}
		// a medida do M4A2a (sai no relatório do teste)
		System.out.println(String.format(Locale.ROOT, "[juntas] %d juntas da fuselagem, o pior canto a %.5f px do par", juntas, pior));
		assertTrue(juntas >= 3 * 4 * 3 * 4, "as juntas conferidas: " + juntas);
		assertEquals(List.of(), problemas);
		// a prova: a seção de trás 0,05 px fora do lugar
		Aviao a = montar(2, 1, POSES[0]);
		Carro torta = a.secoes().get(2).comLugar(a.secoes().get(2).x() + 0.05 / 16, a.secoes().get(2).z(), a.secoes().get(2).chao());
		assertFalse(junta(a.partes().get(1), a.secoes().get(1), a.partes().get(2), torta).isEmpty(), "a prova da junta");
	}

	/** Os cantos da casca no plano da junta (a ponta de trás de 'a', a da frente de 'b'; virada, a outra), no mundo (px). */
	private static List<double[]> pontaDaCasca(Montagem.Parte p, Carro c, boolean tras) throws IOException {
		boolean max = tras != p.virada();
		double zPonta = max ? -Double.MAX_VALUE : Double.MAX_VALUE;
		List<double[]> locais = new ArrayList<>();
		for (Cubo cubo : cubos(c.tipo())) {
			if (!cubo.normal() || cubo.emPrefixo("vidro_")) {
				continue;
			}
			for (double[] q : cubo.cantos()) {
				if (Math.hypot(q[0], q[1]) >= CASCA - 0.6) {
					locais.add(q);
					zPonta = max ? Math.max(zPonta, q[2]) : Math.min(zPonta, q[2]);
				}
			}
		}
		List<double[]> saida = new ArrayList<>();
		for (double[] q : locais) {
			if (Math.abs(q[2] - zPonta) < 0.01) {
				double[] w = noMundo(c, q);
				saida.add(new double[] {w[0] * 16, w[1] * 16, w[2] * 16});
			}
		}
		return saida;
	}

	private static List<String> junta(Montagem.Parte pa, Carro a, Montagem.Parte pb, Carro b) throws IOException {
		List<String> p = new ArrayList<>();
		List<double[]> ca = pontaDaCasca(pa, a, true);
		List<double[]> cb = pontaDaCasca(pb, b, false);
		if (ca.size() < 60 || cb.size() < 60) {
			p.add(a.tipo() + " e " + b.tipo() + ": poucos cantos na junta (" + ca.size() + ", " + cb.size() + ")");
		}
		for (double pior : new double[] {pior(ca, cb), pior(cb, ca)}) {
			if (pior >= 0.01) {
				p.add(a.tipo() + (pa.virada() ? " (virado)" : "") + " e " + b.tipo() + (pb.virada() ? " (virado)" : "") + ": um canto sem o par a "
						+ String.format(Locale.ROOT, "%.4f", pior) + " px");
			}
		}
		return p;
	}

	/** A maior distância de um canto de 'a' ao canto mais perto de 'b'. */
	private static double pior(List<double[]> a, List<double[]> b) {
		double pior = 0;
		for (double[] q : a) {
			double perto = Double.MAX_VALUE;
			for (double[] r : b) {
				perto = Math.min(perto, dist(q, r));
			}
			pior = Math.max(pior, perto);
		}
		return pior;
	}

	@Test
	void oEspelhoDaAsaBateEElaEncostaNoTonelDaAsa() {
		// a asa direita é a esquerda girada 180 - diedro: a planta dela é a da esquerda espelhada (a menos de 0,01 px); a ponta da
		// asa de dentro é a raiz da de fora; a raiz da asa de dentro fica dentro da casca do tonel da asa (sem fresta)
		List<String> problemas = new ArrayList<>();
		Montagem.Pose pose = new Montagem.Pose(0, 0, 0, 180, 0, 0);
		for (int n : JM.comprimentos()) {
			Aviao a = montar(n, 7, pose);
			Map<String, Carro> pecas = new HashMap<>();
			for (int i = 0; i < a.partes().size(); i++) {
				FamiliaDeAviao.Secao s = a.partes().get(i).secao();
				if (s.papel().espelhada()) {
					pecas.put(s.papel() + (s.lado() < 0 ? "e" : "d"), a.secoes().get(i));
				}
			}
			for (TipoDeCarro t : new TipoDeCarro[] {TipoDeCarro.AVIAO_JM_ASA_INT, TipoDeCarro.AVIAO_JM_ASA_EXT}) {
				Papel papel = papel(t);
				problemas.addAll(espelho(pecas.get(papel + "e"), pecas.get(papel + "d"), JM.planta(t)));
			}
			double[][] pi = JM.planta(TipoDeCarro.AVIAO_JM_ASA_INT);
			double[][] pe = JM.planta(TipoDeCarro.AVIAO_JM_ASA_EXT);
			for (String lado : new String[] {"e", "d"}) {
				Carro ci = pecas.get(Papel.ASA_INT + lado);
				Carro ce = pecas.get(Papel.ASA_EXT + lado);
				// a ponta da asa de dentro (os pontos 1 e 2: o bordo de ataque e o de fuga) é a raiz da de fora (0 e 3)
				if (dist(planta(ci, pi[1]), planta(ce, pe[0])) * 16 >= 0.01 || dist(planta(ci, pi[2]), planta(ce, pe[3])) * 16 >= 0.01) {
					problemas.add(n + " tonéis, lado " + lado + ": a ponta da asa de dentro longe da raiz da de fora");
				}
				// a raiz da asa de dentro (0 e 3) dentro da casca
				for (int k : new int[] {0, 3}) {
					double[] r = planta(ci, pi[k]);
					double dy = r[1] * 16 - EIXO;
					double meia = Math.sqrt(CASCA * CASCA - dy * dy);
					if (Math.abs(r[0] * 16) >= meia) {
						problemas.add(n + " tonéis, lado " + lado + ": a raiz da asa fora da casca (" + r[0] * 16 + " px, a casca em " + meia + ")");
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: a asa direita com a rolagem 0,1 grau a mais
		Aviao a = montar(2, 7, pose);
		Carro esq = null;
		Carro dir = null;
		for (int i = 0; i < a.partes().size(); i++) {
			FamiliaDeAviao.Secao s = a.partes().get(i).secao();
			if (s.papel() == Papel.ASA_EXT) {
				if (s.lado() < 0) {
					esq = a.secoes().get(i);
				} else {
					dir = a.secoes().get(i).comAngulos(a.secoes().get(i).inclinacao(), a.secoes().get(i).rolagem() + 0.1F);
				}
			}
		}
		assertFalse(espelho(esq, dir, JM.planta(TipoDeCarro.AVIAO_JM_ASA_EXT)).isEmpty(), "a prova do espelho");
	}

	/** O ponto da planta (px, a peça em escala cheia, y 0) no mundo (blocos). */
	private static double[] planta(Carro c, double[] p) {
		double[] w = Postura.matriz(c).noMundo(p[0] / 16, 0, p[1] / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	private static List<String> espelho(Carro esq, Carro dir, double[][] planta) {
		List<String> p = new ArrayList<>();
		for (double[] q : planta) {
			double[] e = planta(esq, q);
			double[] d = planta(dir, q);
			double[] espelhado = {-e[0], e[1], e[2]};
			if (dist(espelhado, d) * 16 >= 0.01) {
				p.add(esq.tipo() + ": o ponto " + Arrays.toString(q) + " da planta a " + dist(espelhado, d) * 16 + " px do espelho");
			}
		}
		return p;
	}

	// ============================================================================================ faces e caixas das vizinhas

	/** Uma face pintada no mundo (px): os 4 cantos, a normal, o lado de fora e o quanto vai em cada eixo. */
	private record Face(String dono, double[][] cantos, double[] normal, double d, double[] min, double[] max) {
	}

	private static List<Face> facesPintadas(Carro c, int extras) throws IOException {
		List<Face> f = new ArrayList<>();
		for (Cubo cubo : cubos(c.tipo())) {
			boolean acessorio = cubo.extra() != null;
			if (cubo.forma() > 0 || cubo.em("vidro_trincado") || cubo.emPrefixo("perto_") || acessorio && !ligado(c.tipo(), cubo, extras)) {
				continue;
			}
			for (String nome : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (cubo.nula(nome)) {
					continue;
				}
				double[][] q = cubo.face(nome);
				double[][] w = new double[4][];
				double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
				double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
				for (int i = 0; i < 4; i++) {
					double[] m = noMundo(c, q[i]);
					w[i] = new double[] {m[0] * 16, m[1] * 16, m[2] * 16};
					for (int k = 0; k < 3; k++) {
						min[k] = Math.min(min[k], w[i][k]);
						max[k] = Math.max(max[k], w[i][k]);
					}
				}
				double[] u = sub(w[1], w[0]);
				double[] v = sub(w[3], w[0]);
				double[] n = cruz(u, v);
				double t = Math.sqrt(dot(n, n));
				if (t < 1e-9) {
					continue;
				}
				// a face recuada 0,01 px de cada lado: duas faces que só se encostam na junta (com a sobra do passo de 1/4096 bloco,
				// 0,004 px) não brigam; a briga de verdade tem largura
				double lu = Math.sqrt(dot(u, u));
				double lv = Math.sqrt(dot(v, v));
				if (lu < 0.03 || lv < 0.03) {
					continue;
				}
				double[] eu = {u[0] / lu * 0.01, u[1] / lu * 0.01, u[2] / lu * 0.01};
				double[] ev = {v[0] / lv * 0.01, v[1] / lv * 0.01, v[2] / lv * 0.01};
				w[0] = new double[] {w[0][0] + eu[0] + ev[0], w[0][1] + eu[1] + ev[1], w[0][2] + eu[2] + ev[2]};
				w[1] = new double[] {w[1][0] - eu[0] + ev[0], w[1][1] - eu[1] + ev[1], w[1][2] - eu[2] + ev[2]};
				w[2] = new double[] {w[2][0] - eu[0] - ev[0], w[2][1] - eu[1] - ev[1], w[2][2] - eu[2] - ev[2]};
				w[3] = new double[] {w[3][0] + eu[0] - ev[0], w[3][1] + eu[1] - ev[1], w[3][2] + eu[2] - ev[2]};
				n = new double[] {n[0] / t, n[1] / t, n[2] / t};
				f.add(new Face(c.tipo() + "/" + cubo.nome() + "/" + nome, w, n, dot(n, w[0]), min, max));
			}
		}
		return f;
	}

	private static double[] sub(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	private static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	private static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}

	/** As faces pintadas de 'a' e de 'b' que dividem o mesmo plano (a menos de 0,01 px) com área em comum (o z-fighting). */
	private static List<String> brigas(List<Face> a, List<Face> b) {
		// a grade de 8 px pelo meio de cada face de 'b'
		Map<Long, List<Face>> grade = new HashMap<>();
		for (Face f : b) {
			for (long k : chaves(f.min(), f.max())) {
				grade.computeIfAbsent(k, x -> new ArrayList<>()).add(f);
			}
		}
		List<String> p = new ArrayList<>();
		Set<String> vistas = new HashSet<>();
		for (Face f : a) {
			for (long k : chaves(f.min(), f.max())) {
				for (Face g : grade.getOrDefault(k, List.of())) {
					if (Math.abs(Math.abs(dot(f.normal(), g.normal())) - 1) > 1e-6 || Math.abs(dot(f.normal(), g.cantos()[0]) - f.d()) > 0.01) {
						continue;
					}
					boolean longe = false;
					for (int i = 0; i < 3; i++) {
						longe |= f.min()[i] > g.max()[i] + 0.01 || g.min()[i] > f.max()[i] + 0.01;
					}
					if (longe || !vistas.add(f.dono() + "|" + g.dono())) {
						continue;
					}
					double area = areaComum(f, g);
					if (area > 0.01) {
						p.add(f.dono() + " e " + g.dono() + String.format(Locale.ROOT, " (%.2f px²)", area));
					}
				}
			}
		}
		return p;
	}

	private static List<Long> chaves(double[] min, double[] max) {
		List<Long> k = new ArrayList<>();
		int x0 = (int) Math.floor(min[0] / 8);
		int x1 = (int) Math.floor(max[0] / 8);
		int z0 = (int) Math.floor(min[2] / 8);
		int z1 = (int) Math.floor(max[2] / 8);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				k.add(((long) x << 32) ^ (z & 0xFFFFFFFFL));
			}
		}
		return k;
	}

	/** A área em comum das duas faces (no plano da primeira): o recorte de um quadrilátero convexo pelo outro. */
	private static double areaComum(Face f, Face g) {
		double[] n = f.normal();
		double[] u = Math.abs(n[0]) < 0.9 ? cruz(n, new double[] {1, 0, 0}) : cruz(n, new double[] {0, 1, 0});
		double tu = Math.sqrt(dot(u, u));
		u = new double[] {u[0] / tu, u[1] / tu, u[2] / tu};
		double[] v = cruz(n, u);
		List<double[]> pa = new ArrayList<>();
		List<double[]> pb = new ArrayList<>();
		for (int i = 0; i < 4; i++) {
			pa.add(new double[] {dot(f.cantos()[i], u), dot(f.cantos()[i], v)});
			pb.add(new double[] {dot(g.cantos()[i], u), dot(g.cantos()[i], v)});
		}
		anti(pa);
		anti(pb);
		List<double[]> r = pa;
		for (int i = 0; i < pb.size() && !r.isEmpty(); i++) {
			double[] e0 = pb.get(i);
			double[] e1 = pb.get((i + 1) % pb.size());
			List<double[]> saida = new ArrayList<>();
			for (int j = 0; j < r.size(); j++) {
				double[] p = r.get(j);
				double[] q = r.get((j + 1) % r.size());
				double sp = lado(e0, e1, p);
				double sq = lado(e0, e1, q);
				if (sp >= 0) {
					saida.add(p);
				}
				if (sp >= 0 != sq >= 0) {
					double t = sp / (sp - sq);
					saida.add(new double[] {p[0] + t * (q[0] - p[0]), p[1] + t * (q[1] - p[1])});
				}
			}
			r = saida;
		}
		return Math.abs(area(r));
	}

	private static double lado(double[] a, double[] b, double[] p) {
		return (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]);
	}

	private static double area(List<double[]> p) {
		double s = 0;
		for (int i = 0; i < p.size(); i++) {
			double[] a = p.get(i);
			double[] b = p.get((i + 1) % p.size());
			s += a[0] * b[1] - b[0] * a[1];
		}
		return s / 2;
	}

	private static void anti(List<double[]> p) {
		if (area(p) < 0) {
			java.util.Collections.reverse(p);
		}
	}

	/** As seções vizinhas (as caixas dos cantos das faces se tocam). */
	private static boolean vizinhas(List<Face> a, List<Face> b) {
		double[] amin = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
		double[] amax = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		double[] bmin = amin.clone();
		double[] bmax = amax.clone();
		for (Face f : a) {
			for (int i = 0; i < 3; i++) {
				amin[i] = Math.min(amin[i], f.min()[i]);
				amax[i] = Math.max(amax[i], f.max()[i]);
			}
		}
		for (Face f : b) {
			for (int i = 0; i < 3; i++) {
				bmin[i] = Math.min(bmin[i], f.min()[i]);
				bmax[i] = Math.max(bmax[i], f.max()[i]);
			}
		}
		for (int i = 0; i < 3; i++) {
			if (amin[i] > bmax[i] + 0.05 || bmin[i] > amax[i] + 0.05) {
				return false;
			}
		}
		return true;
	}

	@Test
	void nenhumaFacePintadaDeSecoesVizinhasNoMesmoPlano() throws IOException {
		// duas faces pintadas de seções diferentes, uma por cima da outra, brigam na profundidade do jogo (o TrensTest confere dentro
		// de cada modelo; aqui, entre as seções do avião montado, com os acessórios que a montagem liga)
		List<String> problemas = new ArrayList<>();
		int pares = 0;
		for (int n : JM.comprimentos()) {
			Aviao a = montar(n, 3, POSES[0]);
			List<List<Face>> faces = new ArrayList<>();
			for (int i = 0; i < a.secoes().size(); i++) {
				faces.add(facesPintadas(a.secoes().get(i), a.secoes().get(i).extras()));
			}
			for (int i = 0; i < faces.size(); i++) {
				for (int j = i + 1; j < faces.size(); j++) {
					if (vizinhas(faces.get(i), faces.get(j))) {
						pares++;
						problemas.addAll(brigas(faces.get(i), faces.get(j)));
					}
				}
			}
		}
		assertTrue(pares >= 3 * 10, "os pares de vizinhas: " + pares);
		assertEquals(List.of(), problemas);
		// a prova: uma seção contra ela mesma
		Aviao a = montar(1, 3, POSES[0]);
		List<Face> tonel = facesPintadas(a.secoes().get(1), a.secoes().get(1).extras());
		assertFalse(brigas(tonel, tonel.subList(0, 40)).isEmpty(), "a prova das faces");
	}

	/** Uma caixa no mundo (blocos): o meio, os 3 eixos e as meias medidas. */
	private record Caixa3(String dono, double[] c, double[][] e, double[] h) {
	}

	private static List<Caixa3> caixas(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] o = m.noMundo(0, 0, 0);
		double[][] eixos = new double[3][];
		for (int i = 0; i < 3; i++) {
			double[] w = m.noMundo(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0);
			eixos[i] = sub(w, o);
		}
		List<Caixa3> saida = new ArrayList<>();
		int i = 0;
		for (double[] k : c.tipo().caixas(c.rodas(), c.amassado(), c.extras())) {
			double[] w = m.noMundo((k[0] + k[3]) / 2, (k[1] + k[4]) / 2, (k[2] + k[5]) / 2);
			saida.add(new Caixa3(c.tipo() + "#" + i++, new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]}, eixos,
					new double[] {(k[3] - k[0]) / 2, (k[4] - k[1]) / 2, (k[5] - k[2]) / 2}));
		}
		return saida;
	}

	/** As duas caixas se cruzam mais que 'folga' (blocos)? Os eixos separados (o SAT das caixas orientadas). */
	private static boolean cruzam(Caixa3 a, Caixa3 b, double folga) {
		List<double[]> eixos = new ArrayList<>();
		for (int i = 0; i < 3; i++) {
			eixos.add(a.e()[i]);
			eixos.add(b.e()[i]);
			for (int j = 0; j < 3; j++) {
				double[] x = cruz(a.e()[i], b.e()[j]);
				if (dot(x, x) > 1e-10) {
					eixos.add(x);
				}
			}
		}
		double[] d = sub(b.c(), a.c());
		for (double[] l : eixos) {
			double t = Math.sqrt(dot(l, l));
			double[] u = {l[0] / t, l[1] / t, l[2] / t};
			double ra = 0;
			double rb = 0;
			for (int i = 0; i < 3; i++) {
				ra += a.h()[i] * Math.abs(dot(a.e()[i], u));
				rb += b.h()[i] * Math.abs(dot(b.e()[i], u));
			}
			if (Math.abs(dot(d, u)) >= ra + rb - folga) {
				return false;
			}
		}
		return true;
	}

	@Test
	void asCaixasDeSecoesVizinhasNaoSeCruzam() {
		// as caixas da colisão (com os acessórios da montagem) de duas seções não entram uma na outra (encostar pode): a célula
		// disputada fica só na junta, e o dono dela é um (a crítica, 4)
		List<String> problemas = new ArrayList<>();
		for (int n : JM.comprimentos()) {
			for (Montagem.Pose pose : POSES) {
				Aviao a = montar(n, 5, pose);
				for (int i = 0; i < a.secoes().size(); i++) {
					for (int j = i + 1; j < a.secoes().size(); j++) {
						for (Caixa3 x : caixas(a.secoes().get(i))) {
							for (Caixa3 y : caixas(a.secoes().get(j))) {
								if (cruzam(x, y, 0.02 / 16)) {
									problemas.add(n + " tonéis: " + x.dono() + " e " + y.dono());
								}
							}
						}
					}
				}
			}
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(20, problemas.size())));
		// a prova: duas caixas que se cruzam e duas que só se tocam
		double[][] eixos = {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
		assertTrue(cruzam(new Caixa3("a", new double[] {0, 0, 0}, eixos, new double[] {1, 1, 1}),
				new Caixa3("b", new double[] {1.5, 0.5, 0}, eixos, new double[] {1, 1, 1}), 0.001), "a prova das caixas");
		assertFalse(cruzam(new Caixa3("a", new double[] {0, 0, 0}, eixos, new double[] {1, 1, 1}),
				new Caixa3("b", new double[] {2, 0.5, 0}, eixos, new double[] {1, 1, 1}), 0.001), "as caixas que só se tocam");
	}

	@Test
	void aSecaoDeAviaoNaoAssenta() {
		// a pose da seção é rígida, em volta do meio dela: o aplicar não move (o assento é dos veículos de rodas)
		for (TipoDeCarro t : avioes()) {
			for (float rol : new float[] {0, 30, 90, 175, -120}) {
				assertEquals(List.of(), movidas(t, rol), t + " " + rol);
			}
		}
		// a prova: o carro deitado assenta
		assertFalse(movidas(TipoDeCarro.SEDA, 90).isEmpty(), "a prova do assento");
	}

	private static List<String> movidas(TipoDeCarro t, float rol) {
		List<String> p = new ArrayList<>();
		Postura.aplicar(t, 37, 4, rol, 0, 0, 0, new Postura.Destino() {
			@Override
			public void mover(double x, double y, double z) {
				if (Math.abs(x) + Math.abs(y) + Math.abs(z) > 1e-12) {
					p.add(t + ": moveu " + x + ", " + y + ", " + z);
				}
			}

			@Override
			public void girarX(double graus) {
			}

			@Override
			public void girarY(double graus) {
			}

			@Override
			public void girarZ(double graus) {
			}
		});
		return p;
	}

	// ============================================================================================ o mapa das faces (o Cube do jogo)

	/**
	 * O plano de cada polígono do Cube do jogo no modelo (net.minecraft.client.model.geom.ModelPart.Cube, 1.20.1; python
	 * lab/fonte_mc.py ModelPart): {o eixo, 0 o menor ou 1 o maior}. O DOWN tem os vértices em minY (vertex, 2, 5 e 6), o UP em maxY,
	 * o WEST em minX, o EAST em maxX, o NORTH em minZ, o SOUTH em maxZ.
	 */
	private static int[] planoDoJogo(Direction d) {
		return switch (d) {
			case DOWN -> new int[] {1, 0};
			case UP -> new int[] {1, 1};
			case WEST -> new int[] {0, 0};
			case EAST -> new int[] {0, 1};
			case NORTH -> new int[] {2, 0};
			case SOUTH -> new int[] {2, 1};
		};
	}

	/**
	 * A região da textura do polígono 'd' do Cube (o mesmo arquivo: i e j o texOffs, o uv_offset; k, l e m a largura, a altura e o
	 * fundo do cubo): {du, dv, largura, altura} a partir do uv_offset.
	 */
	private static double[] regiaoDoJogo(Direction d, double k, double l, double m) {
		return switch (d) {
			// (i + m, j) a (i + m + k, j + m)
			case DOWN -> new double[] {m, 0, k, m};
			// (i + m + k, j) a (i + m + 2k, j + m)
			case UP -> new double[] {m + k, 0, k, m};
			// (i, j + m) a (i + m, j + m + l)
			case WEST -> new double[] {0, m, m, l};
			// (i + m, j + m) a (i + m + k, j + m + l)
			case NORTH -> new double[] {m, m, k, l};
			// (i + m + k, j + m) a (i + 2m + k, j + m + l)
			case EAST -> new double[] {m + k, m, m, l};
			// (i + 2m + k, j + m) a (i + 2m + 2k, j + m + l)
			case SOUTH -> new double[] {2 * m + k, m, k, l};
		};
	}

	@Test
	void oMapaDasFacesEODoCubeDoJogo() throws IOException {
		// o gerador escreve as faces no espaço dele; o modelo do jogo tem o X e o Y trocados de sinal (ModeloDoCarro): a face "east"
		// (o +x do gerador) fica no menor x do modelo, o polígono WEST do Cube; a "up", no menor y, o DOWN. O FacesDoModelo diz isso, e
		// a região da textura de cada face pintada do .bbmodel é a que o Cube lê do uv_offset para aquele polígono
		Map<String, int[]> doGerador = Map.of("east", new int[] {0, 1}, "west", new int[] {0, 0}, "up", new int[] {1, 1}, "down", new int[] {1, 0},
				"north", new int[] {2, 0}, "south", new int[] {2, 1});
		for (Map.Entry<String, int[]> e : doGerador.entrySet()) {
			int[] g = e.getValue();
			// o X e o Y trocam de sinal: o maior vira o menor; o Z fica
			int[] noModelo = {g[0], g[0] == 2 ? g[1] : 1 - g[1]};
			assertTrue(Arrays.equals(noModelo, planoDoJogo(FacesDoModelo.direcao(e.getKey()))), e.getKey() + ": o polígono do Cube");
		}
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(regioes(t, FacesDoModelo::direcao));
		}
		assertEquals(List.of(), problemas.subList(0, Math.min(10, problemas.size())));
		// a prova: o mapa sem trocar o X (a east no EAST)
		assertFalse(regioes(TipoDeCarro.AVIAO_JM_TONEL_A, n -> n.equals("east") ? Direction.EAST : n.equals("west") ? Direction.WEST
				: FacesDoModelo.direcao(n)).isEmpty(), "a prova do mapa");
	}

	private static List<String> regioes(TipoDeCarro t, java.util.function.Function<String, Direction> mapa) throws IOException {
		List<String> p = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			double w = Math.abs(c.ate()[0] - c.de()[0]);
			double h = Math.abs(c.ate()[1] - c.de()[1]);
			double d = Math.abs(c.ate()[2] - c.de()[2]);
			for (String nome : new String[] {"north", "south", "east", "west", "up", "down"}) {
				if (c.nula(nome)) {
					continue;
				}
				JsonArray uv = c.faces().getAsJsonObject(nome).getAsJsonArray("uv");
				double u0 = Math.min(uv.get(0).getAsDouble(), uv.get(2).getAsDouble()) - c.uv()[0];
				double v0 = Math.min(uv.get(1).getAsDouble(), uv.get(3).getAsDouble()) - c.uv()[1];
				double lu = Math.abs(uv.get(2).getAsDouble() - uv.get(0).getAsDouble());
				double lv = Math.abs(uv.get(3).getAsDouble() - uv.get(1).getAsDouble());
				double[] r = regiaoDoJogo(mapa.apply(nome), w, h, d);
				if (Math.abs(u0 - r[0]) > 1e-3 || Math.abs(v0 - r[1]) > 1e-3 || Math.abs(lu - r[2]) > 1e-3 || Math.abs(lv - r[3]) > 1e-3) {
					p.add(t + "/" + c.nome() + "/" + nome + ": a região " + u0 + "," + v0 + " " + lu + "x" + lv + " e a do jogo " + Arrays.toString(r));
				}
			}
		}
		return p;
	}

	// ============================================================================================ a escada na porta

	@Test
	void aEscadaDoPatioAlcancaAPortaDoJatoMedio() {
		for (int n : JM.comprimentos()) {
			assertEquals(List.of(), porta(JM.porta(n)), n + " tonéis");
		}
		// a prova: a soleira a 7 m passa da lança do lugar
		assertFalse(porta(new double[] {-30.5, 7 * 16, -158}).isEmpty(), "a prova da porta");
	}

	private static List<String> porta(double[] porta) {
		List<String> p = new ArrayList<>();
		double soleira = porta[1] / 16;
		double lanca = NoAeroporto.lancaPara(soleira);
		if (Math.abs(NoAeroporto.alturaDaPlataforma(lanca) - soleira) > 1e-9) {
			p.add("a plataforma não chega na soleira " + soleira);
		}
		if (lanca < 0 || lanca > NoAeroporto.LANCA_DO_LUGAR) {
			p.add("a lança " + lanca + " fora de 0 a " + NoAeroporto.LANCA_DO_LUGAR);
		}
		if (Math.abs(soleira - NoAeroporto.ALTURA_DA_PLATAFORMA) > 1e-9) {
			p.add("a soleira " + soleira + " não é a do pátio (" + NoAeroporto.ALTURA_DA_PLATAFORMA + ")");
		}
		if (porta[0] >= 0 || Math.abs(porta[0]) / 16 > NoAeroporto.MEIA_FUSELAGEM) {
			p.add("a porta 1E fora do lado esquerdo do casco: " + porta[0]);
		}
		return p;
	}

	// ============================================================================================ as formas e o vidro (a crítica, 1)

	/** A tabela FORMAS_AVIAO do lab/amassados.py: o papel, e os nomes das formas de cada zona. */
	private static Map<String, String[][]> formasDoPython() throws IOException {
		String s = Files.readString(AMASSADOS_PY, StandardCharsets.UTF_8).replace("\r\n", "\n");
		int ini = s.indexOf("FORMAS_AVIAO = {");
		int fim = s.indexOf("\n}\n", ini);
		String bloco = s.substring(ini, fim);
		Map<String, String[][]> t = new TreeMap<>();
		Matcher papel = Pattern.compile("\"(\\w+)\": \\{(.*?)\\}", Pattern.DOTALL).matcher(bloco);
		while (papel.find()) {
			String[][] zonas = new String[5][];
			Matcher zona = Pattern.compile("\"(frente|traseira|teto|lado_e|lado_d)\": \\(([^)]*)\\)").matcher(papel.group(2));
			while (zona.find()) {
				List<String> nomes = new ArrayList<>();
				Matcher nome = Pattern.compile("\"(\\w+)\"").matcher(zona.group(2));
				while (nome.find()) {
					nomes.add(nome.group(1));
				}
				zonas[Amassado.Zona.valueOf(zona.group(1).toUpperCase(Locale.ROOT)).ordinal()] = nomes.toArray(new String[0]);
			}
			t.put(papel.group(1), zonas);
		}
		return t;
	}

	private static List<String> compararFormas(Map<String, String[][]> py) {
		List<String> p = new ArrayList<>();
		if (!py.keySet().equals(new HashSet<>(AmassadoDoAviao.chaves()))) {
			p.add("os papéis: " + py.keySet() + " e " + AmassadoDoAviao.chaves());
		}
		for (String chave : AmassadoDoAviao.chaves()) {
			for (Amassado.Zona z : Amassado.Zona.values()) {
				String[] java = AmassadoDoAviao.nomes(chave, z);
				String[] python = py.containsKey(chave) ? py.get(chave)[z.ordinal()] : null;
				if (!Arrays.equals(java, python)) {
					p.add(chave + " " + z + ": " + Arrays.toString(java) + " e " + Arrays.toString(python));
				}
			}
		}
		return p;
	}

	@Test
	void asFormasDoAviaoBatemComOModeloEComOPython() throws IOException {
		// a tabela dos nomes mora em dois lugares (o AmassadoDoAviao e o FORMAS_AVIAO): iguais; cada tipo tem, em cada zona, as formas
		// do papel dele, e o modelo tem o grupo de cada uma (o marcador garante o da forma que tira tudo)
		Map<String, String[][]> py = formasDoPython();
		assertEquals(List.of(), compararFormas(py));
		for (TipoDeCarro t : avioes()) {
			String chave = AmassadoDoAviao.chave(papel(t));
			Set<String> grupos = new HashSet<>();
			for (Cubo c : cubos(t)) {
				for (Grupo g : c.grupos()) {
					grupos.add(g.nome());
				}
			}
			for (Amassado.Zona z : Amassado.Zona.values()) {
				int quantas = AmassadoDoAviao.nomes(chave, z).length;
				for (int f = 1; f < 8; f++) {
					String sufixo = "__" + z.nome() + "_" + f;
					boolean noModelo = grupos.stream().anyMatch(g -> g.endsWith(sufixo));
					assertEquals(f < quantas, t.temForma(z, f), t + ": a ficha e a forma " + sufixo);
					assertEquals(f < quantas, noModelo, t + ": o modelo e a forma " + sufixo);
				}
			}
		}
		// as formas da destruição: a ruptura nas pontas da fuselagem, a do flap avesso no lado direito
		assertEquals(AmassadoDoAviao.RUPTURA, AmassadoDoAviao.indice(Papel.TONEL, Amassado.Zona.FRENTE, "ruptura"));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO_AVESSO, AmassadoDoAviao.flapPendurado(1));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO, AmassadoDoAviao.flapPendurado(-1));
		assertEquals(AmassadoDoAviao.FLAP_PENDURADO_AVESSO, AmassadoDoAviao.indice(Papel.ASA_EXT, Amassado.Zona.TRASEIRA, "flap_pendurado_avesso"));
		// a prova: o Python sem uma forma
		Map<String, String[][]> torta = new TreeMap<>(py);
		String[][] f = torta.get("motor").clone();
		f[0] = new String[] {"normal"};
		torta.put("motor", f);
		assertFalse(compararFormas(torta).isEmpty(), "a prova das formas");
	}

	@Test
	void oVidroDoAviaoFicaNosGruposEOsDetalhesNumPngSo() throws IOException {
		// o equivalente do TrensTest.oQueNaoTemVidroTemUmDetalheSo: a seção de avião tem um PNG de detalhes só (o vidro trincado é
		// pintado no mesmo PNG, num grupo à parte); o vidro inteiro e o trincado têm as mesmas peças
		for (TipoDeCarro t : avioes()) {
			assertTrue(Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_inteiro.png")), t + ": os detalhes");
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_trincado.png")), t + ": o detalhe do vidro trincado à parte");
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_detalhes_sem.png")), t + ": o detalhe sem o vidro à parte");
			int inteiro = 0;
			int trincado = 0;
			for (Cubo c : cubos(t)) {
				inteiro += c.em("vidro_inteiro") ? 1 : 0;
				trincado += c.em("vidro_trincado") ? 1 : 0;
			}
			assertEquals(inteiro, trincado, t + ": o vidro inteiro e o trincado");
		}
		int vidros = 0;
		for (Cubo c : cubos(TipoDeCarro.AVIAO_JM_NARIZ)) {
			vidros += c.em("vidro_inteiro") ? 1 : 0;
		}
		assertTrue(vidros > 6, "o nariz tem os vidros da cabine e as janelas");
	}

	// ============================================================================================ o dono de cada célula (a crítica, 4)

	/** O Carro que o jogo refaz da ficha do bloco (CarroBlockEntity: o meio relativo ao bloco, em float). */
	private static Carro doBloco(Carro c, int mx, int my, int mz) {
		float dx = (float) (c.x() - mx);
		float dy = (float) (c.chao() - my);
		float dz = (float) (c.z() - mz);
		return new Carro(c.tipo(), mx + dx, mz + dz, my + dy, c.rumo(), c.inclinacao(), c.rolagem(), c.apoio(), c.cor(), c.cor2(), c.ferrugem(),
				c.vidro(), c.rodas(), c.portaAberta(), c.portaFaltando(), c.amassado(), c.extras(), 0, 0);
	}

	/** A dona da célula pela regra do jogo (ParteDoCarro: entre as que têm a célula, Montagem.ganha), ou -1. */
	private static int dona(List<Carro> secoes, int[] ordens, List<Set<Long>> todas, long k, int x, int z) {
		int melhor = -1;
		int raiosMelhor = -1;
		for (int i = 0; i < secoes.size(); i++) {
			if (!todas.get(i).contains(k)) {
				continue;
			}
			int r = Pegada.raios(secoes.get(i), x, z);
			if (melhor < 0 || Montagem.ganha(r, ordens[i], raiosMelhor, ordens[melhor])) {
				melhor = i;
				raiosMelhor = r;
			}
		}
		return melhor;
	}

	private static List<Set<Long>> todasAsCelulas(List<Carro> secoes) {
		List<Set<Long>> t = new ArrayList<>();
		for (Carro c : secoes) {
			Set<Long> s = new HashSet<>();
			for (Pegada.Celula cel : Pegada.celulas(c)) {
				s.add(Montagem.chave(cel.x(), cel.y(), cel.z()));
			}
			t.add(s);
		}
		return t;
	}

	/**
	 * Quebrar cada célula do avião (a regra do jogo): a seção dona sai, e só as células dela. 'comDono': o desmontar respeita o dono
	 * (o de agora); sem ele, tira todas as células da seção (o de antes do M4A2a).
	 */
	private static List<String> quebrar(List<Carro> secoes, int[] ordens, List<Set<Long>> donos, boolean comDono) {
		List<String> p = new ArrayList<>();
		List<Set<Long>> todas = todasAsCelulas(secoes);
		// a dona de cada célula pela regra do jogo (o acharMestre), uma vez
		Map<Long, Integer> dona = new HashMap<>();
		for (int i = 0; i < secoes.size(); i++) {
			for (long k : todas.get(i)) {
				if (!dona.containsKey(k)) {
					dona.put(k, dona(secoes, ordens, todas, k, net.minecraft.core.BlockPos.getX(k), net.minecraft.core.BlockPos.getZ(k)));
				}
			}
		}
		// quebrar qualquer célula de uma seção acha a seção (a dona) e tira o que o desmontar tira
		for (int quem : new java.util.TreeSet<>(dona.values())) {
			Set<Long> sai = new HashSet<>();
			for (long q : todas.get(quem)) {
				if (!comDono || dona.get(q) == quem) {
					sai.add(q);
				}
			}
			int afetadas = 0;
			for (int j = 0; j < secoes.size(); j++) {
				Set<Long> dela = new HashSet<>(donos.get(j));
				dela.retainAll(sai);
				afetadas += dela.isEmpty() ? 0 : 1;
			}
			if (afetadas != 1 || comDono && !sai.equals(donos.get(quem))) {
				p.add(secoes.get(quem).tipo() + ": quebrar uma célula dela mexe em " + afetadas + " seções");
			}
		}
		return p;
	}

	@Test
	void cadaCelulaDoAviaoTemUmDonoSoEQuebrarUmaTiraUmaSecaoSo() {
		List<String> problemas = new ArrayList<>();
		int celulas = 0;
		for (int n : JM.comprimentos()) {
			for (long semente = 1; semente <= 2; semente++) {
				for (Montagem.Pose pose : POSES) {
					Aviao a = montar(n, semente, pose);
					int[] ordens = a.ordens();
					List<Set<Long>> donos = Montagem.donos(a.secoes(), ordens);
					List<Set<Long>> todas = todasAsCelulas(a.secoes());
					Set<Long> uniao = new HashSet<>();
					Set<Long> deDono = new HashSet<>();
					for (int i = 0; i < donos.size(); i++) {
						uniao.addAll(todas.get(i));
						for (long k : donos.get(i)) {
							if (!deDono.add(k)) {
								problemas.add(n + " tonéis: a célula " + k + " em duas seções");
							}
						}
					}
					celulas += deDono.size();
					int disputadas = 0;
					Set<Long> vistas = new HashSet<>();
					for (Set<Long> t : todas) {
						for (long k : t) {
							disputadas += vistas.add(k) ? 0 : 1;
						}
					}
					if (semente == 1 && pose == POSES[1]) {
						// a medida do M4A2a (sai no relatório do teste)
						System.out.println(String.format(Locale.ROOT, "[donos] %d tonéis: %d células, %d disputadas por duas seções (cada uma com um dono)", n,
								deDono.size(), disputadas));
					}
					if (!uniao.equals(deDono)) {
						problemas.add(n + " tonéis: célula sem dono");
					}
					// o jogo refaz cada seção da ficha do bloco do meio (o meio em float, relativo ao bloco): o mesmo Carro
					List<Carro> refeitas = new ArrayList<>();
					for (int i = 0; i < a.secoes().size(); i++) {
						Carro c = a.secoes().get(i);
						int my = Integer.MAX_VALUE;
						for (long k : donos.get(i)) {
							if (net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ()) {
								my = Math.min(my, net.minecraft.core.BlockPos.getY(k));
							}
						}
						if (my == Integer.MAX_VALUE) {
							problemas.add(c.tipo() + ": sem o bloco do meio");
							continue;
						}
						Carro r = doBloco(c, c.mestreX(), my, c.mestreZ());
						if (r.x() != c.x() || r.z() != c.z() || r.chao() != c.chao()) {
							problemas.add(c.tipo() + ": a ficha do bloco muda o meio");
						}
						refeitas.add(r);
					}
					if (refeitas.size() == a.secoes().size()) {
						problemas.addAll(quebrar(refeitas, ordens, donos, true));
					}
				}
			}
		}
		assertTrue(celulas > 3000, "as células conferidas: " + celulas);
		assertEquals(List.of(), problemas);
		// a prova: sem o dono (o desmontar de antes), quebrar a célula da junta tira um pedaço da vizinha
		Aviao a = montar(2, 1, POSES[1]);
		List<Set<Long>> donos = Montagem.donos(a.secoes(), a.ordens());
		assertFalse(quebrar(a.secoes(), a.ordens(), donos, false).isEmpty(), "a prova do dono");
	}

	// ============================================================================================ a espessura e a asa (a crítica, 5)

	@Test
	void asCaixasTemAEspessuraMinimaEADebaixoDaAsaTemCelula() {
		// a caixa mais fina (0,55 m, 9 px) sempre dá uma célula na coluna (a regra das células: do meio bloco de baixo ao topo)
		List<String> finas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			finas.addAll(finas(t + "", t.caixasDoAviao()));
		}
		assertEquals(List.of(), finas);
		assertFalse(finas("prova", new int[][] {{0, 0, 0, 8, 20, 20}}).isEmpty(), "a prova da espessura");
		// toda coluna debaixo da planta da asa (o quadrado inteiro dentro dela) tem célula de alguma seção
		List<String> problemas = new ArrayList<>();
		for (int n : JM.comprimentos()) {
			for (Montagem.Pose pose : new Montagem.Pose[] {new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0), new Montagem.Pose(10.3, 64, -7.7, 180, 0, 0)}) {
				Aviao a = montar(n, 11, pose);
				Set<Long> colunas = new HashSet<>();
				for (Carro c : a.secoes()) {
					for (Pegada.Celula cel : Pegada.celulas(c)) {
						colunas.add(((long) cel.x() << 32) ^ (cel.z() & 0xFFFFFFFFL));
					}
				}
				for (int i = 0; i < a.partes().size(); i++) {
					TipoDeCarro t = a.partes().get(i).tipo();
					if (JM.planta(t) != null) {
						problemas.addAll(debaixoDaAsa(a.secoes().get(i), JM.planta(t), colunas));
					}
				}
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as células, a coluna falta
		Aviao a = montar(1, 11, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		int asa = 0;
		while (JM.planta(a.partes().get(asa).tipo()) == null) {
			asa++;
		}
		assertFalse(debaixoDaAsa(a.secoes().get(asa), JM.planta(a.partes().get(asa).tipo()), Set.of()).isEmpty(), "a prova da asa");
	}

	private static List<String> finas(String quem, int[][] caixas) {
		List<String> p = new ArrayList<>();
		for (int[] k : caixas) {
			for (int i = 0; i < 3; i++) {
				if (k[3 + i] - k[i] < 9) {
					p.add(quem + ": a caixa " + Arrays.toString(k) + " fina no eixo " + i);
				}
			}
		}
		return p;
	}

	private static List<String> debaixoDaAsa(Carro c, double[][] planta, Set<Long> colunas) {
		List<double[]> poligono = new ArrayList<>();
		for (double[] q : planta) {
			double[] w = planta(c, q);
			poligono.add(new double[] {w[0], w[2]});
		}
		anti(poligono);
		double[] min = {Double.MAX_VALUE, Double.MAX_VALUE};
		double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] q : poligono) {
			for (int i = 0; i < 2; i++) {
				min[i] = Math.min(min[i], q[i]);
				max[i] = Math.max(max[i], q[i]);
			}
		}
		List<String> p = new ArrayList<>();
		int dentro = 0;
		for (int x = (int) Math.floor(min[0]); x <= max[0]; x++) {
			for (int z = (int) Math.floor(min[1]); z <= max[1]; z++) {
				boolean todo = true;
				for (double[] q : new double[][] {{x, z}, {x + 1, z}, {x + 1, z + 1}, {x, z + 1}}) {
					for (int i = 0; i < poligono.size() && todo; i++) {
						todo = lado(poligono.get(i), poligono.get((i + 1) % poligono.size()), q) >= 0;
					}
				}
				if (!todo) {
					continue;
				}
				dentro++;
				if (!colunas.contains(((long) x << 32) ^ (z & 0xFFFFFFFFL))) {
					p.add(c.tipo() + ": a coluna " + x + "," + z + " debaixo da asa sem célula");
				}
			}
		}
		if (dentro == 0) {
			p.add(c.tipo() + ": nenhuma coluna inteira debaixo da planta");
		}
		return p;
	}

	@Test
	void todaSecaoDoAviaoGanhaOBlocoDoMeioEmTodaPoseGerada() {
		// as poses que a montagem gera (de rodas em vários rumos, de nariz no chão, de barriga nas naceles, inclinado no chão torto) e
		// as seções soltas do destroçado: cada seção tem uma célula DELA na coluna do meio (o Estacionar põe a ficha ali)
		List<String> problemas = new ArrayList<>();
		PoseNosApoios.Chao plano = (x, z) -> 64;
		PoseNosApoios.Chao torto = (x, z) -> 64 + 0.06 * x - 0.04 * z;
		for (int n : JM.comprimentos()) {
			List<Montagem.Pose> poses = new ArrayList<>();
			for (int r = 0; r < 360; r += 30) {
				poses.add(new Montagem.Pose(100.3 + r, 64, -20.6, r, 0, 0));
			}
			poses.add(PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null, plano, 3.3, 4.4, 75,
					PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JM, n, List.of("nacele_e", "nacele_d", "barriga_nariz"), List.of("roda_nariz", "principal_e", "principal_d"),
					null, plano, -7.1, 9.9, 200, PoseNosApoios.Faixa.PARADO).pose());
			poses.add(PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, torto, 20.2, 31.7, 133,
					PoseNosApoios.Faixa.PARADO).pose());
			for (Montagem.Pose pose : poses) {
				for (long semente = 1; semente <= 3; semente++) {
					Aviao a = montar(n, semente, pose);
					problemas.addAll(semMeio(a.secoes(), a.ordens()));
				}
			}
		}
		// as seções soltas, em poses ao acaso (o destroçado)
		SplittableRandom q = new SplittableRandom(99);
		Aviao a = montar(2, 4, POSES[1]);
		for (int vez = 0; vez < 40; vez++) {
			List<Carro> soltas = new ArrayList<>();
			for (Carro c : a.secoes()) {
				soltas.add(new Carro(c.tipo(), c.x() * 1.3 + q.nextDouble(), c.z() * 1.3 + q.nextDouble(), 64 + q.nextDouble(),
						(float) (q.nextDouble() * 360), (float) ((q.nextDouble() - 0.5) * 20), (float) (q.nextDouble() * 360 - 180), Postura.Apoio.CHAO,
						0, -1, 3, 2, 2, -1, -1, 0, c.extras(), 0, 0));
			}
			// cada seção solta é um grupo dela (o destroçado: a e2 não deixa duas se cruzarem)
			for (Carro c : soltas) {
				problemas.addAll(semMeio(List.of(c), new int[] {0}));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: sem as células da coluna do meio
		Aviao b = montar(1, 1, POSES[1]);
		List<Set<Long>> vazias = new ArrayList<>();
		for (int i = 0; i < b.secoes().size(); i++) {
			vazias.add(Set.of());
		}
		assertFalse(colunasDoMeio(b.secoes(), vazias).isEmpty(), "a prova do bloco do meio");
	}

	private static List<String> semMeio(List<Carro> secoes, int[] ordens) {
		List<String> p = new ArrayList<>();
		for (Carro c : secoes) {
			if (!Pegada.temMeio(c)) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": sem a coluna do meio");
			}
		}
		p.addAll(colunasDoMeio(secoes, Montagem.donos(secoes, ordens)));
		return p;
	}

	private static List<String> colunasDoMeio(List<Carro> secoes, List<Set<Long>> donos) {
		List<String> p = new ArrayList<>();
		for (int i = 0; i < secoes.size(); i++) {
			Carro c = secoes.get(i);
			boolean tem = false;
			for (long k : donos.get(i)) {
				tem |= net.minecraft.core.BlockPos.getX(k) == c.mestreX() && net.minecraft.core.BlockPos.getZ(k) == c.mestreZ();
			}
			if (!tem) {
				p.add(c.tipo() + " " + c.rumo() + "/" + c.inclinacao() + "/" + c.rolagem() + ": a coluna do meio é de outra seção");
			}
		}
		return p;
	}

	// ============================================================================================ a arte das peças planas (a crítica, 11)

	private static List<BufferedImage> camadas(TipoDeCarro t) throws IOException {
		List<BufferedImage> c = new ArrayList<>();
		List<String> nomes = new ArrayList<>(List.of("pintura", "detalhes_inteiro", "ferrugem_1", "ferrugem_2", "ferrugem_3"));
		for (int k = 1; k <= 15; k++) {
			nomes.add("pintura2_" + k);
		}
		for (String n : nomes) {
			Path p = TEXTURAS.resolve(t.nome() + "_" + n + ".png");
			if (Files.exists(p)) {
				c.add(ImageIO.read(p.toFile()));
			}
		}
		return c;
	}

	/** A região da face no PNG (a do Cube do jogo, pelo uv_offset): {u, v, largura, altura}. */
	private static int[] regiao(Cubo c, String face) {
		double[] r = regiaoDoJogo(FacesDoModelo.direcao(face), Math.abs(c.ate()[0] - c.de()[0]), Math.abs(c.ate()[1] - c.de()[1]),
				Math.abs(c.ate()[2] - c.de()[2]));
		return new int[] {(int) Math.round(c.uv()[0] + r[0]), (int) Math.round(c.uv()[1] + r[1]), (int) Math.round(r[2]), (int) Math.round(r[3])};
	}

	private static boolean iguais(List<BufferedImage> camadas, int[] a, int[] b) {
		if (a[2] != b[2] || a[3] != b[3]) {
			return false;
		}
		for (BufferedImage img : camadas) {
			for (int y = 0; y < a[3]; y++) {
				for (int x = 0; x < a[2]; x++) {
					if (img.getRGB(a[0] + x, a[1] + y) != img.getRGB(b[0] + x, b[1] + y)) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/**
	 * A peça plana do lado direito é a esquerda girada 180 graus em volta do eixo do avião: o que fica para cima nela é a face de
	 * BAIXO do modelo. Então a arte de cima e a de baixo são iguais, ponto a ponto (o Cube lê as duas com o u e o v no mesmo
	 * sentido: o u do maior x para o menor, o v do maior z para o menor). Peles separadas (a de cima só com a face de cima, a de
	 * baixo só com a de baixo), o par pelas mesmas medidas em x e z; as peças com as duas faces, a de cima com a de baixo. Ficam de
	 * fora os acessórios "_cima" e "_baixo" (um de cada lado: a montagem escolhe) e as formas amassadas (o estrago não é simétrico;
	 * o flap pendurado, sim: a forma "avesso").
	 */
	private static List<String> artesDasFaces(TipoDeCarro t, List<BufferedImage> camadas) throws IOException {
		List<String> p = new ArrayList<>();
		List<Cubo> soCima = new ArrayList<>();
		List<Cubo> soBaixo = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			if (c.forma() > 0 || c.emSufixo("_cima") || c.emSufixo("_baixo")) {
				continue;
			}
			boolean cima = !c.nula("up");
			boolean baixo = !c.nula("down");
			if (cima && baixo) {
				if (!iguais(camadas, regiao(c, "up"), regiao(c, "down"))) {
					p.add(t + "/" + c.nome() + ": a arte de cima e a de baixo diferentes");
				}
			} else if (cima) {
				soCima.add(c);
			} else if (baixo) {
				soBaixo.add(c);
			}
		}
		for (Cubo c : soCima) {
			Cubo par = null;
			for (Cubo d : soBaixo) {
				if (d.de()[0] == c.de()[0] && d.ate()[0] == c.ate()[0] && d.de()[2] == c.de()[2] && d.ate()[2] == c.ate()[2]
						&& Arrays.equals(d.rot(), c.rot())) {
					par = d;
				}
			}
			if (par == null) {
				p.add(t + "/" + c.nome() + ": a pele de cima sem a de baixo");
			} else if (!iguais(camadas, regiao(c, "up"), regiao(par, "down"))) {
				p.add(t + "/" + c.nome() + " e " + par.nome() + ": a arte da pele de cima e a da de baixo diferentes");
			}
		}
		if (soBaixo.size() != soCima.size()) {
			p.add(t + ": " + soCima.size() + " peles de cima e " + soBaixo.size() + " de baixo");
		}
		return p;
	}

	@Test
	void aArteDaPecaPlanaEAMesmaNasDuasFaces() throws IOException {
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			if (papel(t).espelhada()) {
				problemas.addAll(artesDasFaces(t, camadas(t)));
			}
		}
		assertEquals(List.of(), problemas);
		// a prova: um pixel da pintura trocado numa pele de cima
		TipoDeCarro t = TipoDeCarro.AVIAO_JM_ASA_INT;
		List<BufferedImage> camadas = camadas(t);
		BufferedImage pintura = camadas.get(0);
		BufferedImage copia = new BufferedImage(pintura.getWidth(), pintura.getHeight(), BufferedImage.TYPE_INT_ARGB);
		copia.getGraphics().drawImage(pintura, 0, 0, null);
		for (Cubo c : cubos(t)) {
			if (c.forma() <= 0 && !c.nula("up") && c.nula("down") && !c.emSufixo("_cima")) {
				int[] r = regiao(c, "up");
				copia.setRGB(r[0] + r[2] / 2, r[1] + r[3] / 2, copia.getRGB(r[0] + r[2] / 2, r[1] + r[3] / 2) ^ 0x00FFFFFF);
				break;
			}
		}
		List<BufferedImage> tortas = new ArrayList<>(camadas);
		tortas.set(0, copia);
		assertFalse(artesDasFaces(t, tortas).isEmpty(), "a prova da arte");
	}

	// ============================================================================================ os tonéis (a crítica, 12)

	/** A fração dos pares de tonéis vizinhos com a mesma cara (a mesma variante e o mesmo giro). */
	private static double iguaisVizinhos(List<String> caras) {
		int pares = 0;
		int iguais = 0;
		for (int i = 0; i + 1 < caras.size(); i++) {
			if (caras.get(i) != null && caras.get(i + 1) != null) {
				pares++;
				iguais += caras.get(i).equals(caras.get(i + 1)) ? 1 : 0;
			}
		}
		return pares == 0 ? 0 : (double) iguais / pares;
	}

	@Test
	void osToneisVizinhosRaramenteSaoIguais() {
		// duas variantes (a e b) e o giro de 180 graus: quatro caras; dois vizinhos iguais em ~1/4 (o acaso), nunca sempre
		List<String> todas = new ArrayList<>();
		Map<String, Integer> porCara = new TreeMap<>();
		int avioes = 0;
		for (long semente = 0; semente < 4000; semente++) {
			List<String> caras = new ArrayList<>();
			for (Montagem.Parte p : Montagem.partes(JM, 3, true, semente)) {
				String cara = p.secao().papel() == Papel.TONEL ? p.tipo() + (p.virada() ? "/virado" : "") : null;
				caras.add(cara);
				if (cara != null) {
					porCara.merge(cara, 1, Integer::sum);
				}
			}
			todas.addAll(caras);
			todas.add(null);
			avioes++;
		}
		double f = iguaisVizinhos(todas);
		assertTrue(f > 0.18 && f < 0.32, "os vizinhos iguais: " + f);
		assertEquals(4, porCara.size(), "as quatro caras: " + porCara);
		for (int n : porCara.values()) {
			assertEquals(0.25, n / (3.0 * avioes), 0.03, "cada cara: " + porCara);
		}
		// a prova: tonéis sempre iguais
		assertTrue(iguaisVizinhos(List.of("a", "a", "a", "a")) > 0.32, "a prova dos vizinhos");
	}

	// ============================================================================================ a cinta (a crítica, 13)

	@Test
	void aCintaFicaDentroDaEspessuraDaCascaEUmaPorJunta() throws IOException {
		// a cinta é uma tira por dentro da espessura das placas (de R - T a R): só aparece pela fresta entre duas placas (a mesma
		// pintura), nunca por fora; e a montagem liga uma só por junta, a da ponta de trás da seção da frente
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			// o tonel em degraus (só a comparação do casco: sai quando o dono escolher) não tem a casca redonda
			if (!papel(t).daFuselagem() || t == TipoDeCarro.AVIAO_JM_TONEL_DEGRAUS) {
				continue;
			}
			problemas.addAll(cintas(t, cubos(t)));
		}
		assertEquals(List.of(), problemas);
		for (int n : JM.comprimentos()) {
			for (long semente = 0; semente < 50; semente++) {
				List<Montagem.Parte> partes = Montagem.partes(JM, n, true, semente);
				for (int i = 0; i + 1 < partes.size(); i++) {
					Montagem.Parte a = partes.get(i);
					Montagem.Parte b = partes.get(i + 1);
					if (!a.secao().papel().daFuselagem() || !b.secao().papel().daFuselagem()) {
						continue;
					}
					int naJunta = (a.extras() & a.tipo().bit(a.virada() ? "cinta_frente" : "cinta_tras")) != 0 ? 1 : 0;
					naJunta += (b.extras() & b.tipo().bit(b.virada() ? "cinta_tras" : "cinta_frente")) != 0 ? 1 : 0;
					assertEquals(1, naJunta, n + " tonéis, " + a.tipo() + " e " + b.tipo() + ": as cintas da junta");
				}
			}
		}
		// a prova: uma cinta por fora
		Cubo c = new Cubo("cinta_prova", List.of(new Grupo("carro", new float[3], null), new Grupo("extra_cinta_tras", new float[3], null)),
				new float[] {-3, 31, 40}, new float[] {3, 32.5F, 44}, null, new float[3], new JsonObject(), new float[2]);
		assertFalse(cintas(TipoDeCarro.AVIAO_JM_TONEL_A, List.of(c)).isEmpty(), "a prova da cinta");
	}

	private static List<String> cintas(TipoDeCarro t, List<Cubo> cubos) {
		List<String> p = new ArrayList<>();
		int quantas = 0;
		for (Cubo c : cubos) {
			if (c.extra() == null || !c.extra().startsWith("extra_cinta")) {
				continue;
			}
			quantas++;
			for (double[] q : c.cantos()) {
				double r = Math.hypot(q[0], q[1]);
				if (r < CASCA - ESPESSURA + 0.2 || r > CASCA - 0.2) {
					p.add(t + "/" + c.nome() + ": a cinta a " + String.format(Locale.ROOT, "%.2f", r) + " px do eixo (a casca de "
							+ (CASCA - ESPESSURA) + " a " + CASCA + ")");
					break;
				}
			}
		}
		if (quantas == 0) {
			p.add(t + ": sem a cinta");
		}
		return p;
	}

	// ============================================================================================ as chances (a crítica, 18) e os nomes (22)

	/** As frações fora de 5% a 95% (o detalhe que aparece em todos, ou em nenhum). */
	private static List<String> foraDasChances(Map<String, Double> fracoes) {
		List<String> p = new ArrayList<>();
		for (Map.Entry<String, Double> e : fracoes.entrySet()) {
			if (e.getValue() < 0.05 || e.getValue() > 0.95) {
				p.add(e.getKey() + ": " + e.getValue());
			}
		}
		return p;
	}

	@Test
	void nenhumDetalheAparecEmTodosOsAvioes() {
		// nada com cara de padrão (a crítica, 18): a asa cinza, cada variante do casco e da deriva, a nacele da cor 2, o tonel b, o
		// tonel virado, o arrendado: cada um entre 5% e 95% dos aviões
		Map<String, int[]> conta = new LinkedHashMap<>();
		int total = 0;
		for (PinturasDeAviao.Classe classe : PinturasDeAviao.Classe.values()) {
			for (long s = 0; s < 3000; s++) {
				SplittableRandom q = new SplittableRandom(s * 31 + classe.ordinal());
				PinturasDeAviao.Esquema e = PinturasDeAviao.escolher(classe, 777, 0x3F6E8C, q);
				int[] cores = PinturasDeAviao.cores(e, q);
				Map<String, Boolean> tem = new LinkedHashMap<>();
				tem.put("asa cinza", cores[2] != cores[0]);
				tem.put("arrendado", e.nome().equals("arrendado"));
				PinturasDeAviao.Pintura casco = PinturasDeAviao.daSecao(e, cores, Papel.TONEL);
				PinturasDeAviao.Pintura deriva = PinturasDeAviao.daSecao(e, cores, Papel.DERIVA);
				PinturasDeAviao.Pintura motor = PinturasDeAviao.daSecao(e, cores, Papel.MOTOR);
				tem.put("casco sem a cor 2", casco.variante() == PinturasDeAviao.SEM);
				tem.put("casco com a faixa", casco.variante() == PinturasDeAviao.FAIXA_DAS_JANELAS);
				tem.put("casco com a barriga", casco.variante() == PinturasDeAviao.BARRIGA);
				tem.put("deriva inteira", deriva.variante() == PinturasDeAviao.CAUDA_INTEIRA);
				tem.put("deriva diagonal", deriva.variante() == PinturasDeAviao.CAUDA_DIAGONAL);
				tem.put("deriva na ponta", deriva.variante() == PinturasDeAviao.CAUDA_PONTA);
				tem.put("deriva dividida", deriva.variante() == PinturasDeAviao.CAUDA_DIVIDIDA);
				tem.put("nacele da cor 2", motor.variante() == PinturasDeAviao.NACELE_COR2);
				boolean b = false;
				boolean virado = false;
				for (Montagem.Parte p : Montagem.partes(JM, 2, true, s)) {
					b |= p.tipo() == TipoDeCarro.AVIAO_JM_TONEL_B;
					virado |= p.virada();
				}
				tem.put("algum tonel b", b);
				tem.put("algum tonel virado", virado);
				for (Map.Entry<String, Boolean> x : tem.entrySet()) {
					conta.computeIfAbsent(x.getKey(), k -> new int[1])[0] += x.getValue() ? 1 : 0;
				}
				total++;
			}
		}
		Map<String, Double> fracoes = new LinkedHashMap<>();
		for (Map.Entry<String, int[]> e : conta.entrySet()) {
			fracoes.put(e.getKey(), e.getValue()[0] / (double) total);
		}
		assertEquals(List.of(), foraDasChances(fracoes), "as frações: " + fracoes);
		// a prova: o detalhe em todos
		assertFalse(foraDasChances(Map.of("sempre", 1.0)).isEmpty(), "a prova das chances");
	}

	@Test
	void osNomesNaoSaoDeMarca() throws IOException {
		// a crítica, 22: a ponta curva da asa não usa o nome de marca; os esquemas são L, NA, IN e o arrendado
		List<String> problemas = new ArrayList<>();
		for (TipoDeCarro t : avioes()) {
			problemas.addAll(marcas(t + "", nomes(t)));
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.LOCAIS) {
			assertTrue(e.nome().matches("L\\d+"), e.nome());
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.NACIONAIS) {
			assertTrue(e.nome().matches("NA\\d+"), e.nome());
		}
		for (PinturasDeAviao.Esquema e : PinturasDeAviao.INTERNACIONAIS) {
			assertTrue(e.nome().matches("IN\\d+"), e.nome());
		}
		assertEquals(List.of(), problemas);
		assertTrue(extras(TipoDeCarro.AVIAO_JM_ASA_EXT).contains("ponta_curva_cima"), "a ponta curva");
		// a prova: o nome de marca
		assertFalse(marcas("prova", List.of("extra_sharklet")).isEmpty(), "a prova dos nomes");
	}

	private static List<String> nomes(TipoDeCarro t) throws IOException {
		List<String> n = new ArrayList<>();
		for (Cubo c : cubos(t)) {
			n.add(c.nome());
			for (Grupo g : c.grupos()) {
				n.add(g.nome());
			}
		}
		return n;
	}

	private static List<String> marcas(String quem, List<String> nomes) {
		List<String> p = new ArrayList<>();
		for (String n : nomes) {
			String m = n.toLowerCase(Locale.ROOT);
			if (m.contains("sharklet") || m.contains("winglet") || m.contains("airbus") || m.contains("boeing") || m.contains("embraer")) {
				p.add(quem + ": " + n);
			}
		}
		return p;
	}

	// ============================================================================================ a pintura 2 em variantes

	@Test
	void asVariantesDaPintura2FicamNosBitsAltosEOsPngsExistem() throws IOException {
		SplittableRandom q = new SplittableRandom(5);
		for (int i = 0; i < 1000; i++) {
			int extras = q.nextInt(1 << 20);
			int k = q.nextInt(16);
			int com = TipoDeCarro.comVariantePintura2(extras, k);
			assertEquals(k, TipoDeCarro.variantePintura2(com));
			assertEquals(extras, com & ((1 << TipoDeCarro.BIT_DA_PINTURA2) - 1), "os acessórios ficam");
		}
		// nenhum tipo tem acessório nos bits da variante
		for (TipoDeCarro t : TipoDeCarro.values()) {
			for (String e : extras(t)) {
				assertTrue(t.bit(e) < 1 << TipoDeCarro.BIT_DA_PINTURA2, t + ": o acessório " + e + " nos bits da variante");
			}
		}
		// a montagem põe a variante do acabamento na ficha
		Montagem.Parte p = Montagem.partes(JM, 2, true, 1).get(0);
		Carro c = Montagem.carro(p, POSES[1], Montagem.Acabamento.simples(0, 0, 2, 1, 0), 1);
		assertEquals(2, TipoDeCarro.variantePintura2(c.extras()));
		assertEquals(p.extras(), c.extras() & ((1 << TipoDeCarro.BIT_DA_PINTURA2) - 1));
		// os PNG das variantes: de 1 em diante, sem buraco, até a maior variante que a pintura dá ao papel
		Map<Papel, Integer> maior = new EnumMap<>(Papel.class);
		for (Papel papel : Papel.values()) {
			maior.put(papel, 0);
		}
		for (PinturasDeAviao.Esquema[] lista : new PinturasDeAviao.Esquema[][] {PinturasDeAviao.LOCAIS, PinturasDeAviao.NACIONAIS,
			PinturasDeAviao.INTERNACIONAIS}) {
			for (PinturasDeAviao.Esquema e : lista) {
				for (Papel papel : Papel.values()) {
					int v = PinturasDeAviao.daSecao(e, new int[] {0xD8D6CE, 0x2E4262, 0xA9ABAD}, papel).variante();
					maior.merge(papel, v, Math::max);
				}
			}
		}
		for (TipoDeCarro t : avioes()) {
			int k = 0;
			while (Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + (k + 1) + ".png"))) {
				k++;
			}
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2_" + (k + 2) + ".png")), t + ": um buraco nas variantes");
			assertTrue(k >= maior.get(papel(t)), t + ": " + k + " variantes da pintura 2, a pintura pede " + maior.get(papel(t)));
			assertFalse(Files.exists(TEXTURAS.resolve(t.nome() + "_pintura2.png")), t + ": a pintura 2 sem variante");
		}
	}

	// ============================================================================================ a pose pelos 3 apoios

	/** Os apoios do resultado encostam no chão (a menos de 0,01 bloco) e os outros não entram nele (0,05)? */
	private static List<String> encosta(FamiliaDeAviao f, int n, PoseNosApoios.Resultado r, PoseNosApoios.Chao chao) {
		return encosta(f, n, r, chao, List.of());
	}

	private static List<String> encosta(FamiliaDeAviao f, int n, PoseNosApoios.Resultado r, PoseNosApoios.Chao chao, List<String> ausentes) {
		List<String> p = new ArrayList<>();
		Montagem.Pose pose = r.pose();
		for (FamiliaDeAviao.Apoio a : f.apoios(n)) {
			if (ausentes.contains(a.nome())) {
				continue;
			}
			double[] w = pose.noMundo(a.x(), a.y(), a.z());
			double folga = w[1] - chao.altura(w[0], w[2]);
			if (r.apoios().contains(a.nome()) && Math.abs(folga) > 0.01) {
				p.add(a.nome() + " longe do chão: " + folga);
			}
			if (!r.apoios().contains(a.nome()) && folga < -0.05) {
				p.add(a.nome() + " dentro do chão: " + folga);
			}
		}
		return p;
	}

	@Test
	void aPosePelosTresApoios() {
		PoseNosApoios.Chao plano = (x, z) -> 64;
		for (int n : JM.comprimentos()) {
			// de rodas, no chão plano: reto, na altura do chão
			PoseNosApoios.Resultado r = PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, plano, 100.3, 200.7, 37,
					PoseNosApoios.Faixa.PARADO);
			assertEquals(0, r.pose().inclinacao(), 1e-3, n + ": a inclinação de rodas");
			assertEquals(0, r.pose().rolagem(), 1e-3, n + ": a rolagem de rodas");
			assertEquals(64, r.pose().y(), 1e-6, n + ": a altura de rodas");
			assertTrue(r.naFaixa());
			assertEquals(List.of(), encosta(JM, n, r, plano));
			// de nariz no chão (o trem do nariz quebrado): o radome entraria no chão antes da barriga do nariz? a barriga encosta
			// primeiro e a conta troca o apoio; o nariz desce (a inclinação negativa: + levanta a frente)
			PoseNosApoios.Resultado nariz = PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), List.of("roda_nariz"), null,
					plano, 10.5, 20.5, 180, PoseNosApoios.Faixa.PARADO);
			assertTrue(nariz.apoios().contains("barriga_nariz"), n + ": a barriga do nariz entra no lugar do radome: " + nariz.apoios());
			FamiliaDeAviao.Apoio bn = JM.apoio(n, "barriga_nariz");
			FamiliaDeAviao.Apoio pe = JM.apoio(n, "principal_e");
			double esperada = -Math.toDegrees(Math.atan2(bn.y() - pe.y(), pe.z() - bn.z()));
			assertEquals(esperada, nariz.pose().inclinacao(), 0.05, n + ": a inclinação de nariz no chão");
			assertTrue(nariz.pose().inclinacao() < -5 && nariz.naFaixa(), n + ": o nariz desce");
			assertEquals(List.of(), encosta(JM, n, nariz, plano, List.of("roda_nariz")));
			// sem dizer que a roda do nariz falta, a conta volta para a pose de rodas (a roda entraria no chão)
			assertFalse(PoseNosApoios.resolver(JM, n, List.of("radome", "principal_e", "principal_d"), null, plano, 10.5, 20.5, 180,
					PoseNosApoios.Faixa.PARADO).apoios().contains("barriga_nariz"), n + ": sem os ausentes");
			// no chão torto, os três encostam
			PoseNosApoios.Chao torto = (x, z) -> 64 + 0.05 * (x - 100) - 0.08 * (z - 200);
			PoseNosApoios.Resultado t = PoseNosApoios.resolver(JM, n, List.of("roda_nariz", "principal_e", "principal_d"), null, torto, 100, 200, 121,
					PoseNosApoios.Faixa.PARADO);
			assertTrue(t.vao() < 0.01, n + ": o vão no chão torto " + t.vao());
			assertEquals(List.of(), encosta(JM, n, t, torto));
		}
		// os pontos dados (a metade partida): o corpo fica em cima
		PoseNosApoios.Resultado g = PoseNosApoios.resolverPontos(List.of("a", "b", "c"),
				new double[][] {{-14, 33, 50}, {10, 31, 50}, {0, 30.5, 182}}, new double[] {0, 62, 120}, List.of(), plano, 5, 5, 171,
				PoseNosApoios.Faixa.PARADO);
		assertTrue(g.vao() < 0.01, "o vão dos pontos dados");
		assertTrue(g.pose().noMundo(0, 62, 120)[1] > 64, "o corpo em cima do chão");
		// as faixas: o capotado em volta de 180, o pilonado de nariz para baixo
		assertTrue(PoseNosApoios.Faixa.CAPOTADO.aceita(0, 178) && PoseNosApoios.Faixa.CAPOTADO.aceita(0, -179));
		assertFalse(PoseNosApoios.Faixa.CAPOTADO.aceita(0, 0));
		assertTrue(PoseNosApoios.Faixa.PILONADO.aceita(-60, 5));
		assertFalse(PoseNosApoios.Faixa.PILONADO.aceita(-20, 0));
		// a prova: a pose de rodas com 2 graus de rolagem a mais não encosta
		PoseNosApoios.Resultado r = PoseNosApoios.resolver(JM, 2, List.of("roda_nariz", "principal_e", "principal_d"), null, plano, 0, 0, 0,
				PoseNosApoios.Faixa.PARADO);
		Montagem.Pose p = r.pose();
		PoseNosApoios.Resultado torta = new PoseNosApoios.Resultado(new Montagem.Pose(p.x(), p.y(), p.z(), p.rumo(), p.inclinacao(), p.rolagem() + 2),
				r.apoios(), r.vao(), r.folgaDosOutros(), r.naFaixa());
		assertFalse(encosta(JM, 2, torta, plano).isEmpty(), "a prova dos apoios");
	}

	// ============================================================================================ a caixa com a altura

	@Test
	void aCaixaComAAlturaDeixaACarretaPassarDebaixoDaAsa() {
		Aviao a = montar(2, 1, new Montagem.Pose(0.5, 64, 0.5, 180, 0, 0));
		List<CaixaAlta> caixas = CaixaAlta.doAviao(a.secoes());
		assertEquals(a.secoes().size(), caixas.size());
		// a carreta de bagagem (1,6 m de alto) debaixo da asa de fora: passa; debaixo da fuselagem: não
		CaixaAlta carreta = new CaixaAlta(new Trens.Caixa(0.5 - 11, 0.5 + 4, 0, 1, 1.6, 0.8), 64, 65.6);
		CaixaAlta naFuselagem = new CaixaAlta(new Trens.Caixa(0.5, 0.5 - 6, 0, 1, 1.6, 0.8), 64, 65.95);
		assertFalse(CaixaAlta.cruzam(List.of(carreta), caixas, 0.3), "a carreta debaixo da asa");
		assertTrue(CaixaAlta.cruzam(List.of(naFuselagem), caixas, 0.3), "a carreta debaixo da fuselagem");
		// a mesma carreta, no chão, sem a altura (o retângulo só): cruzaria a asa
		boolean noChao = false;
		for (CaixaAlta c : caixas) {
			noChao |= carreta.caixa().cruza(c.caixa(), 0.3);
		}
		assertTrue(noChao, "o retângulo da carreta debaixo da asa cruza o da asa");
	}

	// ============================================================================================ a família

	@Test
	void aFamiliaJatoMedioEstaInteira() {
		assertNotNull(JM, "a família jato_medio registrada");
		assertEquals(List.of(1, 2, 3), JM.comprimentos(), "o curto, o médio e o longo");
		for (int n : JM.comprimentos()) {
			Set<String> nomes = new HashSet<>();
			for (FamiliaDeAviao.Apoio ap : JM.apoios(n)) {
				nomes.add(ap.nome());
			}
			assertTrue(nomes.containsAll(List.of("roda_nariz", "principal_e", "principal_d", "radome", "barriga_nariz", "nacele_e", "nacele_d",
					"barriga_cauda", "cone_cauda")), n + ": os apoios " + nomes);
			double z = -Double.MAX_VALUE;
			for (FamiliaDeAviao.Secao s : JM.secoes(n)) {
				assertTrue(s.tipo() == null || s.tipo().aviao(), s + ": um tipo de avião");
				if (s.papel().daFuselagem()) {
					assertTrue(s.z() > z, n + ": a fuselagem da frente para trás");
					z = s.z();
				}
				assertEquals(s.papel().espelhada() || s.papel() == Papel.MOTOR, s.lado() != 0, s + ": o lado");
				assertEquals(s.papel() == Papel.TONEL, s.tipo() == null, s + ": só o tonel escolhe a variante");
			}
		}
		for (TipoDeCarro t : JM.tipos()) {
			assertTrue(t.aviao(), t + ": avião");
		}
		assertNotNull(JM.planta(TipoDeCarro.AVIAO_JM_ASA_INT));
		assertNotNull(JM.planta(TipoDeCarro.AVIAO_JM_ASA_EXT));
	}
}
