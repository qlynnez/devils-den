package com.devilsden.ruinas.cidade;

import java.util.SplittableRandom;

import com.devilsden.ruinas.cidade.Arquiteto.Desenho;
import com.devilsden.ruinas.cidade.Rotatoria.Centro;

/**
 * O CENTRO DA ROTATÓRIA da metrópole (07/10/2026; o pedido do dono: "uma rotatória que pode ter variações de apresentar uma
 * fonte ao centro ou um monumento, variando de cidade para cidade"). O Predio ROTATORIA é a plataforma calçada no meio da
 * ilha; o desenho sai de frente para o norte, como no Arquiteto (que gira e, no fim, faz desabar o que ficou solto). O tipo
 * do centro vai no campo dos andares do Predio (centro). Tudo com a sua chance ([[nada-com-cara-de-padrao]]) e com o estrago
 * pelo estado: inteiro (0,85), danificado (0,55) ou arruinado (0,25).
 *
 * - FONTE (35%): a bacia redonda de borda de pedra, SECA (nunca há água: [[agua-nao-gerada]]), o fundo rachado com o chão do
 *   bioma, o entulho e os canos enferrujados à mostra; no meio, o pedestal com a taça e o cano da bica; as bicas da borda
 *   (o pilarzinho com o cano para dentro), algumas quebradas; às vezes a bacia de dentro, mais alta.
 * - OBELISCO (15%): a base de dois degraus, o fuste de 3 por 3 e a ponta fina; a ponta quebrada caída na plataforma.
 * - COLUNA (15%): a base, o fuste em cruz (o redondo dos blocos), o capitel e a estátua em cima (o corpo, os braços, a
 *   cabeça); quebrada, fica só a perna, e o resto está no chão.
 * - EQUESTRE (15%): o pedestal comprido e o cavalo de pé ou empinado, com o cavaleiro e a espada (o vergalhão enferrujado);
 *   sem placa nem letra nenhuma.
 * - RELOGIO (10%): a torre de tijolo ou de concreto com os quatro relógios parados (o bloco do relógio da estação, a hora
 *   pela semente) e o telhado; o alto desaba no arruinado.
 * - ESCULTURA (10%): o aço enferrujado: o pilar de viga com as chapas em espiral e os braços; no estrago, as chapas no chão
 *   e o alto caído.
 * Os materiais: a pedra (os blocos de pedra do jogo, os tijolos de pedra e os rachados, a pedra lisa e o muro: Peca.PEDRA*),
 * o concreto e as peças da cidade. ⚑ Tudo proposta do agente, para o dono julgar pelas fotos.
 */
public final class Monumentos {
	/** A altura da caixa do desenho (o obelisco mais alto cabe). */
	static final int ALTURA = 26;
	/** As chances de cada tipo de centro, na ordem de Centro (proposta do agente). */
	static final double[] CHANCES = {0.35, 0.15, 0.15, 0.15, 0.10, 0.10};

	private Monumentos() {
	}

	/** O tipo do centro pelo sorteio u (de 0 a 1). */
	static Centro sortear(double u) {
		double acumulado = 0;
		for (int i = 0; i < CHANCES.length; i++) {
			acumulado += CHANCES[i];
			if (u < acumulado) {
				return Centro.values()[i];
			}
		}
		return Centro.FONTE;
	}

	/** O tipo do centro do Predio ROTATORIA (guardado no campo dos andares). */
	public static Centro centro(Predio p) {
		return Centro.values()[Math.max(0, Math.min(Centro.values().length - 1, p.andares()))];
	}

	/** O estrago pelo estado: 0 inteiro, 1 danificado, 2 arruinado. */
	public static int estrago(double estado) {
		return estado >= 0.7 ? 0 : estado >= 0.4 ? 1 : 2;
	}

	/** O desenho do centro (w por d, a frente para o norte). */
	static Desenho desenhar(Centro centro, int w, int d, double estado, SplittableRandom r) {
		Volume v = new Volume(w, ALTURA, d);
		int e = estrago(estado);
		plataforma(v, w, d, e, r);
		int c = w / 2;
		int k = d / 2;
		switch (centro) {
			case FONTE -> fonte(v, c, k, Math.min(c, k), e, r);
			case OBELISCO -> obelisco(v, c, k, e, r);
			case COLUNA -> coluna(v, c, k, e, r);
			case EQUESTRE -> equestre(v, c, k, e, r);
			case RELOGIO -> relogio(v, c, k, e, r);
			case ESCULTURA -> escultura(v, c, k, e, r);
		}
		return new Desenho(v, false);
	}

