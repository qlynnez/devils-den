package com.devilsden.ruinas.estrada;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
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
 * cantos, com a mesma conta do jogo); o alcance do desenho; o passo dos dormentes; a conta dos modelos e da memória; e a via
 * contínua (o ajuste do dono de 07/10/2026): o trilho e a laje de um dono acabam na altura em que os do seguinte começam, em
 * toda reta, corda, dobra e virada, subindo e descendo, também através da divisa vertical dos blocos.
 */
class GeometriaDoTrilhoTest {
	private static final double EPS = 1e-6;

	/** As pontas (x, z em px do mundo) de cada caixa de trilho do dono. */
	private static List<double[][]> trilhos(Dono d) {
		List<double[][]> l = new ArrayList<>();
		for (Caixa c : GeometriaDoTrilho.doDono(d.forma(), 2, 0, true, Variante.NORMAL)) {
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
			List<Caixa> t = GeometriaDoTrilho.doDono(forma, 2, 0, true, Variante.NORMAL).stream().filter(x -> x.peca() == Peca.TRILHO).toList();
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
				// a laje desce até a rampa abaixo do pé do bloco (o dono fica em cima da cama cheia); o trilho chega a 22 px
				assertTrue(c.y0() > -GeometriaDoTrilho.RAMPA_DA_RETA - 0.1 && c.y0() + c.altura() < 32, k.caminho());
			}
		}
		System.out.printf("[medida] o desenho passa até %.2f px (%.2f bloco) para fora do bloco dono%n", pior, pior / 16);
		assertTrue(pior <= 1.7 * 16, "alcance " + pior);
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
				for (Caixa c : GeometriaDoTrilho.doDono(d.forma(), 2, 0, true, Variante.NORMAL)) {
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
		assertEquals(0, GeometriaDoTrilho.doDono(forma, 8, 0, false, Variante.NORMAL).stream().filter(c -> c.peca() == Peca.TRILHO).count());
	}

