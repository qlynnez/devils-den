package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

import com.devilsden.ruinas.estrada.FormasDoTrilho.Forma;

/**
 * A geometria do trilho (M4A1a): as CAIXAS que o modelo de cada bloco da ferrovia desenha, em px dentro do bloco (x e z
 * de 0 a 16, y a partir do pé do bloco). Conta pura, sem nada do Minecraft: o cliente transforma as caixas em
 * elementos de modelo (ModelosDosTrilhos), e os testes conferem a emenda, a esquadria, o sinal do giro e o alcance.
 *
 * <b>A bitola larga</b> (a escolha do dono, 07/10/2026: "Deixe o trilho com 3 blocos de largura, criando um bloco único
 * para ele"): 24 px entre os eixos dos trilhos (1,5 m), dormentes de 40 px (2,5 m). ⚑ {@link #MEIA_BITOLA} é a constante
 * ÚNICA da bitola: o TRILHO, a passagem, o para-choque e (no M4A1b) os truques dos trens leem daqui.
 *
 * <b>O bloco dono</b> desenha, por cima do lastro: os dormentes (1 px acima do lastro), os dois trilhos (2 × 2 px, em cima
 * dos dormentes) e, com nível n &gt; 0, a caixa do lastro de 2n px. O desenho passa até 1,4 bloco para as colunas
 * vizinhas, que só têm lastro. A altura vai de 2 em 2 px: o topo do lastro em px absolutos (T) dá o bloco
 * {@link #blocoDoTopo} e o nível {@link #nivelDoTopo}.
 *
 * <b>O sinal do giro</b> ({@link #anguloDoJogo}, a lição a-convencao-do-sinal-mora-num-lugar-so): uma caixa nasce ao
 * longo de +x e gira em volta do eixo +y do jogo pelo ângulo dado; o giro do jogo (FaceBakery, Quaternionf.rotationAxis)
 * leva +x para (cos a, −sen a), então o ângulo que leva +x para (ux, uz) é −atan2(uz, ux). Escrito AQUI e só aqui; o
 * teste confere a diagonal (1, 1) pelos cantos.
 */
public final class GeometriaDoTrilho {
	/** Metade da bitola: o eixo de cada trilho a 12 px do eixo da via (24 px = 1,5 m entre os eixos). */
	public static final double MEIA_BITOLA = 12;
	public static final double TRILHO_LARGO = 2;
	public static final double TRILHO_ALTO = 2;
	/** Metade do comprimento do dormente: 20 px do eixo, 2,5 m de ponta a ponta. */
	public static final double MEIO_DORMENTE = 20;
	public static final double DORMENTE_LARGO = 4;
	/** O dormente aparece 1 px acima do lastro (o resto, enterrado). */
	public static final double DORMENTE_ALTO = 1;
	/** O topo do trilho, acima do topo do lastro (px). */
	public static final double TOPO_DO_TRILHO = DORMENTE_ALTO + TRILHO_ALTO;
	/** As formas de curva ficam 0,05 px abaixo: onde um dormente da curva cruza um da reta (a agulha), não brigam. */
	public static final double ABAIXO_NA_CURVA = 0.05;
	/** A espessura de uma camada do lastro (px) e quantos níveis cabem no bloco do trilho (0 a 7). */
	public static final int CAMADA = 2;
	public static final int NIVEIS = 8;
	/** Na passagem de nível, o boleto embutido fica 0,1 px acima do piso (sem brigar com o asfalto vizinho). */
	public static final double ACIMA_DO_PISO = 0.1;
	/** O sulco escuro do lado de dentro de cada trilho embutido (px). */
	public static final double SULCO_LARGO = 1;
	/** O desvio lateral do trilho flambado, no meio do passo (px; proposta do agente). */
	public static final double FLAMBAGEM = 1.5;
	/** O para-choque: os postes (4 × 4 × 12 px) atrás da viga (40 × 6 × 4 px), na altura do engate (o estudo). */
	public static final double POSTE_LADO = 4;
	public static final double POSTE_ALTO = 12;
	public static final double VIGA_ALTA = 6;
	/** O trilho solto: o pedaço de 28 px (1,75 bloco) e a inclinação do erguido (encostado). Proposta do agente. */
	public static final double TRILHO_SOLTO = 28;
	public static final double INCLINACAO_DO_ERGUIDO = 22.5;
	/**
	 * Os rumos do trilho solto: 16, de 22,5 em 22,5° na volta inteira. O erguido não é simétrico (a ponta levantada vai
	 * para o rumo): com 8 em meia volta, todo trilho encostado do mundo apontaria para o mesmo lado da bússola (⛑ 07/10/2026,
	 * a revisão da rodada 1b; nada-com-cara-de-padrao).
	 */
	public static final int RUMOS_DO_TRILHO_SOLTO = 16;
	/**
	 * Acima deste vão (px) entre os dormentes dos dois lados do vértice da dobra, entra um dormente no meio dele (proposta
	 * do agente: o passo normal vai de 7,5 a 10 px; só as dobras com a diagonal passam disto, com 12,5).
	 */
	public static final double VAO_NO_VERTICE = 11;