	/** A plataforma calçada (o piso inteiro do quadrado): placas que faltam (o chão), rachadas e entulho, mais no estrago. */
	private static void plataforma(Volume v, int w, int d, int e, SplittableRandom r) {
		double falta = 0.04 + 0.05 * e;
		for (int x = 0; x < w; x++) {
			for (int z = 0; z < d; z++) {
				double u = r.nextDouble();
				v.por(x, 0, z, u < falta ? Peca.CHAO : u < falta + 0.12 ? Peca.PEDRA_LISA : Peca.CALCADA);
			}
		}
	}

	/** Espalha 'quantos' pedaços (entulho e laje de entulho) no chão do desenho, onde está livre e apoiado. */
	private static void cacos(Volume v, int quantos, int x0, int z0, int x1, int z1, SplittableRandom r) {
		for (int n = 0; n < quantos; n++) {
			int x = x0 + r.nextInt(x1 - x0 + 1);
			int z = z0 + r.nextInt(z1 - z0 + 1);
			for (int y = 1; y < 4; y++) {
				if (!v.em(x, y, z).solida() && v.em(x, y - 1, z).solida()) {
					v.por(x, y, z, r.nextDouble() < 0.6 ? Peca.ENTULHO_LAJE : Peca.ENTULHO);
					break;
				}
			}
		}
	}

	/** Um pedaço deitado na plataforma (o que caiu do alto): 'n' blocos a partir de (x, z) no rumo (dx, dz), em y = 1. */
	private static void deitado(Volume v, int x, int z, int dx, int dz, int n, Peca peca) {
		for (int i = 0; i < n; i++) {
			int xi = x + dx * i;
			int zi = z + dz * i;
			if (v.dentro(xi, 1, zi) && !v.em(xi, 1, zi).solida() && v.em(xi, 0, zi).solida()) {
				v.por(xi, 1, zi, peca);
			}
		}
	}

