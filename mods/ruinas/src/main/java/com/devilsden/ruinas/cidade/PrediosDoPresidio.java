package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;

/**
 * O PRESÍDIO da metrópole (M4A3, 15/10/2026; o pedido do dono de 08/10/2026: "Prisões e presídios: incluir o ônibus dos presidiários e
 * mais presença nas ruas da polícia"; o desenho é proposta do agente). Um quarteirão inteiro do anel de fora (PlantaDaMetropole), desenhado
 * de frente para o norte (a rua, z = 0), como todos:
 *
 * - o ADRO de concreto (z 0 a 2) com o MASTRO; a MURALHA de concreto (6 a 8 blocos) a partir de z = FRENTE, com a CONCERTINA por cima;
 *   no SEMIABERTO (25%), o alambrado de 4 com a concertina no lugar da muralha;
 * - a PORTARIA no meio da fachada: a ECLUSA (dois portões de aço com o vão coberto entre eles), a ADMINISTRAÇÃO de 2 andares à esquerda
 *   (encostada na muralha, por dentro, com a escada) e a SALA DA REVISTA à direita, as duas com a porta para a eclusa;
 * - o PÁTIO DOS VEÍCULOS (o asfalto de PATIO_Z0 a PATIO_Z1, livre de peças: o mod Carros põe ali o ônibus de presos e as viaturas);
 * - o MURO DE DENTRO com o portão, a calçada e, atrás, os PAVILHÕES (1 ou 2, de 2 ou 3 andares): o corredor no meio, as celas de 3 x 3
 *   dos dois lados com a frente de grade e a porta de grade (fechada ou ARROMBADA), a janelinha gradeada no alto, a escada no fundo do
 *   corredor; com dois, às vezes o CORREDOR COBERTO na calçada, de uma porta à outra;
 * - o PÁTIO DO BANHO DE SOL ao lado (ou entre) os pavilhões: a quadra, o alambrado alto e a concertina;
 * - as GUARITAS (2 a 4) nos cantos: a torre de concreto sobre a muralha, a cabine de grade e vidro e o HOLOFOTE apagado no teto;
 * - o ESTRAGO próprio (além do de todo prédio, Arquiteto.estragar): o ROMBO da fuga na muralha (1 ou 2, em 40%), uma guarita caída (30%)
 *   e as portas das celas arrombadas (de 10% a 40%, pelo estado).
 * Sem gente, sem palavra, sem letreiro. Todos os números são proposta do agente.
 */
public final class PrediosDoPresidio {
	static final int A = Predio.ALTURA_DO_ANDAR;
	/** A linha da muralha da frente (o z do desenho); antes dela, o adro. */
	public static final int FRENTE = 3;
	/** O pátio dos veículos, no desenho: de z PATIO_Z0 a PATIO_Z1, de x 2 a w - 3. */
	public static final int PATIO_Z0 = 11;
	public static final int PATIO_Z1 = 18;
	/** O muro entre o pátio dos veículos e os pavilhões. */
	static final int MURO_DE_DENTRO = 19;
	/** O começo da área dos pavilhões (depois da calçada de 2). */
	static final int PAVILHOES_Z0 = 22;
	/** A largura de um pavilhão: a parede, as celas, a grade, o corredor de 3, a grade, as celas e a parede. */
	static final int LARGURA_DO_PAVILHAO = 13;
	/** O lote menor de cada lado (no desenho: a fachada e o fundo) que cabe o presídio. */
	public static final int MINIMO_LARGURA = 30;
	public static final int MINIMO_FUNDO = 34;
	/** A guarita: o quadrado no canto. */
	static final int GUARITA = 3;

	private PrediosDoPresidio() {
	}

	/** O desenho cabe no lote de fachada w e fundo d? */
	public static boolean cabe(int w, int d) {
		return w >= MINIMO_LARGURA && d >= MINIMO_FUNDO;
	}

