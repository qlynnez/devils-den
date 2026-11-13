package com.devilsden.decoracao;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.SplittableRandom;

import com.devilsden.decoracao.Comodos.Comodo;
import com.devilsden.ruinas.cidade.Peca;
import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * A PRAÇA E A ESCOLA DA 3D (a decoração parte 3, a onda 3, a frente 3D, 05/11/2026; a lista §3.9 e §3.16; as fichas RU 18, RU 40 e LA 30, o
 * julgamento da base 5 e o "+3D" do coreto da 3R; ⚑ os números são proposta do agente, para o dono julgar nas fotos):
 * <ul>
 * <li>A BASE 5, O AO AR NA ESCOLA (aoArDaEscola; publicada: a 4D a usa na mesa de pingue-pongue e nos pneus enterrados): a QUADRA (o piso da
 * quadra com as faixas, dentro do alambrado) e o PÁTIO (o concreto do fundo sem quadra e o chão de terra em volta do bloco), cada pedaço um
 * cômodo ao ar com o ambiente dele; o pátio ganha o parquinho;</li>
 * <li>O PARQUINHO QUEBRADO (parquinhoQuebrado, no pós-passe): o trio de hoje da praça e do pátio de 1, 2 ou 3 peças, às vezes virado; cada
 * peça quebrada em PARQUINHO_QUEBRADO (o balanço por uma corrente, no chão, sem as correntes, de trave torta, o pórtico tombado; o
 * escorregador de rampa solta, furado, sem escada, tombado; a gangorra partida, sem assento, fora do eixo);</li>
 * <li>O COMÉRCIO AMBULANTE: o carrinho de pipoca, de cachorro-quente ou de picolé (o guarda-sol, o botijão e a caixa de isopor no desenho) na
 * praça e na calçada da frente da escola (a base 3 da 3I); o triciclo fica para a onda 4 (o corte do Carros);</li>
 * <li>AS ESTANTES DO CORETO (o "+3D" da 3R): no piso da plataforma (o y 2), as estantes de partitura viradas para o meio, de pé e tombadas,
 * as cadeiras e as partituras soltas;</li>
 * <li>A CENA DAS BANDEIRINHAS (a festa junina que não aconteceu, raríssima): os cordões de alambrado a alambrado por cima da quadra (no y do
 * alto do alambrado; o barbante desce no meio, como o varal de parede a parede), coloridos ou desbotados, só o barbante, partidos e
 * pendurados de um lado, caídos e embolados; as barracas de caixote com o guarda-sol fechado, as cadeiras e a lenha da fogueira empilhada,
 * APAGADA (a ?10: "não haverá fogo").</li>
 * </ul>
 */
public final class Praca3D {
	/** Os ambientes de cada item novo da praça e da escola (a complementaridade). */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.ofEntries(
			Map.entry(Mobilia.BANDEIRINHAS, EnumSet.of(Ambiente.QUADRA)),
			Map.entry(Mobilia.LENHA_EMPILHADA, EnumSet.of(Ambiente.QUADRA)),
			// a barraca de caixote das bandeirinhas com o guarda-sol fechado ao lado (a cena; a autoauditoria final, 13/11/2026, a tabela que faltava)
			Map.entry(Mobilia.GUARDA_SOL, EnumSet.of(Ambiente.QUADRA)),
			Map.entry(Mobilia.CARRINHO_AMBULANTE, EnumSet.of(Ambiente.PRACA)),
			Map.entry(Mobilia.ESTANTE_DE_PARTITURA, EnumSet.of(Ambiente.CORETO)),
			// a bola da casa também na quadra e no pátio
			Map.entry(Mobilia.BRINQUEDOS_NO_CHAO, EnumSet.of(Ambiente.QUADRA, Ambiente.PATIO_DA_ESCOLA)));