	// ------------------------------------------------------------------------------------------------- a fonte
	private static void fonte(Volume v, int c, int k, int meia, int e, SplittableRandom r) {
		int rb = Math.max(3, meia - (r.nextDouble() < 0.4 ? 2 : 1));
		double falhaDaBorda = new double[] {0.03, 0.12, 0.3}[e];
		for (int x = c - rb - 1; x <= c + rb + 1; x++) {
			for (int z = k - rb - 1; z <= k + rb + 1; z++) {
				double rho = Math.hypot(x - c, z - k);
				if (rho < rb - 0.5) {
					// o fundo seco: o concreto rachado, o chão do bioma que entrou com o vento, folhas e entulho
					double u = r.nextDouble();
					v.por(x, 0, z, u < 0.22 ? Peca.CHAO : u < 0.4 ? Peca.CONCRETO : Peca.BASE);
				} else if (rho < rb + 0.5) {
					// a borda de pedra, com falhas
					v.por(x, 0, z, Peca.PEDRA);
					if (r.nextDouble() >= falhaDaBorda) {
						v.por(x, 1, z, r.nextDouble() < 0.25 + 0.2 * e ? Peca.PEDRA_RACHADA : Peca.PEDRA);
					} else {
						v.por(x, 1, z, Peca.ENTULHO_LAJE);
					}
				}
			}
		}
		// a bacia de dentro, mais alta (35%): o anel de pedra de raio 2 em volta do pedestal
		boolean dentro = rb >= 5 && r.nextDouble() < 0.35;
		if (dentro) {
			for (int x = c - 2; x <= c + 2; x++) {
				for (int z = k - 2; z <= k + 2; z++) {
					double rho = Math.hypot(x - c, z - k);
					if (rho >= 1.5 && rho < 2.5 && r.nextDouble() >= falhaDaBorda) {
						v.por(x, 1, z, Peca.PEDRA_LAJE);
					}
				}
			}
		}
		// o pedestal com a taça e a bica (no arruinado, quebrado; os pedaços da taça no fundo)
		int alto = e == 2 ? 1 : 2 + r.nextInt(3);
		for (int y = 1; y <= alto; y++) {
			v.por(c, y, k, Peca.PEDRA);
		}
		if (e < 2) {
			int taca = alto + 1;
			v.por(c, taca, k, Peca.PEDRA);
			for (int[] p : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				if (e == 0 || r.nextDouble() < 0.6) {
					v.por(c + p[0], taca, k + p[1], Peca.PEDRA_LAJE);
				}
			}
			if (r.nextDouble() < 0.5) {
				// a segunda taça, menor, em cima da coluna fina, e o remate (no danificado, quebrado na coluna)
				v.por(c, taca + 1, k, Peca.PEDRA_LISA);
				v.por(c, taca + 2, k, Peca.PEDRA_LISA);
				if (e == 0) {
					v.por(c, taca + 3, k, Peca.PEDRA_LAJE);
					v.por(c, taca + 4, k, Peca.PEDRA_MURO);
				} else {
					deitado(v, c + 2, k - 1, 0, 1, 1, Peca.PEDRA_LAJE);
				}
			} else if (e == 0 || r.nextBoolean()) {
				// a bica de cima: o cano enferrujado
				v.por(c, taca + 1, k, Peca.POSTE);
			}
		} else {
			deitado(v, c + 1, k + 1, 1, 0, 2, Peca.PEDRA_LAJE);
			deitado(v, c - 2, k, 0, 1, 1, Peca.PEDRA);
		}
		// as bicas da borda: o pilarzinho e o cano para dentro (4 ou 8; algumas quebradas, sem o cano)
		int bicas = r.nextDouble() < 0.5 ? 4 : 8;
		for (int i = 0; i < bicas; i++) {
			double a = 2 * Math.PI * i / bicas;
			int x = c + (int) Math.round(rb * Math.cos(a));
			int z = k + (int) Math.round(rb * Math.sin(a));
			if (!v.em(x, 1, z).solida() || v.em(x, 1, z) == Peca.ENTULHO_LAJE) {
				continue;
			}
			if (r.nextDouble() < 0.25 * e) {
				continue;
			}
			v.por(x, 2, z, Peca.PEDRA_MURO);
			int dx = (int) -Math.signum(Math.round(Math.cos(a) * 2));
			int dz = (int) -Math.signum(Math.round(Math.sin(a) * 2));
			if ((dx == 0 || dz == 0) && r.nextDouble() >= 0.3 * e) {
				v.por(x + dx, 2, z + dz, Peca.CANO, dx != 0 ? 1 : 0);
			}
		}
		// os canos enferrujados do fundo, à mostra (o vergalhão e o cano), de uma bica até o pedestal
		if (r.nextDouble() < 0.6) {
			int dx = r.nextBoolean() ? 1 : -1;
			for (int i = 2; i < rb; i++) {
				if (!v.em(c + dx * i, 1, k).solida() && r.nextDouble() > 0.15 * e) {
					v.por(c + dx * i, 1, k, r.nextDouble() < 0.5 ? Peca.CANO : Peca.VERGALHAO, 1);
				}
			}
		}
		cacos(v, 2 + 3 * e + r.nextInt(3), c - rb + 1, k - rb + 1, c + rb - 1, k + rb - 1, r);
	}