	/** A peça de cada caixa: escolhe a textura e as faixas de UV. */
	public enum Peca { LASTRO, DORMENTE, DORMENTE_PODRE, TRILHO, TALA, PISO, TRILHO_EMBUTIDO, SULCO, POSTE, VIGA }

	/** As faces de uma caixa, no referencial dela (o comprimento ao longo de +x): OESTE é a ponta de trás, LESTE a da frente. */
	public enum Lado { CIMA, BAIXO, NORTE, SUL, OESTE, LESTE }

	/** As variantes do bloco TRILHO (sorteadas pela posição no cliente, com peso). */
	public enum Variante { NORMAL, PODRE, FALTANDO, JUNTA, FLAMBADO }

	/**
	 * Uma caixa: o meio da base (cx, y0, cz), comprida ao longo de (ux, uz) (unitário), 'largura' de través e 'altura'
	 * para cima. 'inclinacao' (graus, quase sempre 0) gira a caixa em volta do eixo z, pela aresta de baixo da ponta de
	 * trás: só no trilho solto erguido, e então (ux, uz) = (1, 0) e o rumo vai no giro do modelo inteiro.
	 */
	public record Caixa(double cx, double y0, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca,
			double inclinacao) {
		public Caixa(double cx, double y0, double cz, double ux, double uz, double comprimento, double largura, double altura, Peca peca) {
			this(cx, y0, cz, ux, uz, comprimento, largura, altura, peca, 0);
		}

		public float anguloDoJogo() {
			return GeometriaDoTrilho.anguloDoJogo(this.ux, this.uz);
		}

		/** Sem giro nenhum (ao longo de x). */
		public boolean alinhada() {
			return this.ux == 1 && this.uz == 0 && this.inclinacao == 0;
		}

		/** Os 4 cantos vistos de cima (x, z), na ordem: trás-direita, frente-direita, frente-esquerda, trás-esquerda. */
		public double[][] cantos() {
			double mx = this.ux * this.comprimento / 2, mz = this.uz * this.comprimento / 2;
			double nx = -this.uz * this.largura / 2, nz = this.ux * this.largura / 2;
			return new double[][] {{this.cx - mx + nx, this.cz - mz + nz}, {this.cx + mx + nx, this.cz + mz + nz},
					{this.cx + mx - nx, this.cz + mz - nz}, {this.cx - mx - nx, this.cz - mz - nz}};
		}

		/** As duas pontas do eixo da caixa (x, z): a de trás e a da frente. */
		public double[][] pontas() {
			double mx = this.ux * this.comprimento / 2, mz = this.uz * this.comprimento / 2;
			return new double[][] {{this.cx - mx, this.cz - mz}, {this.cx + mx, this.cz + mz}};
		}
	}

