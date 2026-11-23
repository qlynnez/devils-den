package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O TRAÇADO DA DEFENSA (a frente B3 dos ajustes da Alpha, 22/11/2026; o pedido do dono: os guard rails que se emendam como os trilhos): a
 * linha da defensa e os pedaços dela, conta pura (sem o mundo), no princípio dos trilhos (o dono de cada passo e a emenda pela borda
 * dividida: docs/arquitetura/10-a-ferrovia.md). Antes, a defensa ia em toda coluna da faixa de fora do acostamento, cada bloco com a
 * mesma lâmina presa ao meio dele e girada de 22,5 em 22,5 graus: na rodovia torta, os pedaços saíam de lado e em escada.
 * <ul>
 * <li>A LINHA: a paralela em meia-esquadria ao eixo do trecho a |lado| = borda − 0,5 (4,0 na rodovia: o meio do acostamento de 1; a linha
 * do poste de luz e da cruz). O vértice i é o ponto i do eixo mais σ·L·(n₀ + n₁)/(1 + n₀·n₁), com as normais n₀ e n₁ dos dois
 * segmentos: cada segmento da linha fica paralelo ao do eixo, a L dele.</li>
 * <li>As JUNTAS: no segmento da linha de eixo maior x (|Δx| ≥ |Δz|), cada x inteiro que ele corta (o começo entra, o fim não); no de z,
 * cada z inteiro. A junta sai só dos dois vértices do segmento: os dois pedaços que a dividem acham o mesmo número (a borda dividida).</li>
 * <li>Os PEDAÇOS, de uma junta à seguinte. O COMUM vai de um inteiro ao seguinte no mesmo eixo (a faixa de 1 bloco): o DONO é a coluna
 * que contém o ponto da linha no meio da faixa (a até 0,5 bloco da linha, no acostamento). O da TROCA DE EIXO (perto de 45°: da última
 * junta de x à primeira de z) e o comum cujo dono cairia fora do acostamento escolhem o dono entre as colunas perto da corda: a primeira
 * no acostamento que não é a de um vizinho.</li>
 * </ul>
 * Um bloco por pedaço: nunca dois na mesma faixa. A conta de um pedaço só depende das juntas dele (e, no da troca, dos donos dos
 * vizinhos): a coluna de qualquer chunk acha o mesmo pedaço e o mesmo dono.
 */
public final class TracadoDaDefensa {
	/** Os segmentos de cada lado da coluna (ou da estação) que a busca olha: os pedaços da janela, menos os 2 das pontas. */
	static final int JANELA = 4;

	private TracadoDaDefensa() {
	}

	/**
	 * Uma JUNTA: o ponto da linha (x, z), a estação no eixo do trecho, o segmento da linha onde cai, o eixo dela (0 o x inteiro, 1 o z), o
	 * inteiro e a normal da linha ali (a do segmento, unitária, do lado positivo do lado: (−dirZ, dirX)).
	 */
	public record Junta(double x, double z, double s, int segmento, int eixo, int k, double nx, double nz) {
	}

	/**
	 * Um PEDAÇO da linha: as juntas a e b (na ordem do trecho), o MEIO (o ponto da linha no meio da faixa; no pedaço da troca, o meio da
	 * corda) e a estação dele, se é COMUM (de um inteiro ao seguinte no mesmo eixo), a FAIXA (o menor dos dois inteiros; o poste a cada 2) e
	 * o DONO (a coluna; temDono falso: nenhuma coluna no acostamento).
	 */
	public record Pedaco(Junta a, Junta b, double meioX, double meioZ, double estacao, boolean comum, int faixa, boolean temDono, int donoX,
			int donoZ) {
		/** A coluna (x, z) é o dono deste pedaço? */
		public boolean dono(int x, int z) {
			return this.temDono && this.donoX == x && this.donoZ == z;
		}
	}

	/** O pedaço e os vizinhos dele na linha (o de antes e o de depois, na ordem do trecho). */
	public record Vizinhanca(Pedaco antes, Pedaco pedaco, Pedaco depois) {
	}

