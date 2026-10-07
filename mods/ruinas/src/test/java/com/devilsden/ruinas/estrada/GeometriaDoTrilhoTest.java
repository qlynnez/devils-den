package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

import com.devilsden.ruinas.estrada.FormasDoTrilho.Tipo;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Caixa;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Lado;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Peca;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho.Variante;
import com.devilsden.ruinas.estrada.ModelosDoTrilho.Chave;
import com.devilsden.ruinas.estrada.VitrineDoTrilho.Dono;

/**
 * A geometria do bloco dono do trilho (M4A1a, a bitola larga do dono): a emenda de dono a dono em toda corda, desvio e
 * dobra; a meia-esquadria; o sinal do giro (a lição a-convencao-do-sinal-mora-num-lugar-so: a diagonal conferida pelos
 * cantos, com a mesma conta do jogo); o alcance do desenho; o passo dos dormentes; e a conta dos modelos e da memória.
 */
class GeometriaDoTrilhoTest {
	private static final double EPS = 1e-6;

	/** As pontas (x, z em px do mundo) de cada caixa de trilho do dono. */
	private static List<double[][]> trilhos(Dono d) {
		List<double[][]> l = new ArrayList<>();
		for (Caixa c : GeometriaDoTrilho.doDono(d.forma(), 0, true, Variante.NORMAL)) {
			if (c.peca() == Peca.TRILHO) {
				double[][] p = c.pontas();
				for (double[] q : p) {
					q[0] += 16 * d.x();
					q[1] += 16 * d.z();
				}
				l.add(p);
			}
		}
		return l;
	}

	/** De dono a dono, os dois trilhos emendam: exatamente 2 pontas de um coincidem com pontas do seguinte. */
	private static void emendam(List<Dono> donos, String nome) {
		for (int i = 0; i + 1 < donos.size(); i++) {
			int juntas = 0;
			for (double[][] a : trilhos(donos.get(i))) {
				for (double[][] b : trilhos(donos.get(i + 1))) {
					for (double[] pa : a) {
						for (double[] pb : b) {
							if (Math.hypot(pa[0] - pb[0], pa[1] - pb[1]) <= EPS) {
								juntas++;
							}
						}
					}
				}
			}
			assertEquals(2, juntas, nome + ": os donos " + i + " " + donos.get(i) + " e " + (i + 1) + " " + donos.get(i + 1));
		}
	}

	/** O passo de uma direção da família, no sentido dado. */
	private static int[] passo(int direcao, int sentido) {
		return new int[] {sentido * FormasDoTrilho.PASSO[direcao][0], sentido * FormasDoTrilho.PASSO[direcao][1]};
	}

	/** Os trechos de prova: todas as retas e cordas nos dois sentidos, todas as dobras e as viradas de R = 160 a 384. */
	private static List<List<Dono>> trechos() {
		List<List<Dono>> l = new ArrayList<>();
		for (int d = 0; d < FormasDoTrilho.DIRECOES; d++) {
			for (int s = -1; s <= 1; s += 2) {
				int[] p = passo(d, s);
				l.add(VitrineDoTrilho.pernas(0, 0, new int[] {p[0], p[1], 3}));
				for (int vizinha : new int[] {d + 1, d - 1}) {
					int[] q = passo(Math.floorMod(vizinha, FormasDoTrilho.DIRECOES), 1);
					if (p[0] * q[0] + p[1] * q[1] < 0) {
						q = new int[] {-q[0], -q[1]};
					}
					l.add(VitrineDoTrilho.pernas(0, 0, new int[] {p[0], p[1], 2}, new int[] {q[0], q[1], 2}));
				}
			}
		}
		for (int raio : new int[] {160, 224, 300, 384}) {
			int[][] v = VitrineDoTrilho.virada(raio, 3, 3);
			l.add(VitrineDoTrilho.pernas(0, 0, v));
			int[][] espelho = new int[v.length][], volta = new int[v.length][];
			for (int i = 0; i < v.length; i++) {
				espelho[i] = new int[] {v[i][0], -v[i][1], v[i][2]};
				volta[v.length - 1 - i] = new int[] {-v[i][0], -v[i][1], v[i][2]};
			}
			l.add(VitrineDoTrilho.pernas(5, -7, espelho));
			l.add(VitrineDoTrilho.pernas(-3, 11, volta));
		}
		return l;
	}

