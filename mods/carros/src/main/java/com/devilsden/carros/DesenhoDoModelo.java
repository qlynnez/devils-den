package com.devilsden.carros;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.imageio.ImageIO;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * O DESENHO dos modelos (M4A2a, 08/10/2026; a revisão do M4A2a): a leitura do .bbmodel na conta do jogo (os grupos e os cubos, a
 * rotação do ModelPart: S·R·S), o que o CarroRenderer desenha de um Carro (as formas de cada zona, os acessórios pelos bits, as rodas
 * e os aros, o vidro, as portas que faltam; os "perto_*" ficam de fora: o interior), os pontos disso no mundo (o contorno do opaco de
 * cada face, pelos PNG), e as caixas da colisão no mundo (as caixas orientadas e o teste dos eixos separados). Conta pura, sem o
 * cliente: lê os .bbmodel e os PNG pelo carregador de classes (os assets do mod). Quem usa: a vitrine dos aviões do devilsden_dev (a
 * seção solta do destroçado apoiada no ponto mais baixo do desenho), o AvioesBaseTest e o VitrineDosAvioesTest. Guarda o que o desenho
 * usa (os cubos, as formas, os pontos visíveis, os acessórios); soltar() larga tudo (a vitrine solta depois de usar).
 * ⛑ A revisão da B1 da rota nova (28/11/2026): o .bbmodel inteiro de cada avião ficava guardado (o JSONS: as árvores do gson, 409 MB os 48
 * aviões depois de um GC completo, no jogo até fechar), e cada cubo segurava a subárvore das faces. Agora o .bbmodel é lido, usado e solto,
 * e o cubo guarda só as {@link Faces} (as nulas e os uv): os 48 aviões guardam o que o PesoDosDesenhosTest mede (o doc 05).
 */
public final class DesenhoDoModelo {
	private static final Pattern FORMA = Pattern.compile(".*__(frente|traseira|teto|lado_e|lado_d)_([0-9])$");

	private DesenhoDoModelo() {
	}

	/** O arquivo dos assets do mod Carros pelo carregador de classes ("models/carro/x.bbmodel"). */
	private static InputStream abrir(String dentro) throws IOException {
		InputStream in = DesenhoDoModelo.class.getResourceAsStream("/assets/devilsden_carros/" + dentro);
		if (in == null) {
			throw new IOException("não achei os assets/devilsden_carros/" + dentro);
		}
		return in;
	}

	/** O arquivo existe nos assets do mod Carros? */
	private static boolean existe(String dentro) {
		return DesenhoDoModelo.class.getResource("/assets/devilsden_carros/" + dentro) != null;
	}

	// ============================================================================================ a leitura, na conta do jogo

	/** Um grupo do .bbmodel: o nome, a origem e a rotação (graus, como o Blockbench guarda). */
	public record Grupo(String nome, float[] origem, float[] rot) {
	}

	/**
	 * As 6 faces de um cubo do .bbmodel (a revisão da B1): só o que se lê delas, no lugar da subárvore do gson. A face nula (a ausente, ou com
	 * "texture": null) e o uv de cada face (4 números, na ordem do .bbmodel; null na ausente).
	 */
	public static final class Faces {
		private static final List<String> NOMES = List.of("north", "south", "east", "west", "up", "down");
		private final int nulas;
		private final double[][] uv;

		private Faces(int nulas, double[][] uv) {
			this.nulas = nulas;
			this.uv = uv;
		}

		/** As faces de um "faces" do .bbmodel (null: nenhuma face). */
		public static Faces de(JsonObject faces) {
			int nulas = 0;
			double[][] uv = new double[NOMES.size()][];
			for (int i = 0; i < NOMES.size(); i++) {
				JsonObject f = faces == null ? null : faces.getAsJsonObject(NOMES.get(i));
				if (f == null || f.has("texture") && f.get("texture").isJsonNull()) {
					nulas |= 1 << i;
				}
				if (f != null && f.has("uv")) {
					JsonArray a = f.getAsJsonArray("uv");
					uv[i] = new double[a.size()];
					for (int k = 0; k < a.size(); k++) {
						uv[i][k] = a.get(k).getAsDouble();
					}
				}
			}
			return new Faces(nulas, uv);
		}

		/** A face (north, south, east, west, up, down) é nula: ausente, ou com a textura null. */
		public boolean nula(String face) {
			int i = NOMES.indexOf(face);
			return i < 0 || (this.nulas >> i & 1) != 0;
		}