	// ------------------------------------------------------------------------------------------------ o obelisco
	private static void obelisco(Volume v, int c, int k, int e, SplittableRandom r) {
		// a base: o degrau de 5 por 5 e o de 3 por 3
		quadrado(v, c, k, 2, 1, Peca.PEDRA);
		quadrado(v, c, k, 1, 2, Peca.PEDRA_LISA);
		int fuste = 9 + r.nextInt(5);
		int topo = 2 + fuste;
		int ponta = 3;
		int corte = e == 0 ? topo + ponta : e == 1 ? topo - 1 - r.nextInt(3) : 3 + fuste / 3 + r.nextInt(2);
		for (int y = 3; y <= topo && y <= corte; y++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean racha = r.nextDouble() < 0.12 + 0.18 * e;
					v.por(c + dx, y, k + dz, racha ? Peca.PEDRA_RACHADA : Peca.PEDRA);
				}
			}
		}
		if (corte > topo) {
			v.por(c, topo + 1, k, Peca.PEDRA_LISA);
			v.por(c, topo + 2, k, Peca.PEDRA_MURO);
		} else {
			// a parte de cima caída na plataforma, deitada para um lado (e o entulho em volta do pé)
			int[] rumo = new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}[r.nextInt(4)];
			int sobra = Math.min(topo - corte, Math.max(v.largura, v.profundidade) / 2 - 3);
			deitado(v, c + rumo[0] * 3, k + rumo[1] * 3, rumo[0], rumo[1], sobra, Peca.PEDRA_RACHADA);
			cacos(v, 4 + 4 * e, c - 3, k - 3, c + 3, k + 3, r);
		}
	}

	/** O quadrado de meio lado 'm' em volta de (c, k) no nível y. */
	private static void quadrado(Volume v, int c, int k, int m, int y, Peca peca) {
		for (int dx = -m; dx <= m; dx++) {
			for (int dz = -m; dz <= m; dz++) {
				v.por(c + dx, y, k + dz, peca);
			}
		}
	}

	// -------------------------------------------------------------------------------------------------- a coluna
	private static void coluna(Volume v, int c, int k, int e, SplittableRandom r) {
		quadrado(v, c, k, 2, 1, Peca.PEDRA);
		quadrado(v, c, k, 1, 2, Peca.PEDRA);
		int fuste = 7 + r.nextInt(4);
		int topo = 2 + fuste;
		int corte = e == 2 && r.nextDouble() < 0.5 ? 3 + fuste / 2 : topo;
		// o fuste em cruz (o redondo possível em blocos), de pedra lisa no meio
		for (int y = 3; y <= corte; y++) {
			v.por(c, y, k, Peca.PEDRA_LISA);
			for (int[] p : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
				v.por(c + p[0], y, k + p[1], r.nextDouble() < 0.1 + 0.15 * e ? Peca.PEDRA_RACHADA : Peca.PEDRA);
			}
		}
		if (corte < topo) {
			// a coluna partida: o resto e a estátua no chão
			deitado(v, c + 3, k - 1, 0, 1, 3, Peca.PEDRA_LISA);
			deitado(v, c - 3, k + 1, 0, 1, 2, Peca.PEDRA);
			cacos(v, 6, c - 4, k - 4, c + 4, k + 4, r);
			return;
		}
		// o capitel e a estátua: as pernas, o corpo, os braços, a cabeça
		quadrado(v, c, k, 1, topo + 1, Peca.PEDRA_LAJE);
		v.por(c, topo + 1, k, Peca.PEDRA);
		int pe = topo + 2;
		v.por(c, pe, k, Peca.PEDRA_MURO);
		if (e == 2) {
			// só as pernas ficaram; o corpo caiu na plataforma
			deitado(v, c - 1, k + 3, 1, 0, 2, Peca.PEDRA);
			cacos(v, 4, c - 4, k - 4, c + 4, k + 4, r);
			return;
		}
		v.por(c, pe + 1, k, Peca.PEDRA);
		v.por(c, pe + 2, k, Peca.PEDRA);
		boolean bracoErguido = r.nextBoolean();
		v.por(c - 1, pe + 2, k, Peca.PEDRA_MURO);
		if (e == 0 || r.nextBoolean()) {
			v.por(c + 1, pe + 2, k, Peca.PEDRA_MURO);
			if (bracoErguido) {
				v.por(c + 1, pe + 3, k, Peca.PEDRA_MURO);
			}
		} else {
			deitado(v, c + 2, k - 3, 1, 0, 1, Peca.PEDRA_MURO);
		}
		if (e == 0) {
			v.por(c, pe + 3, k, Peca.PEDRA_MURO);
		} else {
			// a cabeça caiu
			deitado(v, c - 3, k - 2, 1, 0, 1, Peca.PEDRA_LAJE);
			cacos(v, 2, c - 4, k - 4, c + 4, k + 4, r);
		}
	}

	// ------------------------------------------------------------------------------------------- a estátua equestre
	private static void equestre(Volume v, int c, int k, int e, SplittableRandom r) {
		// o pedestal comprido (3 de largura, 9 ao longo de z), 4 de altura: a base de pedra e o corpo de pedra lisa, rachado
		for (int dz = -4; dz <= 4; dz++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int y = 1; y <= 4; y++) {
					v.por(c + dx, y, k + dz, y == 1 ? Peca.PEDRA : r.nextDouble() < 0.1 + 0.1 * e ? Peca.PEDRA_RACHADA : Peca.PEDRA_LISA);
				}
			}
		}
		int y0 = 5;
		boolean empinado = r.nextDouble() < 0.35;
		// as patas de trás (o muro fino, 2 de altura) e o corpo de 2 de altura; empinado, a frente sobe 1 e as patas da frente
		// ficam no ar, dobradas debaixo do peito
		v.por(c, y0, k + 2, Peca.PEDRA_MURO);
		v.por(c, y0 + 1, k + 2, Peca.PEDRA_MURO);
		int frente = k - 3;
		if (!empinado) {
			v.por(c, y0, k - 3, Peca.PEDRA_MURO);
			v.por(c, y0 + 1, k - 3, Peca.PEDRA_MURO);
			for (int dz = -3; dz <= 2; dz++) {
				v.por(c, y0 + 2, k + dz, Peca.PEDRA);
				v.por(c, y0 + 3, k + dz, Peca.PEDRA);
			}
		} else {
			for (int dz = 0; dz <= 2; dz++) {
				v.por(c, y0 + 2, k + dz, Peca.PEDRA);
				v.por(c, y0 + 3, k + dz, Peca.PEDRA);
			}
			for (int dz = -3; dz <= -1; dz++) {
				v.por(c, y0 + 3, k + dz, Peca.PEDRA);
				v.por(c, y0 + 4, k + dz, Peca.PEDRA);
			}
			v.por(c, y0 + 2, k - 3, Peca.PEDRA_MURO);
		}
		int lombo = empinado ? y0 + 4 : y0 + 3;
		// o rabo, o pescoço e a cabeça (para a frente, o focinho de laje)
		v.por(c, y0 + 3, k + 3, Peca.PEDRA_MURO);
		v.por(c, y0 + 2, k + 3, Peca.PEDRA_MURO);
		boolean semCabeca = e == 2 && r.nextBoolean();
		if (!semCabeca) {
			v.por(c, lombo + 1, frente, Peca.PEDRA);
			v.por(c, lombo + 2, frente, Peca.PEDRA);
			v.por(c, lombo + 2, frente - 1, Peca.PEDRA_LAJE);
		} else {
			deitado(v, c + 3, k - 5, 0, 1, 2, Peca.PEDRA);
		}
		// o cavaleiro: as pernas na sela, o corpo, a cabeça e o braço com a espada erguida (o vergalhão enferrujado); no estrago,
		// caído na plataforma
		int sela = empinado ? k : k - 1;
		int ys = (empinado ? y0 + 3 : y0 + 3) + 1;
		if (e == 2) {
			deitado(v, c - 3, k + 1, 0, 1, 3, Peca.PEDRA);
			cacos(v, 5, c - 4, k - 5, c + 4, k + 5, r);
			return;
		}
		v.por(c, ys, sela, Peca.PEDRA);
		v.por(c, ys + 1, sela, Peca.PEDRA);
		v.por(c, ys + 2, sela, Peca.PEDRA_MURO);
		if (e == 0 || r.nextBoolean()) {
			v.por(c + 1, ys + 1, sela, Peca.PEDRA_MURO);
			v.por(c + 1, ys + 2, sela, Peca.VERGALHAO);
			v.por(c + 1, ys + 3, sela, Peca.VERGALHAO);
		} else {
			deitado(v, c + 3, k + 2, 0, 1, 2, Peca.VERGALHAO);
		}
		cacos(v, 1 + 2 * e, c - 4, k - 5, c + 4, k + 5, r);
	}

	// --------------------------------------------------------------------------------------- a torre do relógio
	private static void relogio(Volume v, int c, int k, int e, SplittableRandom r) {
		int topo = 10 + r.nextInt(4);
		int corte = e == 2 ? topo - 3 - r.nextInt(3) : topo;
		for (int y = 1; y <= corte; y++) {
			for (int dx = -1; dx <= 1; dx++) {
				for (int dz = -1; dz <= 1; dz++) {
					boolean canto = Math.abs(dx) == 1 && Math.abs(dz) == 1;
					boolean meio = dx == 0 && dz == 0;
					// as frestas no meio da altura, nas quatro faces (menos na base)
					boolean fresta = !canto && !meio && y % 4 == 2 && y > 2 && y < topo - 2;
					v.por(c + dx, y, k + dz, meio ? Peca.AR : canto ? Peca.PILAR : fresta ? Peca.AR : y == 1 ? Peca.BASE : Peca.PAREDE);
				}
			}
		}
		if (corte < topo) {
			// o alto desabou: os tijolos no pé da torre
			cacos(v, 8, c - 3, k - 3, c + 3, k + 3, r);
			deitado(v, c + 2, k - 2, 0, 1, 3, Peca.PAREDE);
			return;
		}
		// os relógios parados nas quatro faces, perto do alto (no danificado, falta um, caído no chão)
		int yr = topo - 1;
		int[][] faces = {{0, -2, 0}, {2, 0, 1}, {0, 2, 2}, {-2, 0, 3}};
		int falta = e == 1 ? r.nextInt(4) : -1;
		for (int i = 0; i < 4; i++) {
			int[] f = faces[i];
			if (i == falta) {
				v.porSeVazio(c + f[0] + (f[0] == 0 ? 1 : 0), 1, k + f[1] + (f[1] == 0 ? 1 : 0), Peca.RELOGIO, f[2]);
				continue;
			}
			v.por(c + f[0] / 2, yr, k + f[1] / 2, Peca.PAREDE);
			v.por(c + f[0], yr, k + f[1], Peca.RELOGIO, f[2]);
		}
		// o telhado: a laje e a ponta de telha (no danificado, só a laje)
		quadrado(v, c, k, 1, topo + 1, Peca.LAJE);
		if (e == 0) {
			v.por(c, topo + 2, k, Peca.TELHA);
			v.por(c, topo + 3, k, Peca.POSTE);
		}
		cacos(v, 1 + 2 * e, c - 4, k - 4, c + 4, k + 4, r);
	}

	// ------------------------------------------------------------------------------------ a escultura de aço
	private static void escultura(Volume v, int c, int k, int e, SplittableRandom r) {
		// a base de concreto e o pilar de viga
		quadrado(v, c, k, 1, 1, Peca.CONCRETO);
		int alto = 9 + r.nextInt(4);
		int corte = e == 2 ? 4 + r.nextInt(3) : alto;
		for (int y = 2; y <= corte; y++) {
			v.por(c, y, k, Peca.VIGA_Y);
		}
		// as chapas em espiral em volta do pilar, duas a cada volta de 90 graus
		int[][] lados = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};
		int giro = r.nextInt(4);
		for (int y = 3; y <= corte; y++) {
			int[] l = lados[(giro + (y - 3) / 2) & 3];
			if (r.nextDouble() < 0.15 + 0.25 * e) {
				continue;
			}
			v.por(c + l[0], y, k + l[1], Peca.CHAPA);
		}
		// os braços: a viga deitada a meia altura, para os dois lados (com a ponta virada para cima)
		int yb = 4 + r.nextInt(3);
		if (yb <= corte) {
			for (int i = 1; i <= 3; i++) {
				v.por(c + i, yb, k, Peca.VIGA_X);
			}
			v.por(c + 3, yb + 1, k, Peca.VIGA_Y);
			v.por(c + 3, yb + 2, k, Peca.VIGA_Y);
			if (e < 2) {
				for (int i = 1; i <= 2; i++) {
					v.por(c, yb + 3, k - i, Peca.VIGA_Z);
				}
			}
		}
		if (e > 0) {
			// as chapas que caíram, no chão; no arruinado, o alto deitado
			for (int i = 0; i < 2 + 2 * e; i++) {
				int x = c - 3 + r.nextInt(7);
				int z = k - 3 + r.nextInt(7);
				if (!v.em(x, 1, z).solida()) {
					v.por(x, 1, z, Peca.CHAPA);
				}
			}
			if (e == 2) {
				deitado(v, c - 1, k + 3, -1, 0, Math.min(4, alto - corte), Peca.VIGA_X);
			}
		}
	}
}
