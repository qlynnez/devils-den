package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.BlocosDaRua3R;

/**
 * O DESENHO DA DEFENSA CONTÍNUA (a frente B3 dos ajustes da Alpha, 22/11/2026): as faces que o DefensaRenderer emite e as caixas da colisão
 * do bloco, conta pura a partir da ficha (o FichaDaDefensa) e da forma do estado; o teste confere as emendas sem o jogo. As medidas são as
 * do modelo de antes (lab/gera_rua_3r.py, a defensa), agora ao longo da linha: a lâmina de 2 px a 3 px da linha para a pista (de 5 a 10 px
 * acima do nível), o poste de C de 2 × 2 px entre a linha e a lâmina, 1 px acima dela.
 * <ul>
 * <li>A LÂMINA vai da entrada ao meio e do meio à saída, cada ponta na seção dela: a normal da linha na junta (a meia-esquadria: o canto
 * de um é o canto do vizinho), o nível contínuo e o amassado. A PONTA desce até o chão (a seção da ponta de 3 px a −2 px do pé do bloco);
 * o CORTE e a PONTA levam a tampa; a CONTINUA não.</li>
 * <li>A LÂMINA NO CHÃO (deitada do lado da pista), a PENDURADA (pela beira de fora, descendo o talude) e o SÓ O POSTE como antes.</li>
 * <li>O POSTE no meio (o ponto da ficha), da base do bloco até 1 px acima da lâmina; o torto inclinado para fora.</li>
 * </ul>
 * A ferrugem é a TEXTURA (o renderizador troca a da lâmina pela enferrujada): uma passada só (a lição o-iris-inverte-as-passadas-do-block-entity).
 */
public final class DesenhoDaDefensa {
	public static final double PX = 1 / 16.0;
	/** As texturas: a lâmina (ou a enferrujada), a amassada e o poste de C. */
	public static final int LAMINA = 0, AMASSADA = 1, POSTE = 2;

	private DesenhoDaDefensa() {
	}

	/** Um quadrilátero: 4 vértices de 5 números (x, y, z em blocos relativos ao bloco; u e v em px da textura, de 0 a 16), a normal e a textura. */
	public record Quad(float[] v, float nx, float ny, float nz, int textura) {
	}

	/** A seção da lâmina num ponto: os 4 cantos (x, y, z) atrás-embaixo, frente-embaixo, frente-em-cima e atrás-em-cima. */
	public record Secao(double[] ab, double[] fb, double[] ft, double[] at) {
	}

	/** A forma é a de uma lâmina de pé (a inteira, a amassada, o poste torto e a ponta)? */
	public static boolean dePe(int forma) {
		return forma == BlocosDaRua3R.DEFENSA_INTEIRA || forma == BlocosDaRua3R.DEFENSA_AMASSADA || forma == BlocosDaRua3R.POSTE_TORTO
				|| forma == BlocosDaRua3R.PONTA;
	}

	/**
	 * O FIM de uma ponta pelo vizinho que está no mundo (o cliente; a revisão da junção 30, 22/11/2026): a forma do bloco do vizinho, ou −1
	 * sem ele. As duas lâminas de pé CONTINUAM; o resto dá o CORTE (o vizinho estragado: o só o poste, a pendurada, a deitada; e a deitada
	 * nunca continua: ela fica no chão do próprio bloco, e na subida o vizinho está um bloco acima: cada pedaço caído fica tampado); sem o
	 * vizinho, o PADRÃO da ficha (a PONTA, ou o CORTE do estrago pela conta). Os dois lados de uma emenda acham o mesmo.
	 */
	public static int fim(int minhaForma, int formaDoVizinho, int padrao) {
		if (formaDoVizinho < 0) {
			return padrao;
		}
		return dePe(minhaForma) && dePe(formaDoVizinho) ? FichaDaDefensa.CONTINUA : FichaDaDefensa.CORTE;
	}

	private static double[] p(double x, double y, double z) {
		return new double[] {x, y, z};
	}

	private static double[] unit(double x, double z) {
		double l = Math.hypot(x, z);
		return l < 1e-9 ? new double[] {1, 0} : new double[] {x / l, z / l};
	}

	/** A normal do meio: a média das duas pontas. */
	private static double[] normalDoMeio(FichaDaDefensa f) {
		return unit(f.nax() + f.nbx(), f.naz() + f.nbz());
	}

