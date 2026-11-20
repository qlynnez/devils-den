package com.devilsden.criaturas.acoes;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * O ESQUELETO PURO da criatura (a V3, 20/11/2026): a conta do {@code ModelPart} sem o jogo, para o IK dos apoios, a cabeça que segue o
 * jogador e o teste. O cliente copia os campos das partes do modelo para cá a cada quadro, resolve e devolve a rotação das partes que mudaram
 * ({@code AnimadorDaCriatura}); o teste monta o mesmo esqueleto do plano da {@code Montagem}.
 * <p>
 * <b>A conta</b> (a do {@code ModelPart.translateAndRotate}, {@code ModelPart.java:150-159}): cada parte no espaço do pai, em px do modelo
 * (X para a esquerda, Y para BAIXO, Z para trás): translada (x, y, z), gira {@code Rz(zRot)·Ry(yRot)·Rx(xRot)} (o Rx age primeiro) e escala.
 * O mundo aqui é o espaço do modelo (o da parte de cima, sem nome). As cadeias não escalam (a V2 escala os CUBOS, nunca o osso): a rotação do
 * mundo usada no IK ignora a escala.
 * <p>
 * <b>O IK de 2 ossos</b> ({@link #ik}): a cadeia (os segmentos e o punho, o pivô da mão) partida ao meio: a parte de cima (os segmentos 1 a
 * ⌈n/2⌉) e a de baixo (o resto até o punho), cada uma rígida com o zigue-zague de base; a lei dos cossenos põe o cotovelo do lado do polo; a
 * correção (o arco mais curto) é COMPOSTA na rotação que a parte já tinha (o fenótipo e a ação ficam) e escrita em Z, Y, X.
 */
public final class Esqueleto {
	final String[] nomes;
	final int[] pai;
	final Map<String, Integer> indice;
	/** O local de cada parte (os campos do {@code ModelPart}): a posição (px), a rotação (rad) e a escala. */
	public final double[] x;
	public final double[] y;
	public final double[] z;
	public final double[] rx;
	public final double[] ry;
	public final double[] rz;
	public final double[] sx;
	public final double[] sy;
	public final double[] sz;
	/** O mundo: a rotação pura (3×3, por linhas), a rotação com a escala (para os filhos) e o pivô (px). */
	final double[][] rot;
	final double[][] mat;
	final double[][] piv;
	/**
	 * O seno de 20°: abaixo disso a junta conta como reta para a "virada" (a junta que passa pelo reto troca o lado da dobra sem salto; a
	 * que vira dobrada de verdade, de um quadro ao outro, é o defeito).
	 */
	public static final double DOBRA_MINIMA = Math.sin(Math.toRadians(20.0));
	private final double[] r9 = new double[9];
	private final double[] m9 = new double[9];

	private Esqueleto(String[] nomes, int[] pai) {
		int n = nomes.length;
		this.nomes = nomes;
		this.pai = pai;
		this.indice = new HashMap<>();
		for (int i = 0; i < n; i++) {
			this.indice.put(nomes[i], i);
		}
		this.x = new double[n];
		this.y = new double[n];
		this.z = new double[n];
		this.rx = new double[n];
		this.ry = new double[n];
		this.rz = new double[n];
		this.sx = new double[n];
		this.sy = new double[n];
		this.sz = new double[n];
		this.rot = new double[n][9];
		this.mat = new double[n][9];
		this.piv = new double[n][3];
		Arrays.fill(this.sx, 1.0);
		Arrays.fill(this.sy, 1.0);
		Arrays.fill(this.sz, 1.0);
	}

	/**
	 * O esqueleto das partes dadas (o nome e o pai; o pai null ou fora da lista: a parte de cima). A ordem de dentro põe o pai antes do filho.
	 */
	public static Esqueleto de(List<String> nomes, List<String> pais) {
		Map<String, String> paiDe = new HashMap<>();
		for (int i = 0; i < nomes.size(); i++) {
			paiDe.put(nomes.get(i), pais.get(i));
		}
		List<String> ordem = new ArrayList<>();
		Map<String, Integer> feito = new HashMap<>();
		for (String n : nomes) {
			porEmOrdem(n, paiDe, ordem, feito);
		}
		String[] ns = ordem.toArray(String[]::new);
		int[] p = new int[ns.length];
		for (int i = 0; i < ns.length; i++) {
			String pn = paiDe.get(ns[i]);
			p[i] = pn != null && feito.containsKey(pn) ? feito.get(pn) : -1;
		}
		return new Esqueleto(ns, p);
	}

	private static void porEmOrdem(String n, Map<String, String> paiDe, List<String> ordem, Map<String, Integer> feito) {
		if (feito.containsKey(n)) {
			return;
		}
		String p = paiDe.get(n);
		if (p != null && paiDe.containsKey(p) && !feito.containsKey(p)) {
			porEmOrdem(p, paiDe, ordem, feito);
		}
		feito.put(n, ordem.size());
		ordem.add(n);
	}

	public int tamanho() {
		return this.nomes.length;
	}

	/** O índice da parte, ou −1. */
	public int indice(String nome) {
		Integer i = this.indice.get(nome);
		return i == null ? -1 : i;
	}

	public String nome(int i) {
		return this.nomes[i];
	}

	public int pai(int i) {
		return this.pai[i];
	}

	/** Põe o local de uma parte (o que o {@code ModelPart} tem agora). */
	public void local(int i, double px, double py, double pz, double ax, double ay, double az, double ex, double ey, double ez) {
		this.x[i] = px;
		this.y[i] = py;
		this.z[i] = pz;
		this.rx[i] = ax;
		this.ry[i] = ay;
		this.rz[i] = az;
		this.sx[i] = ex;
		this.sy[i] = ey;
		this.sz[i] = ez;
	}

	/** O FK de todas as partes (o pai antes do filho). */
	public void calcular() {
		double[] r = this.r9;
		for (int i = 0; i < this.nomes.length; i++) {
			rotZYX(this.rz[i], this.ry[i], this.rx[i], r);
			int p = this.pai[i];
			if (p < 0) {
				System.arraycopy(r, 0, this.rot[i], 0, 9);
				escalar(r, this.sx[i], this.sy[i], this.sz[i], this.mat[i]);
				this.piv[i][0] = this.x[i];
				this.piv[i][1] = this.y[i];
				this.piv[i][2] = this.z[i];
			} else {
				vezes(this.rot[p], r, this.rot[i]);
				vezes(this.mat[p], r, this.m9);
				escalar(this.m9, this.sx[i], this.sy[i], this.sz[i], this.mat[i]);
				double[] m = this.mat[p];
				this.piv[i][0] = this.piv[p][0] + m[0] * this.x[i] + m[1] * this.y[i] + m[2] * this.z[i];
				this.piv[i][1] = this.piv[p][1] + m[3] * this.x[i] + m[4] * this.y[i] + m[5] * this.z[i];
				this.piv[i][2] = this.piv[p][2] + m[6] * this.x[i] + m[7] * this.y[i] + m[8] * this.z[i];
			}
		}
	}

	/** O pivô da parte no mundo (px). Depois do {@link #calcular}. */
	public double[] pivo(int i) {
		return this.piv[i];
	}

	/** A rotação da parte no mundo (3×3 por linhas, sem a escala). */
	public double[] rotacao(int i) {
		return this.rot[i];
	}

	/** Um ponto no espaço da parte (px) levado ao mundo. */
	public double[] noMundo(int i, double px, double py, double pz) {
		double[] m = this.mat[i];
		return new double[] {this.piv[i][0] + m[0] * px + m[1] * py + m[2] * pz, this.piv[i][1] + m[3] * px + m[4] * py + m[5] * pz,
				this.piv[i][2] + m[6] * px + m[7] * py + m[8] * pz};
	}

	/**
	 * Gira a parte por R (3×3 no MUNDO, em volta do pivô dela) com os filhos: a rotação local nova é Rp⁻¹·R·Rp·Rl (Rp a do pai no mundo),
	 * escrita em Z, Y, X. Depois, o {@link #calcular} de novo para quem lê o mundo.
	 */
	public void girarNoMundo(int i, double[] r) {
		int p = this.pai[i];
		double[] rl = new double[9];
		rotZYX(this.rz[i], this.ry[i], this.rx[i], rl);
		double[] nova = new double[9];
		if (p < 0) {
			vezes(r, rl, nova);
		} else {
			double[] rp = this.rot[p];
			double[] t1 = new double[9];
			double[] t2 = new double[9];
			vezes(r, rp, t1);
			vezes(transposta(rp), t1, t2);
			vezes(t2, rl, nova);
		}
		double[] a = zyx(nova);
		this.rx[i] = a[0];
		this.ry[i] = a[1];
		this.rz[i] = a[2];
	}

	/**
	 * Aponta a parte: o eixo local dado (o comprimento da mão, do pé) vai para a direção no mundo, pelo arco mais curto, com o peso (0 a 1).
	 * Calcula de novo.
	 */
	public void apontar(int i, double[] eixoLocal, double[] direcao, double peso) {
		double[] r = this.rot[i];
		double[] atual = {r[0] * eixoLocal[0] + r[1] * eixoLocal[1] + r[2] * eixoLocal[2], r[3] * eixoLocal[0] + r[4] * eixoLocal[1] + r[5] * eixoLocal[2],
				r[6] * eixoLocal[0] + r[7] * eixoLocal[1] + r[8] * eixoLocal[2]};
		double[] g = arco(atual, direcao, peso);
		if (g != null) {
			this.girarNoMundo(i, g);
			this.calcular();
		}
	}

	/**
	 * O IK de 2 ossos (a classe acima): a cadeia {@code segmentos} (do ombro para a ponta) e o {@code punho} (o pivô que chega ao alvo, o da mão);
	 * o {@code alvo} e o {@code polo} (a direção para onde o cotovelo dobra) no mundo. O {@code peso} (0 a 1) mistura o alvo com onde o punho já
	 * está (a pose da ação por baixo). Devolve a distância que ficou do punho ao alvo pesado (px). Calcula de novo.
	 */
	public double ik(int[] segmentos, int punho, double[] alvo, double[] polo, double peso) {
		return this.ik(segmentos, punho, alvo, polo, peso, null, Math.PI);
	}

	/**
	 * O IK com a COERÊNCIA NO TEMPO: {@code lado} (entra e sai; 3 números, zeros na 1ª vez) é a normal do plano de dobra do quadro anterior,
	 * e o plano de agora gira em volta da direção do alvo, do lado de antes para o do polo, no máximo {@code giroMax} radianos (o animador:
	 * ~10 rad/s × o tempo do quadro). Nenhum polo fixo serve a toda trajetória (o braço que sobe para cobrir a cabeça, o que avança no bote:
	 * o polo fica paralelo ao alvo e troca de lado de uma vez); assim o cotovelo nunca pula: quando o polo pede o outro lado, ele varre.
	 */
	public double ik(int[] segmentos, int punho, double[] alvo, double[] polo, double peso, double[] lado, double giroMax) {
		this.calcular();
		int n = segmentos.length;
		if (n == 0 || peso <= 0.0) {
			return 0.0;
		}
		double[] jw = this.piv[punho].clone();
		double[] t = {jw[0] + (alvo[0] - jw[0]) * peso, jw[1] + (alvo[1] - jw[1]) * peso, jw[2] + (alvo[2] - jw[2]) * peso};
		double[] j0 = this.piv[segmentos[0]].clone();
		if (n == 1) {
			double[] g = arco(menos(jw, j0), menos(t, j0), 1.0);
			if (g != null) {
				this.girarNoMundo(segmentos[0], g);
				this.calcular();
			}
			return dist(this.piv[punho], t);
		}
		int m = (n + 1) / 2;
		double[] jm = this.piv[segmentos[m]].clone();
		double l1 = dist(jm, j0);
		double l2 = dist(jw, jm);
		double[] dv = menos(t, j0);
		double d = norma(dv);
		if (l1 < 1e-4 || l2 < 1e-4 || d < 1e-4) {
			return dist(jw, t);
		}
		double[] dir = {dv[0] / d, dv[1] / d, dv[2] / d};
		double dd = Math.max(Math.abs(l1 - l2) + 0.05 * Math.min(l1, l2), Math.min((l1 + l2) * 0.999, d));
		double[] q = perpendicular(polo, dir);
		if (lado != null && norma(lado) > 0.5) {
			// o lado de antes (o q que o plano do quadro anterior dá com a direção de agora) e o giro limitado até o do polo
			double[] antes = perpendicular(cruz(lado, dir), dir);
			double ang = Math.atan2(dot(cruz(antes, q), dir), dot(antes, q));
			if (Math.abs(ang) > giroMax) {
				double[] r = eixoAngulo(dir, Math.copySign(giroMax, ang));
				q = perpendicular(aplicar(r, antes), dir);
			}
		}
		double cos = Math.max(-1.0, Math.min(1.0, (l1 * l1 + dd * dd - l2 * l2) / (2.0 * l1 * dd)));
		double sen = Math.sqrt(Math.max(0.0, 1.0 - cos * cos));
		double[] e = {j0[0] + l1 * (cos * dir[0] + sen * q[0]), j0[1] + l1 * (cos * dir[1] + sen * q[1]), j0[2] + l1 * (cos * dir[2] + sen * q[2])};
		// a parte de cima gira pelo PLANO DE DOBRA, não pelo arco mais curto: o plano da cadeia como está (o ombro, o cotovelo e o punho) vai
		// para o plano da solução (o ombro, o cotovelo novo e o alvo). O arco mais curto perto de 180° (a cadeia pendurada para trás e o
		// cotovelo para a frente) deixava o giro em volta do braço solto: a dobra virava de um quadro para o outro.
		// o plano da solução é o de dir e q (q perpendicular a dir por construção: a normal dir × q nunca some, nem no braço esticado)
		double[] wsol = cruz(dir, q);
		if (lado != null) {
			lado[0] = wsol[0];
			lado[1] = wsol[1];
			lado[2] = wsol[2];
		}
		double[] g1 = alinhar(menos(jm, j0), cruz(menos(jm, j0), menos(jw, jm)), menos(e, j0), wsol, polo);
		this.girarNoMundo(segmentos[0], g1);
		this.calcular();
		// a parte de baixo gira em volta da normal do plano, pelo ângulo com sinal: o arco mais curto perto de 180° (o braço dobrado sobre si,
		// o alvo perto do ombro) não tem eixo, e a dobra virava
		double[] jm2 = this.piv[segmentos[m]];
		double[] jw2 = this.piv[punho];
		double[] a = menos(jw2, jm2);
		double[] b = menos(t, jm2);
		double ang = Math.atan2(dot(cruz(a, b), wsol), dot(a, b));
		if (Math.abs(ang) > 1e-9) {
			this.girarNoMundo(segmentos[m], eixoAngulo(normal(wsol), ang));
			this.calcular();
		}
		return dist(this.piv[punho], t);
	}

	/**
	 * A normal do plano de dobra de cada junta de uma cadeia (os pivôs dos segmentos e o punho): o produto vetorial dos dois pedaços em volta da
	 * junta (o {@code checar_movimento} do trailer). Uma normal que inverte de um quadro ao outro (o produto escalar &lt; −0,3) é o braço que
	 * "virou". A junta pouco dobrada (menos de 20°: o seno abaixo de {@link #DOBRA_MINIMA}) dá 0: o plano dela mal existe, e a normal pula
	 * com qualquer meio grau (a perna esticada de pé) ou gira inteira quando a junta passa pelo reto (o braço que estica e dobra de novo).
	 */
	public double[][] normais(int[] segmentos, int punho) {
		int n = segmentos.length;
		double[][] pts = new double[n + 1][];
		for (int k = 0; k < n; k++) {
			pts[k] = this.piv[segmentos[k]].clone();
		}
		pts[n] = this.piv[punho].clone();
		double[][] s = new double[Math.max(0, n - 1)][];
		for (int k = 1; k < n; k++) {
			double[] a = menos(pts[k], pts[k - 1]);
			double[] b = menos(pts[k + 1], pts[k]);
			double[] c = cruz(a, b);
			double l = norma(c);
			s[k - 1] = l > DOBRA_MINIMA * norma(a) * norma(b) && l > 1e-9 ? new double[] {c[0] / l, c[1] / l, c[2] / l} : new double[3];
		}
		return s;
	}

	/**
	 * A normal do plano de dobra do COTOVELO do IK (o ombro, o pivô da parte de baixo e o punho): o que o {@link #ik} controla. As juntas de
	 * dentro de cada parte são rígidas no IK; a que passa pelo reto no braço esticado gira o zigue-zague sem salto. Dobrado menos de 20°: 0.
	 */
	public double[] normalDoCotovelo(int[] segmentos, int punho) {
		if (segmentos.length < 2) {
			return new double[3];
		}
		int m = (segmentos.length + 1) / 2;
		double[] a = menos(this.piv[segmentos[m]], this.piv[segmentos[0]]);
		double[] b = menos(this.piv[punho], this.piv[segmentos[m]]);
		double[] c = cruz(a, b);
		double l = norma(c);
		return l > DOBRA_MINIMA * norma(a) * norma(b) && l > 1e-9 ? new double[] {c[0] / l, c[1] / l, c[2] / l} : new double[3];
	}

	// ---------------------------------------------------------------- a conta das matrizes (3×3 por linhas)

	/** Rz(z)·Ry(y)·Rx(x) (o {@code Quaternionf.rotationZYX(z, y, x)} do {@code ModelPart}). */
	public static void rotZYX(double az, double ay, double ax, double[] s) {
		double cx = Math.cos(ax);
		double sxx = Math.sin(ax);
		double cy = Math.cos(ay);
		double syy = Math.sin(ay);
		double cz = Math.cos(az);
		double szz = Math.sin(az);
		s[0] = cz * cy;
		s[1] = cz * syy * sxx - szz * cx;
		s[2] = cz * syy * cx + szz * sxx;
		s[3] = szz * cy;
		s[4] = szz * syy * sxx + cz * cx;
		s[5] = szz * syy * cx - cz * sxx;
		s[6] = -syy;
		s[7] = cy * sxx;
		s[8] = cy * cx;
	}

	/** Os ângulos (x, y, z) em radianos com R = Rz(z)·Ry(y)·Rx(x) (a trava do cardã: o z fica 0). */
	public static double[] zyx(double[] r) {
		double s = Math.max(-1.0, Math.min(1.0, -r[6]));
		double ay = Math.asin(s);
		if (Math.abs(s) < 1.0 - 1e-9) {
			return new double[] {Math.atan2(r[7], r[8]), ay, Math.atan2(r[3], r[0])};
		}
		return new double[] {s > 0 ? Math.atan2(r[1], r[4]) : Math.atan2(-r[1], r[4]), ay, 0.0};
	}

	/** A rotação em volta do eixo (unitário) pelo ângulo (rad). */
	public static double[] eixoAngulo(double[] e, double a) {
		double c = Math.cos(a);
		double s = Math.sin(a);
		double t = 1.0 - c;
		double x = e[0];
		double y = e[1];
		double z = e[2];
		return new double[] {t * x * x + c, t * x * y - s * z, t * x * z + s * y, t * x * y + s * z, t * y * y + c, t * y * z - s * x, t * x * z - s * y,
				t * y * z + s * x, t * z * z + c};
	}

	/** A rotação do arco mais curto que leva a direção {@code de} à {@code para}, vezes o peso (o ângulo × peso); null se não há o que girar. */
	public static double[] arco(double[] de, double[] para, double peso) {
		double la = norma(de);
		double lb = norma(para);
		if (la < 1e-9 || lb < 1e-9) {
			return null;
		}
		double[] a = {de[0] / la, de[1] / la, de[2] / la};
		double[] b = {para[0] / lb, para[1] / lb, para[2] / lb};
		double c = Math.max(-1.0, Math.min(1.0, a[0] * b[0] + a[1] * b[1] + a[2] * b[2]));
		double ang = Math.acos(c) * peso;
		if (ang < 1e-7) {
			return null;
		}
		double[] e = cruz(a, b);
		double le = norma(e);
		if (le < 1e-9) {
			e = perpendicular(new double[] {0.0, 0.0, 1.0}, a);
			if (norma(e) < 1e-9) {
				e = perpendicular(new double[] {1.0, 0.0, 0.0}, a);
			}
		} else {
			e = new double[] {e[0] / le, e[1] / le, e[2] / le};
		}
		return eixoAngulo(e, ang);
	}

	/**
	 * A rotação que leva o par (a direção {@code u}, a normal {@code w} do plano) ao par ({@code u2}, {@code w2}): as bases ortonormais
	 * [u, w × u, w] e [u2, w2 × u2, w2]. A normal curta demais (a cadeia reta, o braço esticado) vira u × polo (o mesmo lado nos dois).
	 */
	static double[] alinhar(double[] u, double[] w, double[] u2, double[] w2, double[] polo) {
		double[] a = normal(u);
		double[] b = normal(u2);
		double[] wa = plano(w, a, polo);
		double[] wb = plano(w2, b, polo);
		double[] va = cruz(wa, a);
		double[] vb = cruz(wb, b);
		// R = [b vb wb]·[a va wa]ᵀ
		double[] r = new double[9];
		for (int i = 0; i < 3; i++) {
			for (int j = 0; j < 3; j++) {
				r[3 * i + j] = b[i] * a[j] + vb[i] * va[j] + wb[i] * wa[j];
			}
		}
		return r;
	}

	private static double[] plano(double[] w, double[] u, double[] polo) {
		double[] p = perpendicular(w, u);
		if (norma(w) < 1e-6 * Math.max(1.0, norma(u))) {
			p = perpendicular(cruz(u, polo), u);
		}
		return p;
	}

	private static double[] normal(double[] v) {
		double l = norma(v);
		return l < 1e-12 ? new double[] {0.0, 1.0, 0.0} : new double[] {v[0] / l, v[1] / l, v[2] / l};
	}

	/** O pedaço de v perpendicular a d (unitário), normalizado; se v é paralelo a d, um perpendicular qualquer. */
	public static double[] perpendicular(double[] v, double[] d) {
		double k = v[0] * d[0] + v[1] * d[1] + v[2] * d[2];
		double[] p = {v[0] - k * d[0], v[1] - k * d[1], v[2] - k * d[2]};
		double l = norma(p);
		if (l < 1e-6) {
			double[] o = Math.abs(d[0]) < 0.9 ? new double[] {1.0, 0.0, 0.0} : new double[] {0.0, 1.0, 0.0};
			k = o[0] * d[0] + o[1] * d[1] + o[2] * d[2];
			p = new double[] {o[0] - k * d[0], o[1] - k * d[1], o[2] - k * d[2]};
			l = norma(p);
		}
		return new double[] {p[0] / l, p[1] / l, p[2] / l};
	}

	/** s = a·b (s pode ser a ou b: a conta vai em variáveis antes de escrever). */
	public static void vezes(double[] a, double[] b, double[] s) {
		double s0 = a[0] * b[0] + a[1] * b[3] + a[2] * b[6];
		double s1 = a[0] * b[1] + a[1] * b[4] + a[2] * b[7];
		double s2 = a[0] * b[2] + a[1] * b[5] + a[2] * b[8];
		double s3 = a[3] * b[0] + a[4] * b[3] + a[5] * b[6];
		double s4 = a[3] * b[1] + a[4] * b[4] + a[5] * b[7];
		double s5 = a[3] * b[2] + a[4] * b[5] + a[5] * b[8];
		double s6 = a[6] * b[0] + a[7] * b[3] + a[8] * b[6];
		double s7 = a[6] * b[1] + a[7] * b[4] + a[8] * b[7];
		double s8 = a[6] * b[2] + a[7] * b[5] + a[8] * b[8];
		s[0] = s0;
		s[1] = s1;
		s[2] = s2;
		s[3] = s3;
		s[4] = s4;
		s[5] = s5;
		s[6] = s6;
		s[7] = s7;
		s[8] = s8;
	}

	static void escalar(double[] r, double ex, double ey, double ez, double[] s) {
		for (int i = 0; i < 3; i++) {
			s[3 * i] = r[3 * i] * ex;
			s[3 * i + 1] = r[3 * i + 1] * ey;
			s[3 * i + 2] = r[3 * i + 2] * ez;
		}
	}

	public static double[] transposta(double[] a) {
		return new double[] {a[0], a[3], a[6], a[1], a[4], a[7], a[2], a[5], a[8]};
	}

	public static double[] aplicar(double[] m, double[] v) {
		return new double[] {m[0] * v[0] + m[1] * v[1] + m[2] * v[2], m[3] * v[0] + m[4] * v[1] + m[5] * v[2], m[6] * v[0] + m[7] * v[1] + m[8] * v[2]};
	}

	public static double dot(double[] a, double[] b) {
		return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
	}

	public static double[] menos(double[] a, double[] b) {
		return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
	}

	public static double[] cruz(double[] a, double[] b) {
		return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	public static double norma(double[] a) {
		return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
	}

	public static double dist(double[] a, double[] b) {
		return norma(menos(a, b));
	}
}