	// ---------------------------------------------------------------------------------------- as chances (⚑ proposta do agente)
	/** Cada peça do parquinho quebrada (a lista: "comum dentro do parquinho"). */
	static final double PARQUINHO_QUEBRADO = 0.55;
	/** O trio de 2 peças e o de 1 (o resto, o trio inteiro). */
	static final double TRIO_DE_DOIS = 0.30;
	static final double TRIO_DE_UM = 0.12;
	/** A peça virada para outro rumo (as disposições sorteadas). */
	static final double VIRADA = 0.30;
	/** O parquinho no pátio da escola (de 25 células ou mais). */
	static final double PARQUINHO_NA_ESCOLA = 0.45;
	/** O carrinho ambulante na praça (de 30 células ou mais) e na calçada da frente da escola. */
	static final double AMBULANTE_NA_PRACA = 0.20;
	static final double AMBULANTE_NA_ESCOLA = 0.25;
	/**
	 * As estantes do coreto (o piso da plataforma). A autoauditoria final (13/11/2026): era 0,65 (69% dos coretos na amostra cheia); quem
	 * define o coreto é a obra dele, a estante é um detalhe: até 60%.
	 */
	static final double ESTANTES_NO_CORETO = 0.55;
	/** As bandeirinhas: por quadra de 30 células ou mais (a cena raríssima; λ medido no Frente3DTest). */
	static final double BANDEIRINHAS = 0.04;
	static final long CHAVE_DA_ESCOLA = 0x3DE5_0001L;

	/** As variantes do cordão (a ficha da 3D no Mobilia): o alto, o descendo, o meio, o descendo mais, o de baixo; sem as bandeirinhas, +6. */
	static final int PONTA = 0;
	static final int ALTO = 1;
	static final int DESCENDO = 2;
	static final int MEIO = 3;
	static final int DESCENDO_MAIS = 4;
	static final int BAIXO = 5;
	static final int SO_O_BARBANTE = 6;
	static final int PENDURADO_DO_ALTO = 12;
	static final int PENDURADO = 13;
	static final int EMBOLADO_NO_PE = 14;
	static final int EMBOLADO = 15;

	private Praca3D() {
	}

	/** O cordão nessa variante fica no chão da célula (o embolado: o Mobiliar o põe como os outros do chão)? */
	static boolean noChaoDoCordao(int variante) {
		return variante == EMBOLADO_NO_PE || variante == EMBOLADO;
	}

	private static boolean vazia(Peca e) {
		return e == Peca.AR || e == Peca.NADA;
	}

	// ============================================================================================ a base 5 e o coreto