	/** A seção na linha (x, nível, z) pela normal para a pista (nx, nz): os cantos em (n, y) px, n para a pista e y acima do nível. */
	private static Secao secao(double x, double nivel, double z, double nx, double nz, double[][] ny) {
		double[][] c = new double[4][];
		for (int i = 0; i < 4; i++) {
			c[i] = p(x + nx * ny[i][0] * PX, nivel + ny[i][1] * PX, z + nz * ny[i][0] * PX);
		}
		return new Secao(c[0], c[1], c[2], c[3]);
	}

	/** Os cantos (n, y) da lâmina de pé com o amassado (px para fora, px para baixo), y acima do nível. */
	private static double[][] dePe(double fora, double baixo) {
		return new double[][] {{3 - fora, 5 - baixo}, {5 - fora, 5 - baixo}, {5 - fora, 10 - baixo}, {3 - fora, 10 - baixo}};
	}

	/** Os cantos (n, y) da lâmina enterrada da PONTA, y acima do pé do bloco (de −2 a 3 px). */
	private static final double[][] NO_CHAO = {{3, -2}, {5, -2}, {5, 3}, {3, 3}};

	/** A seção de uma ponta da lâmina de pé: a do fim (o nível, o amassado) ou a da PONTA (descida ao chão do bloco: de −2 a 3 px). */
	private static Secao secaoDaPonta(double x, double nivel, double z, double nx, double nz, double fora, double baixo, int fim, double[] meio) {
		if (fim == FichaDaDefensa.PONTA) {
			return naJunta(secao(x, 0, z, nx, nz, NO_CHAO), x, z, nx, nz, fim, meio);
		}
		return naJunta(secao(x, nivel, z, nx, nz, dePe(fora, baixo)), x, z, nx, nz, fim, meio);
	}

	/** O recuo da ponta que não continua para dentro da faixa (a tampa não fica no plano da face do bloco vizinho: as duas piscariam). */
	static final double RECUO = 0.005;

	/**
	 * A seção da JUNTA cortada pela linha da faixa (a revisão da junção 30, 22/11/2026): cada canto anda ao longo da linha (a direção dela na
	 * junta, perpendicular à normal) até o x inteiro da junta (a de eixo x: o x relativo inteiro) ou o z inteiro (a de eixo z). Antes, a seção
	 * ia pela normal e a quina passava até 0,23 bloco para dentro da coluna da faixa seguinte (na ponta, para dentro do cubo da mureta). Os
	 * dois vizinhos cortam igual (a mesma junta, a mesma normal); a ponta que não continua recua o RECUO para o lado do meio do pedaço.
	 */
	private static Secao naJunta(Secao s, double x, double z, double nx, double nz, int fim, double[] meio) {
		int eixo = x == Math.rint(x) ? 0 : z == Math.rint(z) ? 1 : -1;
		if (eixo < 0) {
			return s;
		}
		double dx = nz;
		double dz = -nx;
		double de = eixo == 0 ? dx : dz;
		if (Math.abs(de) < 0.2) {
			return s;
		}
		double recuo = 0;
		if (fim != FichaDaDefensa.CONTINUA) {
			double para = eixo == 0 ? meio[0] - x : meio[1] - z;
			recuo = Math.signum(para) * RECUO;
		}
		double[][] c = {s.ab(), s.fb(), s.ft(), s.at()};
		double[][] r = new double[4][];
		for (int i = 0; i < 4; i++) {
			// o canto (x + n·nx, z + n·nz) anda t ao longo de (dx, dz) até a linha da faixa (mais o recuo)
			double fora = (eixo == 0 ? c[i][0] - x : c[i][2] - z) - recuo;
			double t = -fora / de;
			r[i] = p(c[i][0] + t * dx, c[i][1], c[i][2] + t * dz);
		}
		return new Secao(r[0], r[1], r[2], r[3]);
	}

	/** O meio de duas seções (cada canto). */
	private static Secao meio(Secao a, Secao b) {
		return new Secao(lerp(a.ab(), b.ab(), 0.5), lerp(a.fb(), b.fb(), 0.5), lerp(a.ft(), b.ft(), 0.5), lerp(a.at(), b.at(), 0.5));
	}

