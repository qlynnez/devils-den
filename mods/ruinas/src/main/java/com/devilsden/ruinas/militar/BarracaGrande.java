package com.devilsden.ruinas.militar;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;

import com.devilsden.ruinas.estrada.FichaDosFios;
import com.devilsden.ruinas.industria.Material;
import com.devilsden.ruinas.industria.Obra;

/**
 * A BARRACA GRANDE DE CAMPANHA (a decoração parte 3, a frente 2B, 30/10/2026; a ficha MI 11; tudo PROPOSTA do agente): a barraca de duas
 * águas com paredes, de 6 de largura × 8 a 10 de fundo, no núcleo da base, de frente para a portaria (a entrada em v0, o fundo em v0 + fundo
 * − 1): as paredes de lona de pé com 2 blocos (as varas a cada 3), o teto em rampa até a cumeeira a 4 do chão (o jogador anda de pé dentro:
 * 2 de vão debaixo das rampas de baixo, 3 debaixo das de cima), as varas do meio debaixo da cumeeira, a entrada de 2 com a aba enrolada em
 * cima, o fundo fechado. A VOCAÇÃO: o HOSPITAL (a cruz vermelha no quadrado branco nas duas águas; os catres em duas fileiras, as caixas, os
 * galões), o COMANDO (as mesas dobráveis emendadas, o rádio de campanha, o mapa de operações no cavalete; o gerador do lado de fora com o cabo
 * no chão até a porta) e o DORMITÓRIO (os catres, os coturnos, as mochilas). A ARRIADA (as varas do meio quebradas, a lona caída por cima de
 * tudo, só as pontas de pé) e a RASGADA (o teto aberto em buracos). A lona verde-oliva ou areia (a do acampamento da base).
 */
public final class BarracaGrande {
	public enum Vocacao {
		HOSPITAL, COMANDO, DORMITORIO
	}

	/** A largura (de través da cumeeira). */
	public static final int LARGURA = 6;
	/** A chance de uma base ter a barraca grande (a ficha: 35% dos batalhões e das bases aéreas, 15% dos postos), a arriada e a rasgada. */
	static final double NO_POSTO = 0.15;
	static final double NO_BATALHAO = 0.35;
	static final double ARRIADA = 0.20;
	static final double ARRIADA_NO_RUIM = 0.15;
	static final double RASGADA = 0.20;

	/** O que foi desenhado: a vocação, a arriada, a rasgada, quantos catres e se o gerador ficou com o cabo. */
	public record Feita(Vocacao vocacao, boolean arriada, boolean rasgada, int catres, boolean gerador, boolean cabo) {
	}

	private BarracaGrande() {
	}