	/** Um pedaço reto do eixo dentro do dono: de S a E, numa direção de passo 'seg' px, com 'n' dormentes; [f0, f1] é a fração do passo. */
	private record Pedaco(double sx, double sz, double ex, double ez, double seg, int n, double f0, double f1) {
		double ux() {
			return (this.ex - this.sx) / Math.hypot(this.ex - this.sx, this.ez - this.sz);
		}

		double uz() {
			return (this.ez - this.sz) / Math.hypot(this.ex - this.sx, this.ez - this.sz);
		}
	}

	private GeometriaDoTrilho() {
	}

	/** ⚑ O ângulo (graus) do giro do jogo em volta de +y que leva +x para (ux, uz). O ÚNICO lugar do sinal. */
	public static float anguloDoJogo(double ux, double uz) {
		return (float) -Math.toDegrees(Math.atan2(uz, ux));
	}

	/**
	 * O ponto (x, z) girado como o jogo gira um vértice (FaceBakery.applyElementRotation, em volta de +y por 'angulo'
	 * graus, pelo centro (ox, oz)). Para o teste e a prévia conferirem o sinal com a mesma conta do jogo.
	 */
	public static double[] girarComoOJogo(double x, double z, double ox, double oz, double angulo) {
		double a = Math.toRadians(angulo), c = Math.cos(a), s = Math.sin(a), dx = x - ox, dz = z - oz;
		return new double[] {ox + dx * c + dz * s, oz - dx * s + dz * c};
	}

	/** O bloco (y) onde fica o trilho de topo do lastro T (px absolutos, par). */
	public static int blocoDoTopo(int topoPx) {
		return Math.floorDiv(topoPx, 16);
	}

	/** O nível (0 a 7: camadas de 2 px) do trilho de topo do lastro T (px absolutos, par). */
	public static int nivelDoTopo(int topoPx) {
		return Math.floorMod(topoPx, 16) / CAMADA;
	}

	/** O topo do lastro em px absolutos para uma altura em blocos, arredondado para a camada de 2 px. */
	public static int topoEmPx(double altura) {
		return CAMADA * (int) Math.round(8 * altura);
	}

	/** A altura (px) de n camadas do LASTRO e do CASCALHO (de 1 a 8). */
	public static int alturaDasCamadas(int camadas) {
		return CAMADA * camadas;
	}

	/** Quantos dormentes por passo do eixo: 3 na diagonal (a cada 7,54 px), 2 nas outras (a cada 8 a 10 px). */
	public static int dormentesPorPasso(int direcao) {
		return direcao == 4 || direcao == 12 ? 3 : 2;
	}

	/** Meio passo do eixo (px) na direção: a meia distância entre os donos vizinhos (8 na reta, 11,31 na diagonal). */
	public static double meioPasso(int direcao) {
		int[] p = direcao == FormasDoTrilho.DIRECOES ? new int[] {-1, 0} : FormasDoTrilho.PASSO[direcao];
		int q = Math.max(Math.abs(p[0]), Math.abs(p[1]));
		return 8 * Math.hypot(p[0], p[1]) / q;
	}

	/** O ponto onde o eixo da forma cruza a linha do meio do bloco (px). */
	private static double[] ponto(int direcao, int desvio) {
		int[] p = FormasDoTrilho.PASSO[direcao];
		return Math.abs(p[0]) >= Math.abs(p[1]) ? new double[] {8, 8 + desvio} : new double[] {8 + desvio, 8};
	}

	/** Um passo inteiro do eixo, centrado em (px, pz). */
	private static Pedaco passo(double px, double pz, int direcao) {
		double[] u = FormasDoTrilho.unitario(direcao);
		double h = meioPasso(direcao);
		return new Pedaco(px - h * u[0], pz - h * u[1], px + h * u[0], pz + h * u[1], 2 * h, dormentesPorPasso(direcao % FormasDoTrilho.DIRECOES), 0, 1);
	}