	/** As 3 seções da lâmina (a entrada, o meio, a saída) da forma, ou null (o só o poste). */
	public static Secao[] secoes(FichaDaDefensa f, int forma) {
		double[] nm = normalDoMeio(f);
		double[] meio = {f.mx(), f.mz()};
		if (dePe(forma)) {
			Secao m = secao(f.mx(), f.my(), f.mz(), nm[0], nm[1], dePe(f.foraM(), f.baixoM()));
			// a ponta de um lado só desce o pedaço inteiro: o meio a meia altura (a de dois lados, o pedaço sozinho, desce dos dois)
			if (f.fimA() == FichaDaDefensa.PONTA ^ f.fimB() == FichaDaDefensa.PONTA) {
				m = meio(m, secao(f.mx(), 0, f.mz(), nm[0], nm[1], NO_CHAO));
			}
			return new Secao[] {secaoDaPonta(f.ax(), f.ay(), f.az(), f.nax(), f.naz(), f.foraA(), f.baixoA(), f.fimA(), meio), m,
					secaoDaPonta(f.bx(), f.by(), f.bz(), f.nbx(), f.nbz(), f.foraB(), f.baixoB(), f.fimB(), meio)};
		}
		double[][] ny;
		if (forma == BlocosDaRua3R.LAMINA_NO_CHAO) {
			// deitada do lado da pista, no chão do bloco (de 3 a 8 px da linha; 1,5 px de alto)
			ny = new double[][] {{3, 0.1}, {8, 0.1}, {8, 1.5}, {3, 1.5}};
		} else if (forma == BlocosDaRua3R.PENDURADA) {
			// pela beira de fora do acostamento, descendo o talude (a de antes girada em volta da beira)
			ny = new double[][] {{-9.6, -8.4}, {-7.6, -7.6}, {-5, -1}, {-7, -1.8}};
		} else {
			return null;
		}
		// a deitada e a pendurada nunca continuam (o chão de cada bloco): as duas pontas recuam
		return new Secao[] {naJunta(secao(f.ax(), 0, f.az(), f.nax(), f.naz(), ny), f.ax(), f.az(), f.nax(), f.naz(), FichaDaDefensa.CORTE, meio),
				secao(f.mx(), 0, f.mz(), nm[0], nm[1], ny),
				naJunta(secao(f.bx(), 0, f.bz(), f.nbx(), f.nbz(), ny), f.bx(), f.bz(), f.nbx(), f.nbz(), FichaDaDefensa.CORTE, meio)};
	}

	/** As faces da defensa da ficha com a forma do estado (os fins já com o "faltou" do cliente). */
	public static List<Quad> quads(FichaDaDefensa f, int forma) {
		List<Quad> l = new ArrayList<>();
		Secao[] s = secoes(f, forma);
		if (s != null) {
			int tex = forma == BlocosDaRua3R.DEFENSA_AMASSADA ? AMASSADA : LAMINA;
			// as faces de cada forma: os px da textura (v) da frente, de cima e de baixo
			float[] v = forma == BlocosDaRua3R.LAMINA_NO_CHAO ? new float[] {6, 7.5F, 6, 11, 6, 11} : new float[] {6, 11, 4, 6, 11, 13};
			// a pendurada é um pedaço solto: tampada nas duas pontas
			FichaDaDefensa fins = forma == BlocosDaRua3R.PENDURADA ? f.comFins(FichaDaDefensa.CORTE, FichaDaDefensa.CORTE) : f;
			lamina(l, fins, s[0], s[1], s[2], tex, v);
		}
		if (temPoste(f, forma)) {
			double[][][] c = poste(f, forma);
			double[] d = unit(f.bx() - f.ax(), f.bz() - f.az());
			double[] nm = normalDoMeio(f);
			float v0 = (float) Math.max(0, 16 - c[1][0][1] * 16);
			double[][] normais = {{-nm[0], -nm[1]}, {d[0], d[1]}, {nm[0], nm[1]}, {-d[0], -d[1]}};
			// os lados: o de trás (cantos 0 e 1), o do fim (1 e 2), o da lâmina (2 e 3), o do começo (3 e 0); e o alto
			int[][] lados = {{0, 1}, {1, 2}, {2, 3}, {3, 0}};
			for (int i = 0; i < 4; i++) {
				int a = lados[i][0];
				int b = lados[i][1];
				l.add(quad(c[0][a], 7, 16, c[0][b], 9, 16, c[1][b], 9, v0, c[1][a], 7, v0, normais[i][0], 0, normais[i][1], POSTE));
			}
			l.add(quad(c[1][0], 7, 0, c[1][1], 9, 0, c[1][2], 9, 2, c[1][3], 7, 2, 0, 1, 0, POSTE));
		}
		return l;
	}

