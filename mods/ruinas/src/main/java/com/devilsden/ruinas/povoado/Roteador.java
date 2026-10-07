package com.devilsden.ruinas.povoado;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O TRAÇADO DO TRILHO (M4A1a, proposta do agente pelo estudo de 06/10/2026, juiz.md seção 5 e trilho.md seção 4):
 * por onde a linha e o ramal passam, e como a curva vira blocos.
 *
 * 1. A ROTA ({@link #rota}): um A* numa grade grossa (128 blocos na linha, 64 no ramal), ancorada no meio de um bloco.
 *    O estado é (nó, rumo de 0 a 7, passos retos desde a última curva); de um nó, segue reto ou vira 45°, e entre duas
 *    curvas há pelo menos MIN_RUN passos (o arco de raio 160 cabe). O custo é o comprimento, mais a curva (250 × 0,9 a
 *    1,1, sorteado por linha), mais a Penalidade (perto da rodovia). Perto do fim (a menos de FECHAR), tenta fechar
 *    com 1 a 3 pernas octilineares até a reta final, que chega na porta no rumo pedido. Os nós a menos de
 *    obstáculo + 0,75 × grade de um Obstaculo, ou fora do corredor (a DESVIO do segmento), ficam fechados.
 * 2. O DESENHO ({@link #desenhar}): cada vértice de 45° vira um "arco em cordas", retas de inclinação 1/4, 1/2 e 3/4
 *    (14,04°, 26,57° e 36,87°) com os vértices nos meios dos blocos. A dobra entre duas cordas é de no máximo 14°, e
 *    dentro da corda o desenho se repete a cada 1, 2 ou 4 colunas: sem escada. O raio é sorteado e encolhe até
 *    RAIO_MINIMO se a perna for curta; o fim da curva cai sempre num meio de bloco da perna seguinte.
 *
 * As 32 direções (o "rumo32"): o octante k (0 leste, +x; 2 sul, +z; 4 oeste; 6 norte; os ímpares, as diagonais) vezes
 * 4, mais 0 (o rumo octilinear), 1, 2 ou 3 (as cordas, do rumo k para o k + 1). As 16 de 0 a 15 são as mesmas mod 180°
 * (a "direção" do Desenho.Dono). Conta pura, inteira onde decide bloco: testada por FerroviasTest e DesenhoTest.
 */
public final class Roteador {
	/** Os 8 rumos octilineares: 0 leste (+x), 1 sudeste, 2 sul (+z), 3 sudoeste, 4 oeste, 5 noroeste, 6 norte, 7 nordeste. */
	static final int[][] RUMO = {{1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}, {0, -1}, {1, -1}};
	/** O vetor da corda 4k + sub (sub de 1 a 3) é RUMO[k]·PESOS[sub - 1][0] + RUMO[k + 1]·PESOS[sub - 1][1]. */
	private static final int[][] PESOS = {{3, 1}, {1, 1}, {1, 3}};
	/**
	 * As três cordas (1/4, 1/2 e 3/4: (4, 1), (2, 1) e (4, 3), vistas do eixo): quantas de cada num arco de raio R são
	 * max(1, round(C·R/|v|)) (trilho.md seção 4, conta em scratchpad/trilho/cordas.py).
	 */
	private static final double[] C_CORDA = {0.2313, 0.1989, 0.1607};
	private static final double[] TAMANHO_CORDA = {Math.sqrt(17), Math.sqrt(5), 5};

	public static final int GRADE_LINHA = 128;
	public static final int GRADE_RAMAL = 64;
	/** O raio do arco (proposta do agente): sorteado entre RAIO_DE e RAIO_ATE; abaixo de RAIO_MINIMO, a rota não serve. */
	public static final double RAIO_MINIMO = 160;
	public static final double RAIO_DE = 224;
	public static final double RAIO_ATE = 384;
	/** O custo de uma curva de 45°, em blocos andados (× 0,9 a 1,1 por linha). */
	public static final double CURVA = 250;
	/** A menos disto (octil) do começo da reta final, a busca tenta fechar. */
	static final double FECHAR = 4000;
	/** Mais expansões que isto, e a rota não existe (o custo de uma linha fica limitado). */
	static final int EXPANSOES = 300_000;

	private Roteador() {
	}

	// ------------------------------------------------------------------------------------ as direções
	/** O vetor inteiro (passo primitivo) do rumo32 (de 0 a 31). */
	public static int[] vetor(int rumo32) {
		int r = Math.floorMod(rumo32, 32);
		int k = r >> 2;
		int sub = r & 3;
		int[] a = RUMO[k];
		if (sub == 0) {
			return new int[] {a[0], a[1]};
		}
		int[] b = RUMO[(k + 1) & 7];
		int[] p = PESOS[sub - 1];
		return new int[] {a[0] * p[0] + b[0] * p[1], a[1] * p[0] + b[1] * p[1]};
	}

	/** O rumo32 do vetor primitivo (dx, dz), ou -1 se não for uma das 32 direções. */
	public static int rumo32(int dx, int dz) {
		for (int r = 0; r < 32; r++) {
			int[] v = vetor(r);
			if (v[0] == dx && v[1] == dz) {
				return r;
			}
		}
		return -1;
	}

	/** O rumo octilinear (0 a 7) de um passo inteiro não nulo que seja múltiplo de um RUMO, ou -1. */
	static int octilinear(int dx, int dz) {
		if (dx == 0 && dz == 0) {
			return -1;
		}
		if (dx != 0 && dz != 0 && Math.abs(dx) != Math.abs(dz)) {
			return -1;
		}
		int sx = Integer.signum(dx);
		int sz = Integer.signum(dz);
		for (int k = 0; k < 8; k++) {
			if (RUMO[k][0] == sx && RUMO[k][1] == sz) {
				return k;
			}
		}
		return -1;
	}

	/** O tipo da corda do rumo32 (não octilinear): 0 a de 1/4 (perto do eixo), 1 a de 1/2, 2 a de 3/4 (perto da diagonal). */
	static int tipoDaCorda(int rumo32) {
		int k = rumo32 >> 2;
		int sub = rumo32 & 3;
		return (k & 1) == 0 ? sub - 1 : 3 - sub;
	}

	/** Quantas cordas de cada tipo (1/4, 1/2, 3/4) há no arco de 45° de raio R. */
	public static int[] cordas(double raio) {
		int[] n = new int[3];
		for (int t = 0; t < 3; t++) {
			n[t] = (int) Math.max(1, Math.round(C_CORDA[t] * raio / TAMANHO_CORDA[t]));
		}
		return n;
	}

	/** Quantos passos do rumo de EIXO (0, 2, 4, 6) o arco come da perna dele. */
	public static int corteNoEixo(int[] n) {
		return 3 * n[0] + n[1] + n[2];
	}

	/** Quantos passos do rumo DIAGONAL (1, 3, 5, 7) o arco come da perna dele (cada passo tem √2 blocos). */
	public static int corteNaDiagonal(int[] n) {
		return n[0] + n[1] + 3 * n[2];
	}

	/** Quanto o arco de raio R come da perna de rumo octilinear k (em passos dela). */
	static int corte(int k, double raio) {
		int[] n = cordas(raio);
		return (k & 1) == 0 ? corteNoEixo(n) : corteNaDiagonal(n);
	}

	// ------------------------------------------------------------------------------------- a rota
	/** Um obstáculo redondo: o centro (em coordenadas do mundo, com fração) e o raio que nenhuma rota atravessa. */
	public record Obstaculo(double x, double z, double raio) {
	}

	/** O custo a mais (em blocos) de andar em linha reta de (x0, z0) a (x1, z1): perto da rodovia, por exemplo. */
	@FunctionalInterface
	public interface Penalidade {
		double custo(double x0, double z0, double x1, double z1);
	}

	/**
	 * O pedido de uma rota, em blocos (os vértices ficam nos meios deles): sai do bloco (sx, sz) no rumo 'rumoSai' e chega
	 * no (tx, tz) andando no rumo 'rumoChega', com os últimos 'retaFinal' passos retos. Nenhum ponto passa a mais de
	 * 'desvio' do segmento (ax, az)–(bx, bz). 'curva': o custo de cada curva. 'deslize': quanto o fim pode andar de lado
	 * (só com 'rumoChega' de eixo; 0 na linha, cujo pátio é fixo): a rota que chega reta, na fileira da grade mais perto,
	 * entra sem o "S" que a grade não deixa fazer em menos de 77 blocos de lado (o ramal; a vila não tem pátio fixo).
	 */
	public record Pedido(int sx, int sz, int rumoSai, int tx, int tz, int rumoChega, int retaFinal, int grade, double ax, double az, double bx,
			double bz, double desvio, List<Obstaculo> obstaculos, Penalidade penalidade, double curva, int deslize) {
	}

	/** Quantos passos da grade entre duas curvas: o arco de raio mínimo (2·R·tan 22,5°) cabe. */
	static int minRun(int grade) {
		return (int) Math.ceil(2 * RAIO_MINIMO * Math.tan(Math.PI / 8) / grade);
	}

	/**
	 * Os vértices (blocos) da rota octilinear, do começo ao fim, sem os colineares; null se não houver rota. A busca é
	 * determinística: a fila desempata pelo número do estado, e nada depende da ordem dos obstáculos.
	 */
	public static List<int[]> rota(Pedido p) {
		int g = p.grade();
		int minRun = minRun(g);
		int[] dB = RUMO[p.rumoChega()];
		int qx = p.tx() - dB[0] * p.retaFinal();
		int qz = p.tz() - dB[1] * p.retaFinal();
		double margem = p.desvio() + g;
		int iMin = (int) Math.floor((Math.min(p.sx(), qx) - margem - p.sx()) / g);
		int iMax = (int) Math.ceil((Math.max(p.sx(), qx) + margem - p.sx()) / g);
		int jMin = (int) Math.floor((Math.min(p.sz(), qz) - margem - p.sz()) / g);
		int jMax = (int) Math.ceil((Math.max(p.sz(), qz) + margem - p.sz()) / g);
		int ni = iMax - iMin + 1;
		int nj = jMax - jMin + 1;
		if ((long) ni * nj * 8 * (minRun + 1) > 40_000_000L) {
			return null;
		}
		boolean[] livre = new boolean[ni * nj];
		for (int i = 0; i < ni; i++) {
			for (int j = 0; j < nj; j++) {
				double x = p.sx() + (i + iMin) * (double) g + 0.5;
				double z = p.sz() + (j + jMin) * (double) g + 0.5;
				boolean ok = distanciaAoSegmento(x, z, p.ax(), p.az(), p.bx(), p.bz()) <= p.desvio();
				for (int o = 0; ok && o < p.obstaculos().size(); o++) {
					Obstaculo ob = p.obstaculos().get(o);
					double dx = x - ob.x();
					double dz = z - ob.z();
					double r = ob.raio() + 0.75 * g;
					ok = dx * dx + dz * dz >= r * r;
				}
				livre[i * nj + j] = ok;
			}
		}
		int is = -iMin;
		int js = -jMin;
		// os rumos a mais de 90° da direção geral fazem laço: ficam proibidos (menos o da saída)
		double rx = qx - p.sx();
		double rz = qz - p.sz();
		double rl = Math.hypot(rx, rz);
		boolean[] permitido = new boolean[8];
		for (int k = 0; k < 8; k++) {
			double cos = rl < 1e-9 ? 1 : (RUMO[k][0] * rx + RUMO[k][1] * rz) / (Math.hypot(RUMO[k][0], RUMO[k][1]) * rl);
			permitido[k] = cos >= -1e-9;
		}
		permitido[p.rumoSai()] = true;

		int runs = minRun + 1;
		int nEstados = ni * nj * 8 * runs;
		double[] custo = new double[nEstados];
		Arrays.fill(custo, Double.POSITIVE_INFINITY);
		int[] veio = new int[nEstados];
		Arrays.fill(veio, -1);
		double[] pena = new double[ni * nj * 8];
		Arrays.fill(pena, Double.NaN);
		Fila fila = new Fila();
		int inicio = ((is * nj + js) * 8 + p.rumoSai()) * runs;
		custo[inicio] = 0;
		fila.por(octil(p.sx(), p.sz(), qx, qz), inicio);
		double melhor = Double.POSITIVE_INFINITY;
		int estadoDoMelhor = -1;
		List<int[]> fechoDoMelhor = null;
		int expansoes = 0;
		while (!fila.vazia()) {
			double f = fila.chaveDoTopo();
			int e = fila.tirar();
			if (f >= melhor) {
				break;
			}
			int run = e % runs;
			int k = (e / runs) & 7;
			int no = e / runs / 8;
			int i = no / nj;
			int j = no % nj;
			double ge = custo[e];
			if (f > ge + octil(p.sx() + (i + iMin) * g, p.sz() + (j + jMin) * g, qx, qz) + 1e-6) {
				continue;
			}
			if (++expansoes > EXPANSOES) {
				break;
			}
			int x = p.sx() + (i + iMin) * g;
			int z = p.sz() + (j + jMin) * g;
			if (octil(x, z, qx, qz) < FECHAR) {
				Fecho fecho = fechar(p, x, z, k, run >= minRun, qx, qz);
				if (fecho != null && ge + fecho.custo() < melhor) {
					melhor = ge + fecho.custo();
					estadoDoMelhor = e;
					fechoDoMelhor = fecho.vertices();
				}
			}
			for (int dk = 0; dk <= 2; dk++) {
				int vira = dk == 0 ? 0 : dk == 1 ? 1 : -1;
				if (vira != 0 && run < minRun) {
					continue;
				}
				int nk = (k + vira) & 7;
				if (!permitido[nk]) {
					continue;
				}
				int ni2 = i + RUMO[nk][0];
				int nj2 = j + RUMO[nk][1];
				if (ni2 < 0 || nj2 < 0 || ni2 >= ni || nj2 >= nj || !livre[ni2 * nj + nj2]) {
					continue;
				}
				int ip = (i * nj + j) * 8 + nk;
				if (Double.isNaN(pena[ip])) {
					pena[ip] = p.penalidade().custo(x + 0.5, z + 0.5, x + RUMO[nk][0] * g + 0.5, z + RUMO[nk][1] * g + 0.5);
				}
				double passo = (nk & 1) == 0 ? g : g * Math.sqrt(2);
				double ng = ge + passo + (vira != 0 ? p.curva() : 0) + pena[ip];
				int nrun = vira == 0 ? Math.min(minRun, run + 1) : 1;
				int ne = ((ni2 * nj + nj2) * 8 + nk) * runs + nrun;
				if (ng < custo[ne] - 1e-9) {
					custo[ne] = ng;
					veio[ne] = e;
					fila.por(ng + octil(x + RUMO[nk][0] * g, z + RUMO[nk][1] * g, qx, qz), ne);
				}
			}
		}
		if (estadoDoMelhor < 0) {
			return null;
		}
		List<int[]> caminho = new ArrayList<>();
		for (int e = estadoDoMelhor; e >= 0; e = veio[e]) {
			int no = e / runs / 8;
			caminho.add(new int[] {p.sx() + (no / nj + iMin) * g, p.sz() + (no % nj + jMin) * g});
		}
		java.util.Collections.reverse(caminho);
		caminho.addAll(fechoDoMelhor);
		return limpar(caminho);
	}

	/** O fechamento: os vértices depois do nó (x, z) até o fim, e quanto custam até o começo da reta final; null se nenhum serve. */
	private record Fecho(double custo, List<int[]> vertices) {
	}

	/**
	 * Do nó (x, z), chegando nele no rumo k, até o começo da reta final (qx, qz) e dali até o fim: 1 a 3 pernas
	 * octilineares, só curvas de 45°, cada perna com espaço para os arcos de raio mínimo, sem obstáculo e no corredor.
	 * 'podeVirar': o nó já andou reto o bastante para virar nele.
	 */
	private static Fecho fechar(Pedido p, int x, int z, int k, boolean podeVirar, int qx, int qz) {
		int dx = qx - x;
		int dz = qz - z;
		List<List<int[]>> candidatos = new ArrayList<>();
		if (dx == 0 && dz == 0 || octilinear(dx, dz) >= 0) {
			candidatos.add(List.of());
		} else {
			// os dois rumos que cercam a direção (um eixo e uma diagonal): D = α·e1 + β·e2, com α e β inteiros
			int o = Math.floorMod((int) Math.floor(Math.atan2(dz, dx) / (Math.PI / 4)), 8);
			int[] e1 = RUMO[o];
			int[] e2 = RUMO[(o + 1) & 7];
			int det = e1[0] * e2[1] - e1[1] * e2[0];
			int alfa = (dx * e2[1] - dz * e2[0]) / det;
			int beta = (e1[0] * dz - e1[1] * dx) / det;
			if (alfa > 0 && beta > 0 && e1[0] * alfa + e2[0] * beta == dx && e1[1] * alfa + e2[1] * beta == dz) {
				int a2 = alfa / 2;
				int b2 = beta / 2;
				candidatos.add(List.of(new int[] {x + e1[0] * alfa, z + e1[1] * alfa}));
				candidatos.add(List.of(new int[] {x + e2[0] * beta, z + e2[1] * beta}));
				candidatos.add(List.of(new int[] {x + e1[0] * a2, z + e1[1] * a2},
						new int[] {x + e1[0] * a2 + e2[0] * beta, z + e1[1] * a2 + e2[1] * beta}));
				candidatos.add(List.of(new int[] {x + e2[0] * b2, z + e2[1] * b2},
						new int[] {x + e2[0] * b2 + e1[0] * alfa, z + e2[1] * b2 + e1[1] * alfa}));
			}
		}
		Fecho melhor = null;
		for (List<int[]> meio : candidatos) {
			List<int[]> v = new ArrayList<>();
			v.add(new int[] {x, z});
			v.addAll(meio);
			v.add(new int[] {qx, qz});
			v.add(new int[] {p.tx(), p.tz()});
			v = limpar(v);
			Double custo = custoDoFecho(p, v, k, podeVirar, qx, qz);
			if (custo != null && (melhor == null || custo < melhor.custo())) {
				melhor = new Fecho(custo, new ArrayList<>(v.subList(1, v.size())));
			}
		}
		// o fim que desliza: chegando reto, na fileira de até 'deslize' de lado, segue reto até o fim deslizado
		int[] dB = RUMO[p.rumoChega()];
		if (p.deslize() > 0 && k == p.rumoChega() && (k & 1) == 0) {
			int lado = -dB[1] * (x - p.tx()) + dB[0] * (z - p.tz());
			int frente = dB[0] * (p.tx() - x) + dB[1] * (p.tz() - z);
			if (Math.abs(lado) <= p.deslize() && frente >= p.retaFinal()) {
				int[] fim = {p.tx() - dB[1] * lado, p.tz() + dB[0] * lado};
				int dqx = fim[0] - dB[0] * p.retaFinal();
				int dqz = fim[1] - dB[1] * p.retaFinal();
				Double custo = custoDoFecho(p, List.of(new int[] {x, z}, fim), k, podeVirar, dqx, dqz);
				if (custo != null && (melhor == null || custo < melhor.custo())) {
					melhor = new Fecho(custo, List.of(fim));
				}
			}
		}
		return melhor;
	}

	/**
	 * O custo do fechamento v (v[0] é o nó, a última é o fim), até o começo da reta final (qx, qz): o comprimento, a
	 * penalidade e as curvas (a do nó, se virar nele, e as dos vértices seguintes); null se ele não serve.
	 */
	private static Double custoDoFecho(Pedido p, List<int[]> v, int k, boolean podeVirar, int qx, int qz) {
		int n = v.size();
		if (n < 2) {
			return null;
		}
		int[] rumos = new int[n - 1];
		for (int a = 0; a + 1 < n; a++) {
			rumos[a] = octilinear(v.get(a + 1)[0] - v.get(a)[0], v.get(a + 1)[1] - v.get(a)[1]);
			if (rumos[a] < 0) {
				return null;
			}
		}
		boolean viraNoNo = rumos[0] != k;
		if (viraNoNo && (!podeVirar || Math.floorMod(rumos[0] - k, 8) != 1 && Math.floorMod(rumos[0] - k, 8) != 7)) {
			return null;
		}
		for (int a = 0; a + 1 < rumos.length; a++) {
			int d = Math.floorMod(rumos[a + 1] - rumos[a], 8);
			if (d != 1 && d != 7) {
				return null;
			}
		}
		double custo = 0;
		boolean antesDaRetaFinal = true;
		for (int a = 0; a + 1 < n; a++) {
			int[] u = v.get(a);
			int[] w = v.get(a + 1);
			// cada perna cabe os arcos de raio mínimo das duas pontas que viram
			boolean viraNoComeco = a > 0 || viraNoNo;
			boolean viraNoFim = a + 2 < n;
			int precisa = (viraNoComeco ? corte(rumos[a], RAIO_MINIMO) : 0) + (viraNoFim ? corte(rumos[a], RAIO_MINIMO) : 0)
					+ (viraNoComeco && viraNoFim ? 1 : 0);
			if (passos(u, w, rumos[a]) < precisa) {
				return null;
			}
			for (Obstaculo ob : p.obstaculos()) {
				if (distanciaAoSegmento(ob.x(), ob.z(), u[0] + 0.5, u[1] + 0.5, w[0] + 0.5, w[1] + 0.5) < ob.raio()) {
					return null;
				}
			}
			if (distanciaAoSegmento(w[0] + 0.5, w[1] + 0.5, p.ax(), p.az(), p.bx(), p.bz()) > p.desvio()) {
				return null;
			}
			if (antesDaRetaFinal) {
				// até o começo da reta final (que pode ter se juntado à última perna do fecho)
				int[] fim = w;
				boolean chegou = w[0] == p.tx() && w[1] == p.tz();
				if (chegou) {
					fim = new int[] {qx, qz};
				}
				custo += Math.hypot(fim[0] - u[0], fim[1] - u[1]) + p.penalidade().custo(u[0] + 0.5, u[1] + 0.5, fim[0] + 0.5, fim[1] + 0.5);
				antesDaRetaFinal = !chegou && !(w[0] == qx && w[1] == qz);
			}
		}
		int curvas = (viraNoNo ? 1 : 0) + rumos.length - 1;
		return custo + curvas * p.curva();
	}

	/** Quantos passos do rumo k de u até w. */
	static int passos(int[] u, int[] w, int k) {
		return (k & 1) == 0 ? Math.abs(w[0] - u[0]) + Math.abs(w[1] - u[1]) : Math.abs(w[0] - u[0]);
	}

	/** Tira os pontos repetidos e os do meio de três colineares (no mesmo sentido). */
	static List<int[]> limpar(List<int[]> pontos) {
		List<int[]> saida = new ArrayList<>();
		for (int[] p : pontos) {
			if (!saida.isEmpty() && saida.get(saida.size() - 1)[0] == p[0] && saida.get(saida.size() - 1)[1] == p[1]) {
				continue;
			}
			if (saida.size() >= 2) {
				int[] a = saida.get(saida.size() - 2);
				int[] b = saida.get(saida.size() - 1);
				long ux = b[0] - a[0];
				long uz = b[1] - a[1];
				long wx = p[0] - b[0];
				long wz = p[1] - b[1];
				if (ux * wz - uz * wx == 0 && ux * wx + uz * wz > 0) {
					saida.set(saida.size() - 1, p);
					continue;
				}
			}
			saida.add(p);
		}
		return saida;
	}

	/** A distância octil (só 0, 45 e 90°) entre dois pontos. */
	static double octil(double x0, double z0, double x1, double z1) {
		double dx = Math.abs(x1 - x0);
		double dz = Math.abs(z1 - z0);
		return Math.max(dx, dz) - Math.min(dx, dz) + Math.sqrt(2) * Math.min(dx, dz);
	}

	/** A distância do ponto (px, pz) ao segmento (ax, az)–(bx, bz). */
	public static double distanciaAoSegmento(double px, double pz, double ax, double az, double bx, double bz) {
		double vx = bx - ax;
		double vz = bz - az;
		double l2 = vx * vx + vz * vz;
		double u = l2 == 0 ? 0 : Math.max(0, Math.min(1, ((px - ax) * vx + (pz - az) * vz) / l2));
		return Math.hypot(ax + vx * u - px, az + vz * u - pz);
	}

	/** A fila de prioridade do A*: o menor (chave, estado) sai primeiro; o desempate pelo estado a deixa determinística. */
	private static final class Fila {
		private double[] chaves = new double[1024];
		private int[] estados = new int[1024];
		private int n;

		boolean vazia() {
			return this.n == 0;
		}

		double chaveDoTopo() {
			return this.chaves[0];
		}

		private boolean antes(int a, int b) {
			return this.chaves[a] < this.chaves[b] || this.chaves[a] == this.chaves[b] && this.estados[a] < this.estados[b];
		}

		private void trocar(int a, int b) {
			double c = this.chaves[a];
			this.chaves[a] = this.chaves[b];
			this.chaves[b] = c;
			int e = this.estados[a];
			this.estados[a] = this.estados[b];
			this.estados[b] = e;
		}

		void por(double chave, int estado) {
			if (this.n == this.chaves.length) {
				this.chaves = Arrays.copyOf(this.chaves, this.n * 2);
				this.estados = Arrays.copyOf(this.estados, this.n * 2);
			}
			this.chaves[this.n] = chave;
			this.estados[this.n] = estado;
			int i = this.n++;
			while (i > 0 && this.antes(i, (i - 1) / 2)) {
				this.trocar(i, (i - 1) / 2);
				i = (i - 1) / 2;
			}
		}

		int tirar() {
			int topo = this.estados[0];
			this.n--;
			this.chaves[0] = this.chaves[this.n];
			this.estados[0] = this.estados[this.n];
			int i = 0;
			while (true) {
				int a = 2 * i + 1;
				int b = a + 1;
				int m = i;
				if (a < this.n && this.antes(a, m)) {
					m = a;
				}
				if (b < this.n && this.antes(b, m)) {
					m = b;
				}
				if (m == i) {
					return topo;
				}
				this.trocar(i, m);
				i = m;
			}
		}
	}

	// ----------------------------------------------------------------------------------- o desenho
	/**
	 * As pernas do trilho pelos vértices (blocos) da rota octilinear: as retas encurtadas e, em cada vértice de 45°, o
	 * arco em cordas. 'raioFixo[i]' (ou NaN) fixa o raio do vértice i; os outros são sorteados entre 'raioDe' e
	 * 'raioAte' pela semente (canal 'canal'). Se uma perna não couber os dois arcos, o maior raio encolhe de 8 em 8 até
	 * RAIO_MINIMO (entre dois arcos sobra pelo menos um passo reto); se nem assim, null.
	 */
	public static List<Perna> desenhar(List<int[]> vertices, double[] raioFixo, double raioDe, double raioAte, long semente, long canal,
			Povoados povoados) {
		int n = vertices.size();
		if (n < 2) {
			return null;
		}
		int[] rumos = new int[n - 1];
		int[] passos = new int[n - 1];
		for (int i = 0; i + 1 < n; i++) {
			int[] a = vertices.get(i);
			int[] b = vertices.get(i + 1);
			rumos[i] = octilinear(b[0] - a[0], b[1] - a[1]);
			if (rumos[i] < 0) {
				return null;
			}
			passos[i] = passos(a, b, rumos[i]);
		}
		double[] raio = new double[n];
		boolean[] fixo = new boolean[n];
		for (int i = 1; i + 1 < n; i++) {
			int d = Math.floorMod(rumos[i] - rumos[i - 1], 8);
			if (d != 1 && d != 7) {
				return null;
			}
			fixo[i] = raioFixo != null && i < raioFixo.length && !Double.isNaN(raioFixo[i]);
			raio[i] = fixo[i] ? raioFixo[i] : raioDe + povoados.dado(semente, i, canal) * (raioAte - raioDe);
		}
		for (int volta = 0; volta < 200; volta++) {
			boolean coube = true;
			for (int i = 0; i + 1 < n; i++) {
				// entre dois arcos sobra pelo menos um passo reto: sem ele, a corda de um encostaria na do outro com uma dobra
				// de duas direções (16°, fora das formas do trilho)
				int come = (i > 0 ? corte(rumos[i], raio[i]) : 0) + (i + 2 < n ? corte(rumos[i], raio[i + 1]) : 0) + (i > 0 && i + 2 < n ? 1 : 0);
				if (come <= passos[i]) {
					continue;
				}
				coube = false;
				// encolhe o maior raio que pode encolher (no empate, o do fim da perna)
				int a = i > 0 && !fixo[i] && raio[i] > RAIO_MINIMO ? i : -1;
				int b = i + 2 < n && !fixo[i + 1] && raio[i + 1] > RAIO_MINIMO ? i + 1 : -1;
				int qual = a < 0 ? b : b < 0 ? a : raio[a] > raio[b] ? a : b;
				if (qual < 0) {
					return null;
				}
				raio[qual] = Math.max(RAIO_MINIMO, raio[qual] - 8);
			}
			if (coube) {
				return pernas(vertices, rumos, passos, raio);
			}
		}
		return null;
	}

	/** As pernas, com os raios já acertados. */
	private static List<Perna> pernas(List<int[]> vertices, int[] rumos, int[] passos, double[] raio) {
		int n = vertices.size();
		List<Perna> saida = new ArrayList<>();
		double s = 0;
		for (int i = 0; i + 1 < n; i++) {
			int[] v = vertices.get(i);
			int de = i > 0 ? corte(rumos[i], raio[i]) : 0;
			int ate = passos[i] - (i + 2 < n ? corte(rumos[i], raio[i + 1]) : 0);
			int[] e = RUMO[rumos[i]];
			int x = v[0] + e[0] * de;
			int z = v[1] + e[1] * de;
			if (ate > de) {
				Perna reta = juntar(saida, new Perna(x, z, 4 * rumos[i], ate - de, s));
				s = reta.s0() + reta.comprimento();
				x = reta.x1();
				z = reta.z1();
			}
			if (i + 2 < n) {
				// o arco em cordas no vértice i + 1: do rumo i para o i + 1, as três cordas na ordem de quem anda
				int vira = Math.floorMod(rumos[i + 1] - rumos[i], 8) == 1 ? 1 : -1;
				int[] cordas = cordas(raio[i + 1]);
				for (int c = 1; c <= 3; c++) {
					int r32 = Math.floorMod(4 * rumos[i] + vira * c, 32);
					// a reta entre dois arcos pode sumir: a corda do fim de um e a do começo do outro viram uma perna só
					Perna corda = juntar(saida, new Perna(x, z, r32, cordas[tipoDaCorda(r32)], s));
					s = corda.s0() + corda.comprimento();
					x = corda.x1();
					z = corda.z1();
				}
			}
		}
		return saida;
	}

	/** Põe a perna no fim da lista, ou junta com a última se for do mesmo rumo (uma perna é sempre a mais longa); devolve a última. */
	private static Perna juntar(List<Perna> pernas, Perna p) {
		if (!pernas.isEmpty()) {
			Perna u = pernas.get(pernas.size() - 1);
			if (u.rumo() == p.rumo() && u.x1() == p.x0() && u.z1() == p.z0()) {
				Perna junta = new Perna(u.x0(), u.z0(), u.rumo(), u.passos() + p.passos(), u.s0());
				pernas.set(pernas.size() - 1, junta);
				return junta;
			}
		}
		pernas.add(p);
		return p;
	}

	/**
	 * O Trecho (Via.FERROVIA) das pernas: o meio do bloco de cada vértice e um ponto a cada Povoados.PASSO blocos, no
	 * máximo; a estação de cada ponto é a da perna mais o quanto andou nela (a mesma conta do Desenho).
	 */
	public static Trecho trecho(Povoado a, Povoado b, long semente, List<Perna> pernas) {
		List<double[]> pontos = new ArrayList<>();
		for (Perna p : pernas) {
			double l = p.comprimento();
			int m = Math.max(1, (int) Math.ceil(l / Povoados.PASSO - 1e-9));
			for (int i = 0; i < m; i++) {
				double u = (double) i / m;
				pontos.add(new double[] {p.x0() + 0.5 + (p.x1() - p.x0()) * u, p.z0() + 0.5 + (p.z1() - p.z0()) * u, p.s0() + l * u});
			}
		}
		Perna ultima = pernas.get(pernas.size() - 1);
		pontos.add(new double[] {ultima.x1() + 0.5, ultima.z1() + 0.5, ultima.s0() + ultima.comprimento()});
		double[] xs = new double[pontos.size()];
		double[] zs = new double[pontos.size()];
		double[] ss = new double[pontos.size()];
		for (int i = 0; i < pontos.size(); i++) {
			xs[i] = pontos.get(i)[0];
			zs[i] = pontos.get(i)[1];
			ss[i] = pontos.get(i)[2];
		}
		return new Trecho(a, b, semente, xs, zs, ss, Via.FERROVIA);
	}
}