	/** A barraca grande no retângulo (u0, v0)-(u0 + 5, v0 + fundo − 1) da obra (o lado de fora livre de 1 em volta). */
	static Feita desenhar(Obra o, int u0, int v0, int fundo, Vocacao voc, boolean arriada, boolean rasgada, int cor, SplittableRandom r) {
		int ultimo = fundo - 1;
		// as paredes compridas (de pé, ao longo do fundo: o dir 1), com a vara a cada 3
		for (int b = 0; b <= ultimo; b++) {
			for (int a : new int[] {0, LARGURA - 1}) {
				boolean vara = b % 3 == 0;
				for (int y = 1; y <= 2; y++) {
					if (vara) {
						o.por(u0 + a, y, v0 + b, Material.VARA, 1, 0);
					} else {
						o.por(u0 + a, y, v0 + b, Material.LONA, 1, Material.lona(cor, 2));
					}
				}
			}
			// o teto: as rampas de baixo (y 3) e as de cima (y 4), subindo para a cumeeira entre a 2 e a 3
			o.por(u0 + 1, 3, v0 + b, Material.LONA, 1, Material.lona(cor, 0));
			o.por(u0 + 4, 3, v0 + b, Material.LONA, 3, Material.lona(cor, 0));
			o.por(u0 + 2, 4, v0 + b, Material.LONA, 1, Material.lona(cor, 0));
			o.por(u0 + 3, 4, v0 + b, Material.LONA, 3, Material.lona(cor, 0));
		}
		// a frente (a entrada de 2 no meio, a aba enrolada em cima) e o fundo fechado (ao longo de u: o dir 0)
		for (int a = 1; a <= 4; a++) {
			boolean entrada = a == 2 || a == 3;
			for (int y = 1; y <= 2; y++) {
				if (!entrada) {
					o.por(u0 + a, y, v0, Material.LONA, 0, Material.lona(cor, 2));
				}
				o.por(u0 + a, y, v0 + ultimo, Material.LONA, 0, Material.lona(cor, 2));
			}
		}
		for (int a = 2; a <= 3; a++) {
			o.por(u0 + a, 3, v0, Material.LONA, 0, Material.lona(cor, 4));
			o.por(u0 + a, 3, v0 + ultimo, Material.LONA, 0, Material.lona(cor, 2));
		}
		// as varas do meio, debaixo da cumeeira (a cada 3, de 1 a 3 de alto)
		for (int b = 3; b < ultimo; b += 3) {
			for (int y = 1; y <= 3; y++) {
				o.por(u0 + 2, y, v0 + b, Material.VARA, 1, 0);
			}
		}
		// a vocação por dentro
		int catres = 0;
		boolean gerador = false;
		boolean cabo = false;
		switch (voc) {
			case HOSPITAL -> {
				// a cruz vermelha nas duas águas, no meio do fundo
				int bc = Math.max(1, ultimo / 2);
				o.por(u0 + 1, 3, v0 + bc, Material.LONA, 1, Material.lona(cor, 3));
				o.por(u0 + 4, 3, v0 + bc, Material.LONA, 3, Material.lona(cor, 3));
				catres = fileiras(o, u0, v0, ultimo, 0.75, r);
				o.por(u0 + 3, 1, v0 + ultimo - 1, Material.CAIXA_MILITAR, 2, Campanha.formaDaCaixa(r, true));
				o.porSeVazio(u0 + 3, 1, v0 + ultimo - 2, Material.GALOES, 1);
				if (r.nextDouble() < 0.4) {
					gerador = true;
					cabo = gerador(o, u0, v0, r);
				}
			}
			case COMANDO -> {
				// as mesas emendadas ao longo do fundo, o rádio no chão ao lado, o mapa no cavalete virado para a entrada
				for (int b = 2; b <= Math.min(4, ultimo - 2); b++) {
					if (o.em(u0 + 3, 1, v0 + b) == Material.NADA) {
						o.por(u0 + 3, 1, v0 + b, Material.MESA_DOBRAVEL, 1, 0);
					}
				}
				o.por(u0 + 4, 1, v0 + 2, Material.RADIO_DE_CAMPANHA, 3, r.nextDouble() < 0.5 ? 0 : 2);
				int mapa = r.nextDouble() < 0.15 ? 6 : 5;
				o.por(u0 + 2, 1, v0 + ultimo - 1, Material.MAPA, 0, mapa);
				o.porSeVazio(u0 + 1, 1, v0 + ultimo - 1, Material.CAIXA_MILITAR, 1);
				gerador = true;
				cabo = gerador(o, u0, v0, r);
			}
			case DORMITORIO -> {
				catres = fileiras(o, u0, v0, ultimo, 0.9, r);
				for (int b = 1; b < ultimo; b++) {
					for (int a : new int[] {2, 3}) {
						if (o.em(u0 + a, 1, v0 + b) != Material.NADA) {
							continue;
						}
						double u = r.nextDouble();
						if (u < 0.22) {
							o.por(u0 + a, 1, v0 + b, Material.COTURNOS, r.nextInt(4), Campanha.formaDosCoturnos(r));
						} else if (u < 0.34) {
							o.por(u0 + a, 1, v0 + b, Material.EQUIPAMENTO, r.nextInt(4), Campanha.formaDoEquipamento(r, false));
						}
					}
				}
			}
		}
		if (arriada) {
			arriar(o, u0, v0, ultimo, cor, r);
		} else if (rasgada) {
			rasgar(o, u0, v0, ultimo, cor, r);
		}
		return new Feita(voc, arriada, !arriada && rasgada, catres, gerador, cabo);
	}

	/** Os catres em duas fileiras, encostados nas paredes compridas (a 1 e a 4), de 1 a ultimo − 1, na chance 'cheio'. */
	private static int fileiras(Obra o, int u0, int v0, int ultimo, double cheio, SplittableRandom r) {
		int n = 0;
		for (int b = 1; b < ultimo; b++) {
			for (int a : new int[] {1, 4}) {
				if (o.em(u0 + a, 1, v0 + b) == Material.NADA && r.nextDouble() < cheio) {
					o.por(u0 + a, 1, v0 + b, Material.CATRE, 1, 0);
					n++;
				}
			}
		}
		return n;
	}