	/** A ponta do trilho do dono t é o começo do dono t + 1 (≤ 1e-6 px), em toda corda, desvio e dobra. */
	@Test
	void osTrilhosEmendamDeDonoADono() {
		int n = 0;
		for (List<Dono> t : trechos()) {
			emendam(t, "trecho " + n++);
		}
		assertTrue(n > 60);
	}

	/** A meia-esquadria das dobras corrige ≤ 1,6 px, e os dois pedaços de cada trilho se encontram no vértice. */
	@Test
	void aEsquadriaDasDobras() {
		double pior = 0;
		for (int forma = FormasDoTrilho.PRIMEIRA_DOBRA; forma < FormasDoTrilho.TODAS; forma++) {
			double c = GeometriaDoTrilho.correcaoDaEsquadria(forma);
			pior = Math.max(pior, c);
			assertTrue(c <= 1.6, "forma " + forma + ": " + c);
			List<Caixa> t = GeometriaDoTrilho.doDono(forma, 0, true, Variante.NORMAL).stream().filter(x -> x.peca() == Peca.TRILHO).toList();
			assertEquals(4, t.size());
			for (int lado = 0; lado < 2; lado++) {
				double[] fim = t.get(2 * lado).pontas()[1], comeco = t.get(2 * lado + 1).pontas()[0];
				assertEquals(0, Math.hypot(fim[0] - comeco[0], fim[1] - comeco[1]), EPS, "forma " + forma);
			}
		}
		System.out.printf("[medida] a meia-esquadria corrige até %.2f px (12 tan(dobra/2), a dobra de até 14,04 graus)%n", pior);
	}

	/**
	 * O sinal do giro: (1, 1) dá −45°, e a caixa ao longo de x girada pela conta do jogo (a mesma do FaceBakery, e a do
	 * joml que ele usa) vai de (0, 0) a (16, 16). E todo elemento girado do jeito do cliente (a caixa alinhada em volta
	 * do meio, pelo anguloDoJogo) cai nos cantos que a geometria calculou.
	 */
	@Test
	void oSinalDoGiro() {
		assertEquals(-45f, GeometriaDoTrilho.anguloDoJogo(1, 1), 1e-6);
		assertEquals(45f, GeometriaDoTrilho.anguloDoJogo(1, -1), 1e-6);
		assertEquals(0f, GeometriaDoTrilho.anguloDoJogo(1, 0), 1e-6);
		double meio = 8 * Math.sqrt(2);
		float a = GeometriaDoTrilho.anguloDoJogo(1, 1);
		double[] de = GeometriaDoTrilho.girarComoOJogo(8 - meio, 8, 8, 8, a), ate = GeometriaDoTrilho.girarComoOJogo(8 + meio, 8, 8, 8, a);
		assertEquals(0, de[0], 1e-9);
		assertEquals(0, de[1], 1e-9);
		assertEquals(16, ate[0], 1e-9);
		assertEquals(16, ate[1], 1e-9);
		Vector3f v = new Vector3f((float) meio, 0, 0);
		new Quaternionf().rotationAxis((float) Math.toRadians(a), new Vector3f(0, 1, 0)).transform(v);
		assertEquals(8, v.x(), 1e-4);
		assertEquals(8, v.z(), 1e-4);
		int conferidas = 0;
		for (Chave k : ModelosDoTrilho.todas()) {
			for (Caixa c : k.caixas()) {
				if (c.alinhada() || c.inclinacao() != 0) {
					continue;
				}
				double[][] cantos = c.cantos();
				double m = c.comprimento() / 2, w = c.largura() / 2;
				double[][] crus = {{c.cx() - m, c.cz() + w}, {c.cx() + m, c.cz() + w}, {c.cx() + m, c.cz() - w}, {c.cx() - m, c.cz() - w}};
				for (int i = 0; i < 4; i++) {
					double[] g = GeometriaDoTrilho.girarComoOJogo(crus[i][0], crus[i][1], c.cx(), c.cz(), c.anguloDoJogo());
					assertEquals(cantos[i][0], g[0], 1e-4, k.caminho());
					assertEquals(cantos[i][1], g[1], 1e-4, k.caminho());
				}
				conferidas++;
			}
		}
		assertTrue(conferidas > 10000);
	}

