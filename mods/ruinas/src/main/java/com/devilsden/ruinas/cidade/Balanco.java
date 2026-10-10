package com.devilsden.ruinas.cidade;

import java.util.ArrayDeque;
import java.util.SplittableRandom;

/**
 * O BALANÇO (M4A2h-b, 10/10/2026; o estudo da destruição do M4A2h, 4.2, e a crítica do plano, 5): "ligado não é firme" (a lição
 * o-que-ficou-solto-desaba, os limites). O desabar derruba o que ficou sem ligação com o chão, mas um corte da queda de avião que deixa o
 * alto de uma torre preso por uma faixa de 2 blocos passa nele e fica pendurado. Só nos prédios que a queda golpeou (as outras cidades e os
 * outros prédios ficam como o dono aprovou), depois do desabar:
 * <ul>
 * <li>o BALANÇO: a peça a mais de CONCRETO blocos na horizontal, no mesmo andar, de um APOIO (uma coluna de blocos que desce reta até o chão
 * ou até um bloco que fica) cai; a viga e o vergalhão, a mais de ACO. ⚑ Proposta do agente (10/10/2026): a conta é a do que o corte
 * PIOROU. O desenho de antes do corte já tem vãos maiores que 4 (a sala de 12 da casa, sem pilar no meio: a laje a 5 da parede), que o dono
 * aprovou; o bloco cai se a distância dele passa do limite E passa a de antes do corte (o bloco novo, como o entulho, só pelo limite);</li>
 * <li>o PEDAÇO FINO (a crítica, 5c: "nenhum pedaço de pé com menos de 6 de largura e mais de 16 de alto"): as colunas com algo acima de
 * ALTURA_DO_PEDACO que nenhum quadrado de LARGURA × LARGURA de colunas assim cobre caem, de uma quebra de 4 a 12 para cima (a lâmina que
 * sobrou do lado da fenda do arrasado; a ponta da torre que a asa não pegou). Se a coluna já era fina antes do corte (o mastro, a torre da
 * igreja), fica;</li>
 * <li>a PAREDE SOZINHA (a fatia fina, D 4.2): o pedaço acima de PAREDE_DESCE_ATE que não se liga ao resto (seis faces) e não tem dois por
 * dois de colunas em lugar nenhum (uma parede de 1 de espessura, um pilar, uma chaminé), mais alto que PAREDE_SOZINHA, cai até
 * PAREDE_DESCE_ATE. A que já estava assim antes do corte fica.</li>
 * </ul>
 * O que cai vira entulho como no desabar (um terço, no primeiro bloco firme embaixo). Conta pura sobre o Volume.
 * <p>
 * O VIDRO NÃO SEGURA NADA (⛑ 10/10/2026, a revisão): nas três contas, o vidro (o inteiro, o quebrado, o fumê) não é apoio, nem caminho,
 * nem pedaço, nem o alto da coluna, no desenho de antes e no de agora. Com o vidro contando, a verga e a borda da laje que se apoiavam nele
 * caíam quando o passo do vidro da queda (antes do balanço) o esvaziava, longe do corte, e a mesma verga ficava de pé no prédio vizinho sem
 * golpe. O vidro mesmo fica ou cai pelo desabar (ligado à moldura).
 */
final class Balanco {
	/** O concreto (a parede, a laje, o pilar e o resto) a até 4 do apoio; o aço (a viga, o vergalhão) a até 6 (D 4.2). */
	static final int CONCRETO = 4;
	static final int ACO = 6;
	/** A parede sozinha mais alta que 12 (3 andares) desce até 8 (2 andares) (D 4.2). */
	static final int PAREDE_SOZINHA = 12;
	static final int PAREDE_DESCE_ATE = 8;
	/** O pedaço de pé: nenhum com menos de 6 de largura e mais de 16 de alto (a crítica, 5c); o fino cai de uma quebra de 4 a 12. */
	static final int LARGURA = 6;
	static final int ALTURA_DO_PEDACO = 16;
	static final int[] QUEBRA_DO_PEDACO = {4, 12};
	/** A distância de quem não chega a nenhum apoio no andar. */
	static final int LONGE = Integer.MAX_VALUE / 4;