	/** A forma tem o poste? (o da ficha, um a cada 2; o só o poste e a pendurada sempre) */
	public static boolean temPoste(FichaDaDefensa f, int forma) {
		return f.poste() || forma == BlocosDaRua3R.SO_O_POSTE || forma == BlocosDaRua3R.PENDURADA;
	}

	/** A lâmina de a a m e de m a b: frente, trás, cima e baixo; as tampas nas pontas que não continuam. v: os px da textura de cada face. */
	private static void lamina(List<Quad> l, FichaDaDefensa f, Secao a, Secao m, Secao b, int tex, float[] v) {
		double am = dist(f.ax(), f.ay(), f.az(), f.mx(), f.my(), f.mz());
		double mb = dist(f.mx(), f.my(), f.mz(), f.bx(), f.by(), f.bz());
		float um = (float) (16 * am / Math.max(1e-9, am + mb));
		for (int metade = 0; metade < 2; metade++) {
			Secao s0 = metade == 0 ? a : m;
			Secao s1 = metade == 0 ? m : b;
			float u0 = metade == 0 ? 0 : um;
			float u1 = metade == 0 ? um : 16;
			double[] n0 = unit(s0.fb()[0] - s0.ab()[0] + s1.fb()[0] - s1.ab()[0], s0.fb()[2] - s0.ab()[2] + s1.fb()[2] - s1.ab()[2]);
			l.add(quad(s0.fb(), u0, v[1], s1.fb(), u1, v[1], s1.ft(), u1, v[0], s0.ft(), u0, v[0], n0[0], 0, n0[1], tex));
			l.add(quad(s1.ab(), u1, v[1], s0.ab(), u0, v[1], s0.at(), u0, v[0], s1.at(), u1, v[0], -n0[0], 0, -n0[1], tex));
			l.add(quad(s0.at(), u0, v[2], s0.ft(), u0, v[3], s1.ft(), u1, v[3], s1.at(), u1, v[2], 0, 1, 0, tex));
			l.add(quad(s1.ab(), u1, v[4], s1.fb(), u1, v[5], s0.fb(), u0, v[5], s0.ab(), u0, v[4], 0, -1, 0, tex));
		}
		double[] d = unit(f.bx() - f.ax(), f.bz() - f.az());
		if (f.fimA() != FichaDaDefensa.CONTINUA) {
			l.add(quad(a.fb(), 0, v[1], a.ab(), 2, v[1], a.at(), 2, v[0], a.ft(), 0, v[0], -d[0], 0, -d[1], tex));
		}
		if (f.fimB() != FichaDaDefensa.CONTINUA) {
			l.add(quad(b.ab(), 0, v[1], b.fb(), 2, v[1], b.ft(), 2, v[0], b.at(), 0, v[0], d[0], 0, d[1], tex));
		}
	}

	/**
	 * Os cantos do poste de C no meio ({base, alto}, 4 cantos cada): 2 px ao longo da linha, de 1 a 3 px para a pista; do pé do bloco a 1 px
	 * acima da lâmina (o torto, o alto 2 px para fora; o da amassada, todo para fora com ela; o da pendurada, o toco de 4 px).
	 */
	public static double[][][] poste(FichaDaDefensa f, int forma) {
		double[] d = unit(f.bx() - f.ax(), f.bz() - f.az());
		double[] nm = normalDoMeio(f);
		double fora = forma == BlocosDaRua3R.DEFENSA_AMASSADA ? f.foraM() : 0;
		double topo;
		if (forma == BlocosDaRua3R.PENDURADA) {
			topo = 4 * PX;
		} else if (dePe(forma)) {
			// 1 px acima da lâmina no meio (na ponta, a lâmina já desce ali)
			topo = Math.max(secoes(f, forma)[1].ft()[1], secoes(f, forma)[1].at()[1]) + PX;
		} else {
			topo = f.my() + 11 * PX;
		}
		topo = Math.max(topo, 3 * PX);
		double tomba = forma == BlocosDaRua3R.POSTE_TORTO ? 2 : 0;
		double[][] base = new double[4][];
		double[][] alto = new double[4][];
		double[][] cantos = {{-1, 1}, {1, 1}, {1, 3}, {-1, 3}};
		for (int i = 0; i < 4; i++) {
			double ao = cantos[i][0] * PX;
			double n0 = (cantos[i][1] - fora) * PX;
			double n1 = (cantos[i][1] - fora - tomba) * PX;
			base[i] = p(f.mx() + d[0] * ao + nm[0] * n0, 0, f.mz() + d[1] * ao + nm[1] * n0);
			alto[i] = p(f.mx() + d[0] * ao + nm[0] * n1, topo, f.mz() + d[1] * ao + nm[1] * n1);
		}
		return new double[][][] {base, alto};
	}