	/** O segmento do eixo (de i a i + 1) da estação s (a busca binária nas estações dos pontos). */
	static int segmento(Trecho t, double s) {
		double[] e = t.s();
		int achado = java.util.Arrays.binarySearch(e, s);
		int i = achado >= 0 ? achado : -achado - 2;
		return Math.max(0, Math.min(e.length - 2, i));
	}

	/** A normal (unitária, do lado positivo) do segmento i do eixo; o segmento de comprimento zero usa a do vizinho. */
	static double[] normal(Trecho t, int i) {
		double[] xs = t.xs();
		double[] zs = t.zs();
		int n = xs.length;
		for (int j = 0; j < n - 1; j++) {
			for (int q : new int[] {i - j, i + j}) {
				if (q < 0 || q > n - 2) {
					continue;
				}
				double vx = xs[q + 1] - xs[q];
				double vz = zs[q + 1] - zs[q];
				double len = Math.sqrt(vx * vx + vz * vz);
				if (len > 1e-9) {
					return new double[] {-vz / len, vx / len};
				}
			}
		}
		return new double[] {1, 0};
	}

	/** O vértice i da linha do lado (±1): a meia-esquadria das paralelas dos dois segmentos (nas pontas, a do único segmento). */
	static double[] vertice(Trecho t, int lado, int i) {
		double l = lado * (t.via().borda - 0.5);
		int n = t.xs().length;
		double px = t.xs()[i];
		double pz = t.zs()[i];
		if (i == 0 || i == n - 1) {
			double[] m = normal(t, i == 0 ? 0 : n - 2);
			return new double[] {px + m[0] * l, pz + m[1] * l};
		}
		double[] n0 = normal(t, i - 1);
		double[] n1 = normal(t, i);
		double f = l / (1 + n0[0] * n1[0] + n0[1] * n1[1]);
		return new double[] {px + (n0[0] + n1[0]) * f, pz + (n0[1] + n1[1]) * f};
	}

	/** As juntas dos segmentos da linha de i0 a i1 (incluídos), na ordem do trecho. */
	static List<Junta> juntas(Trecho t, int lado, int i0, int i1) {
		List<Junta> l = new ArrayList<>();
		double[] e = t.s();
		double[] va = vertice(t, lado, i0);
		for (int i = i0; i <= i1; i++) {
			double[] vb = vertice(t, lado, i + 1);
			double dx = vb[0] - va[0];
			double dz = vb[1] - va[1];
			int eixo = Math.abs(dx) >= Math.abs(dz) ? 0 : 1;
			double c0 = eixo == 0 ? va[0] : va[1];
			double c1 = eixo == 0 ? vb[0] : vb[1];
			double[] nm = normal(t, i);
			if (c1 != c0) {
				int passo = c1 > c0 ? 1 : -1;
				int k = passo > 0 ? (int) Math.ceil(c0) : (int) Math.floor(c0);
				for (; passo > 0 ? k < c1 : k > c1; k += passo) {
					double u = (k - c0) / (c1 - c0);
					double x = eixo == 0 ? k : va[0] + u * dx;
					double z = eixo == 0 ? va[1] + u * dz : k;
					l.add(new Junta(x, z, e[i] + u * (e[i + 1] - e[i]), i, eixo, k, nm[0], nm[1]));
				}
			}
			va = vb;
		}
		return l;
	}

	/** A coluna do meio do bloco (x, z) está no acostamento do lado (|lado| em [borda − 1, borda): a conta da Estrada e do Leito)? */
	static boolean noAcostamento(Trecho t, int lado, int cx, int cz, int i0, int i1) {
		Povoados.Posicao p = Povoados.posicao(t, cx + 0.5, cz + 0.5, i0, i1);
		if (p == null) {
			return false;
		}
		double a = p.lado() * lado;
		return a >= t.via().borda - 1 && a < t.via().borda;
	}

	/** O pedaço cru de a a b: o meio, a estação, se é comum e o dono de antes da escolha (o da faixa, ou a coluna do meio da corda). */
	private record Cru(Junta a, Junta b, double meioX, double meioZ, double estacao, boolean comum, int faixa, int x0, int z0, boolean ok0) {
	}