	private Balanco() {
	}

	/** O aço (a viga e o vergalhão: o "ferro torto que sobrou" da lição). */
	static boolean aco(Peca p) {
		return p == Peca.VIGA_X || p == Peca.VIGA_Y || p == Peca.VIGA_Z || p == Peca.VERGALHAO;
	}

	static int limite(Peca p) {
		return aco(p) ? ACO : CONCRETO;
	}

	/** O que conta nas contas do Balanco: o bloco sólido, menos o vidro ('vidroApoia' só na prova: a RegraDoCorte.VIDRO_NAO_APOIA desligada). */
	static boolean estrutura(Peca p, boolean vidroApoia) {
		return p.solida() && (vidroApoia || !Arquiteto.vidro(p));
	}

	/**
	 * A distância de cada bloco sólido ao apoio dele, pela regra pura (o bloco fica se a distância não passa do limite): o desenho de ANTES do
	 * corte, para a regra do que piorou. No índice do Volume ((y·profundidade + z)·largura + x); 0 onde não há bloco sólido.
	 */
	static int[] distancias(Volume v) {
		return distancias(v, false);
	}

	static int[] distancias(Volume v, boolean vidroApoia) {
		return conta(v, null, null, vidroApoia);
	}

	/**
	 * A CONTA, em camadas de baixo para cima. Em cada camada, os APOIOS são os blocos da estrutura (sólidos, sem o vidro) com o de baixo
	 * firme (no y 0, todo bloco da estrutura); a distância é a do caminho mais curto pelos blocos da estrutura da camada (quatro vizinhos)
	 * até um apoio. O bloco é FIRME se a distância não passa do limite dele ('antes' null) ou do maior entre o limite e a distância de antes
	 * ('antes': a regra do que o corte piorou; quem era vazio antes vale 0). 'firme', se não for null, recebe quem fica (o vidro, nunca).
	 * Devolve as distâncias.
	 */
	static int[] conta(Volume v, int[] antes, boolean[] firme) {
		return conta(v, antes, firme, false);
	}