	/** O desenho passa no máximo 1,4 bloco para fora do bloco dono, em todo modelo (o trilho solto, nos 16 giros). */
	@Test
	void oAlcanceDoDesenho() {
		double pior = 0;
		for (Chave k : ModelosDoTrilho.todas()) {
			for (Caixa c : k.caixas()) {
				for (double[] p : cantosVistosDeCima(c, k)) {
					double fora = Math.max(Math.max(-p[0], p[0] - 16), Math.max(-p[1], p[1] - 16));
					pior = Math.max(pior, fora);
				}
				assertTrue(c.y0() > -0.1 && c.y0() + c.altura() < 32, k.caminho());
			}
		}
		System.out.printf("[medida] o desenho passa até %.2f px (%.2f bloco) para fora do bloco dono%n", pior, pior / 16);
		assertTrue(pior <= 1.4 * 16, "alcance " + pior);
	}

	/** Os cantos (x, z) da caixa como o jogo desenha: o trilho solto inclinado em volta de z e girado pelo rumo. */
	private static List<double[]> cantosVistosDeCima(Caixa c, Chave k) {
		List<double[]> l = new ArrayList<>();
		if (k.tipo() != ModelosDoTrilho.Tipo.TRILHO_SOLTO) {
			for (double[] p : c.cantos()) {
				l.add(p);
			}
			return l;
		}
		double x0 = c.cx() - c.comprimento() / 2, i = Math.toRadians(c.inclinacao());
		for (double x : new double[] {x0, x0 + c.comprimento()}) {
			for (double y : new double[] {c.y0(), c.y0() + c.altura()}) {
				for (double z : new double[] {c.cz() - c.largura() / 2, c.cz() + c.largura() / 2}) {
					double xi = x0 + (x - x0) * Math.cos(i) - (y - c.y0()) * Math.sin(i);
					for (int rumo = 0; rumo < GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO; rumo++) {
						l.add(GeometriaDoTrilho.girarComoOJogo(xi, z, 8, 8, GeometriaDoTrilho.rumoDoTrilhoSolto(rumo)));
					}
				}
			}
		}
		return l;
	}

	/**
	 * O trilho solto aponta para a bússola toda (⛑ 07/10/2026, a revisão da rodada 1b): a ponta levantada do erguido (o +x
	 * do modelo, girado pela conta do jogo) vai para k·22,5° nos 16 rumos, e a do rumo k + 8 é a oposta da do k. Com 8
	 * rumos em meia volta, todo trilho encostado apontava para o sul.
	 */
	@Test
	void oTrilhoSoltoApontaParaTodosOsLados() {
		int n = GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO, norte = 0, sul = 0;
		assertEquals(16, n);
		for (int rumo = 0; rumo < n; rumo++) {
			double[] ponta = GeometriaDoTrilho.girarComoOJogo(1, 0, 0, 0, GeometriaDoTrilho.rumoDoTrilhoSolto(rumo));
			double a = Math.toRadians(22.5 * rumo);
			assertEquals(Math.cos(a), ponta[0], 1e-6, "rumo " + rumo);
			assertEquals(Math.sin(a), ponta[1], 1e-6, "rumo " + rumo);
			double[] oposta = GeometriaDoTrilho.girarComoOJogo(1, 0, 0, 0, GeometriaDoTrilho.rumoDoTrilhoSolto((rumo + n / 2) % n));
			assertEquals(-ponta[0], oposta[0], 1e-6, "rumo " + rumo);
			assertEquals(-ponta[1], oposta[1], 1e-6, "rumo " + rumo);
			norte += ponta[1] < -1e-6 ? 1 : 0;
			sul += ponta[1] > 1e-6 ? 1 : 0;
		}
		assertEquals(7, norte);
		assertEquals(7, sul);
	}