	/** Os pedaços do eixo dentro do dono: um na reta e na corda, dois na dobra (chegando ao vértice e saindo dele). */
	private static List<Pedaco> eixo(int forma) {
		Forma f = FormasDoTrilho.forma(forma);
		if (f.tipo() != FormasDoTrilho.Tipo.DOBRA) {
			double[] p = ponto(f.direcao(), f.desvio());
			return List.of(passo(p[0], p[1], f.direcao()));
		}
		// o lado 0 anda em +u(par) e sai em +u(par + 1) (os braços em −u(par) e +u(par + 1)); o lado 1 anda em +u(par + 1) e
		// sai em +u(par). O par 15 vai até a direção "16", (−1, 0): os dois vetores apontam para o oeste e ficam vizinhos.
		int chega = f.lado() == 0 ? f.direcao() : f.direcao() + 1;
		int sai = f.lado() == 0 ? f.direcao() + 1 : f.direcao();
		double[] a = FormasDoTrilho.unitario(chega), b = FormasDoTrilho.unitario(sai);
		double ha = meioPasso(chega), hb = meioPasso(sai);
		int na = dormentesPorPasso(chega % FormasDoTrilho.DIRECOES), nb = dormentesPorPasso(sai % FormasDoTrilho.DIRECOES);
		return List.of(new Pedaco(8 - ha * a[0], 8 - ha * a[1], 8, 8, 2 * ha, na, 0, 0.5),
				new Pedaco(8, 8, 8 + hb * b[0], 8 + hb * b[1], 2 * hb, nb, 0.5, 1));
	}

	/**
	 * As caixas do bloco dono (TRILHO e TRILHO_NA_CURVA) da forma global, no nível n (0 a 7), com ou sem os trilhos (sem:
	 * o trilho arrancado, só os dormentes) e a variante (só a reta tem as outras; a curva usa NORMAL).
	 */
	public static List<Caixa> doDono(int forma, int nivel, boolean trilhos, Variante variante) {
		boolean curva = !FormasDoTrilho.eReta(forma);
		double base = CAMADA * nivel - (curva ? ABAIXO_NA_CURVA : 0);
		List<Caixa> s = new ArrayList<>();
		if (nivel > 0) {
			s.add(new Caixa(8, 0, 8, 1, 0, 16, 16, CAMADA * nivel, Peca.LASTRO));
		}
		List<Pedaco> eixo = eixo(forma);
		dormentes(s, eixo, base, variante);
		if (trilhos) {
			trilhos(s, eixo, base + DORMENTE_ALTO, TRILHO_ALTO, TRILHO_LARGO, MEIA_BITOLA, Peca.TRILHO, variante);
		}
		return s;
	}