	/**
	 * A BASE 5, O AO AR NA ESCOLA (publicada): no y 1, a QUADRA (as células com o piso da quadra, a QUADRA e a QUADRA_FAIXA, embaixo e o vazio
	 * no y 1 e no 2: o pé das traves fica de fora) e o PÁTIO (o CONCRETO do fundo sem quadra e o CHAO de terra em volta do bloco, com o vazio
	 * em cima); os pedaços de 12 células ou mais. A beira aberta (o vão do alambrado, o que falta dele) é a entrada.
	 */
	public static List<Comodo> aoArDaEscola(Volume v) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] quadra = new boolean[w * d];
		boolean[] patio = new boolean[w * d];
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				if (!vazia(v.em(x, 1, z)) || !vazia(v.em(x, 2, z))) {
					continue;
				}
				Peca chao = v.em(x, 0, z);
				if (chao == Peca.QUADRA || chao == Peca.QUADRA_FAIXA) {
					quadra[z * w + x] = true;
				} else if (chao == Peca.CONCRETO || chao == Peca.CHAO) {
					patio[z * w + x] = true;
				}
			}
		}
		List<Comodo> saida = new ArrayList<>(Comodos.pedacosAoAr(v, 1, quadra, null, Ambiente.QUADRA, 12, true));
		saida.addAll(Comodos.pedacosAoAr(v, 1, patio, null, Ambiente.PATIO_DA_ESCOLA, 12, true));
		return saida;
	}

	/**
	 * O PISO DO CORETO (a 3R desenha a plataforma: a pedra na beira e o ladrilho no meio, no y 1): no y 2, as células com o ladrilho
	 * embaixo (CORETO_PISO) ou a pedra da beira colada nele, e o vazio no y 2 e no 3 (a grade, as colunas e o toco ficam de fora). Vazio sem o
	 * coreto (a praça de antes da 3R).
	 */
	public static List<Comodo> coreto(Volume v) {
		int w = v.largura;
		int d = v.profundidade;
		boolean[] piso = new boolean[w * d];
		boolean algum = false;
		for (int z = 0; z < d; z++) {
			for (int x = 0; x < w; x++) {
				Peca e = v.em(x, 1, z);
				boolean base = e == Peca.CORETO_PISO;
				if (!base && (e == Peca.PEDRA || e == Peca.PEDRA_RACHADA)) {
					for (int k = 0; k < 4 && !base; k++) {
						base = v.em(x + Comodos.DX[k], 1, z + Comodos.DZ[k]) == Peca.CORETO_PISO;
					}
				}
				if (base && vazia(v.em(x, 2, z)) && vazia(v.em(x, 3, z))) {
					piso[z * w + x] = true;
					algum = true;
				}
			}
		}
		return algum ? Comodos.pedacosAoAr(v, 2, piso, null, Ambiente.CORETO, 6, true) : List.of();
	}

	// ============================================================================================ as receitas

	/** A receita da praça e da escola da 3D (a quadra, o pátio, o coreto). */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
		SplittableRandom r = a.r;
		switch (amb) {
			case QUADRA -> {
				// a quadra fica vazia quase sempre (a cena é das bandeirinhas): a bola esquecida, o lixo
				if (r.nextDouble() < 0.12) {
					int i = Obra3D.novo(a, Mobilia.BRINQUEDOS_NO_CHAO, () -> a.solto(Mobilia.BRINQUEDOS_NO_CHAO));
					if (i >= 0) {
						a.variante[i] = r.nextBoolean() ? 0 : 1;
					}
				}
				for (int k = n / 60; k > 0; k--) {
					if (r.nextDouble() < 0.5) {
						a.solto(Mobilia.LIXO_ESPALHADO);
					}
				}
			}
			case PATIO_DA_ESCOLA -> {
				if (n >= 25 && r.nextDouble() < PARQUINHO_NA_ESCOLA) {
					a.parquinho();
				}
				if (r.nextDouble() < 0.3) {
					a.solto(Mobilia.BEBEDOURO_SECO);
				}
				if (n >= 20 && r.nextDouble() < 0.25) {
					a.solto(Mobilia.BANCO_DE_PRACA);
				}
				if (r.nextDouble() < 0.08) {
					int i = Obra3D.novo(a, Mobilia.BRINQUEDOS_NO_CHAO, () -> a.solto(Mobilia.BRINQUEDOS_NO_CHAO));
					if (i >= 0) {
						a.variante[i] = r.nextBoolean() ? 0 : 1;
					}
				}
			}
			case CORETO -> coreto(a, n);
			default -> {
			}
		}
	}

	/**
	 * O PISO DO CORETO: as estantes de partitura (ESTANTES_NO_CORETO: de 2 a 5, viradas para o meio da plataforma, a de pé, a com a partitura,
	 * a de haste torta; o tombado pelo sorteio de sempre), as cadeiras (40%: de 1 a 3) e, no completar, as partituras soltas (os papéis).
	 */
	static void coreto(Interiores.Arranjo a, int n) {
		SplittableRandom r = a.r;
		double mx = 0;
		double mz = 0;
		for (int i : a.c.celulas) {
			mx += i % a.w;
			mz += i / a.w;
		}
		mx /= a.c.celulas.length;
		mz /= a.c.celulas.length;
		if (r.nextDouble() < (RegraDaAutoauditoria.ativa() ? ESTANTES_NO_CORETO : 0.65)) {
			for (int k = 2 + r.nextInt(4); k > 0; k--) {
				for (int t = 0; t < 8; t++) {
					int i = a.c.celulas[r.nextInt(a.c.celulas.length)];
					int x = i % a.w;
					int z = i / a.w;
					double dx = mx - x;
					double dz = mz - z;
					int rumo = Math.abs(dx) >= Math.abs(dz) ? (dx >= 0 ? 1 : 3) : (dz >= 0 ? 2 : 0);
					if (a.por(x, z, Mobilia.ESTANTE_DE_PARTITURA, rumo)) {
						double u = r.nextDouble();
						a.variante[i] = u < 0.5 ? 0 : u < 0.8 ? 1 : 2;
						break;
					}
				}
			}
		}
		if (r.nextDouble() < 0.4) {
			for (int k = 1 + r.nextInt(3); k > 0; k--) {
				a.solto(Mobilia.CADEIRA_DE_PLASTICO);
			}
		}
	}

	// ============================================================================================ o pós-passe

	/** O pós-passe da praça e da escola: o parquinho quebrado, o carrinho ambulante da praça e a cena das bandeirinhas na quadra. */
	static void parteTres(Predio p, Interiores.Sala s, Interiores.Arranjo q, Interiores.Cena cena) {
		Ambiente am = s.ambiente;
		if (am == Ambiente.PRACA || am == Ambiente.PATIO_DA_ESCOLA) {
			parquinhoQuebrado(s, q);
		}
		if (am == Ambiente.PRACA && s.c.tamanho() >= 30 && q.r.nextDouble() < AMBULANTE_NA_PRACA) {
			int i = Obra3D.novo(q, Mobilia.CARRINHO_AMBULANTE, () -> q.solto(Mobilia.CARRINHO_AMBULANTE));
			if (i >= 0) {
				s.a.variante[i] = varianteDoCarrinho(q.r);
				s.a.estado[i] = s.a.estado[i] == Mobilia.Estado.INTEIRO ? Mobilia.Estado.INTEIRO : Mobilia.Estado.GASTO;
			}
		}
		if (cena == Interiores.Cena.BANDEIRINHAS && am == Ambiente.QUADRA) {
			bandeirinhas(s, q);
		}
	}

	/**
	 * O CARRINHO AMBULANTE: o de pipoca (40%: fechado, aberto e vazio, o vidro quebrado, sem as rodas num tijolo, tombado de frente), o de
	 * cachorro-quente (30%: fechado, aberto, o guarda-sol rasgado) e o de picolé (30%: o guarda-sol aberto, fechado, revirado sem ele).
	 */
	static int varianteDoCarrinho(SplittableRandom r) {
		double u = r.nextDouble();
		if (u < 0.4) {
			double t = r.nextDouble();
			return t < 0.3 ? 0 : t < 0.55 ? 1 : t < 0.75 ? 2 : t < 0.9 ? 3 : 10;
		}
		if (u < 0.7) {
			double t = r.nextDouble();
			return t < 0.4 ? 4 : t < 0.7 ? 5 : 6;
		}
		double t = r.nextDouble();
		return t < 0.4 ? 7 : t < 0.75 ? 8 : 9;
	}

	/**
	 * O PARQUINHO QUEBRADO: o trio de hoje (o balanço, o escorregador e a gangorra da receita) fica de 1, 2 ou 3 peças (as que saem, ao acaso),
	 * a peça às vezes virada para outro rumo, e cada uma quebrada em PARQUINHO_QUEBRADO com a forma sorteada (a ficha RU 40): o balanço por
	 * uma corrente, o assento no chão, sem as correntes, a trave torta, o pórtico tombado; o escorregador de rampa solta, furado, sem a
	 * escada, tombado de lado; a gangorra partida, sem um assento, caída do eixo. O quebrado é gasto.
	 */
	static void parquinhoQuebrado(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<Integer> trio = new ArrayList<>(s.onde(Mobilia.BALANCO));
		trio.addAll(s.onde(Mobilia.ESCORREGADOR));
		trio.addAll(s.onde(Mobilia.GANGORRA));
		if (trio.isEmpty()) {
			return;
		}
		trio.sort(null);
		double u = r.nextDouble();
		int tirar = Math.min(trio.size() - 1, u < TRIO_DE_UM ? 2 : u < TRIO_DE_UM + TRIO_DE_DOIS ? 1 : 0);
		for (int k = 0; k < tirar; k++) {
			int i = trio.remove(r.nextInt(trio.size()));
			s.a.ocupa[i] = null;
			s.a.variante[i] = 0;
		}
		for (int i : trio) {
			if (r.nextDouble() < VIRADA) {
				s.a.rumo[i] = r.nextInt(4);
			}
			if (r.nextDouble() >= PARQUINHO_QUEBRADO) {
				continue;
			}
			s.a.variante[i] = switch (s.a.ocupa[i]) {
				case BALANCO -> 1 + r.nextInt(5);
				case ESCORREGADOR -> 1 + r.nextInt(4);
				default -> 1 + r.nextInt(3);
			};
			s.a.estado[i] = Mobilia.Estado.GASTO;
		}
	}

	// ============================================================================================ as bandeirinhas

	/** A peça do Volume segura a ponta do cordão (o alambrado, o poste do alambrado, o pilar da quadra coberta)? */
	static boolean apoio(Peca e) {
		return e == Peca.ALAMBRADO || e == Peca.POSTE || e == Peca.PILAR;
	}

	/**
	 * Os CORDÕES POSSÍVEIS da quadra (conta pura no Volume; o teste e o dev a leem): a linha reta de 4 células ou mais do cômodo, de um apoio ao
	 * outro no y do cordão (o y do cômodo mais 2: o alto do alambrado de 3), com o vazio no Volume em todas as células dela nesse y. Cada um é
	 * {x, z, anda, comprimento}: a primeira célula (com o apoio do lado oposto ao anda), o rumo e o número de células.
	 */
	static List<int[]> cordoes(Interiores.Sala s) {
		List<int[]> saida = new ArrayList<>();
		if (s.v == null) {
			return saida;
		}
		int y = s.c.y + 2;
		for (int i : s.c.celulas) {
			int x = i % s.w;
			int z = i / s.w;
			// só os dois rumos de começo (o oeste e o norte do apoio): cada cordão uma vez
			for (int anda : new int[] {1, 2}) {
				int atras = (anda + 2) & 3;
				if (!apoio(s.v.em(x + Comodos.DX[atras], y, z + Comodos.DZ[atras]))) {
					continue;
				}
				int len = 0;
				int cx = x;
				int cz = z;
				boolean fecha = false;
				while (s.c.contem(cx, cz) && vazia(s.v.em(cx, y, cz)) && len < 40) {
					len++;
					int nx = cx + Comodos.DX[anda];
					int nz = cz + Comodos.DZ[anda];
					if (apoio(s.v.em(nx, y, nz))) {
						fecha = true;
						break;
					}
					cx = nx;
					cz = nz;
				}
				if (fecha && len >= 4) {
					saida.add(new int[] {x, z, anda, len});
				}
			}
		}
		return saida;
	}

	/**
	 * O PERFIL DO CORDÃO (a variante de cada célula, da primeira à última; o barbante desce no meio): a ponta presa, o alto, o descendo, o
	 * meio, o descendo mais e o de baixo, espelhados na outra metade; o do meio é o mais baixo que a metade alcança.
	 */
	static int[] perfil(int len) {
		int m = len / 2;
		int[] metade = switch (m) {
			case 1 -> new int[] {PONTA};
			case 2 -> new int[] {PONTA, DESCENDO};
			case 3 -> new int[] {PONTA, DESCENDO, DESCENDO_MAIS};
			case 4 -> new int[] {PONTA, ALTO, DESCENDO, DESCENDO_MAIS};
			default -> {
				int[] h = new int[m];
				int[] base = {PONTA, ALTO, DESCENDO, MEIO, DESCENDO_MAIS};
				for (int k = 0; k < m; k++) {
					h[k] = k < base.length ? base[k] : BAIXO;
				}
				yield h;
			}
		};
		int[] p = new int[len];
		for (int k = 0; k < m; k++) {
			p[k] = metade[k];
			p[len - 1 - k] = metade[k];
		}
		if ((len & 1) == 1) {
			int ultimo = metade[m - 1];
			p[m] = ultimo == PONTA || ultimo == ALTO ? ALTO : ultimo == DESCENDO || ultimo == MEIO ? MEIO : BAIXO;
		}
		return p;
	}

	/** O rumo do pedaço k do cordão (o modelo desce do oeste, o lado do apoio, para o leste, o meio): a primeira metade e a espelhada. */
	static int rumoDoPedaco(int anda, int k, int len) {
		return k < len / 2 ? (anda + 3) & 3 : (anda + 1) & 3;
	}

	/**
	 * A CENA DAS BANDEIRINHAS na quadra (a cena já sorteada): de 2 a 4 cordões paralelos (o rumo do mais curto), afastados 2 células ou mais; cada
	 * um inteiro (o colorido, 60% desbotado: o gasto), só o barbante (15%), partido (15%: pendurado de um lado, do alto do apoio até o chão,
	 * e o resto embolado no chão) ou caído e embolado (10%); as barracas de caixote (de 1 a 3, a metade com o guarda-sol fechado ao lado), as
	 * cadeiras e a lenha da fogueira empilhada no meio da quadra, apagada.
	 */
	static void bandeirinhas(Interiores.Sala s, Interiores.Arranjo q) {
		SplittableRandom r = q.r;
		List<int[]> todos = cordoes(s);
		if (todos.isEmpty()) {
			return;
		}
		// o rumo dos cordões: o do vão mais curto (a média do comprimento)
		double[] soma = new double[3];
		int[] conta = new int[3];
		for (int[] c : todos) {
			soma[c[2]] += c[3];
			conta[c[2]]++;
		}
		int rumo = conta[1] == 0 ? 2 : conta[2] == 0 ? 1 : soma[1] / conta[1] <= soma[2] / conta[2] ? 1 : 2;
		List<int[]> doRumo = new ArrayList<>();
		for (int[] c : todos) {
			if (c[2] == rumo) {
				doRumo.add(c);
			}
		}
		List<int[]> escolhidos = new ArrayList<>();
		int quer = 2 + r.nextInt(3);
		for (int t = 0; t < 30 && escolhidos.size() < quer; t++) {
			int[] c = doRumo.get(r.nextInt(doRumo.size()));
			boolean longe = true;
			for (int[] e : escolhidos) {
				// a distância de lado (o eixo de lado do rumo)
				int lado = rumo == 1 ? Math.abs(c[1] - e[1]) : Math.abs(c[0] - e[0]);
				longe &= lado >= 2;
			}
			if (longe) {
				escolhidos.add(c);
			}
		}
		Mobilia.Estado estado = r.nextDouble() < 0.6 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
		for (int[] c : escolhidos) {
			double u = r.nextDouble();
			if (u < 0.6) {
				cordao(s, c, 0, estado);
			} else if (u < 0.75) {
				cordao(s, c, SO_O_BARBANTE, estado);
			} else if (u < 0.9) {
				partido(s, q, c, estado);
			} else {
				embolado(s, q, c, estado, 2 + r.nextInt(3));
			}
		}
		// as barracas de caixote na beira, a metade com o guarda-sol fechado ao lado
		for (int k = 1 + r.nextInt(3); k > 0; k--) {
			int[] b = q.corrida(Mobilia.BANCA_DE_CAIXOTES, 1);
			if (b == null || r.nextDouble() >= 0.5) {
				continue;
			}
			for (int lado : new int[] {(b[2] + 1) & 3, (b[2] + 3) & 3}) {
				int x = b[0] + Comodos.DX[lado];
				int z = b[1] + Comodos.DZ[lado];
				if (q.por(x, z, Mobilia.GUARDA_SOL, b[2])) {
					s.a.variante[z * s.w + x] = r.nextBoolean() ? 5 : 6;
					s.a.estado[z * s.w + x] = Mobilia.Estado.GASTO;
					break;
				}
			}
		}
		for (int k = 2 + r.nextInt(5); k > 0; k--) {
			q.solto(Mobilia.CADEIRA_DE_PLASTICO);
		}
		// a lenha da fogueira no meio da quadra (a célula livre mais perto do meio), apagada
		double mx = 0;
		double mz = 0;
		for (int i : s.c.celulas) {
			mx += i % s.w;
			mz += i / s.w;
		}
		mx /= s.c.celulas.length;
		mz /= s.c.celulas.length;
		int melhor = -1;
		double perto = Double.MAX_VALUE;
		for (int i : s.c.celulas) {
			double dd = Math.hypot(i % s.w - mx, i / s.w - mz);
			if (q.livre(i % s.w, i / s.w) && dd < perto) {
				perto = dd;
				melhor = i;
			}
		}
		if (melhor >= 0 && q.por(melhor % s.w, melhor / s.w, Mobilia.LENHA_EMPILHADA, r.nextInt(4))) {
			double v = r.nextDouble();
			s.a.variante[melhor] = v < 0.5 ? 0 : v < 0.8 ? 1 : 2;
			s.a.estado[melhor] = Mobilia.Estado.GASTO;
		}
	}

	/** O y do cordão no mundo (o alto do alambrado: o y do cômodo mais 2). */
	private static int yDoCordao(Interiores.Sala s) {
		return s.p.piso() + s.c.y + 2;
	}

	/** O cordão inteiro de um apoio ao outro, com o perfil (o 'mais' 6: só o barbante). */
	static void cordao(Interiores.Sala s, int[] c, int mais, Mobilia.Estado estado) {
		int[] p = perfil(c[3]);
		for (int k = 0; k < c[3]; k++) {
			int x = c[0] + k * Comodos.DX[c[2]];
			int z = c[1] + k * Comodos.DZ[c[2]];
			s.noAr.add(new Interiores.Movel(s.p.x0() + x, yDoCordao(s), s.p.z0() + z, Mobilia.BANDEIRINHAS, rumoDoPedaco(c[2], k, c[3]), estado, false,
					p[k] + mais));
		}
	}

	/**
	 * O CORDÃO PARTIDO: pendurado de cada apoio (o pedaço do alto, preso no apoio e descendo até o pé do bloco; o pendurado no bloco de baixo,
	 * se o Volume e o cômodo deixam: a ponta solta acima do chão) e o resto embolado no chão.
	 */
	static void partido(Interiores.Sala s, Interiores.Arranjo q, int[] c, Mobilia.Estado estado) {
		int len = c[3];
		for (int ponta : new int[] {0, len - 1}) {
			int x = c[0] + ponta * Comodos.DX[c[2]];
			int z = c[1] + ponta * Comodos.DZ[c[2]];
			int rumo = rumoDoPedaco(c[2], ponta, len);
			s.noAr.add(new Interiores.Movel(s.p.x0() + x, yDoCordao(s), s.p.z0() + z, Mobilia.BANDEIRINHAS, rumo, estado, false, PENDURADO_DO_ALTO));
			// o pendurado no bloco de baixo (o y do cômodo mais 1): o vazio no Volume e nada que passe de 1 bloco no chão
			int i = z * s.w + x;
			Mobilia m = s.a.ocupa[i];
			if (vazia(s.v.em(x, s.c.y + 1, z)) && (m == null || !m.passaDoBloco() && m.altura <= 12)) {
				s.noAr.add(new Interiores.Movel(s.p.x0() + x, yDoCordao(s) - 1, s.p.z0() + z, Mobilia.BANDEIRINHAS, rumo, estado, false, PENDURADO));
			}
		}
		embolado(s, q, c, estado, 1 + q.r.nextInt(2));
	}

	/** O cordão CAÍDO E EMBOLADO no chão: de 1 a 4 montes na linha dele (o do pé do apoio na primeira e na última célula). */
	static void embolado(Interiores.Sala s, Interiores.Arranjo q, int[] c, Mobilia.Estado estado, int montes) {
		SplittableRandom r = q.r;
		for (int t = 0; t < montes * 3 && montes > 0; t++) {
			int k = r.nextInt(c[3]);
			int x = c[0] + k * Comodos.DX[c[2]];
			int z = c[1] + k * Comodos.DZ[c[2]];
			if (q.por(x, z, Mobilia.BANDEIRINHAS, r.nextInt(4))) {
				s.a.variante[z * s.w + x] = k == 0 || k == c[3] - 1 ? EMBOLADO_NO_PE : EMBOLADO;
				s.a.estado[z * s.w + x] = estado;
				montes--;
			}
		}
	}

	/**
	 * A CENA DA 3D no cômodo: as bandeirinhas na quadra da escola (de 30 células ou mais, com 2 cordões possíveis ou mais), pelo dado da cena
	 * (o SAL_CENAS de sempre com a chave da 3D: os dados das outras cenas não mudam).
	 */
	static Interiores.Cena cena(long semente, Comodo c, Interiores.Sala s) {
		if (s.ambiente != Ambiente.QUADRA || c.tamanho() < 30 || Interiores.dadoDaCena(semente, Interiores3D.CHAVE_DA_CENA, c) >= BANDEIRINHAS) {
			return null;
		}
		return cordoes(s).size() >= 2 ? Interiores.Cena.BANDEIRINHAS : null;
	}

	// ============================================================================================ o carrinho na frente da escola (no mundo)

	/**
	 * O CARRINHO AMBULANTE NA CALÇADA DA FRENTE DA ESCOLA (a base 3 da 3I): um carrinho (de pipoca, de cachorro-quente ou de picolé) numa
	 * célula inteira da calçada, fora do meio-fio e das células da 3I, com a frente (o vidro, a tampa) virada para a escola.
	 */
	static void ambulanteNaEscola(Predio p, List<Rua3I.Frente> frente, Set<Long> usadas, List<Interiores.Movel> saida) {
		long s = p.semente();
		Rua3I.Frente f = Interiores3D.achar(frente, usadas, 3, true, Interiores3D.dado(s, CHAVE_DA_ESCOLA + 1));
		if (f == null) {
			return;
		}
		SplittableRandom r = new SplittableRandom(com.devilsden.ruinas.povoado.Povoados.mistura(s ^ Interiores3D.SAL ^ CHAVE_DA_ESCOLA * 31));
		int v = varianteDoCarrinho(r);
		Mobilia.Estado e = r.nextDouble() < 0.7 ? Mobilia.Estado.GASTO : Mobilia.Estado.INTEIRO;
		Interiores3D.naCalcada(saida, usadas, f, Mobilia.CARRINHO_AMBULANTE, (f.rumo() + 2) & 3, e, v);
	}
}