	/**
	 * No para-choque, a ponta de cada trilho fica dentro de um poste (⛑ 07/10/2026, a revisão da rodada 1b: com a ponta no
	 * fundo do poste, a face dela e a de trás do poste ficavam no mesmo plano e brigavam), nos 8 rumos.
	 */
	@Test
	void oTrilhoDoParaChoqueAcabaDentroDoPoste() {
		for (int rumo = 0; rumo < 8; rumo++) {
			List<Caixa> caixas = GeometriaDoTrilho.doParaChoque(rumo, 0);
			List<Caixa> postes = caixas.stream().filter(c -> c.peca() == Peca.POSTE).toList();
			List<Caixa> trilhos = caixas.stream().filter(c -> c.peca() == Peca.TRILHO).toList();
			assertEquals(2, trilhos.size());
			for (Caixa t : trilhos) {
				double[] p = t.pontas()[1];
				boolean dentro = false;
				for (Caixa q : postes) {
					double dx = p[0] - q.cx(), dz = p[1] - q.cz();
					double ao = dx * q.ux() + dz * q.uz(), atraves = -dx * q.uz() + dz * q.ux();
					dentro |= Math.abs(ao) < q.comprimento() / 2 - 0.5 && Math.abs(atraves) + t.largura() / 2 < q.largura() / 2 - 1e-9
							&& t.y0() + t.altura() < q.y0() + q.altura();
				}
				assertTrue(dentro, "rumo " + rumo);
			}
		}
	}

	/** A vitrine não põe duas peças no mesmo bloco. */
	@Test
	void aVitrineNaoEmpilha() {
		Set<String> ocupados = new HashSet<>();
		for (VitrineDoTrilho.Lugar l : VitrineDoTrilho.lugares()) {
			assertTrue(ocupados.add(l.x() + " " + l.dy() + " " + l.z()), "duas peças em " + l);
		}
	}

	/** O passo dos dormentes ao longo da via: o vizinho mais perto de cada um fica entre 6 e 10,5 px, em todo trecho de prova. */
	@Test
	void oPassoDosDormentes() {
		double menor = Double.MAX_VALUE, maior = 0;
		for (List<Dono> t : trechos()) {
			List<double[]> meios = new ArrayList<>();
			for (Dono d : t) {
				for (Caixa c : GeometriaDoTrilho.doDono(d.forma(), 0, true, Variante.NORMAL)) {
					if (c.peca() == Peca.DORMENTE) {
						meios.add(new double[] {c.cx() + 16 * d.x(), c.cz() + 16 * d.z()});
					}
				}
			}
			for (double[] a : meios) {
				double perto = Double.MAX_VALUE;
				for (double[] b : meios) {
					if (a != b) {
						perto = Math.min(perto, Math.hypot(a[0] - b[0], a[1] - b[1]));
					}
				}
				menor = Math.min(menor, perto);
				maior = Math.max(maior, perto);
			}
		}
		System.out.printf("[medida] o passo dos dormentes nos trechos de prova: de %.2f a %.2f px%n", menor, maior);
		assertTrue(menor >= 6 && maior <= 10.5, menor + " " + maior);
	}