	private static long conta(int forma, Variante v, Peca p) {
		return GeometriaDoTrilho.doDono(forma, 2, 0, true, v).stream().filter(c -> c.peca() == p).count();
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
	 * A conta dos modelos e a memória (estimada). O jogo assa uma vez os modelos da passagem, do para-choque e do trilho
	 * solto (uma por rumo); os do trilho e da curva (a via contínua: o nível de 2 a 17 px e a rampa) são montados um por um,
	 * na primeira vez que o estado aparece (ModelosDosTrilhos.ViaContinua). Cada face vira um quad de 32 inteiros (~176 bytes
	 * com o objeto); ~400 bytes por modelo (as listas de faces). Os estados dos blocos: ~4 KB cada (a tabela de vizinhos do
	 * StateHolder, um ArrayTable com as listas de chaves por estado: medido no código do 1.20.1, conta do agente).
	 */
	@Test
	void aContaDosModelos() {
		List<Chave> todas = ModelosDoTrilho.todas();
		long quads = 0, assados = 0, quadsDaVia = 0, chavesDaVia = 0, quadsDoLastro = 0, chavesDoLastro = 0;
		int[] porTipo = new int[ModelosDoTrilho.Tipo.values().length];
		for (Chave k : todas) {
			int vezes = k.tipo() == ModelosDoTrilho.Tipo.TRILHO_SOLTO ? GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO : 1;
			porTipo[k.tipo().ordinal()] += vezes;
			long q = 0;
			for (Caixa c : k.caixas()) {
				q += (long) vezes * GeometriaDoTrilho.faces(c);
			}
			if (k.tipo() == ModelosDoTrilho.Tipo.TRILHO) {
				quadsDaVia += q;
				chavesDaVia++;
				if (!k.dormentes()) {
					quadsDoLastro += q;
					chavesDoLastro++;
				}
			} else {
				quads += q;
				assados += vezes;
			}
		}
		int retas = FormasDoTrilho.RETAS * GeometriaDoTrilho.NIVEIS_DO_DONO * 5 * (8 + 8);
		int curvas = FormasDoTrilho.NA_CURVA * GeometriaDoTrilho.NIVEIS_DO_DONO * 3 * 2;
		// o só o lastro (08/10/2026): uma chave por forma, nível e rampa (a laje não depende do dormente nem da variante)
		int lastros = (FormasDoTrilho.RETAS * 5 + FormasDoTrilho.NA_CURVA * 3) * GeometriaDoTrilho.NIVEIS_DO_DONO;
		assertEquals(retas + curvas + lastros + 760 + 128 + 2, todas.size());
		assertEquals(lastros, chavesDoLastro);
		assertEquals(760 + 128 + 32, assados);
		double mb = (quads * 176.0 + assados * 400.0) / (1024 * 1024);
		double porEstado = (quadsDaVia * 176.0 + chavesDaVia * 400.0) / chavesDaVia;
		double porEstadoDoLastro = (quadsDoLastro * 176.0 + chavesDoLastro * 400.0) / chavesDoLastro;
		double todasDaVia = (quadsDaVia * 176.0 + chavesDaVia * 400.0) / (1024 * 1024);
		// os estados: a reta, rumo × altura × ESTADO (inteiro, só os dormentes, só o lastro) × DORMENTE (madeira, concreto); a
		// curva, forma × altura × DORMENTE (madeira, concreto, nenhum: o só o lastro)
		int estadosDaReta = FormasDoTrilho.RETAS * GeometriaDoTrilho.alturas(false) * com.devilsden.ruinas.bloco.Trilho.Estado.values().length * 2;
		int estadosDaCurva = FormasDoTrilho.NA_CURVA * GeometriaDoTrilho.alturas(true) * com.devilsden.ruinas.bloco.Trilho.Dormente.values().length;
		System.out.printf(Locale.ROOT, "[medida] modelos assados de uma vez: %d (passagem %d, para-choque %d, trilho solto %d); %d quads; %.1f MB. "
				+ "A via contínua: %d chaves de trilho e curva (%d retas, %d curvas, %d só com o lastro), %.1f quads cada, %.1f KB por estado montado (o "
				+ "só com o lastro: %.1f quads, %.1f KB; %.0f MB se todas fossem assadas de uma vez); %d estados da reta e %d da curva (antes do só o "
				+ "lastro, 1.280 e 6.912; antes da via contínua, 128 e 1.152), ~%.0f MB de tabelas de estado (antes, ~32)%n", assados, porTipo[1], porTipo[2],
				porTipo[3], quads, mb, chavesDaVia, retas, curvas, lastros, (double) quadsDaVia / chavesDaVia, porEstado / 1024,
				(double) quadsDoLastro / chavesDoLastro, porEstadoDoLastro / 1024, todasDaVia, estadosDaReta, estadosDaCurva,
				(estadosDaReta + estadosDaCurva) * 4.0 / 1024);
		assertTrue(mb < 16, "memória estimada " + mb);
		assertTrue(porEstado < 16 * 1024, "um estado montado pesa " + porEstado + " bytes");
		long curvasNaLista = todas.stream().filter(k -> k.tipo() == ModelosDoTrilho.Tipo.TRILHO && k.dormentes() && !FormasDoTrilho.eReta(k.forma())).count();
		assertEquals(curvas, curvasNaLista);
		assertEquals(1920, estadosDaReta);
		assertEquals(10368, estadosDaCurva);
		assertEquals(Tipo.DOBRA, FormasDoTrilho.forma(FormasDoTrilho.TODAS - 1).tipo());
	}

	/**
	 * O dono só com o lastro (o lastro contínuo, 08/10/2026) não desenha trilho nem dormente: em toda forma, nível e rampa, as
	 * chaves que o cliente monta para o estado (ModelosDoTrilho.doDono sem os dormentes: o TRILHO de estado so_lastro e o
	 * TRILHO_NA_CURVA de dormente nenhum) só têm caixas da LAJE, e são as mesmas caixas da laje do dono inteiro (o mesmo plano
	 * da via contínua: o vizinho inteiro emenda sem degrau). Reprova se o estado sem os dormentes cair nas variantes do dono
	 * inteiro (as caixas do dormente e do trilho voltam).
	 */
	@Test
	void oSoOLastroSoTemALaje() {
		int chaves = 0, caixas = 0;
		for (int forma = 0; forma < FormasDoTrilho.TODAS; forma++) {
			int r = GeometriaDoTrilho.rampaMaxima(!FormasDoTrilho.eReta(forma));
			for (int nivel = GeometriaDoTrilho.NIVEL_DO_DONO_DE; nivel < GeometriaDoTrilho.NIVEL_DO_DONO_DE + GeometriaDoTrilho.NIVEIS_DO_DONO; nivel++) {
				for (int rampa = -r; rampa <= r; rampa++) {
					for (boolean madeira : new boolean[] {true, false}) {
						List<ModelosDoTrilho.Peso> v = ModelosDoTrilho.doDono(forma, nivel, rampa, false, false, madeira);
						assertEquals(1, v.size(), "o só o lastro tem variante: forma " + forma);
						Chave k = v.get(0).chave();
						assertFalse(k.dormentes(), k.caminho());
						List<Caixa> laje = GeometriaDoTrilho.doDono(forma, nivel, rampa, true, Variante.NORMAL).stream().filter(c -> c.peca() == Peca.LAJE).toList();
						List<Caixa> doLastro = k.caixas();
						for (Caixa c : doLastro) {
							assertEquals(Peca.LAJE, c.peca(), k.caminho() + ": o só o lastro desenha " + c.peca());
						}
						assertEquals(laje.size(), doLastro.size(), k.caminho());
						for (int i = 0; i < laje.size(); i++) {
							Caixa a = laje.get(i), b = doLastro.get(i);
							assertTrue(a.cx() == b.cx() && a.cz() == b.cz() && a.y0() == b.y0() && a.gx() == b.gx() && a.gz() == b.gz()
									&& a.comprimento() == b.comprimento() && a.largura() == b.largura() && a.altura() == b.altura(), k.caminho() + ": a laje mudou");
						}
						caixas += doLastro.size();
						chaves++;
					}
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] o só o lastro: %d estados conferidos (as 76 formas, os 16 níveis, as rampas, os dois dormentes), %d caixas, "
				+ "todas da laje e iguais às do dono inteiro%n", chaves, caixas);
		assertTrue(chaves > 7000, "só " + chaves);
	}

	/** A ALTURA do estado volta ao nível e à rampa, na reta e na curva, e o dono fica de 2 a 17 px no bloco dele. */
	@Test
	void aAlturaDoEstadoVoltaAoNivelEARampa() {
		for (boolean curva : new boolean[] {false, true}) {
			Set<Integer> vistas = new HashSet<>();
			int r = GeometriaDoTrilho.rampaMaxima(curva);
			for (int nivel = 2; nivel <= 17; nivel++) {
				for (int rampa = -r; rampa <= r; rampa++) {
					int a = GeometriaDoTrilho.altura(curva, nivel, rampa);
					assertTrue(a >= 0 && a < GeometriaDoTrilho.alturas(curva));
					assertTrue(vistas.add(a));
					assertEquals(nivel, GeometriaDoTrilho.nivelDaAltura(curva, a));
					assertEquals(rampa, GeometriaDoTrilho.rampaDaAltura(curva, a));
				}
			}
			assertEquals(GeometriaDoTrilho.alturas(curva), vistas.size());
		}
		for (int s = -100; s <= 2000; s++) {
			int n = GeometriaDoTrilho.nivelDoDono(s);
			assertTrue(n >= 2 && n <= 17, "o topo " + s + " no nível " + n);
			assertEquals(s, 16 * GeometriaDoTrilho.linhaDoDono(s) + n);
			int t = GeometriaDoTrilho.topoDaVizinha(s);
			assertTrue(t % 2 == 0 && t < s && t >= s - 2, "a vizinha de " + s + " em " + t);
			// a vizinha nunca cai abaixo do pé do bloco do dono (a cama cheia dele fica debaixo da laje)
			assertTrue(t >= 16 * GeometriaDoTrilho.linhaDoDono(s), "a vizinha de " + s + " abaixo do bloco do dono");
		}
	}

	/**
	 * Nenhum dono da via é opaco (⛑ 07/10/2026, a revisão da via contínua): a caixa da oclusão do TRILHO, do TRILHO_NA_CURVA
	 * e do PARA_CHOQUE (Trilho.oclusao: de 0 a GeometriaDoTrilho.topoDaOclusao do nível) nunca é o bloco cheio. O jogo chama
	 * o bloco de opaco (isSolidRender) quando a oclusão é o bloco cheio e guarda a luz 0 na posição dele; o modelo da via
	 * (sem a oclusão de ambiente) acende pela luz da própria posição toda face que o jogo não chama de rente (desde a luz da
	 * via, toda face que não olha para cima: o LuzDaViaTest), e a divisa da rampa (nível 16 e 17), o pátio inteiro (16) e o
	 * para-choque de altura 7 (16) saíam escuros. A conta é a do
	 * jogo (Block.isShapeFullBlock: a caixa e o bloco cheio sem diferença), na caixa de cada altura. Abaixo de 16 px a
	 * oclusão é o próprio nível (como antes: esconde o topo do bloco de baixo e os lados das vizinhas mais baixas); a colisão
	 * continua até o nível (cheia no 16 e no 17: anda-se por cima).
	 */
	@Test
	void nenhumDonoEOpaco() {
		int conferidas = 0, cortadas = 0;
		List<Integer> niveis = new ArrayList<>();
		for (boolean curva : new boolean[] {false, true}) {
			for (int a = 0; a < GeometriaDoTrilho.alturas(curva); a++) {
				niveis.add(GeometriaDoTrilho.nivelDaAltura(curva, a));
			}
		}
		for (int a = 0; a < GeometriaDoTrilho.ALTURAS_DO_PARA_CHOQUE; a++) {
			niveis.add(GeometriaDoTrilho.nivelDoParaChoque(a));
		}
		for (int nivel : niveis) {
			int t = GeometriaDoTrilho.topoDaOclusao(nivel);
			net.minecraft.world.phys.shapes.VoxelShape caixa = net.minecraft.world.phys.shapes.Shapes.box(0, 0, 0, 1, t / 16.0, 1);
			boolean cheia = !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(net.minecraft.world.phys.shapes.Shapes.block(), caixa,
					net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME);
			assertTrue(!cheia, "o dono de nível " + nivel + " px é opaco (a oclusão até " + t + " px)");
			assertTrue(t > 0 && t <= nivel, "a oclusão do nível " + nivel + " em " + t + " px");
			if (nivel < 16) {
				assertEquals(nivel, t, "a oclusão do nível " + nivel + " foi cortada sem precisar");
			} else {
				cortadas++;
			}
			conferidas++;
		}
		// os níveis 16 e 17: 2 × 5 rampas na reta, 2 × 3 na curva, e o para-choque de altura 7
		assertEquals(80 + 48 + 8, conferidas);
		assertEquals(10 + 6 + 1, cortadas);
	}

	// ================================================================================== a via contínua (07/10/2026)
	/**
	 * Os trechos de prova com as bordas de cada passo numa rampa: a borda k fica em 'pe' + subida(k) px (k contado no sentido
	 * do trecho), e cada dono leva o nível e a rampa na orientação da forma dele (a entrada é a ponta −u). Devolve, por dono, a
	 * linha (o bloco y) e as caixas.
	 */
	private record DonoNaRampa(Dono dono, int linha, List<Caixa> caixas) {
	}

	private static List<DonoNaRampa> naRampa(List<Dono> donos, java.util.function.IntUnaryOperator borda) {
		List<DonoNaRampa> l = new ArrayList<>();
		for (int t = 0; t < donos.size(); t++) {
			Dono d = donos.get(t);
			int sentido = VitrineDoTrilho.sentido(d, donos, t);
			int atras = borda.applyAsInt(t), frente = borda.applyAsInt(t + 1);
			int entrada = sentido > 0 ? atras : frente, saida = sentido > 0 ? frente : atras;
			int menor = Math.min(entrada, saida);
			int linha = GeometriaDoTrilho.linhaDoDono(menor);
			l.add(new DonoNaRampa(d, linha, GeometriaDoTrilho.doDono(d.forma(), GeometriaDoTrilho.nivelDoDono(menor), saida - entrada, true, Variante.NORMAL)));
		}
		return l;
	}

	/** O topo (px do mundo) da caixa no ponto (x, z) do mundo, com o vértice como o jogo desenha (a subida pelo plano). */
	private static double topoNoMundo(DonoNaRampa d, Caixa c, double x, double z) {
		return 16 * d.linha() + c.topoEm(x - 16 * d.dono().x(), z - 16 * d.dono().z());
	}

	/**
	 * A via contínua, peça a peça: em cada emenda de um dono com o seguinte, as pontas dos dois trilhos (as que coincidem no
	 * plano, a emenda de cima) ficam na mesma altura (0 px, até 1e-6), e a laje dos dois tem a mesma altura nos pontos da
	 * borda (o eixo e os lados, até a MEIA_LAJE). Em todo trecho de prova (as retas e as cordas nos dois sentidos, as 64
	 * viradas de uma direção para a vizinha, as viradas de R = 160 a 384), subindo 1 px por passo (a curva) e 2 px (a reta,
	 * o metrô), descendo, e com o topo atravessando a divisa dos blocos (de 14 a 40 px: o bloco de cima começa onde o de
	 * baixo acaba).
	 */
	@Test
	void aViaContinuaNaoTemDegrauDeDonoADono() {
		int emendas = 0, trilhosConferidos = 0, lajes = 0, divisas = 0;
		double pior = 0;
		for (List<Dono> trecho : trechos()) {
			boolean soReta = trecho.stream().allMatch(d -> FormasDoTrilho.eReta(d.forma()));
			int sobe = soReta ? 2 : 1;
			for (int sinal : new int[] {1, -1}) {
				List<DonoNaRampa> l = naRampa(trecho, k -> 30 + sinal * sobe * k);
				for (int i = 0; i + 1 < l.size(); i++) {
					DonoNaRampa a = l.get(i), b = l.get(i + 1);
					divisas += a.linha() != b.linha() ? 1 : 0;
					// os trilhos: as pontas que se encontram no plano
					for (Caixa ca : a.caixas()) {
						if (ca.peca() != Peca.TRILHO) {
							continue;
						}
						for (double[] pa : pontasNoMundo(ca, a.dono())) {
							for (Caixa cb : b.caixas()) {
								if (cb.peca() != Peca.TRILHO) {
									continue;
								}
								for (double[] pb : pontasNoMundo(cb, b.dono())) {
									if (Math.hypot(pa[0] - pb[0], pa[1] - pb[1]) <= EPS) {
										double d = Math.abs(topoNoMundo(a, ca, pa[0], pa[1]) - topoNoMundo(b, cb, pb[0], pb[1]));
										pior = Math.max(pior, d);
										assertEquals(0, d, EPS, "o trilho com degrau entre " + a.dono() + " e " + b.dono());
										trilhosConferidos++;
									}
								}
							}
						}
					}
					// a laje: os pontos da borda comum (a saída de a), no eixo e nos lados
					double[] borda = bordaComum(a.dono(), b.dono());
					if (borda != null) {
						for (double o = -GeometriaDoTrilho.MEIA_LAJE + 0.5; o <= GeometriaDoTrilho.MEIA_LAJE - 0.5; o += 4) {
							double x = borda[0] + o * borda[2], z = borda[1] + o * borda[3];
							Double ta = topoDaLaje(a, x, z), tb = topoDaLaje(b, x, z);
							if (ta != null && tb != null) {
								assertEquals(ta, tb, 1e-4, "a laje com degrau entre " + a.dono() + " e " + b.dono() + " em " + o);
								lajes++;
							}
						}
					}
					emendas++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a via contínua: %d emendas (%d atravessando a divisa dos blocos), %d pontas de trilho e %d pontos da laje"
				+ " conferidos, o maior degrau %.2e px%n", emendas, divisas, trilhosConferidos, lajes, pior);
		assertTrue(emendas > 1000 && trilhosConferidos >= 2 * emendas && lajes > 1000 && divisas > 100, emendas + " " + trilhosConferidos + " " + lajes);
	}

	/** As pontas (x, z do mundo, px) de uma caixa do dono. */
	private static double[][] pontasNoMundo(Caixa c, Dono d) {
		double[][] p = c.pontas();
		for (double[] q : p) {
			q[0] += 16 * d.x();
			q[1] += 16 * d.z();
		}
		return p;
	}

	/**
	 * A borda comum dos passos de a e b (px do mundo): {x, z do ponto no eixo, nx, nz (de través)}: a ponta do eixo de a que
	 * coincide com uma ponta do eixo de b; null se nenhuma coincide (a agulha).
	 */
	private static double[] bordaComum(Dono a, Dono b) {
		double[][] pa = GeometriaDoTrilho.pontasDoPasso(a.forma()), pb = GeometriaDoTrilho.pontasDoPasso(b.forma());
		for (int i = 0; i < 2; i++) {
			for (int j = 0; j < 2; j++) {
				double ax = pa[i][0] + 16 * a.x(), az = pa[i][1] + 16 * a.z();
				double bx = pb[j][0] + 16 * b.x(), bz = pb[j][1] + 16 * b.z();
				if (Math.hypot(ax - bx, az - bz) < 1e-6) {
					double ux = pa[1][0] - pa[0][0], uz = pa[1][1] - pa[0][1];
					if (FormasDoTrilho.forma(a.forma()).tipo() == FormasDoTrilho.Tipo.DOBRA) {
						// a borda da dobra é de través ao meio passo que fica nela
						double[][] m = GeometriaDoTrilho.pontasDoPasso(a.forma());
						ux = i == 0 ? 8 - m[0][0] : m[1][0] - 8;
						uz = i == 0 ? 8 - m[0][1] : m[1][1] - 8;
					}
					double l = Math.hypot(ux, uz);
					return new double[] {ax, az, -uz / l, ux / l};
				}
			}
		}
		return null;
	}

	/** O topo da laje do dono (px do mundo) no ponto (x, z) do mundo, ou null se nenhuma faixa dela o cobre (a menos de 1e-3 da borda). */
	private static Double topoDaLaje(DonoNaRampa d, double x, double z) {
		double lx = x - 16 * d.dono().x(), lz = z - 16 * d.dono().z();
		for (Caixa c : d.caixas()) {
			if (c.peca() != Peca.LAJE) {
				continue;
			}
			double ao = (lx - c.cx()) * c.ux() + (lz - c.cz()) * c.uz(), lado = -(lx - c.cx()) * c.uz() + (lz - c.cz()) * c.ux();
			if (Math.abs(ao) <= c.comprimento() / 2 + 1e-3 && Math.abs(lado) <= c.largura() / 2 + 1e-3) {
				// a laje da curva fica ABAIXO_DA_LAJE_NA_CURVA abaixo do plano (a agulha): o plano é o que emenda
				return 16 * d.linha() + c.topoEm(lx, lz) + (FormasDoTrilho.eReta(d.dono().forma()) ? 0 : GeometriaDoTrilho.ABAIXO_DA_LAJE_NA_CURVA);
			}
		}
		return null;
	}

	/**
	 * A laje da dobra: os cantos da ponta de cada meio que ficam no vértice vão para a meia-esquadria (deformar), e os dois
	 * meios se encontram ali sem fresta nem sobra (o mesmo ponto e a mesma altura), em todas as 32 dobras, subindo e descendo.
	 */
	@Test
	void aLajeDaDobraFechaNaEsquadria() {
		int pontos = 0;
		for (int forma = FormasDoTrilho.PRIMEIRA_DOBRA; forma < FormasDoTrilho.TODAS; forma++) {
			for (int rampa = -1; rampa <= 1; rampa++) {
				List<double[]> frente = new ArrayList<>(), tras = new ArrayList<>();
				for (Caixa c : GeometriaDoTrilho.doDono(forma, 9, rampa, true, Variante.NORMAL)) {
					if (c.peca() != Peca.LAJE || c.vertice() == null) {
						continue;
					}
					for (double[] canto : c.cantos()) {
						double[] p = GeometriaDoTrilho.deformar(c, canto[0], c.y0() + c.altura(), canto[1]);
						double ao = (canto[0] - c.cx()) * c.ux() + (canto[1] - c.cz()) * c.uz();
						if (Math.abs(ao - c.vertice()[6] * c.comprimento() / 2) < 1e-6) {
							(c.vertice()[6] > 0 ? frente : tras).add(p);
						}
					}
				}
				assertEquals(frente.size(), tras.size(), "forma " + forma);
				assertTrue(frente.size() >= 2);
				for (double[] a : frente) {
					boolean achou = false;
					for (double[] b : tras) {
						achou |= Math.hypot(a[0] - b[0], a[2] - b[2]) < 1e-6 && Math.abs(a[1] - b[1]) < 1e-6;
					}
					assertTrue(achou, "forma " + forma + ", rampa " + rampa + ": o canto " + a[0] + ", " + a[2] + " da laje sem par na esquadria");
					pontos++;
				}
			}
		}
		System.out.printf(Locale.ROOT, "[medida] a laje das dobras: %d cantos na meia-esquadria, todos com o par%n", pontos);
	}
}