	/**
	 * Os dormentes: o padrão de cada passo inteiro ((j + 0,5)/n do passo), contínuo de dono a dono. Na dobra, cada meio
	 * leva os seus; o dormente que cairia no vértice (o da diagonal, n = 3) não entra como está: entre a dobra de 3/4 para
	 * 45° ele ficaria a 5 px do vizinho (um dormente dobrado) e, sem ele, sobraria um vão de 12,5 px. Entra um no MEIO do
	 * vão, de través ao pedaço onde cai (no vértice exato, de través à bissetriz): os vãos ficam de 6,3 px.
	 */
	private static void dormentes(List<Caixa> s, List<Pedaco> eixo, double base, Variante variante) {
		List<Caixa> d = new ArrayList<>();
		double antes = 0, depois = 0;
		int doPrimeiro = 0;
		for (int k = 0; k < eixo.size(); k++) {
			Pedaco p = eixo.get(k);
			double ux = p.ux(), uz = p.uz();
			double primeiro = Double.MAX_VALUE, ultimo = -Double.MAX_VALUE;
			for (int j = 0; j < p.n(); j++) {
				double f = (j + 0.5) / p.n();
				boolean dentro = eixo.size() == 1 || (k == 0 ? f < 0.5 - 1e-9 : f > 0.5 + 1e-9);
				if (!dentro) {
					continue;
				}
				primeiro = Math.min(primeiro, f);
				ultimo = Math.max(ultimo, f);
				double u = (f - p.f0()) * p.seg();
				d.add(dormente(p.sx() + ux * u, p.sz() + uz * u, ux, uz, base));
			}
			if (eixo.size() > 1) {
				if (k == 0) {
					antes = (0.5 - ultimo) * p.seg();
					doPrimeiro = d.size();
				} else {
					depois = (primeiro - 0.5) * p.seg();
				}
			}
		}
		if (eixo.size() > 1 && antes + depois > VAO_NO_VERTICE) {
			Pedaco a = eixo.get(0), b = eixo.get(1);
			double m = (depois - antes) / 2;
			Caixa meio;
			if (Math.abs(m) < 1e-9) {
				double bx = a.ux() + b.ux(), bz = a.uz() + b.uz(), l = Math.hypot(bx, bz);
				meio = dormente(8, 8, bx / l, bz / l, base);
			} else if (m > 0) {
				meio = dormente(8 + b.ux() * m, 8 + b.uz() * m, b.ux(), b.uz(), base);
			} else {
				meio = dormente(8 + a.ux() * m, 8 + a.uz() * m, a.ux(), a.uz(), base);
			}
			d.add(doPrimeiro, meio);
		}
		for (int i = 0; i < d.size(); i++) {
			Caixa c = d.get(i);
			if (variante == Variante.PODRE && i == 0) {
				c = new Caixa(c.cx(), c.y0(), c.cz(), c.ux(), c.uz(), c.comprimento(), c.largura(), c.altura(), Peca.DORMENTE_PODRE);
			}
			if (variante == Variante.FALTANDO && i == d.size() - 1) {
				continue;
			}
			s.add(c);
		}
	}

	/** Um dormente com o meio em (x, z), de través à via de rumo (ux, uz). */
	private static Caixa dormente(double x, double z, double ux, double uz, double base) {
		return new Caixa(x, base, z, -uz, ux, 2 * MEIO_DORMENTE, DORMENTE_LARGO, DORMENTE_ALTO, Peca.DORMENTE);
	}

	/**
	 * Os dois trilhos (ou os boletos embutidos, ou os sulcos) a 'meia' px do eixo, de y0 a y0 + altura. No vértice da
	 * dobra os dois pedaços se encontram em meia-esquadria: no ponto onde as duas paralelas se cruzam.
	 */
	private static void trilhos(List<Caixa> s, List<Pedaco> eixo, double y0, double altura, double largura, double meia, Peca peca,
			Variante variante) {
		for (int lado = -1; lado <= 1; lado += 2) {
			double o = lado * meia;
			for (int i = 0; i < eixo.size(); i++) {
				Pedaco p = eixo.get(i);
				double ux = p.ux(), uz = p.uz(), nx = -uz, nz = ux;
				double[] a = {p.sx() + o * nx, p.sz() + o * nz};
				double[] b = {p.ex() + o * nx, p.ez() + o * nz};
				if (eixo.size() > 1) {
					double[] m = esquadria(eixo.get(0), eixo.get(1), o);
					if (i == 0) {
						b = m;
					} else {
						a = m;
					}
				}
				if (variante == Variante.FLAMBADO) {
					double[] meio = {(a[0] + b[0]) / 2 + FLAMBAGEM * nx, (a[1] + b[1]) / 2 + FLAMBAGEM * nz};
					s.add(entre(a, meio, y0, largura, altura, peca));
					s.add(entre(meio, b, y0, largura, altura, peca));
				} else {
					s.add(entre(a, b, y0, largura, altura, peca));
				}
				if (variante == Variante.JUNTA && i == 0) {
					// a junta (as talas aparafusadas dos dois lados do trilho), no começo do passo: metade dela fica no dono de trás
					for (int t = -1; t <= 1; t += 2) {
						double d = t * (largura / 2 + 0.25);
						s.add(new Caixa(a[0] + d * nx, y0, a[1] + d * nz, ux, uz, 6, 0.5, 1.5, Peca.TALA));
					}
				}
			}
		}
	}