	/** Toda face desenhada lê dentro da textura (0 a 16) e não é um ponto; a variante tem o que diz ter. */
	@Test
	void asFacesEAsVariantes() {
		for (Chave k : ModelosDoTrilho.todas()) {
			for (Caixa c : k.caixas()) {
				assertTrue(GeometriaDoTrilho.faces(c) > 0, k.caminho());
				for (Lado l : Lado.values()) {
					float[] uv = GeometriaDoTrilho.uv(c, l);
					if (uv != null) {
						for (float f : uv) {
							assertTrue(f >= 0 && f <= 16, k.caminho() + " " + c.peca() + " " + l);
						}
						assertTrue(uv[0] != uv[2] && uv[1] != uv[3], k.caminho() + " " + c.peca() + " " + l);
					}
				}
			}
		}
		int forma = 0;
		long normal = conta(forma, Variante.NORMAL, Peca.DORMENTE);
		assertEquals(normal - 1, conta(forma, Variante.FALTANDO, Peca.DORMENTE));
		assertEquals(1, conta(forma, Variante.PODRE, Peca.DORMENTE_PODRE));
		assertEquals(4, conta(forma, Variante.JUNTA, Peca.TALA));
		assertEquals(4, conta(forma, Variante.FLAMBADO, Peca.TRILHO));
		assertEquals(3, conta(1, Variante.NORMAL, Peca.DORMENTE));
		assertEquals(0, GeometriaDoTrilho.doDono(forma, 3, false, Variante.NORMAL).stream().filter(c -> c.peca() == Peca.TRILHO).count());
	}

	private static long conta(int forma, Variante v, Peca p) {
		return GeometriaDoTrilho.doDono(forma, 0, true, v).stream().filter(c -> c.peca() == p).count();
	}

	/** O caminho do modelo volta à mesma chave (o cliente acha o modelo pelo nome). */
	@Test
	void oNomeDoModeloVoltaAChave() {
		for (Chave k : ModelosDoTrilho.todas()) {
			assertEquals(k, ModelosDoTrilho.ler(k.caminho()), k.caminho());
		}
		assertEquals(null, ModelosDoTrilho.ler("trilho_f99_n0_inteiro_madeira_normal"));
		assertEquals(null, ModelosDoTrilho.ler("outra_coisa"));
	}

	/**
	 * A conta dos modelos e a memória (estimada): o jogo assa cada modelo uma vez (o trilho solto, uma por rumo), e cada
	 * face vira um quad de 32 inteiros (~176 bytes com o objeto); ~400 bytes por modelo assado (as listas de faces).
	 */
	@Test
	void aContaDosModelos() {
		List<Chave> todas = ModelosDoTrilho.todas();
		long quads = 0, assados = 0;
		int[] porTipo = new int[ModelosDoTrilho.Tipo.values().length];
		for (Chave k : todas) {
			int vezes = k.tipo() == ModelosDoTrilho.Tipo.TRILHO_SOLTO ? GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO : 1;
			assados += vezes;
			porTipo[k.tipo().ordinal()] += vezes;
			for (Caixa c : k.caixas()) {
				quads += (long) vezes * GeometriaDoTrilho.faces(c);
			}
		}
		assertEquals(512 + 1152 + 760 + 128 + 2, todas.size());
		assertEquals(2584, assados);
		double mb = (quads * 176.0 + assados * 400.0) / (1024 * 1024);
		System.out.printf("[medida] modelos assados da ferrovia: %d (trilho e curva %d, passagem %d, para-choque %d, trilho solto %d); %d quads"
				+ " (%.1f por modelo); memória estimada %.1f MB%n", assados, porTipo[0], porTipo[1], porTipo[2], porTipo[3], quads,
				(double) quads / assados, mb);
		assertTrue(mb < 16, "memória estimada " + mb);
		long curvas = todas.stream().filter(k -> k.tipo() == ModelosDoTrilho.Tipo.TRILHO && !FormasDoTrilho.eReta(k.forma())).count();
		assertEquals(FormasDoTrilho.NA_CURVA * 8 * 2, curvas);
		assertEquals(Tipo.DOBRA, FormasDoTrilho.forma(FormasDoTrilho.TODAS - 1).tipo());
	}
}