	static int[] conta(Volume v, int[] antes, boolean[] firme, boolean vidroApoia) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		int[] dist = new int[w * h * d];
		boolean[] fica = firme != null ? firme : new boolean[w * h * d];
		int[] fila = new int[w * d];
		for (int y = 0; y < h; y++) {
			int base = y * d * w;
			int ini = 0;
			int fim = 0;
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = base + z * w + x;
					if (!estrutura(v.em(x, y, z), vidroApoia)) {
						continue;
					}
					if (y == 0 || fica[i - d * w]) {
						dist[i] = 0;
						fila[fim++] = z * w + x;
					} else {
						dist[i] = LONGE;
					}
				}
			}
			while (ini < fim) {
				int c = fila[ini++];
				int x = c % w;
				int z = c / w;
				int dc = dist[base + c];
				for (int k = 0; k < 4; k++) {
					int xx = x + (k == 0 ? 1 : k == 1 ? -1 : 0);
					int zz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
					if (xx < 0 || zz < 0 || xx >= w || zz >= d) {
						continue;
					}
					int j = base + zz * w + xx;
					if (dist[j] > dc + 1 && estrutura(v.em(xx, y, zz), vidroApoia)) {
						dist[j] = dc + 1;
						fila[fim++] = zz * w + xx;
					}
				}
			}
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = base + z * w + x;
					Peca p = v.em(x, y, z);
					if (!estrutura(p, vidroApoia)) {
						continue;
					}
					int pode = limite(p);
					if (antes != null) {
						pode = Math.max(pode, antes[i]);
					}
					fica[i] = dist[i] <= pode;
				}
			}
		}
		return dist;
	}

	/** As voltas do balanço, do pedaço fino e da parede sozinha (o que um derruba pode soltar o outro). */
	static final int VOLTAS = 12;

	/**
	 * O BALANÇO, o PEDAÇO FINO e a PAREDE SOZINHA no desenho 'v', contra o de antes do corte ('antes', do mesmo tamanho), até nada mais cair
	 * (no máximo VOLTAS voltas). Devolve quantos blocos caíram (quem chama roda o desabar de novo, se caiu algo). 'vidroApoia' só na prova
	 * (a RegraDoCorte.VIDRO_NAO_APOIA desligada: o vidro conta como apoio, a regra de antes da revisão); no jogo, false.
	 */
	static int aplicar(Volume v, Volume antes, SplittableRandom r, boolean vidroApoia) {
		int[] dAntes = distancias(antes, vidroApoia);
		boolean[] finoAntes = colunasFinas(antes, vidroApoia);
		int[][] pedacosAntes = pedacos(antes, vidroApoia);
		int caiu = 0;
		for (int volta = 0; volta < VOLTAS; volta++) {
			int n = balanco(v, dAntes, r, vidroApoia) + pedacoFino(v, finoAntes, r, vidroApoia) + paredeSozinha(v, pedacosAntes, r, vidroApoia);
			caiu += n;
			if (n == 0) {
				break;
			}
		}
		return caiu;
	}

	/** O balanço: cai o que não fica pela conta do que piorou. Devolve quantos caíram. */
	static int balanco(Volume v, int[] dAntes, SplittableRandom r, boolean vidroApoia) {
		boolean[] fica = new boolean[v.largura * v.altura * v.profundidade];
		conta(v, dAntes, fica, vidroApoia);
		boolean[] cai = new boolean[fica.length];
		int n = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					int i = (y * v.profundidade + z) * v.largura + x;
					if (estrutura(v.em(x, y, z), vidroApoia) && !fica[i]) {
						cai[i] = true;
						n++;
					}
				}
			}
		}
		if (n > 0) {
			derrubar(v, cai, fica, r);
		}
		return n;
	}

	/** Quantos blocos o balanço derrubaria (0 no desenho pronto: o teste 2, "nada pendurado"). */
	static int pendurados(Volume v, Volume antes) {
		return pendurados(v, antes, false);
	}

	/** Os pendurados; 'vidroApoia' só na prova (a regra de antes da revisão: o vidro como apoio). */
	static int pendurados(Volume v, Volume antes, boolean vidroApoia) {
		boolean[] fica = new boolean[v.largura * v.altura * v.profundidade];
		conta(v, distancias(antes, vidroApoia), fica, vidroApoia);
		int n = 0;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < v.profundidade; z++) {
				for (int x = 0; x < v.largura; x++) {
					if (estrutura(v.em(x, y, z), vidroApoia) && !fica[(y * v.profundidade + z) * v.largura + x]) {
						n++;
					}
				}
			}
		}
		return n;
	}

	/**
	 * A BASE LARGA de cada coluna (no índice z·largura + x): a maior altura até onde ela faz parte de um bloco de LARGURA × LARGURA colunas
	 * (o maior, entre os quadrados que a contêm, do menor alto do quadrado); 0 se nenhum quadrado cabe.
	 */
	static int[] baseLarga(Volume v, boolean vidroApoia) {
		int w = v.largura;
		int d = v.profundidade;
		int[] alto = altos(v, vidroApoia);
		int[] base = new int[w * d];
		for (int z0 = 0; z0 + LARGURA <= d; z0++) {
			for (int x0 = 0; x0 + LARGURA <= w; x0++) {
				int menor = Integer.MAX_VALUE;
				for (int z = z0; z < z0 + LARGURA; z++) {
					for (int x = x0; x < x0 + LARGURA; x++) {
						menor = Math.min(menor, alto[z * w + x]);
					}
				}
				for (int z = z0; z < z0 + LARGURA; z++) {
					for (int x = x0; x < x0 + LARGURA; x++) {
						base[z * w + x] = Math.max(base[z * w + x], menor);
					}
				}
			}
		}
		return base;
	}

	/** O alto de cada coluna (o y do bloco da estrutura mais alto, sem o entulho solto em cima; 0 sem nenhum), no índice z·largura + x. */
	static int[] altos(Volume v, boolean vidroApoia) {
		int w = v.largura;
		int d = v.profundidade;
		int[] alto = new int[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				for (int y = v.altura - 1; y >= 1; y--) {
					Peca p = v.em(x, y, z);
					if (estrutura(p, vidroApoia) && p != Peca.ENTULHO && p != Peca.ENTULHO_LAJE) {
						alto[z * w + x] = y;
						break;
					}
				}
			}
		}
		return alto;
	}

	/**
	 * As colunas FINAS do desenho (no índice z·largura + x): as que sobem mais de ALTURA_DO_PEDACO acima da base larga delas (o pedaço com
	 * menos de LARGURA de largura e mais de 16 de alto, do chão ou de cima do bloco largo; o aço que fica para fora do corte e o entulho no
	 * telhado não passam disso).
	 */
	static boolean[] colunasFinas(Volume v, boolean vidroApoia) {
		int[] alto = altos(v, vidroApoia);
		int[] base = baseLarga(v, vidroApoia);
		boolean[] fina = new boolean[alto.length];
		for (int i = 0; i < fina.length; i++) {
			fina[i] = alto[i] - base[i] > ALTURA_DO_PEDACO;
		}
		return fina;
	}

	/**
	 * O pedaço fino (a crítica, 5c): a coluna fina agora, que não era fina antes, cai de uma quebra de 4 a 12 acima da base larga dela para
	 * cima.
	 */
	static int pedacoFino(Volume v, boolean[] finoAntes, SplittableRandom r, boolean vidroApoia) {
		boolean[] fina = colunasFinas(v, vidroApoia);
		int[] base = baseLarga(v, vidroApoia);
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		boolean[] cai = new boolean[w * h * d];
		int n = 0;
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				if (!fina[z * w + x] || finoAntes[z * w + x]) {
					continue;
				}
				int quebra = base[z * w + x] + QUEBRA_DO_PEDACO[0] + r.nextInt(QUEBRA_DO_PEDACO[1] - QUEBRA_DO_PEDACO[0] + 1);
				for (int y = quebra + 1; y < h; y++) {
					if (v.em(x, y, z).solida()) {
						cai[(y * d + z) * w + x] = true;
						n++;
					}
				}
			}
		}
		if (n > 0) {
			derrubar(v, cai, null, r);
		}
		return n;
	}

	/**
	 * Os pedaços acima de PAREDE_DESCE_ATE (seis faces, só os blocos de y maior): o rótulo de cada bloco (−1 fora), e por rótulo, se é fino
	 * (nenhum dois por dois de colunas) e o alto.
	 */
	static int[][] pedacos(Volume v, boolean vidroApoia) {
		int w = v.largura;
		int h = v.altura;
		int d = v.profundidade;
		int[] rotulo = new int[w * h * d];
		java.util.Arrays.fill(rotulo, -1);
		java.util.List<int[]> info = new java.util.ArrayList<>();
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		int[][] viz = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};
		java.util.Set<Long> colunas = new java.util.HashSet<>();
		for (int y = PAREDE_DESCE_ATE + 1; y < h; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					if (rotulo[i] >= 0 || !estrutura(v.em(x, y, z), vidroApoia)) {
						continue;
					}
					int r = info.size();
					rotulo[i] = r;
					fila.add(new int[] {x, y, z});
					colunas.clear();
					int alto = y;
					while (!fila.isEmpty()) {
						int[] c = fila.poll();
						colunas.add(((long) c[0] << 32) | c[2]);
						alto = Math.max(alto, c[1]);
						for (int[] n : viz) {
							int xx = c[0] + n[0];
							int yy = c[1] + n[1];
							int zz = c[2] + n[2];
							if (yy <= PAREDE_DESCE_ATE || !v.dentro(xx, yy, zz)) {
								continue;
							}
							int j = (yy * d + zz) * w + xx;
							if (rotulo[j] < 0 && estrutura(v.em(xx, yy, zz), vidroApoia)) {
								rotulo[j] = r;
								fila.add(new int[] {xx, yy, zz});
							}
						}
					}
					boolean fino = true;
					for (long c : colunas) {
						int x0 = (int) (c >> 32);
						int z0 = (int) c;
						if (colunas.contains(((long) (x0 + 1) << 32) | z0) && colunas.contains(((long) x0 << 32) | (z0 + 1))
								&& colunas.contains(((long) (x0 + 1) << 32) | (z0 + 1))) {
							fino = false;
							break;
						}
					}
					info.add(new int[] {fino ? 1 : 0, alto});
				}
			}
		}
		int[][] saida = new int[info.size() + 1][];
		saida[0] = rotulo;
		for (int k = 0; k < info.size(); k++) {
			saida[k + 1] = info.get(k);
		}
		return saida;
	}

	/**
	 * As PAREDES NOVAS: os blocos dos pedaços finos (acima de PAREDE_DESCE_ATE) mais altos que PAREDE_SOZINHA que não eram assim antes do
	 * corte (o pedaço que tem algum bloco que, antes, era de uma parede sozinha fica: o dono aprovou o desenho de antes).
	 */
	static boolean[] paredesNovas(Volume v, int[][] deAntes, boolean vidroApoia) {
		int[][] agora = pedacos(v, vidroApoia);
		int[] rotulo = agora[0];
		boolean[] novo = new boolean[agora.length - 1];
		boolean algum = false;
		for (int k = 0; k + 1 < agora.length; k++) {
			if (agora[k + 1][0] == 1 && agora[k + 1][1] > PAREDE_SOZINHA) {
				novo[k] = true;
				algum = true;
			}
		}
		boolean[] cai = new boolean[rotulo.length];
		if (!algum) {
			return cai;
		}
		for (int i = 0; i < rotulo.length; i++) {
			int k = rotulo[i];
			if (k >= 0 && novo[k] && deAntes[0][i] >= 0) {
				int[] ia = deAntes[deAntes[0][i] + 1];
				if (ia[0] == 1 && ia[1] > PAREDE_SOZINHA) {
					novo[k] = false;
				}
			}
		}
		for (int i = 0; i < rotulo.length; i++) {
			cai[i] = rotulo[i] >= 0 && novo[rotulo[i]];
		}
		return cai;
	}

	/** A parede sozinha (D 4.2): a parede nova (paredesNovas) cai até PAREDE_DESCE_ATE. */
	static int paredeSozinha(Volume v, int[][] deAntes, SplittableRandom r, boolean vidroApoia) {
		boolean[] cai = paredesNovas(v, deAntes, vidroApoia);
		int n = 0;
		for (boolean c : cai) {
			n += c ? 1 : 0;
		}
		if (n > 0) {
			derrubar(v, cai, null, r);
		}
		return n;
	}

	/** Quantos pedaços finos de pé há (o teste 2): {as colunas finas que não eram, os blocos das paredes sozinhas que não eram}, no desenho. */
	static int[] finos(Volume v, Volume antes) {
		boolean[] fina = colunasFinas(v, false);
		boolean[] finaAntes = colunasFinas(antes, false);
		int colunas = 0;
		for (int i = 0; i < fina.length; i++) {
			colunas += fina[i] && !finaAntes[i] ? 1 : 0;
		}
		int paredes = 0;
		for (boolean c : paredesNovas(v, pedacos(antes, false), false)) {
			paredes += c ? 1 : 0;
		}
		return new int[] {colunas, paredes};
	}

	/**
	 * Derruba os blocos marcados: viram AR, e um terço vira entulho em cima do primeiro bloco firme lá embaixo (como o desabar). 'fica' (ou
	 * null: todo bloco sólido que não cai) diz o que é firme embaixo.
	 */
	static void derrubar(Volume v, boolean[] cai, boolean[] fica, SplittableRandom r) {
		int w = v.largura;
		int d = v.profundidade;
		for (int y = 1; y < v.altura; y++) {
			for (int z = 0; z < d; z++) {
				for (int x = 0; x < w; x++) {
					int i = (y * d + z) * w + x;
					if (!cai[i]) {
						continue;
					}
					v.por(x, y, z, Peca.AR);
					if (r.nextDouble() >= 0.33) {
						continue;
					}
					int yy = y - 1;
					while (yy > 0) {
						int j = (yy * d + z) * w + x;
						boolean firme = v.em(x, yy, z).solida() && !cai[j] && (fica == null || fica[j]);
						if (firme) {
							break;
						}
						yy--;
					}
					if (!v.em(x, yy + 1, z).solida() && yy + 1 < y) {
						v.por(x, yy + 1, z, Peca.ENTULHO);
						if (fica != null) {
							fica[((yy + 1) * d + z) * w + x] = true;
						}
					}
				}
			}
		}
	}
}