	/** O ponto de meia-esquadria da paralela a 'o' px do eixo, no vértice entre os pedaços a (chega) e b (sai). */
	static double[] esquadria(Pedaco a, Pedaco b, double o) {
		double n1x = -a.uz(), n1z = a.ux(), n2x = -b.uz(), n2z = b.ux();
		double cos = a.ux() * b.ux() + a.uz() * b.uz();
		return new double[] {a.ex() + o * (n1x + n2x) / (1 + cos), a.ez() + o * (n1z + n2z) / (1 + cos)};
	}

	/** A caixa ao longo do segmento de a a b (x, z). */
	private static Caixa entre(double[] a, double[] b, double y0, double largura, double altura, Peca peca) {
		double dx = b[0] - a[0], dz = b[1] - a[1], l = Math.hypot(dx, dz);
		return new Caixa((a[0] + b[0]) / 2, y0, (a[1] + b[1]) / 2, dx / l, dz / l, l, largura, altura, peca);
	}

	/** A correção da meia-esquadria (px) na dobra: quanto a ponta do trilho anda além do ponto reto, 12·tan(δ/2). */
	public static double correcaoDaEsquadria(int forma) {
		List<Pedaco> e = eixo(forma);
		if (e.size() < 2) {
			return 0;
		}
		double[] m = esquadria(e.get(0), e.get(1), MEIA_BITOLA);
		Pedaco a = e.get(0);
		return Math.hypot(m[0] - (a.ex() - MEIA_BITOLA * a.uz()), m[1] - (a.ez() + MEIA_BITOLA * a.ux()));
	}

	/**
	 * As caixas do TRILHO_NA_PASSAGEM: o piso da rodovia (o bloco cheio, ou a laje com 'metade'), os boletos embutidos
	 * 0,1 px acima dele e o sulco escuro do lado de dentro de cada um, na geometria da forma (a mesma bitola).
	 */
	public static List<Caixa> daPassagem(int forma, boolean metade) {
		double h = metade ? 8 : 16;
		List<Caixa> s = new ArrayList<>();
		s.add(new Caixa(8, 0, 8, 1, 0, 16, 16, h, Peca.PISO));
		List<Pedaco> eixo = eixo(forma);
		trilhos(s, eixo, h + ACIMA_DO_PISO - 1, 1, TRILHO_LARGO, MEIA_BITOLA, Peca.TRILHO_EMBUTIDO, Variante.NORMAL);
		trilhos(s, eixo, h + ACIMA_DO_PISO / 2 - 1, 1, SULCO_LARGO, MEIA_BITOLA - (TRILHO_LARGO + SULCO_LARGO) / 2, Peca.SULCO, Variante.NORMAL);
		return s;
	}

	/** O vetor unitário (x, z) do rumo r do para-choque (0 a 7, de 45 em 45 graus a partir de +x, girando para +z). */
	public static double[] rumoDoParaChoque(int rumo) {
		double a = Math.toRadians(45 * rumo);
		double x = Math.abs(Math.cos(a)) < 1e-9 ? 0 : Math.cos(a), z = Math.abs(Math.sin(a)) < 1e-9 ? 0 : Math.sin(a);
		return new double[] {x, z};
	}

