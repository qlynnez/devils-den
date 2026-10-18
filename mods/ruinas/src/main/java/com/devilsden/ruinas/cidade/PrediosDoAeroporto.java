package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.cidade.Predio.Tipo;

/**
 * OS PRÉDIOS DO AEROPORTO (M4A1d; o desenho do estudo de 06/10/2026, proposta do agente), desenhados como os outros
 * (de frente para o norte, z = 0; o Arquiteto gira e estraga, e a Construcao põe no mundo):
 * - o TERMINAL: o corpo comprido com o saguão de pé-direito duplo (no internacional, de 3 andares, com as alas de 2), a
 *   fachada do pátio (o fundo) toda de vidro entre pilares, a frente da cidade com as portas e a marquise sobre pilares,
 *   os balcões e a esteira de bagagem, a escada até a laje; as PONTES DE EMBARQUE (corredores de chapa e vidro) saindo do
 *   fundo sobre o pátio, inteiras, caídas (sem o pilar, o desabar do Arquiteto derruba) ou arrancadas; e partes QUEIMADAS
 *   (o concreto preto de fuligem, sem vidro);
 * - o HANGAR: a estrutura de aço (as colunas a cada 6), a chapa enferrujada, o teto em arco (meia elipse de chapa, com as
 *   costelas de aço) ou plano (com as treliças), o portão de aço em toda a frente (fechado, entreaberto ou caído), a
 *   oficina de 2 andares num canto do fundo, os tambores e os pneus. O desabado é uma explosão da planta no meio do teto;
 * - a TORRE DE CONTROLE: a base de 1 andar, o fuste de 6 × 6 com a escada até a cabine, a cabine de 10 × 10 toda de vidro
 *   com os consoles, a laje com o beiral e a antena; às vezes a cabine estourada (sem vidro, queimada, o teto furado). O
 *   fuste partido é uma explosão da planta (o desabar derruba o topo);
 * - os TANQUES de combustível: 1 a 3 cilindros de chapa (quantos cabem no lote) dentro de um dique baixo, os canos e os
 *   tambores.
 * Nada com cara de padrão: o tamanho, o teto, as pontes, as portas e o estrago saem do sorteio de cada prédio. Conta pura
 * (ArquitetoTest).
 *
 * As ALTURAS não vêm dos andares da ficha (o hangar, a torre e os tanques têm 1 andar na ficha, para o estrago do
 * Arquiteto não cortar o alto deles: o estrago de cada um é o daqui e o das explosões da planta): o hangar sai da largura
 * do lote, a torre do tamanho do lote (14: a regional; 16: a internacional). O terminal tem 2 andares (o regional) ou 3 (o
 * internacional); o fundo do lote além do corpo é a faixa das pontes.
 */
public final class PrediosDoAeroporto {
	static final int A = Predio.ALTURA_DO_ANDAR;
	/** O fundo do corpo do terminal (da marquise ao vidro do pátio), regional e internacional: o resto do lote é das pontes. */
	static final int CORPO_REGIONAL = 29;
	static final int CORPO_INTERNACIONAL = 37;
	/** O lado do lote da torre regional; a internacional usa 16. */
	static final int TORRE_REGIONAL = 14;

	private PrediosDoAeroporto() {
	}

	static Desenho desenhar(Tipo tipo, int w, int d, int andares, double estado, SplittableRandom r) {
		return switch (tipo) {
			case TERMINAL -> terminal(w, d, andares, estado, r);
			case HANGAR -> hangar(w, d, estado, r);
			case TORRE_DE_CONTROLE -> torre(w, d, estado, r);
			case TANQUES -> tanques(w, d, r);
			default -> throw new IllegalArgumentException("não é do aeroporto: " + tipo);
		};
	}