	private static Cru cru(Trecho t, int lado, Junta a, Junta b) {
		int n = t.xs().length;
		int i0 = Math.max(0, Math.min(a.segmento(), b.segmento()) - 2);
		int i1 = Math.min(n - 1, Math.max(a.segmento(), b.segmento()) + 3);
		if (a.eixo() == b.eixo() && Math.abs(b.k() - a.k()) == 1) {
			int e = a.eixo();
			int faixa = Math.min(a.k(), b.k());
			double c = faixa + 0.5;
			for (int i = Math.min(a.segmento(), b.segmento()); i <= Math.max(a.segmento(), b.segmento()); i++) {
				double[] va = vertice(t, lado, i);
				double[] vb = vertice(t, lado, i + 1);
				double ce = e == 0 ? va[0] : va[1];
				double de = (e == 0 ? vb[0] : vb[1]) - ce;
				if (de == 0) {
					continue;
				}
				double u = (c - ce) / de;
				if (u < 0 || u > 1) {
					continue;
				}
				double mx = e == 0 ? c : va[0] + u * (vb[0] - va[0]);
				double mz = e == 0 ? va[1] + u * (vb[1] - va[1]) : c;
				double s = t.s()[i] + u * (t.s()[i + 1] - t.s()[i]);
				int x0 = e == 0 ? faixa : (int) Math.floor(mx);
				int z0 = e == 0 ? (int) Math.floor(mz) : faixa;
				return new Cru(a, b, mx, mz, s, true, faixa, x0, z0, noAcostamento(t, lado, x0, z0, i0, i1));
			}
		}
		double mx = (a.x() + b.x()) / 2;
		double mz = (a.z() + b.z()) / 2;
		return new Cru(a, b, mx, mz, (a.s() + b.s()) / 2, false, Integer.MIN_VALUE, (int) Math.floor(mx), (int) Math.floor(mz), false);
	}