		/** O uv da face (os 4 números do .bbmodel), ou null se a face não tem. */
		public double[] uv(String face) {
			int i = NOMES.indexOf(face);
			return i < 0 || this.uv[i] == null ? null : this.uv[i].clone();
		}

		/** Iguais pelo conteúdo, como o JsonObject das faces era. */
		@Override
		public boolean equals(Object o) {
			return o instanceof Faces f && f.nulas == this.nulas && java.util.Arrays.deepEquals(f.uv, this.uv);
		}

		@Override
		public int hashCode() {
			return 31 * this.nulas + java.util.Arrays.deepHashCode(this.uv);
		}
	}

	/** Um cubo do .bbmodel: o nome, os grupos (de fora para dentro), o de, o até, a rotação e o pivô, as faces e o uv_offset. */
	public record Cubo(String nome, List<Grupo> grupos, float[] de, float[] ate, float[] rot, float[] pivo, Faces faces, float[] uv) {
		public boolean em(String grupo) {
			for (Grupo g : this.grupos) {
				if (g.nome().equals(grupo)) {
					return true;
				}
			}
			return false;
		}

		public boolean emPrefixo(String prefixo) {
			for (Grupo g : this.grupos) {
				if (g.nome().startsWith(prefixo)) {
					return true;
				}
			}
			return false;
		}

		public boolean emSufixo(String sufixo) {
			for (Grupo g : this.grupos) {
				if (g.nome().endsWith(sufixo)) {
					return true;
				}
			}
			return false;
		}

		/** A forma da zona do grupo (0 a normal), ou -1 fora das zonas. */
		public int forma() {
			for (Grupo g : this.grupos) {
				Matcher m = FORMA.matcher(g.nome());
				if (m.matches()) {
					return Integer.parseInt(m.group(2));
				}
			}
			return -1;
		}

		/** O grupo do acessório (extra_*), ou null. */
		public String extra() {
			for (Grupo g : this.grupos) {
				if (g.nome().startsWith("extra_")) {
					return g.nome();
				}
			}
			return null;
		}

		/** Da geometria de sempre: nem as formas amassadas, nem os acessórios, nem o vidro trincado, nem o de perto. */
		public boolean normal() {
			return this.forma() <= 0 && this.extra() == null && !this.em("vidro_trincado") && !this.emPrefixo("perto_");
		}

		public boolean nula(String face) {
			return this.faces.nula(face);
		}

		/** O ponto do cubo (px, o espaço do gerador) na conta do jogo: a rotação dele no pivô e a dos grupos, de dentro para fora. */
		public double[] conta(double x, double y, double z) {
			float[] p = {(float) x, (float) y, (float) z};
			p = girar(p, this.pivo, this.rot);
			for (int i = this.grupos.size() - 1; i >= 0; i--) {
				p = girar(p, this.grupos.get(i).origem(), this.grupos.get(i).rot());
			}
			return new double[] {p[0], p[1], p[2]};
		}

		public double[][] cantos() {
			double[][] c = new double[8][];
			for (int i = 0; i < 8; i++) {
				c[i] = this.conta((i & 1) == 0 ? this.de[0] : this.ate[0], (i & 2) == 0 ? this.de[1] : this.ate[1], (i & 4) == 0 ? this.de[2] : this.ate[2]);
			}
			return c;
		}

