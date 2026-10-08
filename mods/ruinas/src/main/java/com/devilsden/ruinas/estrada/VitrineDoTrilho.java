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
	/** Os níveis mostrados (o topo do lastro do dono a 2, 8 e 16 px no bloco: GeometriaDoTrilho.nivelDoDono) e os dois dormentes. */
	public static final int[] NIVEIS = {2, 8, 16};

	public enum Tipo { TRILHO, PASSAGEM, PARA_CHOQUE, TRILHO_SOLTO, TRELICA }

	/**
	 * Um bloco da vitrine: a coluna (x, z), dy blocos acima do chão da vitrine e o que vai nela. TRILHO: a forma global,
	 * o nível (2 a 17 px), a rampa (px, saída − entrada), com ou sem os trilhos, com ou sem os dormentes (sem os dois: só o
	 * lastro, 08/10/2026) e o dormente; PASSAGEM: a forma, a laje e o piso (o índice de ModelosDoTrilho.PISOS); PARA_CHOQUE:
	 * o rumo, a altura (0 a 7) e o dormente; TRILHO_SOLTO: o rumo e a pose; TRELICA: o eixo e a peça (0 sobe, 1 desce, 2 cruz).
	 */
	public record Lugar(int x, int dy, int z, Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, int piso, boolean metade, int rumo,
			boolean erguido, boolean eixoZ, int peca, int rampa, boolean dormentes) {
		static Lugar trilho(int x, int dy, int z, int forma, int nivel, boolean madeira) {
			return trilho(x, dy, z, forma, nivel, 0, madeira);
		}

		static Lugar trilho(int x, int dy, int z, int forma, int nivel, int rampa, boolean madeira) {
			return via(x, dy, z, forma, nivel, rampa, madeira, true, true);
		}

		/** O dono com o estado da via: inteiro (os trilhos e os dormentes), só os dormentes (só na reta) ou só o lastro (nenhum dos dois). */
		static Lugar via(int x, int dy, int z, int forma, int nivel, int rampa, boolean madeira, boolean trilhos, boolean dormentes) {
			return new Lugar(x, dy, z, Tipo.TRILHO, forma, nivel, trilhos && dormentes, madeira, 0, false, 0, false, false, 0, rampa, dormentes);
		}

		Lugar(int x, int dy, int z, Tipo tipo, int forma, int nivel, boolean trilhos, boolean madeira, int piso, boolean metade, int rumo,
				boolean erguido, boolean eixoZ, int peca) {
			this(x, dy, z, tipo, forma, nivel, trilhos, madeira, piso, metade, rumo, erguido, eixoZ, peca, 0, true);
		}

		/** O topo do lastro (px acima do chão da vitrine) do dono (TRILHO, na borda mais baixa) ou do para-choque; −1 nos outros. */
		public int topo() {
			return switch (this.tipo) {
				case TRILHO -> 16 * this.dy + this.nivel;
				case PARA_CHOQUE -> 16 * this.dy + GeometriaDoTrilho.nivelDoParaChoque(this.nivel);
				default -> -1;
			};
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
	 *   rumos (altura 0 de madeira e 3 de concreto), os trilhos soltos nos 16 rumos (deitados e erguidos), duas paredes de
	 *   treliça (a Warren de 10 × 5, em x e em z) e as três peças dela soltas, nos dois eixos;
	 * - os TRECHOS (x ≥ 160): a reta em x e em z, as duas diagonais, a virada de R = 48, a agulha e as RAMPAS da via
	 *   contínua (rampas()): a reta subindo 1 px por bloco, a do metrô 2 px por bloco, a diagonal e a virada de R = 48
	 *   subindo 1 px por passo, cada dono começando na altura em que o de trás acaba;
	 * - O SÓ O LASTRO (o lastro contínuo, 08/10/2026): as 76 formas só com o lastro nos níveis 2, 8 e 16 (três painéis a
	 *   partir de z = 128) e as RAMPAS ARRANCADAS (rampasArrancadas(), a partir de (160, 108)): as mesmas quatro rampas com o
	 *   meio sem os trilhos (a reta e a do metrô: inteira, só os dormentes, só o lastro e inteira de novo; a diagonal também;
	 *   na virada, as cordas e as dobras só com o lastro), para a foto do lastro sem degrau ao lado da via inteira.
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
		trecho(l, pernas(160, 0, new int[] {1, 0, 16}), 2, true);
		trecho(l, pernas(182, 0, new int[] {0, 1, 16}), 2, false);
		trecho(l, pernas(190, 0, new int[] {1, 1, 14}), 2, true);
		trecho(l, pernas(232, 0, new int[] {-1, 1, 14}), 8, false);
		trecho(l, pernas(160, 24, virada(48, 4, 6)), 2, true);
		trecho(l, agulha(160, 56, 36, 6), 2, false);
		for (List<Dono> r : rampas()) {
			rampa(l, r, r == rampas().get(1) ? 2 : 1, null);
		}
		// o só o lastro: as 76 formas nos níveis 2, 8 e 16 e as rampas com o meio arrancado (08/10/2026)
		for (int j = 0; j < NIVEIS.length; j++) {
			int px = j * (10 * PASSO + 8);
			for (int i = 0; i < FormasDoTrilho.TODAS; i++) {
				l.add(Lugar.via(px + (i % 10) * PASSO, 0, LASTRO_Z + (i / 10) * PASSO, i, NIVEIS[j], 0, true, false, false));
			}
		}
		for (List<Dono> r : rampasArrancadas()) {
			rampa(l, r, r == rampasArrancadas().get(1) ? 2 : 1, arrancado(r));
		}
		return l;
	}

	/** Os painéis das formas só com o lastro começam aqui (z), depois dos extras. */
	public static final int LASTRO_Z = 128;

	/**
	 * Uma coluna da BEIRA das rampas da vitrine (a beira da via, 08/10/2026): o lastro (ou o cascalho, na berma) inclinado, no
	 * bloco dy acima do chão da vitrine, com o nível e o padrão dos cantos (CantosDoLastro), a faixa da seção e o trecho (a rampa).
	 */
	public record Beira(int x, int z, int dy, int nivel, int cantos, PlanoDaFerrovia.Faixa faixa, int trecho) {
		/** Os 4 cantos (px acima do chão da vitrine, a ordem do CantosDoLastro). */
		public int[] cantosNoChao() {
			int[] k = CantosDoLastro.noBloco(this.nivel, this.cantos);
			return new int[] {16 * this.dy + k[0], 16 * this.dy + k[1], 16 * this.dy + k[2], 16 * this.dy + k[3]};
		}
	}

	/**
	 * A beira das rampas da vitrine (as de rampas() e as arrancadas), como o plano a faz no mundo: cada coluna a até 3,5 blocos
	 * do eixo de uma rampa (fora dos donos) fica na faixa pela distância ao passo do dono mais perto, e cada canto na altura que
	 * PlanoDaFerrovia.canto dá ao topo do lastro contínuo ali: o plano do passo do dono mais perto do PONTO (a entrada e a
	 * saída dele em linha reta, a mesma conta do modelo, sem a meia-esquadria da dobra). O vizinho divide o canto: sem degrau.
	 */
	public static List<Beira> beira() {
		List<List<Lugar>> trechos = new ArrayList<>();
		for (List<Dono> r : rampas()) {
			List<Lugar> l = new ArrayList<>();
			rampa(l, r, r == rampas().get(1) ? 2 : 1, null);
			trechos.add(l);
		}
		for (List<Dono> r : rampasArrancadas()) {
			List<Lugar> l = new ArrayList<>();
			rampa(l, r, r == rampasArrancadas().get(1) ? 2 : 1, arrancado(r));
			trechos.add(l);
		}
		Set<Long> ocupadas = new HashSet<>();
		for (List<Lugar> l : trechos) {
			for (Lugar d : l) {
				ocupadas.add(chave(d.x(), d.z()));
			}
		}
		List<Beira> saida = new ArrayList<>();
		Set<Long> vistas = new HashSet<>();
		for (List<Lugar> l : trechos) {
			for (Lugar d : l) {
				for (int dx = -4; dx <= 4; dx++) {
					for (int dz = -4; dz <= 4; dz++) {
						int x = d.x() + dx, z = d.z() + dz;
						if (ocupadas.contains(chave(x, z)) || !vistas.add(chave(x, z))) {
							continue;
						}
						// a coluna é do trecho mais perto (como no mundo, do trilho mais perto), e os cantos pelo plano dele
						List<Lugar> dela = null;
						double a = Double.MAX_VALUE;
						for (List<Lugar> t : trechos) {
							double e = pertoDoPasso(t, x + 0.5, z + 0.5)[1];
							if (e < a) {
								a = e;
								dela = t;
							}
						}
						PlanoDaFerrovia.Faixa f = PlanoDaFerrovia.faixa(a);
						if (f == PlanoDaFerrovia.Faixa.TALUDE) {
							continue;
						}
						int[] k = CantosDoLastro.aparados(new int[] {PlanoDaFerrovia.canto(f, pertoDoPasso(dela, x, z)[0]),
								PlanoDaFerrovia.canto(f, pertoDoPasso(dela, x + 1, z)[0]), PlanoDaFerrovia.canto(f, pertoDoPasso(dela, x + 1, z + 1)[0]),
								PlanoDaFerrovia.canto(f, pertoDoPasso(dela, x, z + 1)[0])});
						int menor = Math.min(Math.min(k[0], k[1]), Math.min(k[2], k[3]));
						saida.add(new Beira(x, z, CantosDoLastro.linha(menor), CantosDoLastro.nivel(menor), CantosDoLastro.padraoDe(k), f, trechos.indexOf(dela)));
					}
				}
			}
		}
		return saida;
	}

	/**
	 * O dono das rampas cujo passo (o segmento da entrada à saída, em blocos da vitrine) fica mais perto do ponto: {o topo do
	 * lastro (px acima do chão da vitrine) no pé da perpendicular, a distância (blocos)}.
	 */
	private static double[] pertoDoPasso(List<Lugar> donos, double x, double z) {
		double melhor = Double.MAX_VALUE, h = 0;
		for (Lugar d : donos) {
			if (Math.abs(d.x() + 0.5 - x) > 5 || Math.abs(d.z() + 0.5 - z) > 5) {
				continue;
			}
			double[][] p = GeometriaDoTrilho.pontasDoPasso(d.forma());
			double ax = d.x() + p[0][0] / 16, az = d.z() + p[0][1] / 16, bx = d.x() + p[1][0] / 16, bz = d.z() + p[1][1] / 16;
			double vx = bx - ax, vz = bz - az, t = Math.max(0, Math.min(1, ((x - ax) * vx + (z - az) * vz) / (vx * vx + vz * vz)));
			double dist = Math.hypot(x - ax - t * vx, z - az - t * vz);
			if (dist < melhor - 1e-9) {
				melhor = dist;
				double entrada = d.topo() + Math.max(0, -d.rampa()), saida = d.topo() + Math.max(0, d.rampa());
				h = entrada + t * (saida - entrada);
			}
		}
		return new double[] {h, melhor};
	}

	/**
	 * Os donos de uma rampa da vitrine, subindo 'sobe' px por passo no sentido das pernas, cada dono começando na altura em que
	 * o de trás acaba; 'estado' (null: todos inteiros) diz o estado de cada dono: 0 inteiro, 1 só os dormentes, 2 só o lastro.
	 */
	private static void rampa(List<Lugar> l, List<Dono> r, int sobe, int[] estado) {
		for (int t = 0; t < r.size(); t++) {
			Dono d = r.get(t);
			// a borda de entrada do dono t fica em 4 + sobe·t px, a de saída em 4 + sobe·(t + 1): o vizinho começa onde ele acaba
			int smin = 4 + sobe * t;
			int rampa = sobe * sentido(d, r, t);
			int e = estado == null ? 0 : estado[t];
			l.add(Lugar.via(d.x(), GeometriaDoTrilho.linhaDoDono(smin), d.z(), d.forma(), GeometriaDoTrilho.nivelDoDono(smin), rampa, true, e == 0, e != 2));
		}
	}

	/**
	 * O estado de cada dono das rampas arrancadas: na reta e na diagonal, o primeiro quarto inteiro, o segundo só com os
	 * dormentes, o terceiro só com o lastro e o último inteiro de novo (as três emendas que o lastro contínuo liga); na virada,
	 * as cordas e as dobras só com o lastro (na curva não há só os dormentes) e as retas inteiras.
	 */
	static int[] arrancado(List<Dono> r) {
		int[] e = new int[r.size()];
		boolean virada = r == rampasArrancadas().get(3);
		for (int t = 0; t < e.length; t++) {
			if (virada) {
				e[t] = FormasDoTrilho.eReta(r.get(t).forma()) ? 0 : 2;
			} else {
				int quarto = 4 * t / e.length;
				e[t] = quarto == 1 ? 1 : quarto == 2 ? 2 : 0;
			}
		}
		return e;
	}

	/**
	 * Os trechos das rampas da vitrine (a via contínua): a reta em x (1 px por bloco), a do metrô (2 px por bloco), a
	 * diagonal e a virada de R = 48 (1 px por passo), lado a lado a partir de (160, 70). A altura sobe no sentido das pernas.
	 */
	public static List<List<Dono>> rampas() {
		return RAMPAS;
	}

	/** As mesmas quatro rampas, com o meio arrancado (arrancado()), a partir de (160, 108): o lastro contínuo (08/10/2026). */
	public static List<List<Dono>> rampasArrancadas() {
		return RAMPAS_ARRANCADAS;
	}

	private static final List<List<Dono>> RAMPAS = List.of(pernas(160, 70, new int[] {1, 0, 32}), pernas(160, 76, new int[] {1, 0, 32}),
			pernas(200, 70, new int[] {1, 1, 20}), pernas(160, 82, virada(48, 4, 6)));
	private static final List<List<Dono>> RAMPAS_ARRANCADAS = List.of(pernas(160, 108, new int[] {1, 0, 36}), pernas(160, 114, new int[] {1, 0, 36}),
			pernas(206, 104, new int[] {1, 1, 20}), pernas(160, 122, virada(48, 4, 6)));

	/**
	 * +1 se a forma do dono t é desenhada no sentido em que o trecho anda (a entrada dela, a ponta −u, é a de trás), −1 se
	 * ao contrário: a rampa da forma tem o sinal da subida vezes este.
	 */
	static int sentido(Dono d, List<Dono> trecho, int t) {
		double[][] pontas = GeometriaDoTrilho.pontasDoPasso(d.forma());
		Dono antes = t > 0 ? trecho.get(t - 1) : null;
		Dono depois = t + 1 < trecho.size() ? trecho.get(t + 1) : null;
		double vx = depois != null ? depois.x() - d.x() : d.x() - antes.x();
		double vz = depois != null ? depois.z() - d.z() : d.z() - antes.z();
		double ux = pontas[1][0] - pontas[0][0], uz = pontas[1][1] - pontas[0][1];
		return vx * ux + vz * uz >= 0 ? 1 : -1;
	}

	private static void trecho(List<Lugar> l, List<Dono> donos, int nivel, boolean madeira) {
		for (Dono d : donos) {
			l.add(Lugar.trilho(d.x(), 0, d.z(), d.forma(), nivel, madeira));
		}
	}
}