	/**
	 * As caixas do PARA_CHOQUE de rumo r: a via chega de −u e acaba no bloco. Os dormentes e os trilhos do passo (os
	 * trilhos até o meio dos postes), os dois postes sobre os trilhos e a viga atravessada na frente deles, na altura do
	 * engate (acima do boleto). 'u' aponta para onde o trem pararia.
	 */
	public static List<Caixa> doParaChoque(int rumo, int nivel) {
		double[] u = rumoDoParaChoque(rumo);
		int direcao = FormasDoTrilho.direcao((int) Math.round(u[0] * 2), (int) Math.round(u[1] * 2));
		double h = meioPasso(direcao), base = CAMADA * nivel;
		double nx = -u[1], nz = u[0];
		List<Caixa> s = new ArrayList<>();
		if (nivel > 0) {
			s.add(new Caixa(8, 0, 8, 1, 0, 16, 16, base, Peca.LASTRO));
		}
		Pedaco p = new Pedaco(8 - h * u[0], 8 - h * u[1], 8 + h * u[0], 8 + h * u[1], 2 * h, dormentesPorPasso(direcao), 0, 1);
		dormentes(s, List.of(p), base, Variante.NORMAL);
		double topo = base + DORMENTE_ALTO;
		// o poste vai de 2 a 6 px ao longo de u (o meio em c, logo atrás da viga); o trilho acaba no MEIO dele: a ponta do
		// trilho no fundo do poste (u = 6) brigava com a face de trás dele (⛑ 07/10/2026, a revisão da rodada 1b)
		double c = POSTE_LADO / 2 + POSTE_LADO / 2;
		double fim = c;
		for (int lado = -1; lado <= 1; lado += 2) {
			double o = lado * MEIA_BITOLA;
			double[] a = {8 - h * u[0] + o * nx, 8 - h * u[1] + o * nz}, b = {8 + fim * u[0] + o * nx, 8 + fim * u[1] + o * nz};
			s.add(entre(a, b, topo, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO));
			s.add(new Caixa(8 + c * u[0] + o * nx, topo, 8 + c * u[1] + o * nz, u[0], u[1], POSTE_LADO, POSTE_LADO, POSTE_ALTO, Peca.POSTE));
		}
		s.add(new Caixa(8, topo + POSTE_ALTO - VIGA_ALTA, 8, nx, nz, 2 * MEIO_DORMENTE, POSTE_LADO, VIGA_ALTA, Peca.VIGA));
		return s;
	}

	/**
	 * As caixas do TRILHO_SOLTO, no referencial dele (ao longo de +x; o rumo vai no giro do modelo inteiro,
	 * {@link #rumoDoTrilhoSolto}): deitado no chão, ou erguido (encostado), com a ponta de trás no chão e a da frente a
	 * 10,7 px de altura, o meio da projeção no meio do bloco.
	 */
	public static List<Caixa> doTrilhoSolto(boolean erguido) {
		if (!erguido) {
			return List.of(new Caixa(8, 0, 8, 1, 0, TRILHO_SOLTO, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO));
		}
		double projecao = TRILHO_SOLTO * Math.cos(Math.toRadians(INCLINACAO_DO_ERGUIDO));
		double inicio = 8 - projecao / 2;
		return List.of(new Caixa(inicio + TRILHO_SOLTO / 2, 0, 8, 1, 0, TRILHO_SOLTO, TRILHO_LARGO, TRILHO_ALTO, Peca.TRILHO, INCLINACAO_DO_ERGUIDO));
	}

	/**
	 * O giro (graus, a convenção de {@link #anguloDoJogo}) do trilho solto de rumo k (0 a 15): k·22,5° a partir de +x,
	 * girando para +z, na volta inteira. O +x do modelo (a ponta levantada do erguido) vai para (cos, sen) desse ângulo.
	 */
	public static float rumoDoTrilhoSolto(int rumo) {
		double a = Math.toRadians(22.5 * rumo);
		return anguloDoJogo(Math.cos(a), Math.sin(a));
	}