	/** O gerador do lado de fora, ao lado da entrada, e às vezes o cabo no chão até a porta (o nó dos fios em cima dele: a base 7). */
	private static boolean gerador(Obra o, int u0, int v0, SplittableRandom r) {
		int gu = u0 - 1;
		int gv = v0 + 1;
		if (o.em(gu, 1, gv).solido() || o.em(gu, 2, gv).solido()) {
			return false;
		}
		boolean amarelo = r.nextDouble() < 0.3;
		boolean comCabo = !amarelo && r.nextDouble() < 0.6;
		o.por(gu, 1, gv, Material.GERADOR, r.nextInt(4), Campanha.formaDoGerador(r, amarelo, comCabo));
		if (!comCabo) {
			return false;
		}
		o.por(gu, 2, gv, Material.NO_DOS_FIOS);
		List<double[]> pontos = new ArrayList<>();
		pontos.add(new double[] {gu + 0.5, 1.25, gv + 0.5});
		pontos.add(new double[] {gu + 0.6, 1.03, gv - 0.3});
		pontos.add(new double[] {u0 + 1.2 + r.nextDouble() * 0.6, 1.03, v0 - 0.6});
		pontos.add(new double[] {u0 + 2.6, 1.03, v0 + 0.4});
		for (FichaDosFios.Fio f : FichaDosFios.noChao(pontos, FichaDosFios.Material.CABO)) {
			o.prenderFio(gu, 2, gv, f);
		}
		return true;
	}

	/** A ARRIADA: as pontas (a frente e o fundo) de pé; no meio, o teto e as varas no chão, a lona por cima dos catres e do chão. */
	private static void arriar(Obra o, int u0, int v0, int ultimo, int cor, SplittableRandom r) {
		for (int b = 1; b < ultimo; b++) {
			for (int a = 0; a < LARGURA; a++) {
				for (int y = 2; y <= 4; y++) {
					Material m = o.em(u0 + a, y, v0 + b);
					if (m == Material.LONA || m == Material.VARA) {
						o.tirar(u0 + a, y, v0 + b);
					}
				}
				Material m = o.em(u0 + a, 1, v0 + b);
				// o que fica de pé dentro (o catre, a mesa, o rádio, o mapa no cavalete, a caixa, os cunhetes) fica DEBAIXO da lona caída: a
				// arriada sobre (a 1ª rodada de fotos, 30/10/2026: as mesas da barraca de comando ficavam de pé em cima da lona)
				if (m == Material.CATRE || m == Material.MESA_DOBRAVEL || m == Material.RADIO_DE_CAMPANHA || m == Material.MAPA
						|| m == Material.CAIXA_MILITAR || m == Material.CUNHETES) {
					o.por(u0 + a, 1, v0 + b, Material.LONA, r.nextInt(4), Material.lona(cor, 6));
				} else if (m == Material.LONA || m == Material.VARA || m == Material.NADA || m == Material.COTURNOS || m == Material.EQUIPAMENTO
						|| m == Material.GALOES) {
					o.por(u0 + a, 1, v0 + b, Material.LONA, r.nextInt(4), Material.lona(cor, 5));
				}
			}
		}
	}

	/** A RASGADA: dois a quatro buracos no teto (a rampa sai; a vizinha fica rasgada). */
	private static void rasgar(Obra o, int u0, int v0, int ultimo, int cor, SplittableRandom r) {
		int buracos = 2 + r.nextInt(3);
		for (int k = 0; k < buracos; k++) {
			int b = 1 + r.nextInt(Math.max(1, ultimo - 1));
			int a = 1 + r.nextInt(4);
			int y = a == 1 || a == 4 ? 3 : 4;
			if (o.em(u0 + a, y, v0 + b) == Material.LONA) {
				o.tirar(u0 + a, y, v0 + b);
			}
			int bv = Math.min(ultimo, b + 1);
			if (o.em(u0 + a, y, v0 + bv) == Material.LONA) {
				int dir = Obra.dir(o.codigoEm(u0 + a, y, v0 + bv));
				o.por(u0 + a, y, v0 + bv, Material.LONA, dir, Material.lona(cor, 1));
			}
		}
	}
}
