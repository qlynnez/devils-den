package com.devilsden.ruinas.cidade;

import java.util.ArrayDeque;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * O ARQUITETO desenha cada prédio inteiro (um Volume de peças) antes de ele ir para o mundo (M3c1,
 * pedido do dono de 06/10/2026: "a estrutura precisa parecer mais um prédio completo", "escadas
 * internas", "restos de vidro nas janelas", "restos de blocos dentro", "variações reais").
 *
 * O desenho sai sempre com a frente para o norte (z = 0) e depois gira para a rua do lote. Cada
 * prédio sorteia, pela própria semente, o tamanho do corpo dentro do lote, o telhado, o padrão das
 * janelas e os enfeites; nenhum sai igual ao vizinho.
 *
 * Depois do desenho, o estrago (no sistema do lote):
 * 1. só os prédios com estado abaixo de 0,6 perdem o alto, com a borda irregular. Ali o concreto
 *    cai: nas lajes com viga, fica a VIGA de aço; nos pilares, a coluna de aço ou o VERGALHÃO;
 * 2. as explosões da planta arrancam pedaços (no miolo, até o aço);
 * 3. buracos nas paredes e nas lajes, e paredes gastas, mais quanto menor o estado;
 * 4. DESABAR: o que ficou sem ligação com o chão cai e vira entulho no andar de baixo. Nenhum
 *    bloco fica voando;
 * 5. entulho em montes pelos pisos, mais nos prédios mais destruídos.
 * Conta pura: só depende da ficha do prédio, das explosões e da semente (ArquitetoTest).
 */
public final class Arquiteto {
	static final int A = Predio.ALTURA_DO_ANDAR;

	/** O desenho e se ele tem armação de aço (o concreto que cai deixa vigas). */
	record Desenho(Volume volume, boolean armacao) {
	}

	private Arquiteto() {
	}

	/** O prédio do lote, pronto: x a partir de x0, z a partir de z0, y a partir do piso. */
	public static Volume projetar(Predio p, List<Explosao> explosoes) {
		SplittableRandom r = new SplittableRandom(p.semente());
		boolean troca = p.frente() == Predio.Frente.LESTE || p.frente() == Predio.Frente.OESTE;
		int w = troca ? p.profundidade() : p.largura();
		int d = troca ? p.largura() : p.profundidade();
		Desenho desenho = switch (p.tipo()) {
			case CASA -> casa(w, d, p.andares(), p.estado(), r);
			case SOBRADO -> sobrado(w, d, p.andares(), p.estado(), r);
			case ESQUELETO -> esqueleto(w, d, p.andares(), r);
			case MURO -> muro(w, d, p.estado(), r);
			case PRACA -> praca(w, d, r);
			case TORRE -> PrediosDaMetropole.torre(w, d, p.andares(), p.estado(), r);
			case EDIFICIO -> PrediosDaMetropole.edificio(w, d, p.andares(), p.estado(), r);
			case ESTACIONAMENTO -> PrediosDaMetropole.estacionamento(w, d, p.estado(), r);
			case PARQUE -> PrediosDaMetropole.parque(w, d, r);
			default -> Estabelecimentos.desenhar(p.tipo(), w, d, p.andares(), p.estado(), r);
		};
		Volume v = desenho.volume().girado(p.frente());
		if (p.tipo() != Tipo.PRACA) {
			estragar(v, p, explosoes, desenho.armacao(), r);
			desabar(v, r);
			entulhoDentro(v, p.estado(), r);
			consertarBombas(v);
		}
		return v;
	}

	// ----------------------------------------------------------------------------------- a casa
	/**
	 * A CASA (1 ou 2 andares): quintal na frente, às vezes muro ou grade com portão; telhado de duas
	 * águas com telha (60%) ou laje com mureta; janelas simples, duplas ou altas; varanda, chaminé,
	 * ar-condicionado na parede, uma parede por dentro e, com 2 andares, a escada.
	 */
	private static Desenho casa(int w, int d, int andares, double estado, SplittableRandom r) {
		int frente = Math.min(1 + r.nextInt(3), d - 7);
		int lado = w >= 11 ? 1 : 0;
		int fundo = d - frente >= 9 ? r.nextInt(2) : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = Math.max(0, frente);
		int bz1 = d - 1 - fundo;
		if (andares >= 2 && bz1 - bz0 < 7) {
			andares = 1;
		}
		boolean duasAguas = r.nextDouble() < 0.6;
		boolean cumeeiraEmX = r.nextBoolean();
		int topo = andares * A;
		Volume v = new Volume(w, topo + Math.max(bx1 - bx0, bz1 - bz0) / 2 + 5, d);
		quintal(v, w, d);
		corpo(v, bx0, bz0, bx1, bz1, topo, r.nextDouble() < 0.35);
		for (int k = 1; k < andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, null);
		}
		janelas(v, r, bx0, bz0, bx1, bz1, andares, r.nextInt(3), estado);
		int meio = (bx0 + bx1) / 2;
		boolean portaLarga = bx1 - bx0 >= 8 && r.nextBoolean();
		porta(v, meio, bz0, portaLarga);
		if (bz0 >= 2 && r.nextDouble() < 0.35) {
			// a varanda: dois postes e a laje de telha sobre a porta
			int xa = meio - 1;
			int xb = meio + (portaLarga ? 2 : 1);
			for (int y = 1; y <= 2; y++) {
				v.por(xa, y, bz0 - 1, Peca.PILAR);
				v.por(xb, y, bz0 - 1, Peca.PILAR);
			}
			for (int x = xa; x <= xb; x++) {
				v.por(x, 3, bz0 - 1, Peca.TELHA_LAJE);
			}
		}
		int cobertura;
		if (duasAguas) {
			cobertura = duasAguas(v, bx0, bz0, bx1, bz1, topo, cumeeiraEmX);
			if (r.nextDouble() < 0.35) {
				// a chaminé, do térreo até passar do telhado
				int cx = bx1 - 1;
				int cz = bz1 - 1;
				for (int y = 1; y <= cobertura + 1; y++) {
					v.por(cx, y, cz, Peca.CHAMINE);
				}
			}
		} else {
			lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
			cobertura = topo + 1;
			if (r.nextDouble() < 0.3) {
				v.por(bx1 - 1, topo + 1, bz1 - 1, Peca.AR_CONDICIONADO);
			}
		}
		if (andares >= 2) {
			escadaria(v, bx0 + 1, bz1 - 2, 0, -1, 1, 0, andares - 1);
		}
		if (bz1 - bz0 >= 7 && bx1 - bx0 >= 5 && r.nextDouble() < 0.5) {
			// uma parede por dentro (a sala e o quarto), com a passagem no meio e longe da escada
			int pz = (bz0 + bz1) / 2 - 1;
			for (int x = bx0 + 3; x < bx1; x++) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, pz, x == meio + 1 && y <= 2 ? Peca.AR : Peca.PAREDE);
				}
			}
		}
		if (lado >= 1 && r.nextDouble() < 0.25) {
			v.por(bx1 + 1, 3, (bz0 + bz1) / 2, Peca.AR_CONDICIONADO);
		}
		muroDoLote(v, w, d, bx0, bz0, bx1, bz1, meio, portaLarga, r);
		return new Desenho(v, false);
	}

	// --------------------------------------------------------------------------------- o sobrado
	/**
	 * O SOBRADO (2 a 4 andares) de estrutura de concreto: pilares a cada 3 ou 4 blocos, faixas de
	 * concreto na altura das lajes, janelas em faixa, em pares ou simples; às vezes sacadas com grade,
	 * loja no térreo (vitrine), ar-condicionado na fachada. A escada em zigue-zague vai até a laje,
	 * com a casinha da escada; em cima, caixa d'água, ar-condicionado e antena.
	 */
	private static Desenho sobrado(int w, int d, int andares, double estado, SplittableRandom r) {
		boolean sacadas = d >= 10 && r.nextDouble() < 0.45;
		int frente = sacadas ? 2 : 1;
		int lado = w >= 12 ? r.nextInt(2) : 0;
		int fundo = d - frente >= 10 ? 1 : 0;
		int bx0 = lado;
		int bx1 = w - 1 - lado;
		int bz0 = frente;
		int bz1 = d - 1 - fundo;
		int vao = 3 + r.nextInt(2);
		boolean faixa = r.nextDouble() < 0.6;
		boolean loja = r.nextDouble() < 0.35;
		int padrao = r.nextInt(3);
		int topo = andares * A;
		Volume v = new Volume(w, topo + 7, d);
		quintal(v, w, d);
		corpo(v, bx0, bz0, bx1, bz1, topo, false);
		// os pilares e as faixas na fachada
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (!borda) {
					continue;
				}
				boolean pilar = linha(x, bx0, bx1, vao) && linha(z, bz0, bz1, vao);
				for (int y = 1; y <= topo; y++) {
					if (pilar) {
						v.por(x, y, z, Peca.PILAR);
					} else if (y % A == 0 && faixa) {
						v.por(x, y, z, Peca.FAIXA);
					}
				}
			}
		}
		for (int k = 1; k <= andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
		}
		janelasEntrePilares(v, r, bx0, bz0, bx1, bz1, andares, vao, padrao, estado, loja);
		int meio = (bx0 + bx1) / 2;
		if (loja) {
			// a vitrine do térreo: vidro entre os pilares da frente e a entrada larga no meio
			for (int x = bx0 + 1; x < bx1; x++) {
				if (linha(x, bx0, bx1, vao)) {
					continue;
				}
				for (int y = 1; y <= 3; y++) {
					v.por(x, y, bz0, Math.abs(x - meio) <= 1 && y <= 2 ? Peca.AR : vidro(r, true, estado));
				}
			}
		} else {
			porta(v, meio, bz0, bx1 - bx0 >= 9);
		}
		if (sacadas) {
			for (int k = 1; k < andares; k++) {
				for (int x0 = bx0; x0 < bx1; x0 += vao) {
					if (((x0 - bx0) / vao + k) % 2 != 0) {
						continue;
					}
					int x1 = Math.min(bx1, x0 + vao);
					for (int x = x0 + 1; x < x1; x++) {
						v.por(x, k * A, bz0 - 1, Peca.LAJE);
						v.por(x, k * A + 1, bz0 - 1, Peca.GRADE_X);
						v.por(x, k * A + 1, bz0, Peca.AR);
						v.por(x, k * A + 2, bz0, Peca.AR);
					}
				}
			}
		}
		if (r.nextDouble() < 0.4) {
			for (int k = 1; k < andares; k++) {
				int x = bx0 + 1 + r.nextInt(Math.max(1, bx1 - bx0 - 1));
				v.porSeVazio(x, k * A + 1, bz0 - 1, Peca.AR_CONDICIONADO);
			}
		}
		// a mureta antes da escada: a escada abre a laje do alto, e nada pode fechar o buraco depois
		lajeComMureta(v, bx0, bz0, bx1, bz1, topo, r);
		// a escada em zigue-zague até a laje, e a casinha dela em cima
		boolean aoLongoDeZ = bz1 - bz0 >= 7;
		int[] escada = aoLongoDeZ ? new int[] {bx0 + 1, bz1 - 2, 0, -1, 1, 0} : new int[] {bx1 - 2, bz1 - 1, -1, 0, 0, -1};
		escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares);
		int[] casinha = casinha(v, escada, andares, topo);
		// o que fica na laje, fora da casinha
		if (r.nextDouble() < 0.5) {
			caixaDagua(v, bx1 - 3, bz0 + 1, topo, casinha);
		}
		if (r.nextDouble() < 0.4) {
			for (int n = 0; n < 1 + r.nextInt(3); n++) {
				int x = bx0 + 2 + r.nextInt(Math.max(1, bx1 - bx0 - 3));
				int z = bz0 + 1 + r.nextInt(Math.max(1, bz1 - bz0 - 2));
				if (!dentroDe(casinha, x, z)) {
					v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
				}
			}
		}
		if (r.nextDouble() < 0.25 && !dentroDe(casinha, bx1 - 1, bz1 - 1)) {
			for (int y = topo + 1; y <= topo + 4; y++) {
				v.por(bx1 - 1, y, bz1 - 1, Peca.VERGALHAO);
			}
		}
		if (bx1 - bx0 >= 8) {
			// a parede entre os apartamentos, com a porta de cada andar, longe da escada
			int px = aoLongoDeZ ? bx0 + 4 + (bx1 - bx0 - 4) / 2 : (bx0 + bx1) / 2;
			for (int k = 0; k < andares; k++) {
				for (int z = bz0 + 1; z < bz1; z++) {
					for (int y = k * A + 1; y < (k + 1) * A; y++) {
						if (!v.em(px, y, z).escada()) {
							v.por(px, y, z, z == bz0 + 2 && y <= k * A + 2 ? Peca.AR : Peca.PAREDE);
						}
					}
				}
			}
		}
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------- o esqueleto
	/**
	 * O ESQUELETO: só a estrutura de concreto, pilares em grade (também por dentro) e lajes com
	 * buracos; algumas paredes de enchimento nos andares de baixo, a escada e os vergalhões para fora
	 * no alto dos pilares.
	 */
	private static Desenho esqueleto(int w, int d, int andares, SplittableRandom r) {
		int bx0 = w >= 11 ? 1 : 0;
		int bx1 = w - 1 - bx0;
		int bz0 = 1;
		int bz1 = d - 1 - (d >= 10 ? 1 : 0);
		int vao = 3 + r.nextInt(2);
		int topo = andares * A;
		Volume v = new Volume(w, topo + 4, d);
		quintal(v, w, d);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				for (int y = 1; y <= topo; y++) {
					v.por(x, y, z, Peca.AR);
				}
				if (linha(x, bx0, bx1, vao) && linha(z, bz0, bz1, vao)) {
					for (int y = 1; y <= topo; y++) {
						v.por(x, y, z, Peca.PILAR);
					}
					for (int y = topo + 1; y <= topo + 1 + r.nextInt(2); y++) {
						v.por(x, y, z, Peca.VERGALHAO);
					}
				}
			}
		}
		for (int k = 1; k <= andares; k++) {
			laje(v, bx0, bz0, bx1, bz1, k * A, new int[] {vao});
			for (int x = bx0; x <= bx1; x++) {
				for (int z = bz0; z <= bz1; z++) {
					if (v.em(x, k * A, z) == Peca.LAJE && r.nextDouble() < 0.15) {
						v.por(x, k * A, z, Peca.AR);
					}
				}
			}
		}
		// paredes de tijolo começadas nos andares de baixo
		for (int k = 0; k < Math.min(2, andares); k++) {
			for (int x = bx0 + 1; x < bx1; x++) {
				if (!linha(x, bx0, bx1, vao) && r.nextDouble() < 0.3) {
					for (int y = k * A + 1; y < (k + 1) * A - r.nextInt(2); y++) {
						v.por(x, y, bz1, Peca.PAREDE);
					}
				}
			}
		}
		boolean aoLongoDeZ = bz1 - bz0 >= 7;
		int[] escada = aoLongoDeZ ? new int[] {bx0 + 1, bz1 - 2, 0, -1, 1, 0} : new int[] {bx1 - 2, bz1 - 1, -1, 0, 0, -1};
		escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], andares - 1);
		return new Desenho(v, true);
	}

	// ------------------------------------------------------------------------------------ o muro
	/** O que sobrou de uma casa derrubada: o contorno baixo com falhas, o piso, entulho e, às vezes, a chaminé de pé. */
	private static Desenho muro(int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, 7, d);
		quintal(v, w, d);
		int bx0 = 1;
		int bx1 = w - 2;
		int bz0 = 1 + r.nextInt(2);
		int bz1 = d - 2;
		int altura = estado > 0.5 ? 2 : 1;
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				if (borda && r.nextDouble() > 0.3) {
					for (int y = 1; y <= altura - (r.nextDouble() < 0.3 ? 1 : 0); y++) {
						v.por(x, y, z, r.nextDouble() < 0.3 ? Peca.PAREDE_GASTA : Peca.PAREDE);
					}
				} else if (!borda && r.nextDouble() < 0.3) {
					v.por(x, 1, z, Peca.ENTULHO);
					if (r.nextDouble() < 0.25) {
						v.por(x, 2, z, Peca.ENTULHO_LAJE);
					}
				}
			}
		}
		if (r.nextDouble() < 0.3) {
			for (int y = 1; y <= 3 + r.nextInt(3); y++) {
				v.por(bx1 - 1, y, bz1 - 1, Peca.CHAMINE);
			}
		}
		return new Desenho(v, false);
	}

	// ----------------------------------------------------------------------------------- a praça
	/** A PRAÇA: calçada com placas quebradas, o monumento no meio, bancos, canteiros com árvore morta e postes nos cantos. */
	private static Desenho praca(int w, int d, SplittableRandom r) {
		Volume v = new Volume(w, 8, d);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, r.nextDouble() < 0.08 ? Peca.ENTULHO : Peca.CALCADA);
			}
		}
		int cx = w / 2;
		int cz = d / 2;
		for (int x = cx - 1; x <= cx + 1; x++) {
			for (int z = cz - 1; z <= cz + 1; z++) {
				v.por(x, 1, z, Peca.BASE);
			}
		}
		int alturaDoMonumento = 2 + r.nextInt(3);
		for (int y = 2; y < 2 + alturaDoMonumento; y++) {
			v.por(cx, y, cz, Peca.PILAR);
		}
		v.por(cx, 2 + alturaDoMonumento, cz, r.nextBoolean() ? Peca.CHAPA : Peca.PILAR);
		// os bancos (escadas viradas para o monumento) e os canteiros
		int raio = Math.min(cx, cz) - 3;
		v.por(cx, 1, cz - raio, Peca.ESCADA_S);
		v.por(cx, 1, cz + raio, Peca.ESCADA_N);
		v.por(cx - raio, 1, cz, Peca.ESCADA_L);
		v.por(cx + raio, 1, cz, Peca.ESCADA_O);
		int[][] canteiros = {{cx - raio + 1, cz - raio + 1}, {cx + raio - 1, cz + raio - 1}, {cx - raio + 1, cz + raio - 1}, {cx + raio - 1, cz - raio + 1}};
		for (int[] c : canteiros) {
			if (r.nextDouble() < 0.7) {
				for (int y = 1; y <= 1 + r.nextInt(3); y++) {
					v.por(c[0], y, c[1], Peca.TRONCO);
				}
			}
		}
		int[][] postes = {{1, 1}, {w - 2, 1}, {1, d - 2}, {w - 2, d - 2}};
		for (int[] c : postes) {
			double s = r.nextDouble();
			int altura = s < 0.5 ? 5 : s < 0.8 ? 2 : 0;
			for (int y = 1; y <= altura; y++) {
				v.por(c[0], y, c[1], Peca.POSTE);
			}
			if (altura == 5) {
				v.por(c[0], 6, c[1], Peca.LUMINARIA);
			}
		}
		return new Desenho(v, false);
	}

	// ------------------------------------------------------------------------------ as partes
	/** O chão do lote todo (o quintal, nivelado). */
	static void quintal(Volume v, int w, int d) {
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, Peca.CHAO);
			}
		}
	}

	/** O corpo: o piso, o ar de dentro e as paredes do contorno (os cantos são pilares; o rodapé, a primeira fileira de base). */
	static void corpo(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, boolean rodape) {
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				boolean canto = (x == bx0 || x == bx1) && (z == bz0 || z == bz1);
				v.por(x, 0, z, borda ? Peca.BASE : Peca.PISO);
				for (int y = 1; y <= topo; y++) {
					v.por(x, y, z, !borda ? Peca.AR : canto ? Peca.PILAR : y == 1 && rodape ? Peca.BASE : Peca.PAREDE);
				}
			}
		}
	}

	/** A laje no nível y, por dentro do contorno; com 'vao', nas linhas dos pilares ela leva viga. */
	static void laje(Volume v, int bx0, int bz0, int bx1, int bz1, int y, int[] vao) {
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				Peca peca = Peca.LAJE;
				if (vao != null) {
					if (linha(z, bz0, bz1, vao[0])) {
						peca = Peca.LAJE_VIGA_X;
					} else if (linha(x, bx0, bx1, vao[0])) {
						peca = Peca.LAJE_VIGA_Z;
					}
				}
				v.por(x, y, z, peca);
			}
		}
	}

	/** Está numa linha de pilares? (a cada 'vao' a partir de a, e sempre em b) */
	static boolean linha(int c, int a, int b, int vao) {
		return c == a || c == b || (c - a) % vao == 0;
	}

	/** A laje do alto e a mureta em volta (com falhas). */
	static void lajeComMureta(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, SplittableRandom r) {
		for (int x = bx0 + 1; x < bx1; x++) {
			for (int z = bz0 + 1; z < bz1; z++) {
				if (v.em(x, topo, z) == Peca.AR) {
					v.por(x, topo, z, Peca.TELHADO);
				}
			}
		}
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (borda && r.nextDouble() > 0.12) {
					v.porSeVazio(x, topo + 1, z, Peca.PAREDE);
				}
			}
		}
	}

	/** Telhado de duas águas com telha, sobre as paredes; devolve a altura da cumeeira. */
	static int duasAguas(Volume v, int bx0, int bz0, int bx1, int bz1, int topo, boolean cumeeiraEmX) {
		int cumeeira = topo;
		int comprimento = cumeeiraEmX ? bz1 - bz0 : bx1 - bx0;
		for (int i = 0; i <= comprimento; i++) {
			int sobe = Math.min(i, comprimento - i);
			int y = topo + 1 + sobe;
			boolean meio = i * 2 == comprimento;
			Peca telha = meio ? Peca.TELHA : i * 2 < comprimento ? (cumeeiraEmX ? Peca.TELHA_S : Peca.TELHA_L)
					: (cumeeiraEmX ? Peca.TELHA_N : Peca.TELHA_O);
			int outroInicio = cumeeiraEmX ? bx0 : bz0;
			int outroFim = cumeeiraEmX ? bx1 : bz1;
			for (int j = outroInicio; j <= outroFim; j++) {
				int x = cumeeiraEmX ? j : bx0 + i;
				int z = cumeeiraEmX ? bz0 + i : j;
				v.por(x, y, z, telha);
				boolean empena = j == outroInicio || j == outroFim;
				for (int yy = topo + 1; yy < y; yy++) {
					v.por(x, yy, z, empena ? Peca.PAREDE : Peca.AR);
				}
			}
			cumeeira = Math.max(cumeeira, y);
		}
		// o forro do último andar
		laje(v, bx0, bz0, bx1, bz1, topo, null);
		return cumeeira;
	}

	/** A porta da frente (1 ou 2 de largura, 2 de altura). */
	static void porta(Volume v, int meio, int bz0, boolean larga) {
		for (int y = 1; y <= 2; y++) {
			v.por(meio, y, bz0, Peca.AR);
			if (larga) {
				v.por(meio + 1, y, bz0, Peca.AR);
			}
		}
	}

	/** O vidro de uma janela: inteiro e sujo, quebrado ou sem nada (os inteiros sobram mais nos prédios inteiros). */
	static Peca vidro(SplittableRandom r, boolean paredeEmX, double estado) {
		double s = r.nextDouble();
		double inteiro = 0.12 + 0.3 * estado;
		if (s < inteiro) {
			return paredeEmX ? Peca.VIDRO_X : Peca.VIDRO_Z;
		}
		if (s < inteiro + 0.35) {
			return paredeEmX ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_QUEBRADO_Z;
		}
		return Peca.AR;
	}

	/** As janelas da casa nas quatro paredes: 0 simples (1 a cada 3), 1 duplas (2 por 2), 2 altas (1 a cada 2, 2 de altura). */
	static void janelas(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int andares, int padrao, double estado) {
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				boolean emX = lado < 2;
				int comprimento = emX ? bx1 - bx0 : bz1 - bz0;
				for (int u = 1; u < comprimento; u++) {
					boolean abre = switch (padrao) {
						case 0 -> u % 3 == 2;
						case 1 -> u % 4 == 1 || u % 4 == 2;
						default -> u % 2 == 1;
					};
					if (!abre) {
						continue;
					}
					int x = emX ? bx0 + u : (lado == 2 ? bx0 : bx1);
					int z = emX ? (lado == 0 ? bz0 : bz1) : bz0 + u;
					Peca vidro = vidro(r, emX, estado);
					for (int y = k * A + 2; y <= k * A + (padrao == 0 ? 2 : 3); y++) {
						v.por(x, y, z, vidro);
					}
				}
			}
		}
	}

	/** As janelas do sobrado, entre os pilares: 0 em faixa, 1 em pares, 2 simples; o térreo da loja fica de fora. */
	static void janelasEntrePilares(Volume v, SplittableRandom r, int bx0, int bz0, int bx1, int bz1, int andares, int vao, int padrao,
			double estado, boolean loja) {
		for (int k = 0; k < andares; k++) {
			for (int lado = 0; lado < 4; lado++) {
				if (k == 0 && lado == 0 && loja) {
					continue;
				}
				boolean emX = lado < 2;
				int inicio = emX ? bx0 : bz0;
				int fim = emX ? bx1 : bz1;
				for (int c = inicio + 1; c < fim; c++) {
					if (linha(c, inicio, fim, vao)) {
						continue;
					}
					int u = (c - inicio) % vao;
					boolean abre = switch (padrao) {
						case 0 -> true;
						case 1 -> u == 1 || u == vao - 1;
						default -> u == vao / 2;
					};
					if (!abre) {
						continue;
					}
					int x = emX ? c : (lado == 2 ? bx0 : bx1);
					int z = emX ? (lado == 0 ? bz0 : bz1) : c;
					Peca vidro = vidro(r, emX, estado);
					for (int y = k * A + 2; y <= k * A + 3; y++) {
						v.por(x, y, z, vidro);
					}
				}
			}
		}
	}

	/**
	 * Um lance de escada: 4 degraus de (x0, z0) andando (dx, dz), do nível 'base' ao de cima; abre a
	 * laje de cima sobre os 3 primeiros degraus (o 4º já é o nível da laje).
	 */
	static void lance(Volume v, int x0, int z0, int dx, int dz, int base) {
		Peca degrau = dz < 0 ? Peca.ESCADA_N : dz > 0 ? Peca.ESCADA_S : dx > 0 ? Peca.ESCADA_L : Peca.ESCADA_O;
		for (int k = 1; k <= A; k++) {
			int x = x0 + dx * (k - 1);
			int z = z0 + dz * (k - 1);
			v.por(x, base + k, z, degrau);
			if (k < A) {
				v.por(x, base + A, z, Peca.AR);
				for (int y = base + k + 1; y < base + A; y++) {
					v.por(x, y, z, Peca.AR);
				}
			}
		}
	}

	/**
	 * A escada em zigue-zague: os lances pares sobem de (x0, z0) andando (dx, dz); os ímpares, na raia
	 * ao lado (ox, oz), voltam no sentido contrário. Cada lance começa ao lado de onde o anterior chegou.
	 */
	static void escadaria(Volume v, int x0, int z0, int dx, int dz, int ox, int oz, int lances) {
		for (int f = 0; f < lances; f++) {
			if (f % 2 == 0) {
				lance(v, x0, z0, dx, dz, f * A);
			} else {
				lance(v, x0 + ox + dx * (A - 1), z0 + oz + dz * (A - 1), -dx, -dz, f * A);
			}
		}
	}

	/** A casinha da escada na laje, em volta das duas raias; devolve o retângulo dela (x0, z0, x1, z1). */
	static int[] casinha(Volume v, int[] escada, int andares, int topo) {
		int xa = Math.min(escada[0], escada[0] + escada[4] + escada[2] * (A - 1));
		int xb = Math.max(escada[0], escada[0] + escada[4] + escada[2] * (A - 1));
		int za = Math.min(escada[1], escada[1] + escada[5] + escada[3] * (A - 1));
		int zb = Math.max(escada[1], escada[1] + escada[5] + escada[3] * (A - 1));
		int x0 = xa - 1;
		int x1 = xb + 1;
		int z0 = za - 1;
		int z1 = zb + 1;
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				boolean borda = x == x0 || x == x1 || z == z0 || z == z1;
				for (int y = topo + 1; y <= topo + 3; y++) {
					if (borda) {
						v.por(x, y, z, Peca.PAREDE);
					} else if (!v.em(x, y, z).escada()) {
						v.por(x, y, z, Peca.AR);
					}
				}
				v.por(x, topo + 4, z, Peca.TELHADO);
			}
		}
		// a porta da casinha, para o lado de dentro da laje
		boolean aoLongoDeZ = escada[3] != 0;
		int px = aoLongoDeZ ? x1 : (x0 + x1) / 2;
		int pz = aoLongoDeZ ? (z0 + z1) / 2 : z0;
		v.por(px, topo + 1, pz, Peca.AR);
		v.por(px, topo + 2, pz, Peca.AR);
		return new int[] {x0, z0, x1, z1};
	}

	static boolean dentroDe(int[] ret, int x, int z) {
		return ret != null && x >= ret[0] - 1 && x <= ret[2] + 1 && z >= ret[1] - 1 && z <= ret[3] + 1;
	}

	/** A caixa d'água: 4 pernas de aço e o tanque de chapa 2×2×2 em cima. */
	static void caixaDagua(Volume v, int x0, int z0, int topo, int[] casinha) {
		for (int x = x0; x <= x0 + 1; x++) {
			for (int z = z0; z <= z0 + 1; z++) {
				if (dentroDe(casinha, x, z)) {
					return;
				}
			}
		}
		for (int x = x0; x <= x0 + 1; x++) {
			for (int z = z0; z <= z0 + 1; z++) {
				v.por(x, topo + 1, z, Peca.VIGA_Y);
				v.por(x, topo + 2, z, Peca.CHAPA);
				v.por(x, topo + 3, z, Peca.CHAPA);
			}
		}
	}

	/** O muro do lote (30%), a grade (20%) ou nada, com o portão na frente da porta. */
	private static void muroDoLote(Volume v, int w, int d, int bx0, int bz0, int bx1, int bz1, int meio, boolean portaLarga, SplittableRandom r) {
		double s = r.nextDouble();
		if (s >= 0.5) {
			return;
		}
		boolean grade = s < 0.2;
		int altura = !grade && r.nextBoolean() ? 2 : 1;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				boolean noCorpo = x >= bx0 && x <= bx1 && z >= bz0 && z <= bz1;
				boolean portao = z == 0 && (x == meio || (portaLarga && x == meio + 1) || x == meio - 1);
				if (!borda || noCorpo || portao || r.nextDouble() < 0.1) {
					continue;
				}
				if (grade) {
					v.por(x, 1, z, Peca.BASE);
					v.por(x, 2, z, z == 0 || z == d - 1 ? Peca.GRADE_X : Peca.GRADE_Z);
				} else {
					for (int y = 1; y <= altura; y++) {
						v.por(x, y, z, Peca.BASE);
					}
				}
			}
		}
	}

	// ------------------------------------------------------------------------------ o estrago
	/** O estrago do prédio, no sistema do lote (ver a doc da classe). */
	static void estragar(Volume v, Predio p, List<Explosao> explosoes, boolean armacao, SplittableRandom r) {
		double estado = p.estado();
		int alto = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z).solida()) {
						alto = y;
					}
				}
			}
		}
		// 1. o alto que caiu (só abaixo de 0,6): a borda irregular por um ruído suave. O estabelecimento de
		// 1 andar não perde o alto (sumiria a cobertura do posto, a faixa do mercado): perde pedaços do teto
		boolean umAndar = p.tipo().estabelecimento() && p.andares() <= 1;
		boolean aberto = p.tipo() == Tipo.MURO || p.tipo() == Tipo.PARQUE || p.tipo() == Tipo.ESTACIONAMENTO;
		// no prédio alto (M3c3), o aço que sobra acima do corte vai só de 4 a 14 blocos; dali para cima, caiu tudo
		boolean predioAlto = (p.tipo() == Tipo.TORRE || p.tipo() == Tipo.EDIFICIO || p.tipo() == Tipo.ESQUELETO) && p.andares() >= 6;
		if (estado < 0.6 && !aberto && !umAndar) {
			double base = alto * (0.35 + 0.9 * estado);
			double[][] ruido = ruido(v.largura, v.profundidade, r);
			double[][] aco = predioAlto ? ruido(v.largura, v.profundidade, r) : null;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					double corte = base + (ruido[x][z] - 0.5) * alto * 0.5 * (1 - estado);
					double fimDoAco = aco == null ? Double.MAX_VALUE : corte + 4 + 10 * aco[x][z];
					for (int y = Math.max(1, (int) Math.ceil(corte)); y < v.altura; y++) {
						if (y > fimDoAco) {
							v.por(x, y, z, Peca.AR);
						} else {
							cortar(v, x, y, z, armacao, r);
						}
					}
				}
			}
		}
		if (estado < 0.6 && umAndar) {
			double[][] mancha = ruido(v.largura, v.profundidade, r);
			double limite = (0.6 - estado) * 0.9;
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					if (mancha[x][z] >= limite) {
						continue;
					}
					for (int y = 3; y < v.altura; y++) {
						if (cobertura(v.em(x, y, z))) {
							v.por(x, y, z, Peca.AR);
						}
					}
				}
			}
		}
		// 2. as explosões: no miolo, tudo; na casca, o concreto (fica o aço)
		for (Explosao e : explosoes) {
			double ex = e.x() - p.x0();
			double ey = e.y() - p.piso();
			double ez = e.z() - p.z0();
			// a explosão que não alcança a caixa do prédio fica de fora (a metrópole tem dezenas delas)
			double fx = Math.max(0, Math.max(-ex, ex - v.largura));
			double fy = Math.max(0, Math.max(-ey, ey - v.altura));
			double fz = Math.max(0, Math.max(-ez, ez - v.profundidade));
			if (fx * fx + fy * fy + fz * fz >= e.raio() * e.raio()) {
				continue;
			}
			for (int x = 0; x < v.largura; x++) {
				for (int z = 0; z < v.profundidade; z++) {
					for (int y = 1; y < v.altura; y++) {
						double dist = Math.sqrt((x + 0.5 - ex) * (x + 0.5 - ex) + (y + 0.5 - ey) * (y + 0.5 - ey) + (z + 0.5 - ez) * (z + 0.5 - ez));
						if (dist < e.raio() * 0.7) {
							if (v.em(x, y, z).solida()) {
								v.por(x, y, z, Peca.AR);
							}
						} else if (dist < e.raio()) {
							cortar(v, x, y, z, armacao, r);
						}
					}
				}
			}
		}
		// 3. buracos, paredes gastas e os ferros para fora no alto dos pilares cortados
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					Peca peca = v.em(x, y, z);
					if (peca == Peca.PAREDE) {
						double s = r.nextDouble();
						if (s < (1 - estado) * 0.06) {
							v.por(x, y, z, Peca.AR);
						} else if (s < 0.2 + (1 - estado) * 0.3) {
							v.por(x, y, z, Peca.PAREDE_GASTA);
						}
					} else if ((peca == Peca.LAJE || peca == Peca.TELHADO) && r.nextDouble() < (1 - estado) * 0.12) {
						v.por(x, y, z, Peca.AR);
					} else if (painel(peca) && r.nextDouble() < (1 - estado) * 0.06) {
						v.por(x, y, z, Peca.AR);
					} else if (armacao && peca == Peca.PILAR && v.em(x, y + 1, z) == Peca.AR && y >= A && r.nextDouble() < 0.6) {
						for (int k = 1; k <= 1 + r.nextInt(2); k++) {
							if (v.em(x, y + k, z) == Peca.AR) {
								v.por(x, y + k, z, Peca.VERGALHAO);
							}
						}
					}
				}
			}
		}
	}

	/** O que é teto ou telhado (o estabelecimento de 1 andar perde em pedaços; as vigas ficam). */
	private static boolean cobertura(Peca peca) {
		return switch (peca) {
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, TELHA, TELHA_N, TELHA_L, TELHA_S, TELHA_O, TELHA_LAJE, CHAPA -> true;
			default -> painel(peca);
		};
	}

	static boolean painel(Peca peca) {
		return peca == Peca.PAINEL_VERMELHO || peca == Peca.PAINEL_AZUL || peca == Peca.PAINEL_VERDE || peca == Peca.PAINEL_AMARELO
				|| peca == Peca.PAINEL_BRANCO;
	}

	/** Tira o bloco: o concreto cai; na laje com viga, fica a viga; no pilar, às vezes a coluna de aço. */
	private static void cortar(Volume v, int x, int y, int z, boolean armacao, SplittableRandom r) {
		Peca atual = v.em(x, y, z);
		if (!atual.solida() || atual == Peca.CHAO) {
			return;
		}
		Peca resto = switch (atual) {
			case LAJE_VIGA_X -> armacao && r.nextDouble() < 0.8 ? Peca.VIGA_X : Peca.AR;
			case LAJE_VIGA_Z -> armacao && r.nextDouble() < 0.8 ? Peca.VIGA_Z : Peca.AR;
			case PILAR -> armacao && r.nextDouble() < 0.7 ? Peca.VIGA_Y : Peca.AR;
			case VIGA_X, VIGA_Y, VIGA_Z, VERGALHAO -> atual;
			default -> Peca.AR;
		};
		v.por(x, y, z, resto);
	}

	/** Um ruído suave de 0 a 1 na planta do lote (quadrados de 4 blocos interpolados). */
	static double[][] ruido(int w, int d, SplittableRandom r) {
		int gw = w / 4 + 2;
		int gd = d / 4 + 2;
		double[][] grade = new double[gw][gd];
		for (int i = 0; i < gw; i++) {
			for (int j = 0; j < gd; j++) {
				grade[i][j] = r.nextDouble();
			}
		}
		double[][] saida = new double[w][d];
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double gx = x / 4.0;
				double gz = z / 4.0;
				int i = (int) gx;
				int j = (int) gz;
				double fx = gx - i;
				double fz = gz - j;
				double a = grade[i][j] + (grade[i + 1][j] - grade[i][j]) * fx;
				double b = grade[i][j + 1] + (grade[i + 1][j + 1] - grade[i][j + 1]) * fx;
				saida[x][z] = a + (b - a) * fz;
			}
		}
		return saida;
	}

	// ------------------------------------------------------------------------------- desabar
	/**
	 * DESABAR: o que não está ligado ao chão (pelas seis faces, até o y 0) cai. Um terço do que cai vira
	 * entulho em cima do primeiro bloco firme lá embaixo. Depois disso, nada fica voando.
	 */
	static void desabar(Volume v, SplittableRandom r) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] preso = new boolean[w * h * d];
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (v.em(x, 0, z).solida()) {
					preso[(z * w) + x] = true;
					fila.add(new int[] {x, 0, z});
				}
			}
		}
		int[][] vizinhos = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		while (!fila.isEmpty()) {
			int[] c = fila.poll();
			for (int[] n : vizinhos) {
				int x = c[0] + n[0];
				int y = c[1] + n[1];
				int z = c[2] + n[2];
				if (!v.dentro(x, y, z)) {
					continue;
				}
				int i = (y * d + z) * w + x;
				if (!preso[i] && v.em(x, y, z).solida()) {
					preso[i] = true;
					fila.add(new int[] {x, y, z});
				}
			}
		}
		for (int y = 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					if (preso[i] || !v.em(x, y, z).solida()) {
						continue;
					}
					v.por(x, y, z, Peca.AR);
					if (r.nextDouble() < 0.33) {
						int yy = y - 1;
						while (yy > 0 && !(preso[(yy * d + z) * w + x] && v.em(x, yy, z).solida())) {
							yy--;
						}
						if (!v.em(x, yy + 1, z).solida() && yy + 1 < y) {
							v.por(x, yy + 1, z, Peca.ENTULHO);
							preso[((yy + 1) * d + z) * w + x] = true;
						}
					}
				}
			}
		}
	}

	/**
	 * O entulho pelos pisos, em MONTES: em cada andar, um monte para cada 6 blocos que a chance cobriria,
	 * cada um de raio 1 ou 2, mais alto no meio (o bloco inteiro e, às vezes, outro em cima) e com lajes
	 * na borda; e uns poucos pedaços soltos. Mais no prédio mais destruído; nunca em cima da escada nem
	 * colado nela.
	 * ⛑ 06/10/2026 — espalhado por igual (e depois com um ruído suave), o salão do shopping virou um campo
	 * de cubos soltos (rodadas 2 e 3 do m3c2): o que desaba junta em montes.
	 */
	static void entulhoDentro(Volume v, double estado, SplittableRandom r) {
		double chance = 0.03 + 0.14 * (1 - estado);
		for (int y = 0; y + 1 < v.altura; y++) {
			java.util.List<int[]> pisos = new java.util.ArrayList<>();
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (livreParaEntulho(v, x, y, z)) {
						pisos.add(new int[] {x, z});
					}
				}
			}
			if (pisos.isEmpty()) {
				continue;
			}
			for (int[] c : pisos) {
				if (r.nextDouble() < chance * 0.15) {
					v.por(c[0], y + 1, c[1], r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
				}
			}
			int montes = (int) Math.floor(pisos.size() * chance / 6.0 + r.nextDouble());
			for (int m = 0; m < montes; m++) {
				int[] c = pisos.get(r.nextInt(pisos.size()));
				int raio = 1 + r.nextInt(2);
				for (int dx = -raio; dx <= raio; dx++) {
					for (int dz = -raio; dz <= raio; dz++) {
						double d = Math.hypot(dx, dz);
						int x = c[0] + dx;
						int z = c[1] + dz;
						if (d > raio + 0.3 || !livreParaEntulho(v, x, y, z) || r.nextDouble() >= 0.9 - 0.3 * d) {
							continue;
						}
						boolean meio = dx == 0 && dz == 0;
						v.por(x, y + 1, z, meio || r.nextDouble() < 0.55 ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						if (meio && v.em(x, y + 2, z) == Peca.AR) {
							v.por(x, y + 2, z, r.nextBoolean() ? Peca.ENTULHO : Peca.ENTULHO_LAJE);
						}
					}
				}
			}
		}
	}

	/** Dá para pôr entulho em cima deste bloco? (é piso, laje ou telhado, com ar em cima e longe da escada) */
	private static boolean livreParaEntulho(Volume v, int x, int y, int z) {
		Peca chao = v.em(x, y, z);
		boolean piso = chao == Peca.PISO || chao == Peca.LAJE || chao == Peca.LAJE_VIGA_X || chao == Peca.LAJE_VIGA_Z || chao == Peca.TELHADO;
		return piso && v.em(x, y + 1, z) == Peca.AR && !pertoDeEscada(v, x, y + 1, z);
	}

	/**
	 * A bomba de combustível tem dois blocos: a metade que ficou sem a outra (o estrago levou uma) sai
	 * também. No jogo, a metade sozinha sumiria no primeiro toque.
	 */
	static void consertarBombas(Volume v) {
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.BOMBA_BAIXO && (v.em(x, y + 1, z) != Peca.BOMBA_CIMA || v.rumo(x, y + 1, z) != v.rumo(x, y, z))) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		for (int y = 0; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (v.em(x, y, z) == Peca.BOMBA_CIMA && v.em(x, y - 1, z) != Peca.BOMBA_BAIXO) {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
	}

	private static boolean pertoDeEscada(Volume v, int x, int y, int z) {
		for (int dx = -1; dx <= 1; dx++) {
			for (int dz = -1; dz <= 1; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
					if (v.em(x + dx, y + dy, z + dz).escada()) {
						return true;
					}
				}
			}
		}
		return false;
	}
}
