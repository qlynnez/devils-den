package com.devilsden.criaturas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.devilsden.criaturas.corpo.GuardaDeArvores;
import com.devilsden.criaturas.corpo.LeitorDePecas;
import com.devilsden.criaturas.corpo.Montagem;
import com.devilsden.criaturas.corpo.Montagem.CuboDoPlano;
import com.devilsden.criaturas.corpo.Montagem.Nivel;
import com.devilsden.criaturas.corpo.Montagem.ParteDoPlano;
import com.devilsden.criaturas.corpo.Montagem.Plano;
import com.devilsden.criaturas.corpo.Ossos;
import com.devilsden.criaturas.corpo.Peca;
import com.devilsden.criaturas.corpo.Receita;
import com.devilsden.criaturas.corpo.Receitas;
import com.devilsden.criaturas.genoma.Genoma;
import com.devilsden.criaturas.genoma.Genomas;
import com.devilsden.criaturas.genoma.Marcas;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

/**
 * A biblioteca de peças lida e a árvore por indivíduo montada (a V1, pacote 2; a lista da V1, V1.16 a V1.20, V1.25 e V1.26): o leitor, as
 * formas assadas, as alturas contra as do lab (a conta do {@code ModelPart} em Java, o espelho do {@code lab/criaturas/corpo.py}), a UV, o
 * nível de detalhe pelo tipo, as faces de dentro, a peça de família, a guarda das árvores e a receita.
 */
class MontagemTest {
	static final String ARQUIVO = "/assets/devilsden_criaturas/models/criatura/corpo_trailer.bbmodel";
	/** O desenhista: o pixel do jogador e o translate do LivingEntityRenderer. */
	static final double ESCALA = 0.9375;
	static final double DESCE = 1.501;
	/** O medido no lab (19/11/2026; a lista da V1, V1.8 a V1.10), em m. */
	static final double[] DE_PE = {2.183, 2.159, 2.242};
	static final double[] RASTEJANDO = {1.213, 1.306, 1.268};
	static final double[] TOPO_DO_RETO = {2.556, 2.602, 2.532};
	static final int[] VISIVEIS = {129, 146, 147};
	static final double TOL = 0.003;

	static JsonObject json(String recurso) throws Exception {
		try (InputStream in = MontagemTest.class.getResourceAsStream(recurso)) {
			assertNotNull(in, "não achei " + recurso);
			return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
		}
	}

	static Peca corpo() throws Exception {
		return LeitorDePecas.ler(json(ARQUIVO), "corpo_trailer");
	}

	static Map<String, Peca> biblioteca() throws Exception {
		Peca c = corpo();
		return Map.of(c.nome(), c);
	}

	static Plano plano(char forma) throws Exception {
		return Montagem.montar(biblioteca(), new Receita(List.of(Receitas.CORPO), List.of("forma_" + forma)));
	}

	static int grupos(List<Peca.Grupo> gs) {
		int n = 0;
		for (Peca.Grupo g : gs) {
			n += 1 + grupos(g.filhos());
		}
		return n;
	}

	static int cubos(List<Peca.Grupo> gs) {
		int n = 0;
		for (Peca.Grupo g : gs) {
			n += g.cubos().size() + cubos(g.filhos());
		}
		return n;
	}

	@Test
	void oCorpoDoTrailerLido() throws Exception {
		Peca c = corpo();
		assertEquals("corpo_trailer", c.nome());
		assertEquals(1, c.formato());
		assertEquals(91, grupos(c.grupos()), "os 44 ossos e os 47 caroços");
		assertEquals(149, cubos(c.grupos()), "os 149 blocos do trailer");
		assertEquals(Set.of("forma_a", "forma_b", "forma_c", "pose_de_pe", "pose_rastejar", "pose_rastejar_meio", "pose_teto"), c.estados().keySet());
	}

	@Test
	void asTresFormasAssadas() throws Exception {
		for (int f = 0; f < 3; f++) {
			Plano p = plano((char) ('a' + f));
			assertEquals(VISIVEIS[f], p.cubosVisiveis(), "os blocos visíveis da forma " + (char) ('a' + f));
			assertEquals(149, p.cubos(), "todos os cubos estão na árvore");
			Set<String> nomes = new HashSet<>();
			Set<String> ossos = new TreeSet<>();
			for (ParteDoPlano parte : p.partes()) {
				assertTrue(nomes.add(parte.nome()), "o nome repetido " + parte.nome());
				if (parte.nome().contains("__")) {
					assertEquals(0.0F, Math.abs(parte.x()) + Math.abs(parte.y()) + Math.abs(parte.z()) + Math.abs(parte.xRot()) + Math.abs(parte.yRot())
							+ Math.abs(parte.zRot()), 0.0F, "a subparte do nível de detalhe fica no lugar do osso: " + parte.nome());
				} else {
					ossos.add(parte.nome());
				}
			}
			assertEquals(new TreeSet<>(Ossos.todos()), ossos, "as partes são os nomes do contrato");
			ParteDoPlano ombro = parte(p, "braco_c_e_1");
			assertEquals(f != 0, ombro.visivel(), "o 6º braço some só na A (o visible do ombro), forma " + (char) ('a' + f));
			// as poses ficam para o quadro; a forma foi assada
			assertEquals(Set.of("forma_a", "forma_b", "forma_c", "pose_de_pe", "pose_rastejar", "pose_rastejar_meio", "pose_teto").size() - 1,
					p.estados().size());
			assertFalse(p.estados().containsKey("forma_" + (char) ('a' + f)));
		}
	}