	// ------------------------------------------------------------------------------------------- o terminal
	private static Desenho terminal(int w, int d, int andares, double estado, SplittableRandom r) {
		boolean grande = andares >= 3;
		int corpo = Math.min(d, grande ? CORPO_INTERNACIONAL : CORPO_REGIONAL);
		int ponte = d - corpo;
		int bx0 = 0;
		int bx1 = w - 1;
		int bz0 = 4;
		int bz1 = corpo - 1;
		int topo = andares * A;
		int ala = 2 * A;
		boolean fume = r.nextDouble() < 0.6;
		Volume v = new Volume(w, topo + 6, d);
		// a calçada da frente, debaixo da marquise
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, 0, z, Peca.CALCADA);
			}
		}
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, topo, false);
		// o saguão no meio (o pé-direito duplo; no grande, o de 3 andares), as alas dos lados com a laje do andar de cima
		int s0 = w / 3 + r.nextInt(Math.max(1, w / 10));
		int s1 = w - 1 - w / 3 - r.nextInt(Math.max(1, w / 10));
		for (int x = bx0 + 1; x < bx1; x++) {
			boolean saguao = x >= s0 && x <= s1;
			for (int z = bz0 + 1; z < bz1; z++) {
				if (!saguao) {
					v.por(x, A, z, (z - bz0) % 12 == 0 ? Peca.LAJE_VIGA_X : Peca.LAJE);
				}
			}
		}
		if (grande) {
			// as alas de 2 andares: acima delas, nada; as paredes do saguão sobem até o topo
			for (int x = bx0; x <= bx1; x++) {
				boolean saguao = x >= s0 && x <= s1;
				for (int z = bz0; z <= bz1; z++) {
					for (int y = ala + 1; y <= topo + 5 && !saguao; y++) {
						v.por(x, y, z, Peca.NADA);
					}
					if (!saguao && x > bx0 && x < bx1 && z > bz0 && z < bz1) {
						v.por(x, ala, z, Peca.TELHADO);
					}
				}
			}
			for (int z = bz0; z <= bz1; z++) {
				for (int y = ala; y < topo; y++) {
					v.por(s0, y, z, (z - bz0) % 6 == 0 ? Peca.PILAR : y % A == 2 || y % A == 3 ? Peca.VIDRO_Z : Peca.PAREDE);
					v.por(s1, y, z, (z - bz0) % 6 == 0 ? Peca.PILAR : y % A == 2 || y % A == 3 ? Peca.VIDRO_Z : Peca.PAREDE);
				}
			}
			for (int x = bx0; x <= bx1; x++) {
				if (x < s0 || x > s1) {
					for (int z : new int[] {bz0, bz1}) {
						if (v.em(x, ala + 1, z) == Peca.NADA) {
							v.porSeVazio(x, ala + 1, z, r.nextDouble() > 0.12 ? Peca.PAREDE : Peca.AR);
						}
					}
				}
			}
		}
		// os pilares de dentro, a cada 12
		for (int x = bx0 + 6; x < bx1 - 2; x += 12) {
			for (int z = bz0 + 6; z < bz1 - 2; z += 12) {
				int alto = grande && (x < s0 || x > s1) ? ala : topo;
				for (int y = 1; y < alto; y++) {
					if (v.em(x, y, z) == Peca.AR) {
						v.por(x, y, z, Peca.PILAR);
					}
				}
			}
		}
		// o fundo (o pátio): a pele de vidro entre os pilares a cada 6, com a faixa de concreto na laje
		for (int x = bx0 + 1; x < bx1; x++) {
			int alto = grande && (x < s0 || x > s1) ? ala : topo;
			for (int y = 1; y < alto; y++) {
				if ((x - bx0) % 6 == 0) {
					v.por(x, y, bz1, Peca.PILAR);
				} else if (y % A == 0) {
					v.por(x, y, bz1, Peca.FAIXA);
				} else {
					Estabelecimentos.vidraca(v, x, y, bz1, true, fume, estado, r);
				}
			}
		}
		// a frente (a cidade): o térreo de vidro com as portas a cada 12 a 16; em cima, as janelas em fita
		int passoDaPorta = 12 + r.nextInt(5);
		for (int x = bx0 + 1; x < bx1; x++) {
			int alto = grande && (x < s0 || x > s1) ? ala : topo;
			boolean porta = (x - bx0) % passoDaPorta >= passoDaPorta / 2 - 1 && (x - bx0) % passoDaPorta <= passoDaPorta / 2;
			for (int y = 1; y < alto; y++) {
				if ((x - bx0) % 6 == 0) {
					v.por(x, y, bz0, Peca.PILAR);
				} else if (y < A) {
					if (porta && y <= 2) {
						v.por(x, y, bz0, Peca.AR);
					} else {
						Estabelecimentos.vidraca(v, x, y, bz0, true, fume, estado, r);
					}
				} else if (y % A == 2 || y % A == 3) {
					Estabelecimentos.vidraca(v, x, y, bz0, true, fume, estado, r);
				} else if (y % A == 0) {
					v.por(x, y, bz0, Peca.FAIXA);
				}
			}
		}
		// os lados: janelas em fita
		for (int z = bz0 + 1; z < bz1; z++) {
			for (int x : new int[] {bx0, bx1}) {
				for (int y = 1; y < topo; y++) {
					if (v.em(x, y, z) == Peca.PAREDE && (y % A == 2 || y % A == 3) && (z - bz0) % 6 != 0) {
						Estabelecimentos.vidraca(v, x, y, z, false, fume, estado, r);
					}
				}
			}
		}
		// a marquise da frente, sobre os pilares
		for (int x = bx0; x <= bx1; x++) {
			for (int z = 0; z < bz0; z++) {
				v.por(x, A, z, z == 0 ? Peca.FAIXA : Peca.LAJE);
			}
			if (x % 8 == 4 && x < bx1) {
				for (int y = 1; y < A; y++) {
					v.por(x, y, 0, Peca.PILAR);
				}
			}
		}
		// os balcões do check-in e a esteira de bagagem, no saguão
		int zb = bz0 + 6;
		for (int x = s0 + 2; x <= s1 - 2; x++) {
			if ((x - s0) % 7 < 5 && v.em(x, 1, zb) == Peca.AR) {
				v.por(x, 1, zb, Peca.BASE);
				// a parte 3: a fileira do check-in (o lado do passageiro é a frente, o norte); a BASE sai no fim do projetar
				v.marcar(x, 1, zb, 0, Volume.FILEIRA, 0);
			}
		}
		int ex = (s0 + s1) / 2;
		int ez = bz1 - 8;
		for (int x = ex - 4; x <= ex + 4; x++) {
			for (int z = ez - 2; z <= ez + 2; z++) {
				boolean anel = x == ex - 4 || x == ex + 4 || z == ez - 2 || z == ez + 2;
				if (anel && v.em(x, 1, z) == Peca.AR) {
					v.por(x, 1, z, Peca.CHAPA);
					// a parte 3: o anel da restituição, com o rumo da esteira (no sentido do relógio visto de cima); a CHAPA vira a esteira no fim
					v.marcar(x, 1, z, rumoDoAnel(x - ex, z - ez), Volume.ANEL, 0);
				}
			}
		}
		v.marcar(ex, 1, ez, 0, Volume.CENTRO_DO_ANEL, 0);
		// a escada (num canto de uma ala, até a laje) e a casinha
		int[] escada = {bx0 + 2, bz1 - 2, 0, -1, 1, 0};
		int lances = grande ? 2 : andares;
		Arquiteto.escadaria(v, escada[0], escada[1], escada[2], escada[3], escada[4], escada[5], lances);
		int alto = grande ? ala : topo;
		Arquiteto.lajeComMureta(v, bx0, bz0, Math.min(bx1, grande ? s0 : bx1), bz1, alto, r);
		if (grande) {
			Arquiteto.lajeComMureta(v, s1, bz0, bx1, bz1, ala, r);
			Arquiteto.lajeComMureta(v, s0, bz0, s1, bz1, topo, r);
		}
		Arquiteto.casinha(v, escada, lances, alto);
		// o ar-condicionado na laje
		for (int n = 2 + r.nextInt(4); n > 0; n--) {
			int x = s0 + 1 + r.nextInt(Math.max(1, s1 - s0 - 2));
			int z = bz0 + 2 + r.nextInt(Math.max(1, bz1 - bz0 - 4));
			v.porSeVazio(x, topo + 1, z, Peca.AR_CONDICIONADO);
		}
		// as pontes de embarque, saindo do fundo sobre o pátio (a faixa do lote além do corpo)
		if (ponte >= 10) {
			int quantas = grande ? 1 + r.nextInt(4) : 1;
			for (int k = 0; k < quantas; k++) {
				int px = bx0 + 4 + (int) ((k + 0.5) * (w - 10) / quantas) + r.nextInt(3) - 1;
				px = Math.max(bx0 + 2, Math.min(bx1 - 4, px));
				int comprimento = Math.min(ponte, 14 + r.nextInt(7));
				double s = r.nextDouble();
				pontes(v, px, corpo, comprimento, s < 0.5 ? 0 : s < 0.8 ? 1 : 2, fume, estado, r);
				// a parte 3: o número do portão, pintado por dentro na parede do fundo, em cima da porta da ponte
				v.marcar(px + 1, A + 3, corpo - 2, 0, Volume.PORTAO, k + 1);
			}
		}
		// as partes queimadas: 1 ou 2 manchas no corpo (0 a 2; nem todo terminal pegou fogo)
		int fogos = r.nextDouble() < 0.35 + 0.4 * (1 - estado) ? 1 + r.nextInt(2) : 0;
		for (int k = 0; k < fogos; k++) {
			queimar(v, bx0 + r.nextInt(w), 1 + r.nextInt(Math.max(1, topo - 1)), bz0 + r.nextInt(Math.max(1, bz1 - bz0)), 5 + r.nextInt(5), r);
		}
		return new Desenho(v, true);
	}

	/**
	 * Uma ponte de embarque: o corredor de 3 × 3 (o piso e o teto de chapa, as paredes de vidro e chapa) saindo do fundo do
	 * terminal (z0) sobre o pátio, no nível do andar de cima (y = A), com os dois pilares perto da ponta. O estado: 0 inteira
	 * (o pé do pilar no chão), 1 caída (sem o pilar e solta do terminal: o desabar do Arquiteto a derruba, e um terço vira
	 * entulho no pátio), 2 arrancada (só a porta aberta no vidro).
	 */
	private static void pontes(Volume v, int px, int z0, int comprimento, int estado, boolean fume, double estadoDoPredio, SplittableRandom r) {
		for (int y = A + 1; y <= A + 2; y++) {
			v.por(px + 1, y, z0 - 1, Peca.AR);
		}
		if (estado == 2) {
			return;
		}
		int inicio = estado == 1 ? z0 + 1 : z0;
		for (int z = inicio; z < z0 + comprimento; z++) {
			for (int x = px; x <= px + 2; x++) {
				v.por(x, A, z, Peca.CHAPA);
				v.por(x, A + 3, z, Peca.CHAPA);
			}
			for (int y = A + 1; y <= A + 2; y++) {
				boolean janela = (z - z0) % 3 != 0;
				v.por(px, y, z, janela ? vidroDaPonte(fume, estadoDoPredio, r) : Peca.CHAPA);
				v.por(px + 2, y, z, janela ? vidroDaPonte(fume, estadoDoPredio, r) : Peca.CHAPA);
				v.por(px + 1, y, z, Peca.AR);
			}
		}
		if (estado == 0) {
			int pz = z0 + comprimento - 3;
			for (int x : new int[] {px, px + 2}) {
				v.por(x, 0, pz, Peca.CONCRETO);
				for (int y = 1; y < A; y++) {
					v.por(x, y, pz, Peca.PILAR);
				}
			}
		}
	}

	private static Peca vidroDaPonte(boolean fume, double estado, SplittableRandom r) {
		double s = r.nextDouble();
		double inteiro = 0.12 + 0.3 * estado;
		return s < inteiro ? fume ? Peca.VIDRO_FUME : Peca.VIDRO_Z : s < inteiro + 0.35 ? Peca.VIDRO_QUEBRADO_Z : Peca.AR;
	}

	/**
	 * A parte queimada: numa esfera de raio 'raio', o vidro some e o resto vira concreto queimado (o aço e a escada ficam);
	 * no miolo, um pouco de entulho no chão.
	 */
	static void queimar(Volume v, int cx, int cy, int cz, int raio, SplittableRandom r) {
		for (int y = Math.max(0, cy - raio); y <= Math.min(v.altura - 1, cy + raio); y++) {
			for (int z = Math.max(0, cz - raio); z <= Math.min(v.profundidade - 1, cz + raio); z++) {
				for (int x = Math.max(0, cx - raio); x <= Math.min(v.largura - 1, cx + raio); x++) {
					double d = Math.sqrt((x - cx) * (x - cx) + (y - cy) * (y - cy) + (z - cz) * (z - cz));
					if (d > raio) {
						continue;
					}
					Peca p = v.em(x, y, z);
					switch (p) {
						case VIDRO_X, VIDRO_Z, VIDRO_QUEBRADO_X, VIDRO_QUEBRADO_Z, VIDRO_FUME -> v.por(x, y, z, r.nextDouble() < 0.2 ? Peca.VIDRO_QUEBRADO_X : Peca.AR);
						case PAREDE, PAREDE_GASTA, BASE, FAIXA, PILAR, LAJE, LAJE_VIGA_X, LAJE_VIGA_Z, TELHADO, PISO, CALCADA, CHAPA -> {
							if (r.nextDouble() < 0.8 - 0.3 * d / raio) {
								v.por(x, y, z, Peca.QUEIMADO);
							}
						}
						default -> {
						}
					}
				}
			}
		}
	}

	// -------------------------------------------------------------------------------------------- o hangar
	private static Desenho hangar(int w, int d, double estado, SplittableRandom r) {
		int vao = Math.min(w, d);
		int h = Math.max(5, Math.min(22, (int) Math.round(vao * 0.35) + r.nextInt(4)));
		boolean arco = vao >= 16 && r.nextDouble() < 0.6;
		int parede = arco ? Math.max(4, h - Math.max(3, vao / 4)) : h;
		int bx0 = 0;
		int bx1 = w - 1;
		int bz0 = 0;
		int bz1 = d - 1;
		Volume v = new Volume(w, h + 3, d);
		Arquiteto.corpo(v, bx0, bz0, bx1, bz1, parede, false);
		for (int x = bx0; x <= bx1; x++) {
			for (int z = bz0; z <= bz1; z++) {
				boolean borda = x == bx0 || x == bx1 || z == bz0 || z == bz1;
				if (!borda) {
					continue;
				}
				boolean coluna = (x == bx0 || x == bx1) ? (z - bz0) % 6 == 0 || z == bz1 : (x - bx0) % 6 == 0 || x == bx1;
				for (int y = 1; y <= parede; y++) {
					v.por(x, y, z, coluna ? Peca.VIGA_Y : y == 1 ? Peca.BASE : Peca.CHAPA);
				}
			}
		}
		// o teto: em arco (meia elipse de chapa, no vão de x) ou plano (com as treliças)
		int[] alto = new int[w];
		for (int x = 0; x < w; x++) {
			double u = (x + 0.5 - w / 2.0) / (w / 2.0);
			alto[x] = arco ? parede + (int) Math.round((h - parede) * Math.sqrt(Math.max(0, 1 - u * u))) : h;
		}
		for (int x = 0; x < w; x++) {
			int de = alto[x];
			if (x > 0) {
				de = Math.min(de, alto[x - 1] + 1);
			}
			if (x < w - 1) {
				de = Math.min(de, alto[x + 1] + 1);
			}
			de = Math.max(parede + (arco ? 0 : 0), Math.min(de, alto[x]));
			for (int z = bz0; z <= bz1; z++) {
				for (int y = de; y <= alto[x]; y++) {
					v.por(x, y, z, Peca.CHAPA);
				}
				// a empena da frente e do fundo, debaixo do arco
				if (z == bz0 || z == bz1) {
					for (int y = parede + 1; y < de; y++) {
						v.por(x, y, z, Peca.CHAPA);
					}
				}
				// as costelas de aço a cada 6, debaixo da chapa
				if ((z - bz0) % 6 == 3 && x > 0 && x < w - 1 && alto[x] - 1 > parede) {
					v.porSeVazio(x, alto[x] - 1, z, Peca.VIGA_X);
				}
			}
		}
		if (!arco) {
			for (int z = bz0 + 3; z < bz1; z += 6) {
				for (int x = bx0 + 1; x < bx1; x++) {
					v.porSeVazio(x, h - 1, z, Peca.VIGA_X);
				}
			}
		}
		// o portão de aço em toda a frente (fechado, entreaberto ou caído; no arco, sobe pela empena até onde o arco deixa) e a
		// viga em cima dele
		int portao = arco ? Math.max(3, (parede + h) / 2 - 1) : Math.max(3, parede - 1);
		int a0 = bx0 + 1;
		while (a0 < bx1 && alto[a0] < portao + 1) {
			a0++;
		}
		int a1 = bx1 - 1;
		while (a1 > a0 && alto[a1] < portao + 1) {
			a1--;
		}
		Estabelecimentos.portaDeAco(v, a0, a1, bz0, portao, true, r);
		for (int x = a0; x <= a1; x++) {
			if (portao + 1 < alto[x]) {
				v.por(x, portao + 1, bz0, Peca.VIGA_X);
			}
		}
		// a porta pequena do fundo
		int pfx = bx0 + 2 + r.nextInt(Math.max(1, w - 5));
		if (v.em(pfx, 1, bz1) != Peca.VIGA_Y) {
			v.por(pfx, 1, bz1, Peca.AR);
			v.por(pfx, 2, bz1, Peca.AR);
		}
		// a oficina num canto do fundo (nos hangares grandes): de 2 andares, com a escada, onde a parede deixa; senão, de 1
		if (w >= 24 && d >= 20 && parede > A) {
			int andares = parede > 2 * A ? 2 : 1;
			boolean esquerda = r.nextBoolean();
			int ox0 = esquerda ? bx0 + 1 : bx1 - 8;
			int ox1 = ox0 + 7;
			int oz0 = bz1 - 7;
			int oz1 = bz1 - 1;
			for (int x = ox0; x <= ox1; x++) {
				for (int z = oz0; z <= oz1; z++) {
					boolean borda = x == ox0 || x == ox1 || z == oz0;
					for (int y = 1; y <= andares * A; y++) {
						if (borda && v.em(x, y, z) == Peca.AR) {
							boolean janela = z == oz0 && (y % A == 2 || y % A == 3) && (x - ox0) % 3 != 0;
							v.por(x, y, z, janela ? Arquiteto.vidro(r, true, estado) : Peca.PAREDE);
						}
					}
					if (x > ox0 && x < ox1 && z > oz0) {
						v.por(x, andares * A, z, Peca.TELHADO);
						if (andares == 2) {
							v.por(x, A, z, Peca.LAJE);
						}
					}
				}
			}
			int px = esquerda ? ox1 - 2 : ox0 + 2;
			v.por(px, 1, oz0, Peca.AR);
			v.por(px, 2, oz0, Peca.AR);
			if (andares == 2) {
				Arquiteto.lance(v, esquerda ? ox0 + 1 : ox1 - 1, oz0 + 1, 0, 1, 0);
			}
		}
		espalhar(v, Peca.TAMBOR, 3 + r.nextInt(6), bx0 + 1, bz0 + 2, bx1 - 1, bz1 - 1, 2, r);
		espalhar(v, Peca.PNEUS, 1 + r.nextInt(4), bx0 + 1, bz0 + 2, bx1 - 1, bz1 - 1, 3, r);
		espalhar(v, Peca.ENTULHO, (int) (6 * (1 - estado)), bx0 + 1, bz0 + 2, bx1 - 1, bz1 - 1, 1, r);
		return new Desenho(v, true);
	}

	// -------------------------------------------------------------------------------------------- a torre
	private static Desenho torre(int w, int d, double estado, SplittableRandom r) {
		boolean grande = Math.min(w, d) > TORRE_REGIONAL;
		int c = Math.min(w, d) / 2;
		// o piso da cabine (múltiplo do andar: a escada chega nela), de 16 a 24 (regional) ou de 24 a 36 (internacional)
		int cabine = grande ? 24 + A * r.nextInt(4) : 16 + A * r.nextInt(3);
		Volume v = new Volume(w, cabine + 10, d);
		// a base de 1 andar, com a porta na frente e as janelas
		Arquiteto.corpo(v, 0, 0, w - 1, d - 1, A, false);
		Arquiteto.janelas(v, r, 0, 0, w - 1, d - 1, 1, 0, estado);
		Arquiteto.porta(v, 2, 0, r.nextBoolean());
		Arquiteto.laje(v, 0, 0, w - 1, d - 1, A, null);
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				if (v.em(x, A, z) == Peca.LAJE) {
					v.por(x, A, z, Peca.TELHADO);
				}
			}
		}
		// o fuste de 6 × 6 (a parede, as janelinhas a cada andar), do chão até a cabine
		int f0 = c - 3;
		int f1 = c + 2;
		for (int x = f0; x <= f1; x++) {
			for (int z = f0; z <= f1; z++) {
				boolean borda = x == f0 || x == f1 || z == f0 || z == f1;
				boolean canto = (x == f0 || x == f1) && (z == f0 || z == f1);
				for (int y = 1; y < cabine; y++) {
					if (borda) {
						boolean janela = !canto && y > A && y % A == 2 && (x == c || z == c);
						v.por(x, y, z, canto ? Peca.PILAR : janela ? Arquiteto.vidro(r, z == f0 || z == f1, estado) : Peca.PAREDE);
					} else {
						v.por(x, y, z, Peca.AR);
					}
				}
			}
		}
		// a porta do fuste para dentro da base
		v.por(c, 1, f0, Peca.AR);
		v.por(c, 2, f0, Peca.AR);
		// a escada do chão até a cabine, nas duas raias de dentro do fuste
		Arquiteto.escadaria(v, f0 + 1, f0 + 1, 0, 1, 1, 0, cabine / A);
		// a cabine de 10 × 10, toda de vidro entre os pilares dos cantos, os consoles, o teto com o beiral e a antena
		int k0 = c - 5;
		int k1 = c + 4;
		boolean fume = r.nextDouble() < 0.5;
		boolean estourada = r.nextDouble() < 0.3;
		for (int x = k0; x <= k1; x++) {
			for (int z = k0; z <= k1; z++) {
				boolean dentroDoFuste = x > f0 && x < f1 && z > f0 && z < f1;
				if (!dentroDoFuste || !v.em(x, cabine, z).escada()) {
					v.por(x, cabine, z, dentroDoFuste && v.em(x, cabine, z) == Peca.AR ? Peca.AR : Peca.LAJE);
				}
				boolean borda = x == k0 || x == k1 || z == k0 || z == k1;
				boolean canto = (x == k0 || x == k1) && (z == k0 || z == k1);
				for (int y = cabine + 1; y <= cabine + 3; y++) {
					if (canto) {
						v.por(x, y, z, Peca.PILAR);
					} else if (borda) {
						boolean emX = z == k0 || z == k1;
						v.por(x, y, z, estourada ? (r.nextDouble() < 0.25 ? (emX ? Peca.VIDRO_QUEBRADO_X : Peca.VIDRO_QUEBRADO_Z) : Peca.AR)
								: fume && r.nextDouble() < 0.6 ? Peca.VIDRO_FUME : Arquiteto.vidro(r, emX, Math.max(estado, 0.5)));
					} else if (!v.em(x, y, z).escada()) {
						v.por(x, y, z, Peca.AR);
					}
				}
				// o console encostado no vidro
				boolean console = !borda && (x == k0 + 1 || x == k1 - 1 || z == k0 + 1 || z == k1 - 1) && !dentroDoFuste;
				if (console && r.nextDouble() < 0.6) {
					v.por(x, cabine + 1, z, Peca.BASE);
				}
			}
		}
		for (int x = k0 - 1; x <= k1 + 1; x++) {
			for (int z = k0 - 1; z <= k1 + 1; z++) {
				boolean furo = estourada && r.nextDouble() < 0.25;
				v.por(x, cabine + 4, z, furo ? Peca.AR : Peca.LAJE);
			}
		}
		// o furo do teto da escada fica fechado pela laje: a escada chega no piso da cabine
		for (int y = cabine + 5; y <= cabine + 8; y++) {
			v.por(c, y, c, y <= cabine + 7 ? Peca.POSTE : Peca.VERGALHAO);
		}
		if (estourada) {
			queimar(v, c, cabine + 2, c, 4, r);
		}
		return new Desenho(v, false);
	}

	// ------------------------------------------------------------------------------------------- os tanques
	private static Desenho tanques(int w, int d, SplittableRandom r) {
		Volume v = new Volume(w, 12, d);
		// o dique baixo em volta (com falhas) e o chão de concreto
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				v.por(x, 0, z, Peca.CONCRETO);
				boolean borda = x == 0 || x == w - 1 || z == 0 || z == d - 1;
				boolean entrada = z == 0 && x >= w / 2 - 1 && x <= w / 2 + 1;
				if (borda && !entrada && r.nextDouble() < 0.9) {
					v.por(x, 1, z, Peca.BASE);
				}
			}
		}
		int raio = Math.max(3, Math.min(4 + r.nextInt(2), (d - 4) / 2));
		int quantos = Math.max(1, Math.min(4, (w - 2) / (2 * raio + 3)));
		int h = 6 + r.nextInt(3);
		int passo = (w - 2) / quantos;
		int cz = d / 2;
		int anterior = -1;
		for (int k = 0; k < quantos; k++) {
			int cx = 1 + passo * k + passo / 2;
			int alto = h - r.nextInt(2);
			boolean aberto = r.nextDouble() < 0.25;
			for (int x = cx - raio; x <= cx + raio; x++) {
				for (int z = cz - raio; z <= cz + raio; z++) {
					double dist = Math.hypot(x - cx, z - cz);
					if (dist > raio + 0.3) {
						continue;
					}
					boolean parede = dist > raio - 0.8;
					for (int y = 1; y <= alto; y++) {
						v.por(x, y, z, parede ? Peca.CHAPA : Peca.AR);
					}
					// o teto de chapa (o aberto perdeu o teto)
					if (!aberto) {
						v.por(x, alto + 1, z, Peca.CHAPA);
					}
				}
			}
			// a escada de marinheiro (as vigas) e o cano até o vizinho
			v.por(cx + raio + 1, 1, cz, Peca.VIGA_Y);
			if (anterior >= 0) {
				for (int x = anterior + raio + 1; x < cx - raio; x++) {
					v.porSeVazio(x, 2, cz + 1, Peca.CANO, Estabelecimentos.L);
				}
			}
			anterior = cx;
		}
		espalhar(v, Peca.TAMBOR, 2 + r.nextInt(5), 1, 1, w - 2, d - 2, 2, r);
		return new Desenho(v, false);
	}

	/** Espalha 'quantos' montes da peça (de 1 até 'pilha' de altura) no piso do retângulo, longe das escadas. */
	private static void espalhar(Volume v, Peca peca, int quantos, int x0, int z0, int x1, int z1, int pilha, SplittableRandom r) {
		if (x1 < x0 || z1 < z0) {
			return;
		}
		for (int n = 0; n < quantos; n++) {
			int x = x0 + r.nextInt(x1 - x0 + 1);
			int z = z0 + r.nextInt(z1 - z0 + 1);
			Peca chao = v.em(x, 0, z);
			if (!(chao == Peca.PISO || chao == Peca.CONCRETO || chao == Peca.BASE) || v.em(x, 1, z).solida()) {
				continue;
			}
			if (v.em(x + 1, 1, z).escada() || v.em(x - 1, 1, z).escada() || v.em(x, 1, z + 1).escada() || v.em(x, 1, z - 1).escada()) {
				continue;
			}
			int altura = 1 + r.nextInt(pilha);
			for (int y = 1; y <= altura && !v.em(x, y, z).solida(); y++) {
				v.por(x, y, z, peca);
			}
		}
	}

	// ===================================================================== a decoração parte 3 (a frente 1R, 18/10/2026)
	// Os lugares do terminal que a decoração (a 1D) lê, no quadro do Volume do prédio (o desenho girado para a rua: x a partir de x0, z a partir
	// de z0); a 1R tira a BASE da fileira do check-in e troca a CHAPA do anel pela esteira (a parte3, no fim do projetar). A decoração confere
	// a célula no Volume pronto (a fileira: o ar; a do fogo ficou de concreto queimado). A classe ficou pública: a decoração está noutro mod.

	/** As células da fileira do check-in ({x, z, rumo do lado do passageiro}, no y 1), na ordem do desenho; vazia fora do terminal. */
	public static java.util.List<int[]> fileiraDoCheckIn(Predio p) {
		java.util.List<int[]> l = new java.util.ArrayList<>();
		if (p.tipo() == Tipo.TERMINAL) {
			for (Volume.Marca m : Arquiteto.desenhoCru(p).volume().marcas()) {
				if (m.tipo() == Volume.FILEIRA) {
					l.add(new int[] {m.x(), m.z(), m.rumo()});
				}
			}
		}
		return l;
	}

	/** Os anéis da restituição ({x0, z0, x1, z1} de cada um, no y 1: hoje um por terminal); vazia fora do terminal. */
	public static java.util.List<int[]> aneisDaRestituicao(Predio p) {
		if (p.tipo() != Tipo.TERMINAL) {
			return java.util.List.of();
		}
		int[] c = null;
		for (Volume.Marca m : Arquiteto.desenhoCru(p).volume().marcas()) {
			if (m.tipo() != Volume.ANEL) {
				continue;
			}
			c = c == null ? new int[] {m.x(), m.z(), m.x(), m.z()}
					: new int[] {Math.min(c[0], m.x()), Math.min(c[1], m.z()), Math.max(c[2], m.x()), Math.max(c[3], m.z())};
		}
		return c == null ? java.util.List.of() : java.util.List.of(c);
	}

	/** O rumo da esteira na célula (dx, dz) do anel (em volta do centro, ±4 por ±2), no sentido do relógio visto de cima; a quina já vira. */
	static int rumoDoAnel(int dx, int dz) {
		if (dz == -2) {
			return dx == 4 ? 2 : 1;
		}
		if (dx == 4) {
			return dz == 2 ? 3 : 2;
		}
		if (dz == 2) {
			return dx == -4 ? 0 : 3;
		}
		return 0;
	}

	/**
	 * A PARTE 3 DO TERMINAL, no fim do projetar (depois de todo o sorteio do prédio: só estas células mudam): a BASE da fileira do check-in
	 * vira ar (os balcões são da decoração, a 1D), a CHAPA do anel vira a ESTEIRA DE RESTITUIÇÃO, e os NÚMEROS pintados (o dono, a resposta
	 * 1): o poste da ilha no centro do anel (a chapa de 2 de alto, onde o lugar está vazio e o anel ficou quase inteiro) com o número da
	 * esteira (de 1 a 6, amarelo) nos dois lados compridos, e o de cada portão de ponte (de 1 a 4, branco) por dentro, em cima da porta, só
	 * onde a parede de trás ficou de pé. Inteiro 60%, desbotado 30%, meio apagado 10%. ⚑ proposta do agente
	 */
	static void parte3(Volume v, Predio p) {
		if (RegraDaParte3.antes()) {
			return;
		}
		int esteiras = 0;
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() == Volume.FILEIRA && v.em(m.x(), m.y(), m.z()) == Peca.BASE) {
				v.por(m.x(), m.y(), m.z(), Peca.AR);
			} else if (m.tipo() == Volume.ANEL && v.em(m.x(), m.y(), m.z()) == Peca.CHAPA) {
				v.por(m.x(), m.y(), m.z(), Peca.ESTEIRA_DE_RESTITUICAO, m.rumo());
				esteiras++;
			}
		}
		long h = com.devilsden.ruinas.povoado.Povoados.mistura(p.semente() ^ 0x0E57_E12A_DE03_2190L);
		for (Volume.Marca m : v.marcas()) {
			if (m.tipo() == Volume.CENTRO_DO_ANEL && esteiras >= 12 && v.em(m.x(), 1, m.z()) == Peca.AR && v.em(m.x(), 2, m.z()) == Peca.AR) {
				v.por(m.x(), 1, m.z(), Peca.CHAPA);
				v.por(m.x(), 2, m.z(), Peca.CHAPA);
				int numero = 1 + (int) ((h >>> 11) % 6);
				// o anel é comprido em x no desenho (o rumo 0 da marca): girado um quarto de volta, em z
				boolean emX = (m.rumo() & 1) == 0;
				for (int lado = -1; lado <= 1; lado += 2) {
					int x = m.x() + (emX ? 0 : lado);
					int z = m.z() + (emX ? lado : 0);
					if (v.em(x, 2, z) == Peca.AR) {
						int rumo = emX ? (lado < 0 ? 0 : 2) : (lado < 0 ? 3 : 1);
						v.pintarNumero(x, 2, z, rumo, numero | 1 << 4 | estadoDoNumero(h, 10 + lado) << 5);
					}
				}
			} else if (m.tipo() == Volume.PORTAO && v.em(m.x(), m.y(), m.z()) == Peca.AR && m.valor() >= 1 && m.valor() <= 9) {
				int r = (m.rumo() + 2) & 3;
				int dx = r == 1 ? 1 : r == 3 ? -1 : 0;
				int dz = r == 2 ? 1 : r == 0 ? -1 : 0;
				if (v.em(m.x() + dx, m.y(), m.z() + dz).solida()) {
					v.pintarNumero(m.x(), m.y(), m.z(), m.rumo(), m.valor() | estadoDoNumero(h, m.valor()) << 5);
				}
			}
		}
	}

	/** O estado do número pintado k do prédio: 0 inteiro (60%), 1 desbotado (30%), 2 meio apagado (10%). */
	private static int estadoDoNumero(long h, int k) {
		double u = (com.devilsden.ruinas.povoado.Povoados.mistura(h + k * 0x9E3779B97F4A7C15L) >>> 11) * 0x1.0p-53;
		return u < 0.6 ? 0 : u < 0.9 ? 1 : 2;
	}

}