	/** Os vizinhos de 8 da coluna do meio, na ordem da escolha do dono (depois do meio e dos terços da corda). */
	private static final int[][] EM_VOLTA = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {1, -1}, {-1, 1}, {1, 1}};

	/** O pedaço com o dono escolhido (o cru do meio e os crus dos vizinhos, de antes e de depois). */
	private static Pedaco escolher(Trecho t, int lado, Cru antes, Cru c, Cru depois) {
		if (c.comum() && c.ok0()) {
			return new Pedaco(c.a(), c.b(), c.meioX(), c.meioZ(), c.estacao(), true, c.faixa(), true, c.x0(), c.z0());
		}
		int n = t.xs().length;
		int i0 = Math.max(0, Math.min(c.a().segmento(), c.b().segmento()) - 2);
		int i1 = Math.min(n - 1, Math.max(c.a().segmento(), c.b().segmento()) + 3);
		List<int[]> candidatas = new ArrayList<>();
		candidatas.add(new int[] {c.x0(), c.z0()});
		for (double f : new double[] {1 / 3.0, 2 / 3.0}) {
			candidatas.add(new int[] {(int) Math.floor(c.a().x() + (c.b().x() - c.a().x()) * f), (int) Math.floor(c.a().z() + (c.b().z() - c.a().z()) * f)});
		}
		for (int[] d : EM_VOLTA) {
			candidatas.add(new int[] {c.x0() + d[0], c.z0() + d[1]});
		}
		for (int[] q : candidatas) {
			if (q[0] == antes.x0() && q[1] == antes.z0() || q[0] == depois.x0() && q[1] == depois.z0()) {
				continue;
			}
			if (noAcostamento(t, lado, q[0], q[1], i0, i1)) {
				return new Pedaco(c.a(), c.b(), c.meioX(), c.meioZ(), c.estacao(), c.comum(), c.faixa(), true, q[0], q[1]);
			}
		}
		return new Pedaco(c.a(), c.b(), c.meioX(), c.meioZ(), c.estacao(), c.comum(), c.faixa(), false, 0, 0);
	}

	/**
	 * Os pedaços da linha dos segmentos de i0 a i1, com os donos. O 1º e o último da lista não têm o vizinho de fora: ficam com o dono cru
	 * (servem só de vizinhos dos de dentro).
	 */
	public static List<Pedaco> pedacos(Trecho t, int lado, int i0, int i1) {
		List<Junta> js = juntas(t, lado, i0, i1);
		List<Cru> crus = new ArrayList<>();
		for (int i = 1; i < js.size(); i++) {
			crus.add(cru(t, lado, js.get(i - 1), js.get(i)));
		}
		List<Pedaco> l = new ArrayList<>();
		for (int i = 0; i < crus.size(); i++) {
			Cru c = crus.get(i);
			if (i == 0 || i == crus.size() - 1) {
				l.add(new Pedaco(c.a(), c.b(), c.meioX(), c.meioZ(), c.estacao(), c.comum(), c.faixa(), c.ok0(), c.x0(), c.z0()));
			} else {
				l.add(escolher(t, lado, crus.get(i - 1), c, crus.get(i + 1)));
			}
		}
		return l;
	}

	/** A janela de segmentos em volta da estação: {i0, i1}, ou null no trecho de um ponto só. */
	private static int[] janela(Trecho t, double s) {
		int n = t.xs().length;
		if (n < 2) {
			return null;
		}
		int seg = segmento(t, s);
		return new int[] {Math.max(0, seg - JANELA), Math.min(n - 2, seg + JANELA)};
	}

	/**
	 * O pedaço do lado cujo dono é a coluna (x, z), com os vizinhos, ou null (a coluna não é dona de nenhum). A estação é a da coluna (a da
	 * Estrada): só escolhe a janela; o pedaço e o dono saem das juntas.
	 */
	public static Vizinhanca doDono(Trecho t, int lado, int x, int z, double estacao) {
		int[] j = janela(t, estacao);
		if (j == null) {
			return null;
		}
		List<Pedaco> ps = pedacos(t, lado, j[0], j[1]);
		for (int i = 2; i + 2 < ps.size(); i++) {
			Pedaco p = ps.get(i);
			if (p.dono(x, z)) {
				return new Vizinhanca(ps.get(i - 1), p, ps.get(i + 1));
			}
		}
		return null;
	}

	/**
	 * O pedaço do lado que passa pela coluna (x, z), com os vizinhos, ou null: o da dona, ou o da faixa dela (no comum, a coluna com o
	 * inteiro da faixa no eixo dele; no da troca, a coluna dentro da caixa da corda), o de meio mais perto (a até 1,5). A outra coluna do
	 * acostamento na faixa (a lâmina passa por ela) e o poste de luz perguntam por aqui (a revisão da junção 30, 22/11/2026).
	 */
	public static Vizinhanca daColuna(Trecho t, int lado, int x, int z, double estacao) {
		int[] j = janela(t, estacao);
		if (j == null) {
			return null;
		}
		List<Pedaco> ps = pedacos(t, lado, j[0], j[1]);
		Vizinhanca melhor = null;
		double perto = 1.5;
		for (int i = 2; i + 2 < ps.size(); i++) {
			Pedaco p = ps.get(i);
			if (p.dono(x, z)) {
				return new Vizinhanca(ps.get(i - 1), p, ps.get(i + 1));
			}
			boolean naFaixa = p.comum() ? (p.a().eixo() == 0 ? x : z) == p.faixa()
					: x + 1 > Math.min(p.a().x(), p.b().x()) && x < Math.max(p.a().x(), p.b().x()) && z + 1 > Math.min(p.a().z(), p.b().z())
							&& z < Math.max(p.a().z(), p.b().z());
			double d = Math.hypot(p.meioX() - (x + 0.5), p.meioZ() - (z + 0.5));
			if (naFaixa && d < perto) {
				perto = d;
				melhor = new Vizinhanca(ps.get(i - 1), p, ps.get(i + 1));
			}
		}
		return melhor;
	}

	/** O pedaço do lado que contém a estação s (da entrada, incluída, à saída), com os vizinhos, ou null. */
	public static Vizinhanca naEstacao(Trecho t, int lado, double s) {
		int[] j = janela(t, s);
		if (j == null) {
			return null;
		}
		List<Pedaco> ps = pedacos(t, lado, j[0], j[1]);
		for (int i = 2; i + 2 < ps.size(); i++) {
			Pedaco p = ps.get(i);
			if (s >= p.a().s() && s < p.b().s()) {
				return new Vizinhanca(ps.get(i - 1), p, ps.get(i + 1));
			}
		}
		return null;
	}
}