	static ParteDoPlano parte(Plano p, String nome) {
		for (ParteDoPlano parte : p.partes()) {
			if (parte.nome().equals(nome)) {
				return parte;
			}
		}
		throw new AssertionError("não achei a parte " + nome);
	}

	@Test
	void asAlturasBatemComOLab() throws Exception {
		Map<String, Peca.Estado> poses = corpo().estados();
		for (int f = 0; f < 3; f++) {
			Plano p = plano((char) ('a' + f));
			double[] reto = medida(p, null);
			assertEquals(TOPO_DO_RETO[f], reto[1], TOL, "o topo do esqueleto reto, forma " + (char) ('a' + f));
			double[] dePe = medida(p, poses.get("pose_de_pe"));
			assertEquals(DE_PE[f], dePe[1] - dePe[0], TOL, "de pé, forma " + (char) ('a' + f));
			assertEquals(0.0, dePe[0], 0.01, "os pés no chão, forma " + (char) ('a' + f));
			double[] rastejando = medida(p, poses.get("pose_rastejar"));
			assertEquals(RASTEJANDO[f], rastejando[1] - rastejando[0], TOL, "rastejando, forma " + (char) ('a' + f));
		}
	}

	/**
	 * A conta do {@code ModelPart} (o espelho do {@code corpo.cantos_no_modelo} do lab): o translate do PartPose, a rotação Z, Y, X
	 * ({@code ModelPart.java:150-159}), a escala; a pose do quadro somada como o {@code KeyframeAnimations} (o posVec troca o Y); no mundo, o
	 * {@code scale(-1, -1, 1)}, a escala 0,9375 e o translate de 1,501 do desenhista. Devolve o y mínimo e o máximo (m) das caixas visíveis.
	 */
	static double[] medida(Plano plano, Peca.Estado pose) {
		Map<String, double[][]> matrizes = new HashMap<>();
		Map<String, Boolean> vis = new HashMap<>();
		Map<String, Boolean> base = plano.desenhadas(0);
		double min = Double.POSITIVE_INFINITY;
		double max = Double.NEGATIVE_INFINITY;
		for (ParteDoPlano p : plano.partes()) {
			double x = p.x();
			double y = p.y();
			double z = p.z();
			double xr = p.xRot();
			double yr = p.yRot();
			double zr = p.zRot();
			double[] s = p.escala() == null ? new double[] {1, 1, 1} : new double[] {p.escala()[0], p.escala()[1], p.escala()[2]};
			boolean visivel = base.get(p.nome()) && (p.pai() == null || vis.get(p.pai()));
			Peca.Canais c = pose == null ? null : pose.porParte().get(p.nome());
			if (c != null) {
				if (c.posicao() != null) {
					x += c.posicao()[0];
					y -= c.posicao()[1];
					z += c.posicao()[2];
				}
				if (c.rotacao() != null) {
					xr += Math.toRadians(c.rotacao()[0]);
					yr += Math.toRadians(c.rotacao()[1]);
					zr += Math.toRadians(c.rotacao()[2]);
				}
				if (c.escala() != null) {
					for (int i = 0; i < 3; i++) {
						s[i] += c.escala()[i] - 1.0;
					}
				}
			}
			if (Math.abs(s[0]) < 1e-9 || Math.abs(s[1]) < 1e-9 || Math.abs(s[2]) < 1e-9) {
				visivel = false;
			}
			vis.put(p.nome(), visivel);
			double[][] pai = p.pai() == null ? identidade() : matrizes.get(p.pai());
			double[][] m = vezes(pai, vezes(translacao(x, y, z), vezes(rotacaoZyx(zr, yr, xr), escala(s))));
			matrizes.put(p.nome(), m);
			if (!visivel) {
				continue;
			}
			for (CuboDoPlano cu : p.cubos()) {
				for (int i = 0; i < 2; i++) {
					for (int j = 0; j < 2; j++) {
						for (int k = 0; k < 2; k++) {
							double[] v = aplicar(m, cu.x() + i * cu.w(), cu.y() + j * cu.h(), cu.z() + k * cu.d());
							double noMundo = -ESCALA * (v[1] / 16.0 - DESCE);
							min = Math.min(min, noMundo);
							max = Math.max(max, noMundo);
						}
					}
				}
			}
		}
		return new double[] {min, max};
	}