		/** Os 4 cantos da face (o nome do Blockbench), em volta, na conta do jogo. */
		public double[][] face(String nome) {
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
	public static float[] girar(float[] p, float[] pivo, float[] r) {
		if (r == null || r[0] == 0 && r[1] == 0 && r[2] == 0) {
			return p;
		}
		Vector3f v = new Vector3f(-(p[0] - pivo[0]), -(p[1] - pivo[1]), p[2] - pivo[2]);
		new Quaternionf().rotationZYX((float) Math.toRadians(r[2]), (float) Math.toRadians(-r[1]), (float) Math.toRadians(-r[0])).transform(v);
		return new float[] {pivo[0] - v.x, pivo[1] - v.y, pivo[2] + v.z};
	}

	/** Os guardados de cada tipo (a revisão da B1: mapas concorrentes, porque as threads da geração os pedem juntas). */
	private static final Map<TipoDeCarro, List<Cubo>> CUBOS = new ConcurrentHashMap<>();
	private static final Map<TipoDeCarro, Set<String>> FORMAS = new ConcurrentHashMap<>();
	private static final Map<TipoDeCarro, List<String>> EXTRAS = new ConcurrentHashMap<>();
	/**
	 * Os cubos com alguma face (pela identidade do cubo) e a forma do nome de cada grupo (FORMA: a zona e o número; NENHUMA), guardados.
	 * ⛑ 10/10/2026, o perfil da queda na metrópole: o desenhado lia as 6 faces no JSON e casava o nome de cada grupo a cada desenho (~20%
	 * da conta do avião); a resposta é a mesma.
	 */
	private static final Map<Cubo, Boolean> COM_FACE = java.util.Collections.synchronizedMap(new java.util.IdentityHashMap<>());
	private static final Map<String, FormaDoGrupo> FORMA_DO_GRUPO = new java.util.concurrent.ConcurrentHashMap<>();

	/** A forma no nome de um grupo ("…__frente_2": a zona e o número). */
	private record FormaDoGrupo(Amassado.Zona zona, String nome, int forma) {
		static final FormaDoGrupo NENHUMA = new FormaDoGrupo(null, null, -1);

		static FormaDoGrupo de(String grupo) {
			Matcher m = FORMA.matcher(grupo);
			return m.matches() ? new FormaDoGrupo(Amassado.Zona.valueOf(m.group(1).toUpperCase(Locale.ROOT)), m.group(1), Integer.parseInt(m.group(2)))
					: NENHUMA;
		}
	}

	/**
	 * O .bbmodel do tipo, lido agora e nunca guardado (a revisão da B1: guardado, o de cada avião pesava de 4 a 12 MB no heap; o que o desenho
	 * usa fica nos guardados dele: os cubos, as formas, os pontos visíveis e os acessórios).
	 */
	public static JsonObject json(TipoDeCarro t) throws IOException {
		try (InputStream in = abrir("models/carro/" + t.nome() + ".bbmodel")) {
			return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}

	/** Solta os modelos guardados (o @AfterAll de quem leu: a classe fica carregada até o fim dos testes do mod). */
	public static void soltar() {
		CUBOS.clear();
		EXTRAS.clear();
		FORMAS.clear();
		VISIVEIS.clear();
		COM_FACE.clear();
	}

	public static List<Cubo> cubos(TipoDeCarro t) throws IOException {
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
						Faces.de(el.getAsJsonObject("faces")), numeros(el, "uv_offset")));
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

	/** Os nomes dos acessórios do tipo (os grupos extra_* de cima do modelo). */
	public static List<String> extras(TipoDeCarro t) throws IOException {
		List<String> guardados = EXTRAS.get(t);
		if (guardados != null) {
			return new ArrayList<>(guardados);
		}
		List<String> n = new ArrayList<>();
		for (JsonElement g : json(t).getAsJsonArray("outliner").get(0).getAsJsonObject().getAsJsonArray("children")) {
			if (g.isJsonObject() && g.getAsJsonObject().get("name").getAsString().startsWith("extra_")) {
				n.add(g.getAsJsonObject().get("name").getAsString().substring(6));
			}
		}
		EXTRAS.putIfAbsent(t, List.copyOf(n));
		return n;
	}

	// ============================================================================================ o que o CarroRenderer desenha

	/** As formas que o modelo tem ("zona/forma"). */
	private static Set<String> formas(TipoDeCarro t) throws IOException {
		Set<String> f = FORMAS.get(t);
		if (f == null) {
			Set<String> novas = new HashSet<>();
			for (Cubo c : cubos(t)) {
				for (Grupo g : c.grupos()) {
					Matcher m = FORMA.matcher(g.nome());
					if (m.matches()) {
						novas.add(m.group(1) + "/" + m.group(2));
					}
				}
			}
			FORMAS.putIfAbsent(t, Set.copyOf(novas));
			f = FORMAS.get(t);
		}
		return f;
	}

	/**
	 * O CarroRenderer desenha o cubo neste Carro? A forma de cada zona (ModeloDoCarro.amassar: a forma da ficha, ou a 0 se o modelo
	 * não tem), os acessórios pelos bits, as rodas (com o pneu) e os aros (o murcho), o vidro inteiro e o trincado, as portas que
	 * faltam. O cubo de tamanho zero (o marcador), o sem face e o de perto ("perto_*": o interior) ficam de fora.
	 */
	public static boolean desenhado(Cubo c, Carro carro) throws IOException {
		if (c.de()[0] == c.ate()[0] && c.de()[1] == c.ate()[1] && c.de()[2] == c.ate()[2]) {
			return false;
		}
		boolean algumaFace = COM_FACE.computeIfAbsent(c, k -> {
			boolean alguma = false;
			for (String f : new String[] {"north", "south", "east", "west", "up", "down"}) {
				alguma |= !k.nula(f);
			}
			return alguma;
		});
		if (!algumaFace) {
			return false;
		}
		TipoDeCarro t = carro.tipo();
		for (Grupo g : c.grupos()) {
			String n = g.nome();
			FormaDoGrupo fg = FORMA_DO_GRUPO.computeIfAbsent(n, FormaDoGrupo::de);
			if (fg != FormaDoGrupo.NENHUMA) {
				int f = Amassado.forma(carro.amassado(), fg.zona());
				if (!formas(t).contains(fg.nome() + "/" + f)) {
					f = 0;
				}
				if (fg.forma() != f) {
					return false;
				}
			} else if (n.startsWith("extra_")) {
				if ((carro.extras() & t.bit(n.substring(6))) == 0) {
					return false;
				}
			} else if (n.equals("rodas") || n.startsWith("rodas_")) {
				if (carro.rodas() != 0) {
					return false;
				}
			} else if (n.equals("aros") || n.startsWith("aros_")) {
				if (carro.rodas() != 1) {
					return false;
				}
			} else if (n.equals("vidro_inteiro")) {
				if (carro.vidro() != 0) {
					return false;
				}
			} else if (n.equals("vidro_trincado")) {
				if (carro.vidro() != 1) {
					return false;
				}
			} else if (n.startsWith("perto_")) {
				return false;
			} else if (n.equals("porta_esquerda") && carro.portaFaltando() == 0 || n.equals("porta_direita") && carro.portaFaltando() == 1) {
				return false;
			}
		}
		return true;
	}

	/** O ponto do modelo da seção (px, o espaço do gerador) no mundo (blocos): o desenho do CarroRenderer (a pose, a escala). */
	public static double[] noMundo(Carro c, double[] p) {
		double e = c.tipo().escala;
		double[] w = Postura.matriz(c).noMundo(p[0] * e / 16, p[1] * e / 16, p[2] * e / 16);
		return new double[] {c.x() + w[0], c.chao() + w[1], c.z() + w[2]};
	}

	/**
	 * Os pontos do desenho de todo cubo que o CarroRenderer desenha neste Carro, no mundo (blocos), com o nome do cubo e se é de um
	 * acessório: os cantos do CONTORNO do que é opaco em cada face desenhada (pontosVisiveis: a peça plana recortada pela planta, o
	 * fan redondo, a janela sem vidro não contam o que é transparente).
	 */
	public static List<Canto> cantosDesenhados(Carro c) {
		List<Canto> saida = new ArrayList<>();
		try {
			List<Cubo> todos = cubos(c.tipo());
			List<double[][]> pontos = pontosVisiveis(c.tipo());
			for (int i = 0; i < todos.size(); i++) {
				Cubo cubo = todos.get(i);
				if (!desenhado(cubo, c)) {
					continue;
				}
				for (double[] p : pontos.get(i)) {
					saida.add(new Canto(cubo.nome(), cubo.extra() != null, noMundo(c, cubo.conta(p[0], p[1], p[2]))));
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return saida;
	}

	/** Um ponto do desenho no mundo (blocos), o cubo dele e se o cubo é de um acessório (um grupo extra_*). */
	public record Canto(String cubo, boolean acessorio, double[] p) {
	}

	/** A face do .bbmodel e a do gerador (lab/gera_carros.py: n, s, l, o, c, b). */
	private static final String[][] FACES = {{"north", "n"}, {"south", "s"}, {"east", "l"}, {"west", "o"}, {"up", "c"}, {"down", "b"}};

	/**
	 * Como a caixa de UV de entidade estende cada face do gerador: {o eixo que anda com o u, o sinal, o do v, o sinal} (lab/amassados.py,
	 * EIXOS_UV: a conta do ModelPart.Cube do 1.20.1) e o plano da face {o eixo, 0 o menor ou 1 o maior} (o FACE_PLANO do _aviao.py).
	 */
	private static int[] eixosUv(String face) {
		return switch (face) {
			case "c", "b" -> new int[] {0, -1, 2, -1};
			case "l" -> new int[] {2, -1, 1, -1};
			case "n" -> new int[] {0, -1, 1, -1};
			case "o" -> new int[] {2, 1, 1, -1};
			default -> new int[] {0, 1, 1, -1};
		};
	}

	private static int[] planoDaFace(String face) {
		return switch (face) {
			case "c" -> new int[] {1, 1};
			case "b" -> new int[] {1, 0};
			case "l" -> new int[] {0, 1};
			case "o" -> new int[] {0, 0};
			case "n" -> new int[] {2, 0};
			default -> new int[] {2, 1};
		};
	}

	/** A região da face do gerador na textura (lab/gera_carros.py, regioes): {u0, v0, u1, v1}. */
	private static int[] regiaoDoGerador(Cubo c, String face) {
		int w = Math.round(Math.abs(c.ate()[0] - c.de()[0]));
		int h = Math.round(Math.abs(c.ate()[1] - c.de()[1]));
		int d = Math.round(Math.abs(c.ate()[2] - c.de()[2]));
		int u = Math.round(c.uv()[0]);
		int v = Math.round(c.uv()[1]);
		return switch (face) {
			case "c" -> new int[] {u + d, v, u + d + w, v + d};
			case "b" -> new int[] {u + d + w, v, u + d + 2 * w, v + d};
			case "l" -> new int[] {u, v + d, u + d, v + d + h};
			case "n" -> new int[] {u + d, v + d, u + d + w, v + d + h};
			case "o" -> new int[] {u + d + w, v + d, u + 2 * d + w, v + d + h};
			default -> new int[] {u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h};
		};
	}

	private static final Map<TipoDeCarro, List<double[][]>> VISIVEIS = new ConcurrentHashMap<>();

	/**
	 * Os PONTOS VISÍVEIS de cada cubo do tipo, na ordem dos cubos (px, o espaço do gerador, antes das rotações: Cubo.conta leva ao
	 * jogo): em cada face desenhada, os cantos do contorno convexo dos texels opacos na pintura ou nos detalhes (o recorte da planta da
	 * asa, o fan redondo e o furo da janela zeram o alfa em todas as camadas: lab/veiculos/_aviao.py, pos_pintura); a face de área
	 * zero (o vidro, os planos de dentro) entra pelos 4 cantos da parte opaca. Get, calcular fora, putIfAbsent.
	 */
	public static List<double[][]> pontosVisiveis(TipoDeCarro t) throws IOException {
		List<double[][]> v = VISIVEIS.get(t);
		if (v == null) {
			BufferedImage pintura;
			try (InputStream in = abrir("textures/carro/" + t.nome() + "_pintura.png")) {
				pintura = ImageIO.read(in);
			}
			BufferedImage detalhes = null;
			if (existe("textures/carro/" + t.nome() + "_detalhes_inteiro.png")) {
				try (InputStream in = abrir("textures/carro/" + t.nome() + "_detalhes_inteiro.png")) {
					detalhes = ImageIO.read(in);
				}
			}
			List<double[][]> novos = new ArrayList<>();
			for (Cubo c : cubos(t)) {
				List<double[]> pts = new ArrayList<>();
				for (String[] f : FACES) {
					if (c.nula(f[0])) {
						continue;
					}
					pts.addAll(contorno(c, f[1], pintura, detalhes));
				}
				novos.add(pts.toArray(new double[0][]));
			}
			VISIVEIS.putIfAbsent(t, List.copyOf(novos));
			v = VISIVEIS.get(t);
		}
		return v;
	}

	private static boolean opaco(BufferedImage a, BufferedImage b, int u, int v) {
		return u >= 0 && v >= 0 && u < a.getWidth() && v < a.getHeight() && ((a.getRGB(u, v) >>> 24) != 0 || b != null && (b.getRGB(u, v) >>> 24) != 0);
	}

	/** Os cantos do contorno convexo dos texels opacos da face (do gerador) do cubo, no espaço do gerador (px). */
	private static List<double[]> contorno(Cubo c, String face, BufferedImage pintura, BufferedImage detalhes) {
		int[] r = regiaoDoGerador(c, face);
		int[] e = eixosUv(face);
		int[] plano = planoDaFace(face);
		int largura = r[2] - r[0];
		int altura = r[3] - r[1];
		List<double[]> uv = new ArrayList<>();
		if (largura <= 0 || altura <= 0) {
			// a face de área zero: os 4 cantos (o cubo plano tem a face com medida, a outra é que é zero)
			uv.add(new double[] {0, 0});
			uv.add(new double[] {Math.max(0, largura), 0});
			uv.add(new double[] {0, Math.max(0, altura)});
			uv.add(new double[] {Math.max(0, largura), Math.max(0, altura)});
		} else {
			for (int j = 0; j < altura; j++) {
				int esq = -1;
				int dir = -1;
				for (int i = 0; i < largura; i++) {
					if (opaco(pintura, detalhes, r[0] + i, r[1] + j)) {
						if (esq < 0) {
							esq = i;
						}
						dir = i;
					}
				}
				if (esq >= 0) {
					uv.add(new double[] {esq, j});
					uv.add(new double[] {esq, j + 1});
					uv.add(new double[] {dir + 1, j});
					uv.add(new double[] {dir + 1, j + 1});
				}
			}
			uv = casco(uv);
		}
		List<double[]> saida = new ArrayList<>();
		for (double[] q : uv) {
			double[] p = new double[3];
			p[e[0]] = e[1] < 0 ? c.ate()[e[0]] - q[0] : c.de()[e[0]] + q[0];
			p[e[2]] = e[3] < 0 ? c.ate()[e[2]] - q[1] : c.de()[e[2]] + q[1];
			p[plano[0]] = plano[1] == 1 ? c.ate()[plano[0]] : c.de()[plano[0]];
			saida.add(p);
		}
		return saida;
	}

	/** O contorno convexo dos pontos (a cadeia monótona), sem repetir. */
	private static List<double[]> casco(List<double[]> pts) {
		if (pts.size() < 3) {
			return pts;
		}
		List<double[]> p = new ArrayList<>(pts);
		p.sort((a, b) -> a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]));
		double[][] h = new double[2 * p.size()][];
		int k = 0;
		for (double[] q : p) {
			while (k >= 2 && giro(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		for (int i = p.size() - 2, t = k + 1; i >= 0; i--) {
			double[] q = p.get(i);
			while (k >= t && giro(h[k - 2], h[k - 1], q) <= 0) {
				k--;
			}
			h[k++] = q;
		}
		List<double[]> saida = new ArrayList<>();
		for (int i = 0; i < k - 1; i++) {
			saida.add(h[i]);
		}
		return saida;
	}

	private static double giro(double[] o, double[] a, double[] b) {
		return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
	}

	// ============================================================================================ as caixas da colisão no mundo

	/** Uma caixa no mundo (blocos): o meio, os 3 eixos e as meias medidas. */
	public record Caixa3(String dono, double[] c, double[][] e, double[] h) {
	}

	/** As caixas da colisão do veículo (com os acessórios dele), no mundo. */
	public static List<Caixa3> caixas(Carro c) {
		Postura.Matriz m = Postura.matriz(c);
		double[] o = m.noMundo(0, 0, 0);
		double[][] eixos = new double[3][];
		for (int i = 0; i < 3; i++) {
			double[] w = m.noMundo(i == 0 ? 1 : 0, i == 1 ? 1 : 0, i == 2 ? 1 : 0);
			eixos[i] = new double[] {w[0] - o[0], w[1] - o[1], w[2] - o[2]};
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

	/**
	 * As duas caixas se cruzam mais que 'folga' (blocos)? Os eixos separados (o SAT das caixas orientadas). A folga negativa pede uma
	 * distância: com -0,3, as que ficam a menos de 0,3 uma da outra também "se cruzam".
	 */
	public static boolean cruzam(Caixa3 a, Caixa3 b, double folga) {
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
		double[] d = {b.c()[0] - a.c()[0], b.c()[1] - a.c()[1], b.c()[2] - a.c()[2]};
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

	/** O quanto as caixas de 'a' entram nas de 'b' (blocos; 0 se nenhuma se cruza), pela busca da folga que separa (a medida). */
	public static double penetracao(List<Caixa3> a, List<Caixa3> b) {
		double pior = 0;
		for (Caixa3 x : a) {
			for (Caixa3 y : b) {
				if (!cruzam(x, y, 0)) {
					continue;
				}
				double lo = 0;
				double hi = 20;
				for (int i = 0; i < 30; i++) {
					double meio = (lo + hi) / 2;
					if (cruzam(x, y, meio)) {
						lo = meio;
					} else {
						hi = meio;
					}
				}
				pior = Math.max(pior, lo);
			}
		}
		return pior;
	}

	static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}
}
