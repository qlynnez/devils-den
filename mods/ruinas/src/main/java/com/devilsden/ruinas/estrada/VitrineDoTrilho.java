package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A VITRINE da ferrovia (M4A1a): onde o /dd ferrovia vitrine põe cada bloco, e os trechos de exemplo da prévia vista de
 * cima (GeometriaDoTrilhoTest). Conta pura, em coordenadas relativas ao canto da vitrine.
 *
 * ⚠ {@link #pernas} faz os donos de uma polilinha de pernas com a mesma conta inteira do desenho (trilho.md 13), mas NÃO é
 * o Desenho da rede: serve à vitrine e à prévia. A construção no chunk (rodada 2) usa os donos do Desenho, ligados às
 * formas por FormasDoTrilho.indice.
 */
public final class VitrineDoTrilho {
	/** O espaço entre as peças da grade: o desenho passa 1,4 bloco de cada lado do dono, e sobra 1,2 bloco livre entre dois. */
	public static final int PASSO = 4;
	/** Os níveis mostrados (o topo do lastro a 0, 6 e 14 px no bloco) e os dois dormentes. */
	public static final int[] NIVEIS = {0, 3, 7};

	public enum Tipo { TRILHO, PASSAGEM, PARA_CHOQUE, TRILHO_SOLTO, TRELICA }

	/**
	 * Um bloco da vitrine: a coluna (x, z), dy blocos acima do chão da vitrine e o que vai nela. TRILHO: a forma global,
	 * o nível, com ou sem os trilhos e o dormente; PASSAGEM: a forma, a laje e o piso (o índice de ModelosDoTrilho.PISOS);
	 * PARA_CHOQUE: o rumo, o nível e o dormente; TRILHO_SOLTO: o rumo e a pose; TRELICA: o eixo e a peça (0 sobe, 1 desce,
	 * 2 cruz).
	 */
	public record Lugar(int x, int dy, int z, Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, int piso, boolean metade, int rumo,
			boolean erguido, boolean eixoZ, int peca) {
		static Lugar trilho(int x, int dy, int z, int forma, int nivel, boolean madeira) {
			return new Lugar(x, dy, z, Tipo.TRILHO, forma, nivel, true, madeira, 0, false, 0, false, false, 0);
		}
	}

	/** Um dono de um trecho: a coluna e a forma global. */
	public record Dono(int x, int z, int forma) {
	}

	private VitrineDoTrilho() {
	}

	/**
	 * Os donos de uma polilinha que começa no meio do bloco (x0, z0). Cada perna é {dx, dz, k}: k vezes o passo primitivo
	 * (dx, dz) da família. Em cada passo t do eixo dominante, a coluna v = floorDiv(2·b·t + q, 2·q) (o meio arredonda para
	 * cima) e o desvio 16·(b·t − q·v)/q; o vértice entre duas pernas leva a dobra.
	 */
	public static List<Dono> pernas(int x0, int z0, int[]... pernas) {
		List<Dono> donos = new ArrayList<>();
		int sx = x0, sz = z0;
		for (int i = 0; i < pernas.length; i++) {
			int dx = pernas[i][0], dz = pernas[i][1], k = pernas[i][2];
			boolean emX = Math.abs(dx) >= Math.abs(dz);
			int q = Math.max(Math.abs(dx), Math.abs(dz));
			int sa = Integer.signum(emX ? dx : dz), b = emX ? dz : dx;
			int direcao = FormasDoTrilho.direcao(dx, dz);
			for (int t = 0; t <= k * q; t++) {
				if (t == k * q && i < pernas.length - 1) {
					break;
				}
				long num = (long) b * t;
				int v = (int) Math.floorDiv(2 * num + q, 2L * q);
				int desvio = (int) (16 * (num - (long) q * v) / q);
				int x = emX ? sx + sa * t : sx + v, z = emX ? sz + v : sz + sa * t;
				int forma;
				if (t == 0 && i > 0 && FormasDoTrilho.direcao(pernas[i - 1][0], pernas[i - 1][1]) != direcao) {
					forma = FormasDoTrilho.dobra(pernas[i - 1][0], pernas[i - 1][1], dx, dz);
				} else {
					forma = FormasDoTrilho.indice(direcao, desvio, -1, 0);
				}
				donos.add(new Dono(x, z, forma));
			}
			sx = emX ? sx + sa * k * q : sx + b * k;
			sz = emX ? sz + b * k : sz + sa * k * q;
		}
		return donos;
	}

	/**
	 * A virada de 45° em cordas (trilho.md 4): 'antes' passos de (1, 0), as cordas de 1/4, 1/2 e 3/4 com
	 * k_i = max(1, round(c_i·R/|v_i|)), e 'depois' passos de (1, 1).
	 */
	public static int[][] virada(double raio, int antes, int depois) {
		double[] c = {0.2313, 0.1989, 0.1607};
		int[][] v = {{4, 1}, {2, 1}, {4, 3}};
		int[][] l = new int[5][];
		l[0] = new int[] {1, 0, antes};
		for (int i = 0; i < 3; i++) {
			int k = (int) Math.max(1, Math.round(c[i] * raio / Math.hypot(v[i][0], v[i][1])));
			l[i + 1] = new int[] {v[i][0], v[i][1], k};
		}
		l[4] = new int[] {1, 1, depois};
		return l;
	}

	/**
	 * Uma agulha (o desvio do pátio): a linha reta de 'comprimento' passos em x e o desvio que sai dela no passo 'saida',
	 * em S de 4 × (4, 1) (afasta 4 blocos em 16) e segue paralelo. A linha ganha a coluna disputada, e o desvio perde as 2
	 * primeiras colunas: a agulha foi arrancada (trilho.md 4, a prioridade LINHA > PÁTIO > RAMAL).
	 */
	public static List<Dono> agulha(int x0, int z0, int comprimento, int saida) {
		List<Dono> linha = pernas(x0, z0, new int[] {1, 0, comprimento});
		List<Dono> desvio = pernas(x0 + saida, z0, new int[] {4, 1, 4}, new int[] {1, 0, comprimento - saida - 16});
		Set<Long> tomadas = new HashSet<>();
		for (Dono d : linha) {
			tomadas.add(chave(d.x(), d.z()));
		}
		List<Dono> todos = new ArrayList<>(linha);
		for (int i = 2; i < desvio.size(); i++) {
			Dono d = desvio.get(i);
			if (tomadas.add(chave(d.x(), d.z()))) {
				todos.add(d);
			}
		}
		return todos;
	}

	private static long chave(int x, int z) {
		return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
	}

	/**
	 * Tudo o que a vitrine põe, relativo ao canto (0, 0) e ao chão dela:
	 * - as FORMAS: as 76 (a forma i na coluna i % 10 e na linha i / 10 do painel), num painel por nível (0, 3 e 7, de oeste
	 *   para leste) e por dormente (madeira ao norte, concreto ao sul), a cada {@link #PASSO} blocos;
	 * - os EXTRAS (z ≥ 88): as 76 formas da passagem (o piso i % 5, a laje nas dezenas ímpares de 5), os para-choques nos 8
	 *   rumos (nível 0 de madeira e 3 de concreto), os trilhos soltos nos 16 rumos (deitados e erguidos), duas paredes de
	 *   treliça (a Warren de 10 × 5, em x e em z) e as três peças dela soltas, nos dois eixos;
	 * - os TRECHOS (x ≥ 160): a reta em x e em z, as duas diagonais, a virada de R = 48, a agulha e a rampa de 2 em 2 px.
	 */
	public static List<Lugar> lugares() {
		List<Lugar> l = new ArrayList<>();
		for (int s = 0; s < 2; s++) {
			for (int j = 0; j < NIVEIS.length; j++) {
				int px = j * (10 * PASSO + 8), pz = s * (8 * PASSO + 8);
				for (int i = 0; i < FormasDoTrilho.TODAS; i++) {
					l.add(Lugar.trilho(px + (i % 10) * PASSO, 0, pz + (i / 10) * PASSO, i, NIVEIS[j], s == 0));
				}
			}
		}
		for (int i = 0; i < FormasDoTrilho.TODAS; i++) {
			l.add(new Lugar((i % 10) * PASSO, 0, 88 + (i / 10) * PASSO, Tipo.PASSAGEM, i, 0, true, false, i % 5, (i / 5) % 2 == 1, 0, false, false, 0));
		}
		for (int r = 0; r < 8; r++) {
			l.add(new Lugar(48 + r * PASSO, 0, 88, Tipo.PARA_CHOQUE, 0, 0, true, true, 0, false, r, false, false, 0));
			l.add(new Lugar(48 + r * PASSO, 0, 92, Tipo.PARA_CHOQUE, 0, 3, true, false, 0, false, r, false, false, 0));
		}
		for (int r = 0; r < GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO; r++) {
			l.add(new Lugar(48 + r * PASSO, 0, 100, Tipo.TRILHO_SOLTO, 0, 0, true, false, 0, false, r, false, false, 0));
			l.add(new Lugar(48 + r * PASSO, 0, 104, Tipo.TRILHO_SOLTO, 0, 0, true, false, 0, false, r, true, false, 0));
		}
		for (int u = 0; u < 10; u++) {
			for (int v = 0; v < 5; v++) {
				int peca = u == v ? 0 : u == 9 - v ? 1 : -1;
				if (peca >= 0) {
					l.add(new Lugar(48 + u, v, 112, Tipo.TRELICA, 0, 0, true, false, 0, false, 0, false, false, peca));
					l.add(new Lugar(84, v, 88 + u, Tipo.TRELICA, 0, 0, true, false, 0, false, 0, false, true, peca));
				}
			}
		}
		for (int peca = 0; peca < 3; peca++) {
			l.add(new Lugar(64 + 2 * peca, 0, 116, Tipo.TRELICA, 0, 0, true, false, 0, false, 0, false, false, peca));
			l.add(new Lugar(72 + 2 * peca, 0, 116, Tipo.TRELICA, 0, 0, true, false, 0, false, 0, false, true, peca));
		}
		trecho(l, pernas(160, 0, new int[] {1, 0, 16}), 0, true);
		trecho(l, pernas(182, 0, new int[] {0, 1, 16}), 0, false);
		trecho(l, pernas(190, 0, new int[] {1, 1, 14}), 0, true);
		trecho(l, pernas(232, 0, new int[] {-1, 1, 14}), 3, false);
		trecho(l, pernas(160, 24, virada(48, 4, 6)), 0, true);
		trecho(l, agulha(160, 56, 36, 6), 0, false);
		List<Dono> rampa = pernas(160, 70, new int[] {1, 0, 32});
		for (int t = 0; t < rampa.size(); t++) {
			Dono d = rampa.get(t);
			l.add(Lugar.trilho(d.x(), t / 16, d.z(), d.forma(), (t / 2) % 8, true));
		}
		return l;
	}

	private static void trecho(List<Lugar> l, List<Dono> donos, int nivel, boolean madeira) {
		for (Dono d : donos) {
			l.add(Lugar.trilho(d.x(), 0, d.z(), d.forma(), nivel, madeira));
		}
	}
}