	static double[][] identidade() {
		return new double[][] {{1, 0, 0, 0}, {0, 1, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
	}

	static double[][] translacao(double x, double y, double z) {
		double[][] m = identidade();
		m[0][3] = x;
		m[1][3] = y;
		m[2][3] = z;
		return m;
	}

	static double[][] escala(double[] s) {
		double[][] m = identidade();
		m[0][0] = s[0];
		m[1][1] = s[1];
		m[2][2] = s[2];
		return m;
	}

	/** O {@code Quaternionf.rotationZYX(z, y, x)} do JOML: Rz · Ry · Rx (medido pelo lab no jar do jogo). */
	static double[][] rotacaoZyx(double z, double y, double x) {
		double cz = Math.cos(z);
		double sz = Math.sin(z);
		double cy = Math.cos(y);
		double sy = Math.sin(y);
		double cx = Math.cos(x);
		double sx = Math.sin(x);
		double[][] rz = {{cz, -sz, 0, 0}, {sz, cz, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}};
		double[][] ry = {{cy, 0, sy, 0}, {0, 1, 0, 0}, {-sy, 0, cy, 0}, {0, 0, 0, 1}};
		double[][] rx = {{1, 0, 0, 0}, {0, cx, -sx, 0}, {0, sx, cx, 0}, {0, 0, 0, 1}};
		return vezes(rz, vezes(ry, rx));
	}

	static double[][] vezes(double[][] a, double[][] b) {
		double[][] c = new double[4][4];
		for (int i = 0; i < 4; i++) {
			for (int j = 0; j < 4; j++) {
				double soma = 0;
				for (int k = 0; k < 4; k++) {
					soma += a[i][k] * b[k][j];
				}
				c[i][j] = soma;
			}
		}
		return c;
	}

	static double[] aplicar(double[][] m, double x, double y, double z) {
		return new double[] {m[0][0] * x + m[0][1] * y + m[0][2] * z + m[0][3], m[1][0] * x + m[1][1] * y + m[1][2] * z + m[1][3],
				m[2][0] * x + m[2][1] * y + m[2][2] * z + m[2][3]};
	}

	/** A UV de caixa de cada cubo assado: dentro de 128 × 128 e nenhuma pegada sobre a de outro cubo (a ilha do caroço cabe a maior forma). */
	@Test
	void aUvDentroDoQuadroESemSobrepor() throws Exception {
		for (int f = 0; f < 3; f++) {
			List<float[]> pegadas = new ArrayList<>();
			for (ParteDoPlano p : plano((char) ('a' + f)).partes()) {
				for (CuboDoPlano c : p.cubos()) {
					float[] r = {c.u(), c.v(), c.u() + 2 * (c.d() + c.w()), c.v() + c.d() + c.h()};
					assertTrue(r[0] >= 0 && r[1] >= 0 && r[2] <= LeitorDePecas.TEXTURA + 1e-3F && r[3] <= LeitorDePecas.TEXTURA + 1e-3F,
							"a UV fora do quadro: " + c.nome());
					for (float[] o : pegadas) {
						boolean sobre = r[0] < o[2] - 1e-3F && o[0] < r[2] - 1e-3F && r[1] < o[3] - 1e-3F && o[1] < r[3] - 1e-3F;
						assertFalse(sobre, "a UV de " + c.nome() + " lê a de outro cubo, forma " + (char) ('a' + f));
					}
					pegadas.add(r);
				}
			}
		}
	}

	/** O nível de detalhe pelo TIPO (o doc 21, 2.5): os dedos são FINO, todo osso guarda uma caixa, a silhueta de longe. */
	@Test
	void oNivelDeDetalhePeloTipo() throws Exception {
		Plano p = plano('b');
		int dedos = 0;
		for (ParteDoPlano parte : p.partes()) {
			if (parte.nome().startsWith("mao_") && parte.nome().endsWith(Montagem.FINO)) {
				assertEquals(Nivel.FINO, parte.nivel());
				dedos += parte.cubos().size();
			}
			if (parte.nome().startsWith("caroco_")) {
				float maior = 0;
				for (CuboDoPlano c : parte.cubos()) {
					maior = Math.max(maior, Math.max(c.w(), Math.max(c.h(), c.d())));
				}
				Nivel esperado = maior < Montagem.FINO_PX ? Nivel.FINO : maior < Montagem.SILHUETA_PX ? Nivel.DETALHE : Nivel.SEMPRE;
				assertEquals(esperado, parte.nivel(), parte.nome());
			}
		}
		assertEquals(26, dedos, "os 26 dedos das 6 mãos");
		// todo osso que tinha cubo guarda uma caixa SEMPRE nele (os braços nunca somem de longe)
		Map<String, Integer> sempre = new HashMap<>();
		Set<String> comCubo = new HashSet<>();
		for (ParteDoPlano parte : p.partes()) {
			if (parte.nome().startsWith("caroco_") || parte.cubos().isEmpty()) {
				continue;
			}
			String osso = parte.nome().contains("__") ? parte.nome().substring(0, parte.nome().indexOf("__")) : parte.nome();
			comCubo.add(osso);
			for (CuboDoPlano c : parte.cubos()) {
				if (c.nivel() == Nivel.SEMPRE && !parte.nome().contains("__")) {
					sempre.merge(osso, 1, Integer::sum);
				}
			}
		}
		for (String osso : comCubo) {
			assertTrue(sempre.getOrDefault(osso, 0) >= 1, "o osso " + osso + " ficaria sem caixa de longe");
		}
		int perto = p.caixas(0);
		int meio = p.caixas(1);
		int longe = p.caixas(2);
		System.out.printf("[V1-p2] o nível de detalhe (a forma B): as caixas %d / %d / %d; as faces %d / %d / %d; as faces cortadas %d%n", perto,
				meio, longe, p.faces(0), p.faces(1), p.faces(2), p.facesCortadas());
		assertTrue(meio < perto && longe < meio, "cada nível desenha menos");
		assertTrue(longe >= 35 && longe <= 70, "a silhueta de ~40 caixas (o plano, 2.1): " + longe);
	}

	/** Cada face cortada tem, colado do lado de fora do meio dela, um cubo do mesmo osso que nunca some antes dela. */
	@Test
	void asFacesDeDentro() throws Exception {
		for (int f = 0; f < 3; f++) {
			Plano p = plano((char) ('a' + f));
			Map<String, List<CuboDoPlano>> porOsso = new HashMap<>();
			for (ParteDoPlano parte : p.partes()) {
				String osso = parte.nome().contains("__") ? parte.nome().substring(0, parte.nome().indexOf("__")) : parte.nome();
				porOsso.computeIfAbsent(osso, k -> new ArrayList<>()).addAll(parte.cubos());
			}
			int conferidas = 0;
			for (List<CuboDoPlano> cubos : porOsso.values()) {
				for (CuboDoPlano a : cubos) {
					for (int eixo = 0; eixo < 3; eixo++) {
						for (int lado = 0; lado < 2; lado++) {
							if (a.faces().contains(Montagem.direcao(eixo, lado))) {
								continue;
							}
							double[] ponto = {a.x() + a.w() / 2.0, a.y() + a.h() / 2.0, a.z() + a.d() / 2.0};
							double[] lados = {a.w(), a.h(), a.d()};
							ponto[eixo] += (lado == 0 ? -1 : 1) * (lados[eixo] / 2.0 + 0.0005);
							boolean coberta = false;
							for (CuboDoPlano b : cubos) {
								if (b != a && b.nivel().ordinal() <= a.nivel().ordinal() && dentro(b, ponto)) {
									coberta = true;
								}
							}
							assertTrue(coberta, "a face " + Montagem.direcao(eixo, lado) + " de " + a.nome() + " foi cortada e não está coberta");
							conferidas++;
						}
					}
				}
			}
			assertEquals(p.facesCortadas(), conferidas);
		}
	}

	static boolean dentro(CuboDoPlano b, double[] p) {
		return p[0] >= b.x() - 1e-4 && p[0] <= b.x() + b.w() + 1e-4 && p[1] >= b.y() - 1e-4 && p[1] <= b.y() + b.h() + 1e-4 && p[2] >= b.z() - 1e-4
				&& p[2] <= b.z() + b.d() + 1e-4;
	}

	// ------------------------------------------------------------------------------------------------ o que o leitor recusa

	static JsonObject peca(String outliner, String elementos, String animacoes, int formato) {
		return JsonParser.parseString("{\"devilsden\":{\"formato\":" + formato + ",\"peca\":\"teste\"},\"resolution\":{\"width\":128,\"height\":128},"
				+ "\"elements\":[" + elementos + "],\"outliner\":[" + outliner + "],\"animations\":[" + animacoes + "]}").getAsJsonObject();
	}

	static String cubo(String uuid, String nome, String de, String ate) {
		return "{\"uuid\":\"" + uuid + "\",\"name\":\"" + nome + "\",\"from\":[" + de + "],\"to\":[" + ate + "],\"uv_offset\":[100,90]}";
	}

	@Test
	void oLeitorRecusaEmVozAlta() {
		String grupoB = "{\"name\":\"b\",\"origin\":[0,0,0],\"children\":[]}";
		IllegalArgumentException repetido = assertThrows(IllegalArgumentException.class, () -> LeitorDePecas.ler(peca(
				"{\"name\":\"a\",\"origin\":[0,0,0],\"children\":[" + grupoB + "]},{\"name\":\"c\",\"origin\":[0,0,0],\"children\":[" + grupoB + "]}",
				"", "", 1), "teste"));
		assertTrue(repetido.getMessage().contains("aparece duas vezes"), repetido.getMessage());
		IllegalArgumentException girado = assertThrows(IllegalArgumentException.class, () -> LeitorDePecas.ler(peca(
				"{\"name\":\"a\",\"origin\":[0,0,0],\"children\":[\"u1\"]}",
				"{\"uuid\":\"u1\",\"name\":\"x\",\"from\":[0,0,0],\"to\":[1,1,1],\"rotation\":[0,22.5,0],\"uv_offset\":[0,0]}", "", 1), "teste"));
		assertTrue(girado.getMessage().contains("girado"), girado.getMessage());
		assertThrows(IllegalArgumentException.class, () -> LeitorDePecas.ler(peca("{\"name\":\"a\",\"origin\":[0,0,0],\"children\":[]}", "", "", 2),
				"teste"));
		IllegalArgumentException quadros = assertThrows(IllegalArgumentException.class, () -> LeitorDePecas.ler(peca(
				"{\"name\":\"a\",\"origin\":[0,0,0],\"children\":[]}", "",
				"{\"name\":\"anda\",\"animators\":{\"x\":{\"name\":\"a\",\"keyframes\":[{\"channel\":\"rotation\",\"time\":0.5,"
						+ "\"data_points\":[{\"x\":0,\"y\":10,\"z\":0}]}]}}}", 1), "teste"));
		assertTrue(quadros.getMessage().contains("um quadro"), quadros.getMessage());
	}

	/** A peça de família (o formato da V2): o grupo de cima com o nome e o pivô de um osso; os cubos entram nele; os subgrupos viram partes. */
	@Test
	void aPecaDeFamiliaEncaixa() throws Exception {
		Map<String, Peca> bib = new HashMap<>(biblioteca());
		Peca familia = LeitorDePecas.ler(peca("{\"name\":\"tronco_b\",\"origin\":[0,23,0],\"children\":[\"u1\",{\"name\":\"broto_9\","
				+ "\"origin\":[3,25,1],\"children\":[\"u2\"]}]}", cubo("u1", "bloco_novo", "1,24,0", "2,25,1") + ","
						+ cubo("u2", "bloco_do_broto", "3,25,1", "6,26,2"), "", 1), "teste");
		bib.put(familia.nome(), familia);
		Plano p = Montagem.montar(bib, new Receita(List.of(Receitas.CORPO, "teste"), List.of("forma_b")));
		assertEquals(151, p.cubos(), "os 149 do corpo e os 2 da família");
		ParteDoPlano broto = parte(p, "broto_9");
		assertEquals("tronco_b", broto.pai());
		assertEquals(-3.0F, broto.x(), 1e-5F);
		assertEquals(-2.0F, broto.y(), 1e-5F);
		assertEquals(1.0F, broto.z(), 1e-5F);
		assertEquals(1, broto.cubos().size());
		// o cubo novo no osso do corpo (pequeno: vai para o detalhe dele)
		boolean achou = false;
		for (ParteDoPlano parte : p.partes()) {
			if (parte.nome().startsWith("tronco_b")) {
				for (CuboDoPlano c : parte.cubos()) {
					achou |= c.nome().equals("bloco_novo");
				}
			}
		}
		assertTrue(achou, "o cubo da família entrou no tronco_b");
		// o pivô diferente, o osso que não existe e o nome repetido: recusados
		Map<String, Peca> errada = new HashMap<>(biblioteca());
		errada.put("teste", LeitorDePecas.ler(peca("{\"name\":\"tronco_b\",\"origin\":[0,22,0],\"children\":[]}", "", "", 1), "teste"));
		assertThrows(IllegalArgumentException.class, () -> Montagem.montar(errada, new Receita(List.of(Receitas.CORPO, "teste"), List.of())));
		errada.put("teste", LeitorDePecas.ler(peca("{\"name\":\"osso_que_nao_existe\",\"origin\":[0,0,0],\"children\":[]}", "", "", 1), "teste"));
		assertThrows(IllegalArgumentException.class, () -> Montagem.montar(errada, new Receita(List.of(Receitas.CORPO, "teste"), List.of())));
		errada.put("teste", LeitorDePecas.ler(peca("{\"name\":\"tronco_b\",\"origin\":[0,23,0],\"children\":[{\"name\":\"cabeca\","
				+ "\"origin\":[0,0,0],\"children\":[]}]}", "", "", 1), "teste"));
		assertThrows(IllegalArgumentException.class, () -> Montagem.montar(errada, new Receita(List.of(Receitas.CORPO, "teste"), List.of())));
		// o estado assado que não existe
		assertThrows(IllegalArgumentException.class, () -> Montagem.montar(biblioteca(), new Receita(List.of(Receitas.CORPO), List.of("forma_z"))));
	}

	@Test
	void oNivelPelaDistanciaComHisterese() {
		assertEquals(0, Montagem.nivel(-1, 5));
		assertEquals(1, Montagem.nivel(-1, 20));
		assertEquals(2, Montagem.nivel(-1, 40));
		assertEquals(0, Montagem.nivel(0, 14.5), "na divisa, fica");
		assertEquals(1, Montagem.nivel(0, 15.1));
		assertEquals(1, Montagem.nivel(1, 13.5), "na divisa, fica");
		assertEquals(0, Montagem.nivel(1, 12.9));
		assertEquals(1, Montagem.nivel(1, 32.9));
		assertEquals(2, Montagem.nivel(1, 33.1));
		assertEquals(2, Montagem.nivel(2, 31.5));
		assertEquals(1, Montagem.nivel(2, 30.9));
		assertEquals(2, Montagem.nivel(0, 50), "o salto de perto para longe");
		assertEquals(0, Montagem.nivel(2, 3), "e de volta");
	}

	@Test
	void aGuardaDeArvores() {
		GuardaDeArvores<String> g = new GuardaDeArvores<>(3);
		GuardaDeArvores.Chave a = new GuardaDeArvores.Chave(1L, 0);
		GuardaDeArvores.Chave b = new GuardaDeArvores.Chave(2L, 0);
		GuardaDeArvores.Chave c = new GuardaDeArvores.Chave(3L, 0);
		GuardaDeArvores.Chave aVolta = new GuardaDeArvores.Chave(1L, 7);
		assertEquals("1/0", g.obter(a, k -> k.semente() + "/" + k.volta()));
		g.obter(b, k -> "b");
		g.obter(c, k -> "c");
		assertEquals("1/0", g.obter(a, k -> "outra"), "a guardada não se monta de novo");
		assertEquals(3, g.montadas());
		g.obter(aVolta, k -> "a com a volta");
		assertEquals(3, g.tamanho(), "o teto");
		assertFalse(g.tem(b), "sai a que ficou mais tempo sem uso");
		assertTrue(g.tem(a) && g.tem(c) && g.tem(aVolta), "a mesma semente com outra volta é outra árvore");
		g.limpar();
		assertEquals(0, g.tamanho());
	}

	@Test
	void aReceitaPadrao() {
		for (long s : new long[] {0L, 20261115L, 20261116L, 20261117L, -1L}) {
			Genoma g = Genomas.sortear(s);
			Receita r = Receitas.de(g, Marcas.voltaVazia());
			assertEquals(List.of(Receitas.CORPO), r.pecas());
			assertEquals(List.of("forma_" + g.letraDaForma()), r.estados());
		}
		// as sementes da vitrine (o roteiro alpha-v1): a 1ª de cada forma a partir de 20261115, com o genoma da V2
		StringBuilder vitrine = new StringBuilder();
		for (char forma : new char[] {'a', 'b', 'c'}) {
			long s = 20261115L;
			while (Genomas.sortear(s).letraDaForma() != forma || Math.abs(Genomas.sortear(s).escala() - 1.0F) > 0.06F) {
				s++;
			}
			Genoma g = Genomas.sortear(s);
			vitrine.append(String.format(java.util.Locale.ROOT, " %c=%d (escala %.3f, plano %s)", forma, s, g.escala(), g.plano()));
		}
		System.out.println("[V1-p2] as sementes da vitrine:" + vitrine);
	}

	// ------------------------------------------------------------------------------------------------ o rascunho (o fenótipo da V2)

	static Plano editado(char forma, Montagem.Edicao edicao) throws Exception {
		return Montagem.montar(biblioteca(), new Receita(List.of(Receitas.CORPO), List.of("forma_" + forma)), edicao);
	}

	static float[] caixaDe(Plano p, String osso) {
		float[] c = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
		for (ParteDoPlano parte : p.partes()) {
			if (parte.nome().equals(osso) || parte.nome().startsWith(osso + "__")) {
				for (CuboDoPlano k : parte.cubos()) {
					float[] min = {k.x(), k.y(), k.z()};
					float[] max = {k.x() + k.w(), k.y() + k.h(), k.z() + k.d()};
					for (int e = 0; e < 3; e++) {
						c[e] = Math.min(c[e], min[e]);
						c[3 + e] = Math.max(c[3 + e], max[e]);
					}
				}
			}
		}
		return c;
	}

	/** A escala dos CUBOS (a massa da V2): o osso engrossa em volta do pivô; os filhos ossos não mudam; os caroços do osso vão junto. */
	@Test
	void oAjusteEscalaOsCubosEnaoOsFilhos() throws Exception {
		Plano antes = plano('b');
		Plano depois = editado('b', r -> r.ajustar("tronco_b", new Montagem.Ajuste(true, false, 0, 0, 10, 2, 1, 2, 0, 1.5F, 0)));
		float[] a = caixaDe(antes, "tronco_b");
		float[] d = caixaDe(depois, "tronco_b");
		assertEquals(2 * a[0], d[0], 1e-4F);
		assertEquals(2 * a[3], d[3], 1e-4F);
		assertEquals(a[1], d[1], 1e-4F, "a altura dos cubos fica");
		assertEquals(2 * a[5], d[5], 1e-4F);
		ParteDoPlano pa = parte(antes, "pescoco_a");
		ParteDoPlano pd = parte(depois, "pescoco_a");
		assertEquals(pa.x(), pd.x(), 1e-6F, "o filho osso não escala");
		assertEquals(pa.y(), pd.y(), 1e-6F);
		ParteDoPlano ca = parte(antes, "caroco_4");
		ParteDoPlano cd = parte(depois, "caroco_4");
		assertEquals(2 * ca.x(), cd.x(), 1e-5F, "o caroço do osso vai com a superfície");
		assertEquals(2 * ca.z(), cd.z(), 1e-5F);
		ParteDoPlano ta = parte(antes, "tronco_b");
		ParteDoPlano td = parte(depois, "tronco_b");
		assertEquals(ta.zRot() + (float) Math.toRadians(10), td.zRot(), 1e-6F, "os graus de base no PartPose");
		assertEquals(ta.y() + 1.5F, td.y(), 1e-6F, "os px no pivô");
		assertTrue(td.escala() == null, "nunca a escala do osso");
		assertThrows(IllegalArgumentException.class, () -> editado('b', r -> r.ajustar("tronco_b", new Montagem.Ajuste(true, false, 0, 0, 0, 0, 1, 1,
				0, 0, 0))), "a escala 0 dos cubos: para sumir, o visible");
		Plano semCubos = editado('b', r -> r.ajustar("pescoco_a", new Montagem.Ajuste(true, true, 0, 0, 0, 1, 1, 1, 0, 0, 0)));
		assertTrue(parte(semCubos, "pescoco_a").cubos().isEmpty() && parte(semCubos, "cabeca").cubos().size() > 0, "sem cubos: os filhos ficam");
		Plano escondido = editado('b', r -> r.ajustar("coxa_e", new Montagem.Ajuste(false, false, 0, 0, 0, 1, 1, 1, 0, 0, 0)));
		assertFalse(escondido.desenhadas(0).get("pe_e"), "o escondido esconde os filhos");
		Plano mostrado = editado('a', r -> r.mostrar("braco_c_e_1", true));
		assertTrue(mostrado.desenhadas(0).get("mao_c_e"), "o 6º braço que a forma A escondeu, mostrado pelo fenótipo");
	}

	/** A cadeia do braço do trailer sai e outra, com os MESMOS nomes, entra (o doTrailer falso da V2); os nomes seguem únicos. */
	@Test
	void oBracoDoTrailerSaiEOutroEntra() throws Exception {
		Plano p = editado('b', r -> {
			r.tirar("braco_a_e_1");
			assertFalse(r.tem("braco_a_e_1") || r.tem("braco_a_e_4") || r.tem("mao_a_e"), "a cadeia inteira saiu");
			Montagem.Lugar l = r.superficie("tronco_b", 0.875F, 0.25F);
			r.porCaixa("braco_a_e_1", "tronco_b", new float[] {l.x(), l.y(), l.z()}, new float[] {0, 0, -20}, new float[] {-1, 0, -1, 2, 7, 2}, null);
			r.porCaixa("braco_a_e_2", "braco_a_e_1", new float[] {0, 7, 0}, new float[] {10, 0, 0}, new float[] {-0.9F, 0, -0.9F, 1.8F, 6, 1.8F},
					null);
			r.porCaixa("mao_a_e", "braco_a_e_2", new float[] {0, 6, 0}, new float[3], new float[] {-1.5F, 0, -0.5F, 3, 2.4F, 1}, null);
			r.porCaixa("mao_a_e_dedo_1", "mao_a_e", new float[] {0, 2.4F, 0}, new float[3], new float[] {-0.3F, 0, -0.3F, 0.6F, 4, 0.6F},
					Nivel.FINO);
			assertThrows(IllegalArgumentException.class, () -> r.porCaixa("braco_a_e_2", "tronco_b", new float[3], new float[3],
					new float[] {0, 0, 0, 1, 1, 1}, null), "o nome repetido");
			assertThrows(IllegalArgumentException.class, () -> r.porCaixa("x__y", "tronco_b", new float[3], new float[3], new float[] {0, 0, 0, 1, 1,
					1}, null), "o __ é do desenho");
			assertThrows(IllegalArgumentException.class, () -> r.porCaixa("novo", "osso_que_nao_existe", new float[3], new float[3],
					new float[] {0, 0, 0, 1, 1, 1}, null), "o pai que não existe");
		});
		assertEquals("tronco_b", parte(p, "braco_a_e_1").pai());
		assertFalse(parte(p, "braco_a_e_1").daBiblioteca(), "a parte da edição: a pose do trailer não mexe nela");
		assertTrue(parte(p, "tronco_b").daBiblioteca());
		assertEquals(Nivel.FINO, parte(p, "mao_a_e_dedo_1").nivel(), "o dedo da edição some de meia distância");
		assertFalse(p.partes().stream().anyMatch(x -> x.nome().equals("braco_a_e_3")), "o 3º segmento do trailer não voltou");
		for (ParteDoPlano parte : p.partes()) {
			for (CuboDoPlano c : parte.cubos()) {
				assertTrue(c.u() >= 0 && c.v() >= 0 && c.u() + 2 * (c.d() + c.w()) <= 128 + 1e-3 && c.v() + c.d() + c.h() <= 128 + 1e-3,
						"a UV da caixa nova dentro do quadro: " + parte.nome());
			}
		}
	}

	/** O lugar na superfície do osso (a convenção do Fenotipo): o ombro esquerdo do tronco_b a 0,875 do comprimento. */
	@Test
	void aSuperficieDoOsso() throws Exception {
		editado('a', r -> {
			float[] c = r.caixaDoOsso("tronco_b");
			assertTrue(c[1] < 0 && (c[1] + c[4]) / 2 < 0 && c[4] > 0, "o tronco sobe (o y do modelo é para baixo; um calombo passa do pivô)");
			Montagem.Lugar esquerda = r.superficie("tronco_b", 0.875F, 0.25F);
			assertEquals(0.875F * c[1], esquerda.y(), 1e-4F);
			assertEquals(c[3], esquerda.x(), 1e-4F, "a esquerda é o +x");
			assertEquals(1.0F, esquerda.nx(), 1e-6F);
			Montagem.Lugar frente = r.superficie("tronco_b", 0.5F, 0.0F);
			assertEquals(c[2], frente.z(), 1e-4F, "a frente é o −z");
			assertEquals(-1.0F, frente.nz(), 1e-6F);
			float[] braco = r.caixaDoOsso("braco_a_d_2");
			Montagem.Lugar ponta = r.superficie("braco_a_d_2", 1.0F, 0.5F);
			assertEquals(braco[4], ponta.y(), 1e-4F, "o braço pende (+y): a ponta é o y maior");
			Montagem.Lugar semCubo = r.superficie("broto_2", 0.5F, 0.75F);
			assertEquals(0.0F, semCubo.y(), 1e-6F, "o osso sem cubo dá o pivô");
			assertEquals(-1.0F, semCubo.nx(), 1e-5F, "e a normal da volta (0,75 a direita, −x)");
		});
	}

	/** A parte de pé na normal: o "para cima" do modelo (−y) vira a normal, e o giro gira em volta dela (a conta do ModelPart). */
	@Test
	void aParteDePeNaNormal() {
		java.util.Random rnd = new java.util.Random(20261120L);
		double[][] eixos = {{0, -1, 0}, {0, 1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
		for (int i = 0; i < 500; i++) {
			double[] n = i < eixos.length ? eixos[i] : new double[] {rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()};
			double l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
			float giro = (float) (rnd.nextDouble() * 360.0);
			float[] g = Montagem.grausParaNormal((float) n[0], (float) n[1], (float) n[2], giro);
			double[][] m = rotacaoZyx(Math.toRadians(g[2]), Math.toRadians(g[1]), Math.toRadians(g[0]));
			double[] cima = aplicar(m, 0, -1, 0);
			for (int e = 0; e < 3; e++) {
				assertEquals(n[e] / l, cima[e], 1e-4, "a normal " + i);
			}
		}
	}

	/** A instância de uma peça (as famílias da V2): o grupo de cima vira a parte, os subgrupos ganham o nome dela, a escala nos cubos. */
	@Test
	void aInstanciaDePeca() throws Exception {
		Map<String, Peca> bib = new HashMap<>(biblioteca());
		Peca tumor = LeitorDePecas.ler(peca("{\"name\":\"tumor\",\"origin\":[0,0,0],\"children\":[\"u1\",{\"name\":\"bolha\",\"origin\":[1,2,0],"
				+ "\"children\":[\"u2\"]}]}", cubo("u1", "bloco_tumor", "-1,0,-1", "1,2,1") + "," + cubo("u2", "fino_bolha", "1,2,0", "1.5,2.5,0.5"),
				"", 1), "tumor");
		bib.put("tumor", tumor);
		Plano p = Montagem.montar(bib, new Receita(List.of(Receitas.CORPO), List.of("forma_c")), r -> {
			r.porPeca("tumor_1", "tumor", "tronco_a", new float[] {1, -3, 2}, new float[] {0, 45, 0}, new float[] {2, 2, 2});
			r.porPeca("tumor_2", "tumor", "quadril", new float[] {0, 0, 0}, new float[3], new float[] {1, 1, 1});
		});
		ParteDoPlano t1 = parte(p, "tumor_1");
		assertEquals("tronco_a", t1.pai());
		assertEquals(4.0F, t1.cubos().get(0).w(), 1e-5F, "a escala da instância nos cubos");
		assertEquals((float) Math.toRadians(45), t1.yRot(), 1e-6F);
		ParteDoPlano bolha = parte(p, "tumor_1_bolha");
		assertEquals(-2.0F, bolha.x(), 1e-5F, "o subgrupo: o X trocado e a escala");
		assertEquals(-4.0F, bolha.y(), 1e-5F);
		assertEquals("tumor_2", parte(p, "tumor_2_bolha").pai(), "duas instâncias da mesma peça, nomes próprios");
		ParteDoPlano fino = parte(p, "tumor_2_bolha" + Montagem.FINO);
		assertEquals(Nivel.FINO, fino.cubos().get(0).nivel(), "o nome do cubo escolhe o nível (e ele vai para a subparte do desenho)");
		assertEquals(Nivel.FINO, fino.nivel());
	}

}
