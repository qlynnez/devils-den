package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;

/**
 * Os prédios da METRÓPOLE (M3c3, proposta do agente; o roteiro do M3 pediu "prédios altos e
 * quebrados nas metrópoles"):
 * - TORRE: 8 a 24 andares de escritório sobre a estrutura de concreto, com pele de vidro (fumê ou
 *   sujo) ou janelas em fita; às vezes escalonada (o alto mais estreito, com o terraço); o saguão de
 *   vidro com a marquise; no meio, o NÚCLEO de paredes com a escada de todos os andares e o poço do
 *   elevador vazio; pilares por dentro; na laje, a casinha, o ar-condicionado, a antena e, às vezes,
 *   o heliponto;
 * - EDIFÍCIO de apartamentos: 4 a 14 andares, estrutura aparente, janelas em pares, simples ou em
 *   faixa, sacadas com grade (em todas as janelas da frente ou alternadas) ou aparelhos de ar; o
 *   térreo de PILOTIS (só os pilares), de LOJAS (vitrines, portas de aço e toldos) ou com a portaria e
 *   a grade; o núcleo com a escada e o elevador, a parede entre os apartamentos, a caixa d'água;
 * - ESTACIONAMENTO: o asfalto com as fileiras de vagas, os corredores, os postes, a guarita e a cerca;
 * - PARQUE seco: os caminhos de calçada em cruz e em volta, as árvores mortas, os bancos, a fonte sem
 *   água com a estátua quebrada, os postes e a grade.
 * O desenho sai de frente para o norte, como no Arquiteto, que depois gira e estraga.
 */
final class PrediosDaMetropole {
	static final int A = Predio.ALTURA_DO_ANDAR;
	static final int N = Estabelecimentos.N;
	static final int L = Estabelecimentos.L;
	static final int S = Estabelecimentos.S;
	static final int O = Estabelecimentos.O;

	private PrediosDaMetropole() {
	}