	static Desenho desenhar(int w, int d, int andares, double estado, long semente, SplittableRandom r) {
		boolean semiaberto = r.nextDouble() < 0.25;
		int h = semiaberto ? 4 : 6 + r.nextInt(3);
		int pavimentos = Math.max(2, Math.min(3, andares));
		Volume v = new Volume(w, Math.max(h + 8, pavimentos * A + 6), d);
		Arquiteto.quintal(v, w, d);
		int m = w / 2;
		// o adro na frente da muralha
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < FRENTE; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// as guaritas: quantas e quais cantos (os do fundo primeiro)
		int quantas = 2 + r.nextInt(3);
		boolean[] guarita = new boolean[4];
		int[][] cantos = {{0, d - GUARITA}, {w - GUARITA, d - GUARITA}, {0, FRENTE}, {w - GUARITA, FRENTE}};
		for (int k = 0; k < quantas; k++) {
			guarita[k] = true;
		}
		// 1. a muralha (ou o alambrado do semiaberto) com a concertina
		for (int x = 0; x < w; x++) {
			for (int z = FRENTE; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == FRENTE || z == d - 1;
				if (!borda) {
					continue;
				}
				boolean emX = z == FRENTE || z == d - 1;
				int rumo = emX ? 1 : 0;
				if (semiaberto) {
					boolean poste = (emX ? x : z - FRENTE) % 5 == 0 || (x == 0 || x == w - 1) && (z == FRENTE || z == d - 1);
					v.por(x, 1, z, Peca.BASE);
					for (int y = 2; y <= h; y++) {
						v.por(x, y, z, poste ? Peca.POSTE : Peca.ALAMBRADO, rumo);
					}
				} else {
					for (int y = 1; y <= h; y++) {
						v.por(x, y, z, Peca.CONCRETO);
					}
				}
				v.por(x, h + 1, z, Peca.CONCERTINA, rumo);
			}
		}
		// 2. a portaria: o portão de fora, a eclusa coberta e o portão de dentro
		int z2 = FRENTE + 7;
		for (int x = m - 2; x <= m + 1; x++) {
			for (int y = 1; y <= Math.min(4, h); y++) {
				v.por(x, y, FRENTE, Peca.AR);
			}
			v.por(x, h + 1, FRENTE, semiaberto ? Peca.AR : Peca.CONCERTINA, 1);
			for (int z = FRENTE; z <= z2; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				v.por(x, 5, z, Peca.LAJE);
			}
		}
		Estabelecimentos.portaDeAco(v, m - 2, m + 1, FRENTE, 4, true, r);
		Estabelecimentos.portaDeAco(v, m - 2, m + 1, z2, 4, true, r);
		for (int z = FRENTE + 1; z < z2; z++) {
			for (int y = 1; y <= 4; y++) {
				v.por(m - 3, y, z, Peca.PAREDE);
				v.por(m + 2, y, z, Peca.PAREDE);
			}
		}
		for (int z = FRENTE; z <= z2; z++) {
			v.por(m - 3, 5, z, Peca.PAREDE);
			v.por(m + 2, 5, z, Peca.PAREDE);
		}
		v.por(m - 3, 1, z2, Peca.PILAR);
		v.por(m + 2, 1, z2, Peca.PILAR);
		for (int y = 2; y <= 4; y++) {
			v.por(m - 3, y, z2, Peca.PILAR);
			v.por(m + 2, y, z2, Peca.PILAR);
		}
		int portaZ = FRENTE + 4;
		// 3. a administração, à esquerda da eclusa: 2 andares, as janelas gradeadas no térreo, a escada
		int ax0 = guarita[2] ? GUARITA : 1;
		int ax1 = m - 4;
		int az0 = FRENTE + 1;
		int az1 = z2;
		if (ax1 - ax0 >= 5) {
			Arquiteto.corpo(v, ax0, az0, ax1, az1, 2 * A, true);
			Arquiteto.laje(v, ax0, az0, ax1, az1, A, null);
			Arquiteto.lajeComMureta(v, ax0, az0, ax1, az1, 2 * A, r);
			for (int x = ax0 + 2; x < ax1 - 1; x += 3) {
				for (int y = 2; y <= 3; y++) {
					v.por(x, y, az1, Peca.GRADE_X);
					v.por(x, A + y, az1, Arquiteto.vidro(r, true, estado));
				}
			}
			for (int x = ax0; x <= ax1; x++) {
				v.por(x, A, az1, Peca.PAINEL_AZUL);
			}
			for (int y = 1; y <= 2; y++) {
				v.por(ax1, y, portaZ, Peca.AR);
				v.por(m - 3, y, portaZ, Peca.AR);
				v.por((ax0 + ax1) / 2, y, az1, Peca.AR);
			}
			Arquiteto.escadaria(v, ax0 + 1, az0 + 1, 0, 1, 1, 0, 1);
		}
		// 4. a sala da revista, à direita: 1 andar, a porta para a eclusa e a do pátio
		int sx0 = m + 3;
		int sx1 = Math.min(guarita[3] ? w - GUARITA - 1 : w - 2, m + 9);
		if (sx1 - sx0 >= 4) {
			Arquiteto.corpo(v, sx0, az0, sx1, az1, A, true);
			Arquiteto.lajeComMureta(v, sx0, az0, sx1, az1, A, r);
			for (int y = 1; y <= 2; y++) {
				v.por(sx0, y, portaZ, Peca.AR);
				v.por(m + 2, y, portaZ, Peca.AR);
				v.por((sx0 + sx1) / 2, y, az1, Peca.AR);
			}
			for (int x = sx0 + 2; x < sx1; x += 3) {
				v.por(x, 3, az1, Peca.GRADE_X);
			}
		}
		// o mastro no adro, à direita do portão
		Estabelecimentos.mastro(v, Math.min(w - 2, m + 4), 1, 9, Estabelecimentos.L, r);
		// 5. o pátio dos veículos: o asfalto, livre
		for (int x = 1; x <= w - 2; x++) {
			for (int z = z2 + 1; z <= PATIO_Z1; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.05 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// 6. o muro de dentro com o portão
		for (int x = 1; x <= w - 2; x++) {
			for (int y = 1; y <= 4; y++) {
				v.por(x, y, MURO_DE_DENTRO, Peca.CONCRETO);
			}
			v.por(x, 5, MURO_DE_DENTRO, Peca.CONCERTINA, 1);
		}
		for (int x = m - 1; x <= m + 1; x++) {
			v.por(x, 5, MURO_DE_DENTRO, Peca.AR);
		}
		Estabelecimentos.portaDeAco(v, m - 1, m + 1, MURO_DE_DENTRO, 3, true, r);
		v.por(m - 1, 4, MURO_DE_DENTRO, Peca.CONCRETO);
		// a calçada de dentro
		for (int x = 1; x <= w - 2; x++) {
			for (int z = MURO_DE_DENTRO + 1; z < PAVILHOES_Z0; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		// 7. os pavilhões e o pátio do banho de sol
		int zb0 = PAVILHOES_Z0;
		int zb1 = d - 2;
		double arrombadas = 0.1 + 0.3 * (1 - estado);
		boolean dois = w - 2 >= 2 * LARGURA_DO_PAVILHAO + 8;
		int pa = 1;
		int pb = w - 1 - LARGURA_DO_PAVILHAO;
		int px0;
		int px1;
		if (dois) {
			pavilhao(v, pa, zb0, zb1, pavimentos, arrombadas, r);
			pavilhao(v, pb, zb0, zb1, pavimentos, arrombadas, r);
			px0 = pa + LARGURA_DO_PAVILHAO + 1;
			px1 = pb - 2;
			if (r.nextBoolean()) {
				corredorCoberto(v, pa + 6, pb + 6);
			}
		} else {
			boolean esquerda = r.nextBoolean();
			int p = esquerda ? pa : pb;
			pavilhao(v, p, zb0, zb1, pavimentos, arrombadas, r);
			px0 = esquerda ? pa + LARGURA_DO_PAVILHAO + 1 : 2;
			px1 = esquerda ? w - 3 : pb - 2;
		}
		patioDoSol(v, px0, zb0, px1, zb1 - 1, r);
		// 8. as guaritas (as torres sobre a muralha)
		int caida = r.nextDouble() < 0.3 ? r.nextInt(quantas) : -1;
		for (int k = 0; k < 4; k++) {
			if (guarita[k]) {
				int rumo = k < 2 ? (r.nextBoolean() ? Estabelecimentos.S : k == 0 ? Estabelecimentos.O : Estabelecimentos.L)
						: (r.nextBoolean() ? Estabelecimentos.N : k == 2 ? Estabelecimentos.O : Estabelecimentos.L);
				guarita(v, cantos[k][0], cantos[k][1], h, rumo, k == caida, r);
			}
		}
		// 9. o rombo da fuga na muralha (40%): 1 ou 2, no fundo ou nos lados de trás, com o entulho
		if (r.nextDouble() < 0.4) {
			int rombos = 1 + (r.nextDouble() < 0.35 ? 1 : 0);
			for (int k = 0; k < rombos; k++) {
				rombo(v, w, d, h, r);
			}
		}
		return new Desenho(v, true);
	}

	/** O pavilhão de x0 a x0 + 12, de z0 a z1: as celas dos dois lados do corredor, a escada no fundo, as portas nas pontas. */
	static void pavilhao(Volume v, int x0, int z0, int z1, int andares, double arrombadas, SplittableRandom r) {
		int x1 = x0 + LARGURA_DO_PAVILHAO - 1;
		int topo = andares * A;
		Arquiteto.corpo(v, x0, z0, x1, z1, topo, true);
		for (int k = 1; k < andares; k++) {
			Arquiteto.laje(v, x0, z0, x1, z1, k * A, null);
		}
		Arquiteto.lajeComMureta(v, x0, z0, x1, z1, topo, r);
		// a última divisória antes da escada (o fundo: os 4 blocos dela ficam livres)
		int fim = z0;
		while (fim + 4 <= z1 - 5) {
			fim += 4;
		}
		for (int f = 0; f < andares; f++) {
			int base = f * A;
			for (int[] lado : new int[][] {{x0 + 1, x0 + 3, x0 + 4, x0}, {x0 + 9, x0 + 11, x0 + 8, x1}}) {
				int c0 = lado[0];
				int c1 = lado[1];
				int grade = lado[2];
				int fora = lado[3];
				for (int z = z0 + 1; z <= fim; z++) {
					boolean divisoria = (z - z0) % 4 == 0;
					for (int y = base + 1; y <= base + 3; y++) {
						if (divisoria) {
							for (int x = c0; x <= c1; x++) {
								v.por(x, y, z, Peca.PAREDE);
							}
							v.por(grade, y, z, Peca.PAREDE);
						} else {
							v.por(grade, y, z, Peca.GRADE_Z);
						}
					}
				}
				for (int z = z0 + 2; z < fim; z += 4) {
					// a porta da cela (no meio da frente de grade): fechada (a grade) ou arrombada (o vão)
					boolean arrombada = r.nextDouble() < arrombadas;
					for (int y = base + 1; y <= base + 2; y++) {
						v.por(grade, y, z, arrombada ? Peca.AR : Peca.GRADE_Z);
					}
					// a janelinha gradeada no alto da parede de fora
					v.por(fora, base + 3, z, Peca.GRADE_Z);
				}
			}
		}
		// as portas das pontas do corredor (na frente, para a calçada; no fundo, ao lado da escada)
		for (int y = 1; y <= 2; y++) {
			v.por(x0 + 6, y, z0, Peca.AR);
			v.por(x0 + 7, y, z1, Peca.AR);
		}
		if (andares >= 2) {
			Arquiteto.escadaria(v, x0 + 5, z1 - 4, 0, 1, 1, 0, andares - 1);
		}
	}

	/** O corredor coberto na calçada de dentro, de uma porta de pavilhão à outra: os pilares e a laje. */
	static void corredorCoberto(Volume v, int xa, int xb) {
		for (int x = xa; x <= xb; x++) {
			for (int z = MURO_DE_DENTRO + 1; z < PAVILHOES_Z0; z++) {
				v.porSeVazio(x, 4, z, Peca.LAJE);
			}
			if ((x - xa) % 4 == 0 || x == xb) {
				for (int y = 1; y <= 3; y++) {
					v.porSeVazio(x, y, PAVILHOES_Z0 - 1, Peca.PILAR);
				}
			}
		}
	}

	/** O pátio do banho de sol: a quadra (se cabe), o alambrado alto com a concertina e a abertura na frente. */
	static void patioDoSol(Volume v, int x0, int z0, int x1, int z1, SplittableRandom r) {
		if (x1 - x0 < 4 || z1 - z0 < 4) {
			return;
		}
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
			}
		}
		if (x1 - x0 >= 8 && z1 - z0 >= 8) {
			Estabelecimentos.quadra(v, x0 + 1, z0 + 1, x1 - 1, z1 - 1);
		}
		int meio = (x0 + x1) / 2;
		Estabelecimentos.cercaDeAlambrado(v, x0, z0, x1, z1, 4, meio - 1, meio + 1, r);
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				if (borda && v.em(x, 4, z).solida()) {
					v.por(x, 5, z, Peca.CONCERTINA, z == z0 || z == z1 ? 1 : 0);
				}
			}
		}
	}

