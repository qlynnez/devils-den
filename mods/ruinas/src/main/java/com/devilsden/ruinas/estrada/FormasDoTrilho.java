package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * As FORMAS do bloco dono do trilho (M4A1a, a bitola larga que o dono escolheu em 07/10/2026: "Deixe o trilho com 3 blocos
 * de largura, criando um bloco único para ele"). Conta pura, sem nada do Minecraft.
 *
 * Em cada passo do eixo da linha, UMA coluna (o dono) recebe o bloco do trilho, e o modelo dele desenha a via inteira
 * (os dois trilhos, os dormentes e o lastro de cima) sobre 3 colunas (5 na diagonal). O que o modelo desenha depende só
 * da forma do eixo dentro do dono:
 * <ul>
 * <li><b>a reta</b> (4): o eixo a 0°, 45°, 90° ou 135°, passando pelo meio do bloco. Vão no bloco TRILHO (o rumo);</li>
 * <li><b>a corda</b> (40): o eixo numa das 12 direções inclinadas da família das cordas (1/4, 1/2 e 3/4 e as giradas),
 * cruzando a linha do meio do bloco com um desvio de 0, ±4 ou −8 px no eixo menor;</li>
 * <li><b>a dobra</b> (32): o vértice entre duas direções vizinhas, no meio do bloco: meio passo numa, meio na outra, com
 * os trilhos em meia-esquadria (16 pares de vizinhas × 2 lados).</li>
 * </ul>
 * As 72 de corda e de dobra vão no bloco TRILHO_NA_CURVA (forma 0-71 = a forma global − 4); as 76 vão no
 * TRILHO_NA_PASSAGEM (forma global).
 *
 * <b>⚑ A ORDEM DESTA TABELA É CONTRATO:</b> o número da forma fica salvo nos chunks. Só se acrescenta no fim; o
 * FormasDoTrilhoTest prende a lista de referência.
 *
 * <b>As direções</b> (0 a 15, módulo 180°, em ordem de ângulo a partir de +x, girando para +z, ou seja, do leste para o
 * sul): o passo primitivo {@link #PASSO}. As retas são 0 (ao longo de x), 4 ((1, 1): a linha noroeste-sudeste), 8 (ao
 * longo de z) e 12 ((−1, 1): a linha nordeste-sudoeste).
 *
 * <b>O desvio</b> (px) é o do dono pela conta inteira do desenho: no passo t de uma perna de passo primitivo (q no eixo
 * dominante, b no menor), a coluna é v = floorDiv(2·b·t + q, 2·q) (o meio arredonda para cima) e o desvio é
 * 16·(b·t − q·v)/q, no eixo MENOR do mundo (z se a direção anda mais em x; x se anda mais em z). Dá {−8, −4, 0, 4}
 * quando q = 4 e {−8, 0} quando q = 2, nos dois sentidos da perna.
 *
 * <b>O lado da dobra</b>: com u = o vetor da direção 'par' (o ângulo de 0° a 180°, a menor do par; o par 15 vai até
 * 180°, (−1, 0)), o lado 0 é a dobra com o lado de dentro da curva (o centro dela) em +giro90(u) = (−u.z, u.x), e os
 * braços em −u(par) e +u(par + 1); o lado 1 é o espelho, com os braços em +u(par) e −u(par + 1). Para quem anda em +x e
 * vira para +z (para o sul), é o par 0, lado 0. ⚠ O lado é da FORMA, não de quem anda: NÃO é a direita (0) e a
 * esquerda (1) de quem vira. A mesma curva andada nos dois sentidos vira para a direita num e para a esquerda no outro
 * e tem um lado só ((1, 0) → (4, 1) vira à direita, (−4, −1) → (−1, 0) vira à esquerda: as duas são o par 0, lado 0).
 * Quem tem os passos usa {@link #ladoDaDobra} ou {@link #dobra(int, int, int, int)} (⛑ 07/10/2026, a revisão da rodada
 * 1b: o Desenho da rede, feito em outro worktree, mandaria o lado natural e metade das dobras sairia espelhada).
 */
public final class FormasDoTrilho {
	/** Os passos primitivos das 16 direções, (dx, dz), na ordem dos índices. */
	public static final int[][] PASSO = {{1, 0}, {4, 1}, {2, 1}, {4, 3}, {1, 1}, {3, 4}, {1, 2}, {1, 4}, {0, 1}, {-1, 4}, {-1, 2},
			{-3, 4}, {-1, 1}, {-4, 3}, {-2, 1}, {-4, 1}};
	public static final int DIRECOES = 16;
	public static final int RETAS = 4;
	public static final int CORDAS = 40;
	public static final int DOBRAS = 32;
	/** As formas do TRILHO_NA_CURVA (cordas e dobras). */
	public static final int NA_CURVA = CORDAS + DOBRAS;
	/** As formas do TRILHO_NA_PASSAGEM (todas). */
	public static final int TODAS = RETAS + NA_CURVA;
	/** O primeiro índice global das cordas e o das dobras. */
	public static final int PRIMEIRA_CORDA = RETAS;
	public static final int PRIMEIRA_DOBRA = RETAS + CORDAS;

	public enum Tipo { RETA, CORDA, DOBRA }

	/**
	 * Uma forma: o índice global, o tipo, a direção (na dobra, a do 'par', a menor das duas), o desvio (px; 0 na reta e
	 * na dobra) e o lado da dobra (0 nas outras).
	 */
	public record Forma(int indice, Tipo tipo, int direcao, int desvio, int lado) {
		/** O nome curto, o mesmo da lista de referência do teste: "reta 4", "corda 1 -8", "dobra 15 1". */
		public String nome() {
			return switch (this.tipo) {
				case RETA -> "reta " + this.direcao;
				case CORDA -> "corda " + this.direcao + " " + this.desvio;
				case DOBRA -> "dobra " + this.direcao + " " + this.lado;
			};
		}
	}

	private static final List<Forma> LISTA = montar();

	private FormasDoTrilho() {
	}

	private static List<Forma> montar() {
		List<Forma> l = new ArrayList<>();
		for (int d = 0; d < DIRECOES; d += 4) {
			l.add(new Forma(l.size(), Tipo.RETA, d, 0, 0));
		}
		for (int d = 0; d < DIRECOES; d++) {
			if (d % 4 != 0) {
				for (int desvio : desvios(d)) {
					l.add(new Forma(l.size(), Tipo.CORDA, d, desvio, 0));
				}
			}
		}
		for (int par = 0; par < DIRECOES; par++) {
			for (int lado = 0; lado < 2; lado++) {
				l.add(new Forma(l.size(), Tipo.DOBRA, par, 0, lado));
			}
		}
		return Collections.unmodifiableList(l);
	}

	/** Todas as formas, na ordem do contrato. */
	public static List<Forma> todas() {
		return LISTA;
	}

	public static Forma forma(int indice) {
		return LISTA.get(indice);
	}

	/** O período q da direção: 1 nas retas, 2 nas de inclinação 1/2 (e giradas), 4 nas de 1/4 e 3/4. */
	public static int periodo(int direcao) {
		int[] p = PASSO[direcao];
		return Math.max(Math.abs(p[0]), Math.abs(p[1]));
	}

	/** Os desvios possíveis do dono na direção, em ordem crescente (px). */
	public static int[] desvios(int direcao) {
		return switch (periodo(direcao)) {
			case 1 -> new int[] {0};
			case 2 -> new int[] {-8, 0};
			default -> new int[] {-8, -4, 0, 4};
		};
	}

	/** A direção (0-15) de um passo (dx, dz) qualquer da família (um múltiplo de um passo primitivo, em qualquer sentido), ou −1. */
	public static int direcao(int dx, int dz) {
		if (dx == 0 && dz == 0) {
			return -1;
		}
		for (int d = 0; d < DIRECOES; d++) {
			int px = PASSO[d][0], pz = PASSO[d][1];
			if ((long) dx * pz == (long) dz * px) {
				return d;
			}
		}
		return -1;
	}

	/** O vetor unitário (x, z) da direção, com o ângulo de 0° a 180° ({@code direcao} 16 vale (−1, 0), o fim do par 15). */
	public static double[] unitario(int direcao) {
		int[] p = direcao == DIRECOES ? new int[] {-1, 0} : PASSO[direcao];
		double l = Math.hypot(p[0], p[1]);
		return new double[] {p[0] / l, p[1] / l};
	}

	public static boolean eReta(int forma) {
		return forma >= 0 && forma < RETAS;
	}

	/** O índice no TRILHO_NA_CURVA (0-71) de uma forma global de corda ou dobra. */
	public static int naCurva(int forma) {
		if (forma < RETAS || forma >= TODAS) {
			throw new IllegalArgumentException("a forma " + forma + " não é de curva");
		}
		return forma - RETAS;
	}

	/** A forma global de um índice do TRILHO_NA_CURVA. */
	public static int global(int naCurva) {
		return naCurva + RETAS;
	}

	/** A reta da direção 0, 4, 8 ou 12 (o índice global, que é também o rumo do bloco TRILHO: x, noroeste, z, nordeste). */
	public static int reta(int direcao) {
		if (direcao < 0 || direcao >= DIRECOES || direcao % 4 != 0) {
			throw new IllegalArgumentException("a direção " + direcao + " não é reta");
		}
		return direcao / 4;
	}

	/**
	 * As matrizes {a, b, c, d} do giro e do espelho de uma estrutura no mundo, (x, z) → (a·x + b·z, c·x + d·z), como o jogo
	 * faz (StructureTemplate.transform, conferido no código do 1.20.1): o giro horário (visto de cima: o norte vira o leste)
	 * leva (x, z) a (−z, x), o anti-horário a (z, −x), a meia volta a (−x, −z); o espelho LEFT_RIGHT troca o sinal de z e o
	 * FRONT_BACK o de x.
	 */
	public static final int[] GIRO_HORARIO = {0, -1, 1, 0};
	public static final int[] GIRO_ANTI_HORARIO = {0, 1, -1, 0};
	public static final int[] MEIA_VOLTA = {-1, 0, 0, -1};
	public static final int[] ESPELHO_EM_Z = {1, 0, 0, -1};
	public static final int[] ESPELHO_EM_X = {-1, 0, 0, 1};

	/**
	 * A reta (forma 0 a 3) depois da transformação 'm' do mundo (uma das matrizes acima) e o sinal da rampa dela: {a reta
	 * nova, +1 ou −1}. O −1 vem quando o +u da reta velha, transformado, aponta para o −u da nova: a ALTURA do TRILHO guarda
	 * a rampa como saída − entrada no +u da forma, e sem a troca de sinal o lado alto da via iria para o outro lado
	 * (⛑ 07/10/2026, a revisão da via contínua: o giro e o espelho da estrutura não acompanhavam a rampa).
	 */
	public static int[] retaTransformada(int forma, int[] m) {
		if (!eReta(forma)) {
			throw new IllegalArgumentException("a forma " + forma + " não é reta");
		}
		int[] p = PASSO[forma(forma).direcao()];
		int x = m[0] * p[0] + m[1] * p[1], z = m[2] * p[0] + m[3] * p[1];
		for (int f = 0; f < RETAS; f++) {
			int[] q = PASSO[forma(f).direcao()];
			if (q[0] == x && q[1] == z) {
				return new int[] {f, 1};
			}
			if (q[0] == -x && q[1] == -z) {
				return new int[] {f, -1};
			}
		}
		throw new IllegalArgumentException("a transformação não leva a reta " + forma + " a uma reta");
	}

	/** A corda da direção (inclinada) com o desvio dado (px). */
	public static int corda(int direcao, int desvio) {
		if (direcao <= 0 || direcao >= DIRECOES || direcao % 4 == 0) {
			throw new IllegalArgumentException("a direção " + direcao + " não é de corda");
		}
		int i = PRIMEIRA_CORDA;
		for (int d = 1; d < direcao; d++) {
			if (d % 4 != 0) {
				i += desvios(d).length;
			}
		}
		int[] ds = desvios(direcao);
		for (int k = 0; k < ds.length; k++) {
			if (ds[k] == desvio) {
				return i + k;
			}
		}
		throw new IllegalArgumentException("o desvio " + desvio + " não existe na direção " + direcao);
	}

	/** A dobra do par (par, par + 1) com o lado dado. */
	public static int dobra(int par, int lado) {
		if (par < 0 || par >= DIRECOES || (lado != 0 && lado != 1)) {
			throw new IllegalArgumentException("dobra inválida: par " + par + ", lado " + lado);
		}
		return PRIMEIRA_DOBRA + 2 * par + lado;
	}

	/**
	 * ⚑ A JUNÇÃO com o desenho da rede (o Dono do Desenho: direcao, desvio, dobra, ladoDaDobra): a forma global.
	 * Sem dobra ('dobra' < 0), é a reta (direção 0, 4, 8 ou 12, desvio 0) ou a corda (direção, desvio). Com dobra, a
	 * 'dobra' é a outra direção do vértice (vizinha da 'direcao', ±1 módulo 16), o desvio é 0 e o 'ladoDaDobra' é o de
	 * {@link #ladoDaDobra}(passo de quem chega, passo de quem sai). ⚠ NÃO é a direita ou a esquerda de quem anda (ver a
	 * classe): o 0 e o 1 trocados espelham a dobra, e os trilhos não emendam.
	 */
	public static int indice(int direcao, int desvio, int dobra, int ladoDaDobra) {
		if (dobra < 0) {
			if (direcao % 4 == 0) {
				if (desvio != 0) {
					throw new IllegalArgumentException("a reta " + direcao + " não tem desvio " + desvio);
				}
				return reta(direcao);
			}
			return corda(direcao, desvio);
		}
		if (desvio != 0) {
			throw new IllegalArgumentException("o vértice da dobra fica no meio do bloco: desvio " + desvio);
		}
		return dobra(par(direcao, dobra), ladoDaDobra);
	}

	/** O 'par' (a menor, em ângulo, das duas direções vizinhas d1 e d2; o par 15 é o de 15 com 0). */
	private static int par(int d1, int d2) {
		if (d1 >= 0 && d2 == (d1 + 1) % DIRECOES) {
			return d1;
		}
		if (d2 >= 0 && d1 == (d2 + 1) % DIRECOES) {
			return d2;
		}
		throw new IllegalArgumentException("as direções " + d1 + " e " + d2 + " não são vizinhas");
	}

	/**
	 * ⚑ O LADO DA DOBRA (0 ou 1) de quem chega andando no passo (dx1, dz1) e sai no passo (dx2, dz2) (passos da família,
	 * em qualquer sentido, de direções vizinhas, virando 22,5°): o que o Desenho da rede põe no 'ladoDaDobra' do Dono.
	 * ⚠ NÃO é a direita ou a esquerda de quem anda: é o lado do centro da curva contra o vetor u da menor direção do par
	 * (o 0 com o centro em +giro90(u), a regra da classe). Andar a mesma curva ao contrário dá o mesmo lado.
	 */
	public static int ladoDaDobra(int dx1, int dz1, int dx2, int dz2) {
		int d1 = direcao(dx1, dz1), d2 = direcao(dx2, dz2);
		if (d1 < 0 || d2 < 0) {
			throw new IllegalArgumentException("passo fora da família: (" + dx1 + ", " + dz1 + ") ou (" + dx2 + ", " + dz2 + ")");
		}
		if ((long) dx1 * dx2 + (long) dz1 * dz2 <= 0) {
			throw new IllegalArgumentException("de (" + dx1 + ", " + dz1 + ") para (" + dx2 + ", " + dz2 + ") não é uma virada de 22,5°");
		}
		int par = par(d1, d2);
		// o giro de quem anda (> 0: para a direita, com x para o leste e z para o sul) vezes o sentido dele contra u(par)
		long giro = (long) dx1 * dz2 - (long) dz1 * dx2;
		double[] u = unitario(par);
		double ao = dx1 * u[0] + dz1 * u[1];
		return Math.signum(giro) * ao > 0 ? 0 : 1;
	}

	/**
	 * A dobra de quem chega andando no passo (dx1, dz1) e sai no passo (dx2, dz2) (passos da família, em qualquer
	 * sentido, de direções vizinhas): o par das duas direções e o {@link #ladoDaDobra}.
	 */
	public static int dobra(int dx1, int dz1, int dx2, int dz2) {
		int lado = ladoDaDobra(dx1, dz1, dx2, dz2);
		return dobra(par(direcao(dx1, dz1), direcao(dx2, dz2)), lado);
	}
}