	// ------------------------------------------------------------------------------------------ a torre
	static Desenho torre(int w, int d, int andares, double estado, SplittableRandom r) {
		// no quarteirão inteiro (26 ou mais), a torre fica no meio da praça seca
		boolean praca = w >= 26 && d >= 26;
		int frente = praca ? 4 + r.nextInt(4) : d >= 18 ? 2 + r.nextInt(3) : 1;
		int lado = praca ? 3 + r.nextInt(4) : w >= 18 ? 1 + r.nextInt(2) : 0;
		int fundo = praca ? 2 + r.nextInt(3) : d - frente >= 16 ? 1 : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = frente;
		int bz1 = d - 1 - fundo;
		int vao = 4;
		int topo = andares * A;
		boolean escalonada = andares >= 12 && bx1 - bx0 >= 14 && bz1 - bz0 >= 14 && r.nextDouble() < 0.4;
		int degrau = escalonada ? (int) (andares * (0.55 + 0.15 * r.nextDouble())) : andares;
		boolean pele = r.nextDouble() < 0.6;
		boolean fume = r.nextDouble() < 0.65;
		Volume v = new Volume(w, topo + 14, d);
		Arquiteto.quintal(v, w, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean fora = x < bx0 || x > bx1 || z < bz0 || z > bz1;
				if (fora && (z < bz0 || praca)) {
					v.por(x, 0, z, r.nextDouble() < 0.9 ? Peca.CALCADA : Peca.CHAO);
				}
			}
		}
		if (praca) {
			// os canteiros da praça seca, com a árvore morta
			for (int k = 0; k < 4 + r.nextInt(4); k++) {
				int x = r.nextInt(w);
				int z = r.nextInt(d);
				boolean longe = x < bx0 - 1 || x > bx1 + 1 || z < bz0 - 1 || z > bz1 + 1;
				if (longe && x > 0 && z > 0 && x < w - 1 && z < d - 1) {
					v.por(x, 0, z, Peca.CHAO);
					for (int y = 1; y <= 2 + r.nextInt(3); y++) {
						v.por(x, y, z, Peca.TRONCO);
					}
				}
			}
		}
		// o corpo de baixo e, na escalonada, o de cima, mais estreito, com o terraço em volta
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, degrau * A, false);
		estrutura(v, bx0, bz0, bx1, bz1, 1, degrau * A, vao);
		for (int k = 1; k <= degrau; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		fachada(v, r, bx0, bz0, bx1, bz1, 0, degrau, vao, pele, fume, estado);
		int ux0 = bx0;
		int ux1 = bx1;
		int uz0 = bz0;
		int uz1 = bz1;
		if (escalonada) {
			ux0 = bx0 + 2;
			ux1 = bx1 - 2;
			uz0 = bz0 + 2;
			uz1 = bz1 - 2;
			int base = degrau * A;
			for (int x = ux0; x <= ux1; x++) {
				for (int z = uz0; z <= uz1; z++) {
					boolean borda = x == ux0 || x == ux1 || z == uz0 || z == uz1;
					boolean canto = (x == ux0 || x == ux1) && (z == uz0 || z == uz1);
					for (int y = base + 1; y <= topo; y++) {
						v.por(x, y, z, !borda ? Peca.AR : canto ? Peca.PILAR : Peca.PAREDE);
					}
				}
			}
			estrutura(v, ux0, uz0, ux1, uz1, base + 1, topo, vao);
			for (int k = degrau + 1; k <= andares; k++) {
				Arquiteto.laje(v, ux0, uz0, ux1, uz1, k * A, new int[] {vao});
			}
			fachada(v, r, ux0, uz0, ux1, uz1, degrau, andares, vao, pele, fume, estado);
			// a mureta do terraço, na borda do corpo de baixo
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0; z <= bz1; z++) {
					boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
					if (borda && r.nextDouble() > 0.12) {
						v.porSeVazio(x, base + 1, z, Peca.PAREDE);
					}
				}
			}
		}
		// os pilares de dentro (a cada vão, menos no núcleo)
		int meioX = (bx0 + bx1) / 2;
		int meioZ = (bz0 + bz1) / 2;
		int nx = meioX - 2;
		int nz = meioZ - 2;
		int[] nucleo = {nx - 1, nz - 1, nx + 4, nz + 4};
		for (int x = bx0 + vao; x < bx1; x += vao) {
			for (int z = bz0 + vao; z < bz1; z += vao) {
				if (Arquiteto.dentroDe(nucleo, x, z)) {
					continue;
				}
				for (int y = 1; y <= topo; y++) {
					boolean dentroDoCorpo = y <= degrau * A || x > ux0 && x < ux1 && z > uz0 && z < uz1;
					if (dentroDoCorpo && y % A != 0) {
						v.por(x, y, z, Peca.PILAR);
					}
				}
			}
		}
		// o saguão: a frente de vidro, a porta larga no meio e a marquise
		for (int x = bx0 + 1; x < bx1; x++) {
			if (Arquiteto.linha(x, bx0, bx1, vao) && Math.abs(x - meioX) > 2) {
				continue;
			}
			for (int y = 1; y <= 3; y++) {
				if (Math.abs(x - meioX) <= 1 && y <= 2) {
					v.por(x, y, bz0, Peca.AR);
				} else {
					Estabelecimentos.vidraca(v, x, y, bz0, true, fume, estado, r);
				}
			}
		}
		if (bz0 >= 2) {
			for (int x = meioX - 3; x <= meioX + 3; x++) {
				for (int z = bz0 - 2; z < bz0; z++) {
					v.por(x, 4, z, z == bz0 - 2 ? Peca.CONCRETO : Peca.LAJE);
				}
			}
		}
		// a laje: a mureta (antes da escada, que abre o alto), o núcleo, a escada e a casinha
		Arquiteto.lajeComMureta(v, ux0, uz0, ux1, uz1, topo, r);
		nucleo(v, nx, nz, andares, topo);
		int[] escada = {nx, nz + 3, 0, -1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = Arquiteto.casinha(v, escada, andares, topo);
		// o que fica na laje: o ar-condicionado, a antena e, às vezes, o heliponto
		for (int k = 0; k < 3 + r.nextInt(5); k++) {
			int x = ux0 + 2 + r.nextInt(Math.max(1, ux1 - ux0 - 3));
			int z = uz0 + 1 + r.nextInt(Math.max(1, uz1 - uz0 - 2));
			if (!Arquiteto.dentroDe(casinha, x, z)) {
				v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
			}
		}
		if (r.nextDouble() < 0.7 && !Arquiteto.dentroDe(casinha, ux1 - 1, uz1 - 1)) {
			int alto = 4 + r.nextInt(7);
			for (int y = topo + 1; y <= topo + alto; y++) {
				v.por(ux1 - 1, y, uz1 - 1, y < topo + alto - 1 ? Peca.POSTE : Peca.VERGALHAO);
			}
		}
		if (r.nextDouble() < 0.3 && ux1 - ux0 >= 14 && uz1 - uz0 >= 10) {
			heliponto(v, ux1 - 4, uz0 + 4, topo, casinha);
		}
		return new Desenho(v, true);
	}

	/**
	 * O núcleo: as paredes em volta da escada (as raias nx e nx + 1, de nz a nz + 3) e do poço do
	 * elevador (nx + 2 e nx + 3, de nz + 2 a nz + 3), do térreo até a laje. Em cada andar, as portas da
	 * escada na frente e no fundo e a porta do elevador do lado; o poço fica vazio de cima a baixo.
	 */
	private static void nucleo(Volume v, int nx, int nz, int andares, int topo) {
		int x0 = nx - 1;
		int x1 = nx + 4;
		int z0 = nz - 1;
		int z1 = nz + 4;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				for (int y = 1; y < topo; y++) {
					if (borda) {
						v.por(x, y, z, Peca.PAREDE);
					}
				}
			}
		}
		// o poço do elevador, vazio de cima a baixo (com a parede entre ele e a escada)
		for (int y = 1; y <= topo; y++) {
			for (int x = nx + 2; x <= nx + 3; x++) {
				for (int z = nz + 2; z <= nz + 3; z++) {
					v.por(x, y, z, Peca.AR);
				}
				v.por(x, y, nz + 1, y < topo ? Peca.PAREDE : v.em(x, y, nz + 1));
			}
		}
		for (int k = 0; k < andares; k++) {
			int y0 = k * A + 1;
			for (int y = y0; y <= y0 + 1; y++) {
				v.por(nx, y, z0, Peca.AR);
				v.por(nx + 1, y, z0, Peca.AR);
				v.por(nx, y, z1, Peca.AR);
				v.por(nx + 1, y, z1, Peca.AR);
				v.por(x1, y, nz + 2, Peca.AR);
			}
		}
	}

	/** Os pilares da fachada (a cada 'vao') e as faixas de concreto na altura das lajes, de y0 a y1. */
	private static void estrutura(Volume v, int bx0, int bz0, int bx1, int bz1, int y0, int y1, int vao) {
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				if (x != bx0 && x != bx1 && z != bz0 && z != bz1) {
					continue;
				}
				boolean pilar = Arquiteto.linha(x, bx0, bx1, vao) && Arquiteto.linha(z, bz0, bz1, vao);
				for (int y = y0; y <= y1; y++) {
					if (pilar) {
						v.por(x, y, z, Peca.PILAR);
					} else if (y % A == 0) {
						v.por(x, y, z, Peca.FAIXA);
					}
				}
			}
		}
	}

	/**
	 * A fachada dos andares de k0 a k1 - 1: a pele de vidro (todo o vão entre os pilares e as faixas) ou
	 * as janelas em fita (2 de altura). O térreo da frente fica para o saguão.
	 */
	private static void fachada(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int k0, int k1, int vao, boolean pele,
			boolean fume, double estado) {
		for (int k = k0; k < k1; k++) {
			for (int lado = 0; lado < 4; lado++) {
				if (k == 0 && lado == 0) {
					continue;
				}
				boolean emX = lado < 2;
				int inicio = emX ? bx0 : bz0;
				int fim = emX ? bx1 : bz1;
				for (int c = inicio + 1; c < fim; c++) {
					if (Arquiteto.linha(c, inicio, fim, vao)) {
						continue;
					}
					int x = emX ? c : lado == 2 ? bx0 : bx1;
					int z = emX ? lado == 0 ? bz0 : bz1 : c;
					for (int y = k * A + (pele ? 1 : 2); y <= k * A + 3; y++) {
						Estabelecimentos.vidraca(v, x, y, z, emX, fume, estado, r);
					}
				}
			}
		}
	}

	/** O heliponto pintado na laje: o quadrado amarelo de 7 e o H branco, longe da casinha. */
	private static void heliponto(Volume v, int hx, int hz, int topo, int[] casinha) {
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				int x = hx + dx;
				int z = hz + dz;
				if (Arquiteto.dentroDe(casinha, x, z) || !v.em(x, topo, z).solida() || v.em(x, topo + 1, z).solida()) {
					continue;
				}
				boolean borda = Math.max(Math.abs(dx), Math.abs(dz)) == 3;
				boolean h = Math.abs(dx) == 2 && Math.abs(dz) <= 2 || dz == 0 && Math.abs(dx) <= 1;
				if (borda) {
					v.por(x, topo, z, Peca.PAINEL_AMARELO);
				} else if (h) {
					v.por(x, topo, z, Peca.PAINEL_BRANCO);
				}
			}
		}
	}

	// ------------------------------------------------------------------------------------- o edifício
	static Desenho edificio(int w, int d, int andares, double estado, SplittableRandom r) {
		int frente = d >= 14 ? 2 : 1;
		int lado = w >= 14 ? r.nextInt(2) : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = frente;
		int bz1 = d - 1 - (d >= 15 ? 1 : 0);
		int vao = 3 + r.nextInt(2);
		int topo = andares * A;
		double s = r.nextDouble();
		boolean pilotis = s < 0.3;
		boolean lojas = !pilotis && s < 0.6;
		int sacadas = r.nextInt(3);
		Volume v = new Volume(w, topo + 8, d);
		Arquiteto.quintal(v, w, d);
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		estrutura(v, bx0, bz0, bx1, bz1, 1, topo, vao);
		for (int k = 1; k <= andares; k++) {
			Arquiteto.laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		Arquiteto.janelasEntrePilares(v, r, bx0, bz0, bx1, bz1, andares, vao, r.nextInt(3), estado, true);
		int meio = (bx0 + bx1) / 2;
		// as sacadas na frente: em todas as janelas (0), alternadas (1) ou nenhuma, com o ar-condicionado (2)
		for (int k = 1; k < andares; k++) {
			for (int x0 = bx0; x0 < bx1; x0 += vao) {
				int x1 = Math.min(bx1, x0 + vao);
				boolean temSacada = sacadas == 0 || sacadas == 1 && ((x0 - bx0) / vao + k) % 2 == 0;
				if (temSacada) {
					for (int x = x0 + 1; x < x1; x++) {
						v.por(x, k * A, bz0 - 1, Peca.LAJE);
						v.por(x, k * A + 1, bz0 - 1, Peca.GRADE_X);
						v.por(x, k * A + 1, bz0, Peca.AR);
						v.por(x, k * A + 2, bz0, Peca.AR);
					}
				} else if (r.nextDouble() < 0.35) {
					v.porSeVazio(x0 + 1 + r.nextInt(Math.max(1, x1 - x0 - 1)), k * A + 2, bz0 - 1, Peca.AR_CONDICIONADO);
				}
			}
		}
		// o térreo: pilotis (só os pilares e o hall), lojas (vitrine ou porta de aço, com o toldo) ou a portaria
		if (pilotis) {
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0; z <= bz1; z++) {
					boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
					for (int y = 1; y < A; y++) {
						if (borda && v.em(x, y, z) != Peca.PILAR) {
							v.por(x, y, z, Peca.AR);
						}
					}
					v.por(x, 0, z, Peca.CONCRETO);
				}
			}
		} else if (lojas) {
			Peca toldo = r.nextBoolean() ? Peca.TOLDO_VERMELHO : r.nextBoolean() ? Peca.TOLDO_VERDE : Peca.TOLDO_AZUL;
			for (int x0 = bx0; x0 < bx1; x0 += vao) {
				int x1 = Math.min(bx1, x0 + vao);
				boolean aco = r.nextDouble() < 0.4;
				if (aco) {
					Estabelecimentos.portaDeAco(v, x0 + 1, x1 - 1, bz0, 3, true, r);
				} else {
					for (int x = x0 + 1; x < x1; x++) {
						for (int y = 1; y <= 3; y++) {
							if (x == x0 + 1 && y <= 2) {
								v.por(x, y, bz0, Peca.AR);
							} else {
								Estabelecimentos.vidraca(v, x, y, bz0, true, false, estado, r);
							}
						}
					}
				}
				if (r.nextDouble() < 0.6) {
					for (int x = x0 + 1; x < x1; x++) {
						v.porSeVazio(x, 3, bz0 - 1, toldo, N);
					}
				}
			}
		} else {
			Arquiteto.porta(v, meio, bz0, true);
			for (int x = meio - 1; x <= meio + 2; x++) {
				v.por(x, 3, bz0 - 1, Peca.LAJE);
			}
		}
		// o núcleo com a escada e o elevador, no fundo; a parede entre os apartamentos
		int nx = bx1 - bx0 >= 12 ? bx0 + 2 : meio - 1;
		int nz = bz1 - 5;
		Arquiteto.lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		nucleo(v, nx, nz, andares, topo);
		int[] escada = {nx, nz + 3, 0, -1, 1, 0};
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = Arquiteto.casinha(v, escada, andares, topo);
		if (bx1 - bx0 >= 10) {
			int px = nx + 6 < bx1 - 2 ? nx + 6 : meio;
			for (int k = pilotis ? 1 : 0; k < andares; k++) {
				for (int z = bz0 + 1; z < bz1; z++) {
					for (int y = k * A + 1; y < (k + 1) * A; y++) {
						if (v.em(px, y, z) == Peca.AR) {
							v.por(px, y, z, z == bz0 + 2 && y <= k * A + 2 ? Peca.AR : Peca.PAREDE);
						}
					}
				}
			}
		}
		// a caixa d'água e as antenas
		Arquiteto.caixaDagua(v, bx1 - 3, bz0 + 1, topo, casinha);
		for (int k = 0; k < 1 + r.nextInt(3); k++) {
			int x = bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3));
			int z = bz0 + 1 + r.nextInt(Math.max(1, bz1 - bz0 - 2));
			if (!Arquiteto.dentroDe(casinha, x, z)) {
				for (int y = topo + 1; y <= topo + 2 + r.nextInt(3); y++) {
					v.porSeVazio(x, y, z, Peca.VERGALHAO);
				}
			}
		}
		return new Desenho(v, true);
	}

	// --------------------------------------------------------------------------------- o estacionamento
	static Desenho estacionamento(int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, 8, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.07 ? Peca.CHAO : Peca.ASFALTO);
			}
		}
		// as fileiras de vagas (5 de fundo), com os corredores de 6 entre elas; as faixas a cada 3
		for (int z0 = 2; z0 + 4 < d - 1; z0 += 11) {
			for (int z = z0; z <= z0 + 4; z++) {
				for (int x = 2; x < w - 2; x += 3) {
					if (v.em(x, 0, z) == Peca.ASFALTO && r.nextDouble() < 0.88) {
						v.por(x, 0, z, Peca.VAGA, N);
					}
				}
			}
			// os postes no meio da fileira, a cada 9
			for (int x = 4; x < w - 3; x += 9) {
				if (r.nextDouble() < 0.7) {
					poste(v, x, z0 + 2, r.nextBoolean() ? L : O, r);
				}
			}
		}
		// a cerca: alambrado nos lados e no fundo; na frente, a mureta baixa, com a entrada no meio
		int entrada0 = w / 2 - 3;
		int entrada1 = w / 2 + 3;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				if (!borda || z == 0 && x >= entrada0 && x <= entrada1 || r.nextDouble() < 0.08) {
					continue;
				}
				if (z == 0) {
					v.por(x, 1, z, Peca.BASE);
				} else {
					boolean emX = z == d - 1;
					boolean poste = emX ? x % 5 == 0 : z % 5 == 0;
					for (int y = 1; y <= 2; y++) {
						v.por(x, y, z, poste ? Peca.POSTE : Peca.ALAMBRADO, emX ? L : N);
					}
				}
			}
		}
		// a guarita do lado da entrada
		int gx = entrada1 + 2;
		if (gx + 2 < w - 1) {
			for (int x = gx; x <= gx + 2; x++) {
				for (int z = 1; z <= 3; z++) {
					boolean borda = x == gx || x == gx + 2 || z == 1 || z == 3;
					for (int y = 1; y <= 3; y++) {
						Peca peca = Peca.AR;
						if (borda) {
							boolean janela = y == 2 && (x == gx + 1 || z == 2);
							peca = !janela ? Peca.PAREDE : z == 1 || z == 3 ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_QUEBRADO_Z;
						}
						v.por(x, y, z, peca);
					}
					v.por(x, 4, z, Peca.LAJE);
				}
			}
			v.por(gx, 1, 2, Peca.AR);
			v.por(gx, 2, 2, Peca.AR);
		}
		espalhar(v, Peca.PNEUS, 1 + r.nextInt(3), 1, 1, w - 2, d - 2, r);
		espalhar(v, Peca.TAMBOR, r.nextInt(3), 1, 1, w - 2, d - 2, r);
		espalhar(v, Peca.ENTULHO, 2 + r.nextInt(5), 1, 1, w - 2, d - 2, r);
		return new Desenho(v, false);
	}

	// ------------------------------------------------------------------------------------- o parque
	static Desenho parque(int w, int d, SplittableRandom r) {
		Volume v = new Volume(w, 10, d);
		int cx = w / 2;
		int cz = d / 2;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, Peca.CHAO);
			}
		}
		// os caminhos: a cruz no meio e o anel em volta, de 3 de largura
		int anelX = Math.max(3, w / 2 - 4);
		int anelZ = Math.max(3, d / 2 - 4);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean cruz = Math.abs(x - cx) <= 1 || Math.abs(z - cz) <= 1;
				boolean anel = (Math.abs(Math.abs(x - cx) - anelX) <= 1 && Math.abs(z - cz) <= anelZ + 1)
						|| (Math.abs(Math.abs(z - cz) - anelZ) <= 1 && Math.abs(x - cx) <= anelX + 1);
				if ((cruz || anel) && r.nextDouble() < 0.9) {
					v.por(x, 0, z, Peca.CALCADA);
				}
			}
		}
		// a fonte sem água no meio, com a estátua quebrada
		for (int x = cx - 3; x <= cx + 3; x++) {
			for (int z = cz - 3; z <= cz + 3; z++) {
				double dist = Math.hypot(x - cx, z - cz);
				if (dist <= 3.3) {
					v.por(x, 0, z, dist >= 2.5 ? Peca.CALCADA : Peca.CHAO);
					if (dist >= 2.5) {
						v.por(x, 1, z, Peca.BASE);
					}
				}
			}
		}
		int estatua = 1 + r.nextInt(3);
		for (int y = 1; y <= estatua; y++) {
			v.por(cx, y, cz, Peca.PILAR);
		}
		// as árvores mortas fora dos caminhos, algumas com um galho
		for (int k = 0; k < w * d / 22; k++) {
			int x = 1 + r.nextInt(w - 2);
			int z = 1 + r.nextInt(d - 2);
			if (v.em(x, 0, z) != Peca.CHAO || v.em(x, 1, z).solida() || Math.hypot(x - cx, z - cz) < 4.5) {
				continue;
			}
			int alto = 3 + r.nextInt(4);
			for (int y = 1; y <= alto; y++) {
				v.por(x, y, z, Peca.TRONCO);
			}
			if (r.nextBoolean()) {
				int rumo = r.nextInt(4);
				v.porSeVazio(x + Estabelecimentos.dx(rumo), alto - 1, z + Estabelecimentos.dz(rumo), Peca.TRONCO);
			}
		}
		// os bancos na beira da cruz, virados para ela, e os postes nos cantos do anel
		for (int k = 3; k < Math.max(w, d) / 2 - 2; k += 4) {
			v.porSeVazio(cx + 2, 1, cz + k, Peca.ESCADA_O);
			v.porSeVazio(cx - 2, 1, cz - k, Peca.ESCADA_L);
			v.porSeVazio(cx + k, 1, cz - 2, Peca.ESCADA_S);
			v.porSeVazio(cx - k, 1, cz + 2, Peca.ESCADA_N);
		}
		for (int[] c : new int[][] {{cx - anelX, cz - anelZ}, {cx + anelX, cz - anelZ}, {cx - anelX, cz + anelZ}, {cx + anelX, cz + anelZ}}) {
			if (r.nextDouble() < 0.75) {
				poste(v, c[0], c[1], r.nextInt(4), r);
			}
		}
		// a grade em volta, com os portões nas pontas da cruz
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				boolean portao = Math.abs(x - cx) <= 1 || Math.abs(z - cz) <= 1;
				if (!borda || portao || r.nextDouble() < 0.12) {
					continue;
				}
				v.porSeVazio(x, 1, z, Peca.BASE);
				v.porSeVazio(x, 2, z, z == 0 || z == d - 1 ? Peca.GRADE_X : Peca.GRADE_Z);
			}
		}
		return new Desenho(v, false);
	}

	// ------------------------------------------------------------------------------------- as partes
	/** O poste com o braço (rumo) e a luminária: inteiro, quebrado ou sumido. */
	private static void poste(Volume v, int x, int z, int braco, SplittableRandom r) {
		double s = r.nextDouble();
		int altura = s < 0.55 ? 5 : s < 0.85 ? 2 + r.nextInt(2) : 0;
		if (altura > 0 && altura < 5) {
			// o partido: o alto rasgado, com as lascas para o lado do braço que se foi (as juntas do poste, 07/10/2026)
			Estabelecimentos.postePartido(v, x, z, altura, braco);
			return;
		}
		for (int y = 1; y <= altura; y++) {
			v.por(x, y, z, Peca.POSTE);
		}
		if (altura == 5) {
			v.porSeVazio(x + Estabelecimentos.dx(braco), 5, z + Estabelecimentos.dz(braco), Peca.CANO, braco);
			v.porSeVazio(x + Estabelecimentos.dx(braco), 4, z + Estabelecimentos.dz(braco), Peca.LUMINARIA);
		}
	}

	/** Espalha 'quantos' blocos da peça no chão do retângulo (em cima de asfalto ou chão). */
	private static void espalhar(Volume v, Peca peca, int quantos, int x0, int z0, int x1, int z1, SplittableRandom r) {
		for (int n = 0; n < quantos; n++) {
			int x = x0 + r.nextInt(x1 - x0 + 1);
			int z = z0 + r.nextInt(z1 - z0 + 1);
			Peca chao = v.em(x, 0, z);
			if ((chao == Peca.ASFALTO || chao == Peca.CHAO || chao == Peca.VAGA) && !v.em(x, 1, z).solida()) {
				v.por(x, 1, z, peca);
			}
		}
	}
}