	/** A guarita no canto (x0, z0) (o quadrado de GUARITA): a torre maciça até a muralha, a cabine e o holofote; caída, o toco e o entulho. */
	static void guarita(Volume v, int x0, int z0, int h, int rumo, boolean caida, SplittableRandom r) {
		int x1 = x0 + GUARITA - 1;
		int z1 = z0 + GUARITA - 1;
		int alto = caida ? Math.max(3, h - 2 - r.nextInt(2)) : h + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				for (int y = 1; y <= alto; y++) {
					v.por(x, y, z, Peca.CONCRETO);
				}
				for (int y = alto + 1; y <= h + 6; y++) {
					v.por(x, y, z, Peca.AR);
				}
			}
		}
		if (caida) {
			// o que caiu: o entulho em volta do toco, por dentro do lote
			for (int n = 0; n < 10; n++) {
				int x = x0 - 2 + r.nextInt(GUARITA + 4);
				int z = z0 - 2 + r.nextInt(GUARITA + 4);
				if (v.dentro(x, 1, z) && !v.em(x, 1, z).solida() && v.em(x, 0, z).solida()) {
					v.por(x, 1, z, r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
			return;
		}
		// a cabine: os pilares nos cantos, o peitoril, a grade e o vidro; o teto e o holofote apagado
		int piso = h + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean canto = (x == x0 || x == x1) && (z == z0 || z == z1);
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				boolean emX = z == z0 || z == z1;
				for (int y = piso + 1; y <= piso + 3; y++) {
					if (canto) {
						v.por(x, y, z, Peca.PILAR);
					} else if (borda) {
						v.por(x, y, z, y == piso + 1 ? Peca.PAREDE : y == piso + 2 ? (emX ? Peca.GRADE_X : Peca.GRADE_Z)
								: Arquiteto.vidro(r, emX, 0.5));
					} else {
						v.por(x, y, z, Peca.AR);
					}
				}
				v.por(x, piso + 4, z, Peca.LAJE);
			}
		}
		v.por(x0 + 1, piso + 5, z0 + 1, Peca.HOLOFOTE, rumo);
	}

	/** O rombo da fuga: um pedaço da muralha (de 3 a 5) derrubado até o chão, no fundo ou nos lados de trás, e o entulho dele. */
	static void rombo(Volume v, int w, int d, int h, SplittableRandom r) {
		int lado = r.nextInt(3);
		int largura = 3 + r.nextInt(3);
		int inicio;
		if (lado == 0) {
			inicio = GUARITA + 1 + r.nextInt(Math.max(1, w - 2 * GUARITA - 2 - largura));
		} else {
			inicio = PAVILHOES_Z0 + r.nextInt(Math.max(1, d - GUARITA - 1 - largura - PAVILHOES_Z0));
		}
		for (int k = 0; k < largura; k++) {
			int x = lado == 0 ? inicio + k : lado == 1 ? 0 : w - 1;
			int z = lado == 0 ? d - 1 : inicio + k;
			int resto = k == 0 || k == largura - 1 ? 1 + r.nextInt(3) : 0;
			for (int y = 1 + resto; y <= h + 1; y++) {
				v.por(x, y, z, Peca.AR);
			}
			// o entulho para dentro do lote, junto do rombo
			int dx = lado == 1 ? 1 : lado == 2 ? -1 : 0;
			int dz = lado == 0 ? -1 : 0;
			for (int passo = 0; passo <= 1 + r.nextInt(2); passo++) {
				int ex = x + dx * passo;
				int ez = z + dz * passo;
				if (passo == 0 && resto > 0) {
					continue;
				}
				if (!v.em(ex, 1, ez).solida()) {
					v.por(ex, 1, ez, passo == 0 || r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
		}
	}

	/**
	 * O pátio dos veículos do presídio no mundo (para o mod Carros): {x0, z0, x1, z1, eixo}, com o eixo 0 se o pátio é comprido em x (as
	 * frentes norte e sul) e 1 se em z. As colunas são as do asfalto, de x 2 a w - 3 do desenho (uma de folga da muralha).
	 */
	public static int[] patioDosVeiculos(Predio p) {
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int[] a = noMundo(p, 2, PATIO_Z0);
		int[] b = noMundo(p, w - 3, PATIO_Z1);
		return new int[] {Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.max(a[0], b[0]), Math.max(a[1], b[1]), troca ? 1 : 0};
	}

	/** O ponto (x, z) do desenho (de frente para o norte) no mundo, girado como o Volume.girado. */
	public static int[] noMundo(Predio p, int x, int z) {
		int bigW = p.largura();
		int bigD = p.profundidade();
		int lx;
		int lz;
		switch (p.frente()) {
			case LESTE -> {
				lx = bigW - 1 - z;
				lz = x;
			}
			case SUL -> {
				lx = bigW - 1 - x;
				lz = bigD - 1 - z;
			}
			case OESTE -> {
				lx = z;
				lz = bigD - 1 - x;
			}
			default -> {
				lx = x;
				lz = z;
			}
		}
		return new int[] {p.x0() + lx, p.z0() + lz};
	}
}