	private static Quad quad(double[] a, float ua, float va, double[] b, float ub, float vb, double[] c, float uc, float vc, double[] d, float ud, float vd,
			double nx, double ny, double nz, int tex) {
		return new Quad(new float[] {(float) a[0], (float) a[1], (float) a[2], ua, va, (float) b[0], (float) b[1], (float) b[2], ub, vb, (float) c[0],
				(float) c[1], (float) c[2], uc, vc, (float) d[0], (float) d[1], (float) d[2], ud, vd}, (float) nx, (float) ny, (float) nz, tex);
	}

	private static double dist(double ax, double ay, double az, double bx, double by, double bz) {
		return Math.sqrt((bx - ax) * (bx - ax) + (by - ay) * (by - ay) + (bz - az) * (bz - az));
	}

	private static double[] lerp(double[] a, double[] b, double t) {
		return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
	}

	/**
	 * As caixas da colisão (e do contorno) do bloco, em blocos relativos a ele ({x0, y0, z0, x1, y1, z1}): a lâmina de pé em 4 pedaços ao
	 * longo da corda, do chão do bloco até o alto dela (nada passa por baixo); a deitada rente ao chão; e o poste. Ficam entre −0,99 e 1,99
	 * no chão (a colisão olha só o bloco vizinho) e entre 0 e 1,99 no alto. A pendurada (abaixo do bloco) fica só com o toco.
	 */
	public static List<double[]> caixas(FichaDaDefensa f, int forma) {
		List<double[]> l = new ArrayList<>();
		Secao[] s = forma == BlocosDaRua3R.PENDURADA ? null : secoes(f, forma);
		if (s != null) {
			for (int metade = 0; metade < 2; metade++) {
				Secao s0 = s[metade];
				Secao s1 = s[metade + 1];
				for (double t0 : new double[] {0, 0.5}) {
					List<double[]> ps = new ArrayList<>();
					for (double t : new double[] {t0, t0 + 0.5}) {
						ps.add(lerp(s0.ab(), s1.ab(), t));
						ps.add(lerp(s0.fb(), s1.fb(), t));
						ps.add(lerp(s0.ft(), s1.ft(), t));
						ps.add(lerp(s0.at(), s1.at(), t));
					}
					l.add(caixa(ps, true));
				}
			}
		}
		if (temPoste(f, forma)) {
			double[][][] c = poste(f, forma);
			List<double[]> ps = new ArrayList<>(List.of(c[0]));
			ps.addAll(List.of(c[1]));
			l.add(caixa(ps, true));
		}
		l.removeIf(c -> c[3] - c[0] < 1e-4 || c[4] - c[1] < 1e-4 || c[5] - c[2] < 1e-4);
		return l;
	}

	/** A caixa dos pontos (do chão do bloco, se pedido), entre −0,99 e 1,99 no chão e entre 0 e 1,99 no alto. */
	private static double[] caixa(List<double[]> ps, boolean doChao) {
		double[] c = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
		for (double[] q : ps) {
			for (int i = 0; i < 3; i++) {
				c[i] = Math.min(c[i], q[i]);
				c[i + 3] = Math.max(c[i + 3], q[i]);
			}
		}
		if (doChao) {
			c[1] = 0;
		}
		for (int i = 0; i < 6; i++) {
			c[i] = Math.max(i % 3 == 1 ? 0 : -0.99, Math.min(1.99, c[i]));
		}
		return c;
	}

	/** A caixa (no bloco) que cobre todas as faces: {x0, y0, z0, x1, y1, z1}; para o frustum do renderizador. */
	public static double[] alcance(List<Quad> quads) {
		double[] c = {0, 0, 0, 1, 1, 1};
		for (Quad q : quads) {
			for (int i = 0; i < 4; i++) {
				for (int k = 0; k < 3; k++) {
					c[k] = Math.min(c[k], q.v()[i * 5 + k]);
					c[k + 3] = Math.max(c[k + 3], q.v()[i * 5 + k]);
				}
			}
		}
		return c;
	}
}