	/**
	 * A UV (u0, v0, u1, v1, em texels de 0 a 16) da face 'lado' da caixa, ou null quando a face não é desenhada (as de
	 * baixo do que está apoiado, as laterais do boleto embutido). Cada peça lê a sua faixa da textura (lab/gera_texturas.py,
	 * "a ferrovia"): o dormente, linhas 0-3 o topo, 4 o lado, 6-9 o topo podre, 10 o lado podre; o trilho, linhas 0-1 o
	 * boleto, 2-3 a alma, 4-5 a ponta; o para-choque, a viga listrada em cima à esquerda e o poste na direita.
	 */
	public static float[] uv(Caixa c, Lado lado) {
		float comprido = (float) Math.min(16, c.comprimento());
		float alto = (float) Math.min(16, c.altura());
		return switch (c.peca()) {
			case LASTRO, PISO -> switch (lado) {
				case CIMA, BAIXO -> new float[] {0, 0, 16, 16};
				default -> new float[] {0, 16 - alto, 16, 16};
			};
			case DORMENTE -> switch (lado) {
				case CIMA -> new float[] {0, 0, 16, 4};
				case NORTE, SUL -> new float[] {0, 4, 16, 5};
				case OESTE, LESTE -> new float[] {0, 4, 4, 5};
				case BAIXO -> null;
			};
			case DORMENTE_PODRE -> switch (lado) {
				case CIMA -> new float[] {0, 6, 16, 10};
				case NORTE, SUL -> new float[] {0, 10, 16, 11};
				case OESTE, LESTE -> new float[] {0, 10, 4, 11};
				case BAIXO -> null;
			};
			case TRILHO -> switch (lado) {
				case CIMA -> new float[] {0, 0, comprido, 2};
				case NORTE, SUL -> new float[] {0, 2, comprido, 4};
				case OESTE, LESTE -> new float[] {0, 4, 2, 6};
				case BAIXO -> c.inclinacao() != 0 ? new float[] {0, 2, comprido, 4} : null;
			};
			case TALA -> switch (lado) {
				case CIMA -> new float[] {0, 2, 6, 2.5F};
				case NORTE, SUL -> new float[] {0, 2, 6, 3.5F};
				case OESTE, LESTE -> new float[] {0, 2, 0.5F, 3.5F};
				case BAIXO -> null;
			};
			case TRILHO_EMBUTIDO -> lado == Lado.CIMA ? new float[] {0, 0, comprido, 2} : null;
			case SULCO -> lado == Lado.CIMA ? new float[] {0, 2, comprido, 3} : null;
			case POSTE -> switch (lado) {
				case CIMA -> new float[] {12, 12, 16, 16};
				case BAIXO -> null;
				default -> new float[] {12, 0, 16, 12};
			};
			case VIGA -> switch (lado) {
				case NORTE, SUL -> new float[] {0, 0, 12, 6};
				case CIMA, BAIXO -> new float[] {0, 6, 12, 10};
				case OESTE, LESTE -> new float[] {0, 10, 4, 16};
			};
		};
	}

	/** A face fica no contorno do bloco (o lastro e o piso alinhados): o cliente a esconde quando o vizinho a cobre. */
	public static boolean colada(Caixa c, Lado lado) {
		if (!c.alinhada() || (c.peca() != Peca.LASTRO && c.peca() != Peca.PISO)) {
			return false;
		}
		double x0 = c.cx() - c.comprimento() / 2, x1 = c.cx() + c.comprimento() / 2;
		double z0 = c.cz() - c.largura() / 2, z1 = c.cz() + c.largura() / 2;
		return switch (lado) {
			case BAIXO -> c.y0() == 0;
			case CIMA -> c.y0() + c.altura() == 16;
			case NORTE -> z0 == 0;
			case SUL -> z1 == 16;
			case OESTE -> x0 == 0;
			case LESTE -> x1 == 16;
		};
	}

	/** Quantas faces a caixa desenha (os quads do modelo assado). */
	public static int faces(Caixa c) {
		int n = 0;
		for (Lado l : Lado.values()) {
			if (uv(c, l) != null) {
				n++;
			}
		}
		return n;
	}
}
