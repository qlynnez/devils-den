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
		Receitas.registrar((g, v) -> new Receita(List.of("outra"), List.of()));
		try {
			assertEquals(List.of("outra"), Receitas.de(Genomas.sortear(1L), Marcas.voltaVazia()).pecas(), "a V2 troca a fonte");
		} finally {
			Receitas.registrar(Receitas::doTrailer);
		}
	}
}
