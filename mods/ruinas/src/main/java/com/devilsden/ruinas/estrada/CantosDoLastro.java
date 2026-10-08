package com.devilsden.ruinas.estrada;

import java.util.ArrayList;
import java.util.List;

/**
 * O LASTRO INCLINADO (a beira da via, o pendente das fotos finais do teste_m4n, 08/10/2026): a conta pura do bloco que fica
 * nas colunas de lastro de fora do dono (as vizinhas da coroa, o ombro) e de cascalho da berma, no lugar das camadas de 2 em
 * 2 px. O topo dele passa pelos 4 CANTOS da coluna, cada um na altura (px inteiros) que a conta do plano dá ao PONTO do canto
 * (PlanoDaFerrovia.canto: o topo do lastro contínuo da via ali, menos o da faixa). Dois vizinhos dividem o canto e a aresta,
 * então a superfície emenda sem degrau de coluna a coluna, ao longo da via, em reta, diagonal, corda, dobra e na divisa dos
 * blocos; de través (a coroa para o ombro, o ombro para a berma) fica o degrau da seção, como antes.
 *
 * <b>O estado</b> (CamadaInclinada): o NÍVEL, o canto mais baixo em px acima do pé do bloco (de {@link #NIVEL_DE} a
 * {@link #NIVEL_DE} + {@link #NIVEIS} − 1, 1 a 16: o bloco tem sempre lastro; o canto em 0 fica no bloco de baixo, com 16), e
 * o PADRÃO, quanto cada canto fica acima do mais baixo (de 0 a {@link #SUBIDA} px; um deles é 0). Os padrões numa tabela de
 * ordem fixa ({@link #padrao}): ⚑ a ordem é contrato (o número fica salvo no chunk).
 *
 * <b>Os cantos</b>, na ordem: 0 = (x mínimo, z mínimo), 1 = (x máximo, z mínimo), 2 = (x máximo, z máximo), 3 = (x mínimo, z
 * máximo).
 *
 * <b>O desenho</b> ({@link #faces}): o topo é um quadrilátero só, pelos 4 cantos, que o jogo parte em dois triângulos pela
 * diagonal dos vértices 0 e 2 da face de cima (FaceInfo.UP do 1.20.1: (x0, z0), (x0, z1), (x1, z1), (x1, z0); o índice dos
 * quads, 0-1-2 e 2-3-0): a diagonal do canto 0 ao canto 2 ({@link #altura}). Os 4 lados vão do pé do bloco até a aresta de
 * cima (o trapézio: o vizinho mais baixo vê a parte de cima dele); sem a face de baixo (a cama cheia). Sem a oclusão de
 * ambiente, como a via (ModelosDosTrilhos): a face de cima acesa como a laje do dono (antes, as camadas pela oclusão do jogo,
 * mais escuras que a laje); os lados inclinados para dentro pela luz da via (GeometriaDoTrilho.inclinarParaALuz), acesos pela
 * posição do próprio bloco, que nunca é opaco ({@link #topoDaOclusao}).
 */
public final class CantosDoLastro {
	/** A maior diferença (px) entre os cantos de uma coluna que o estado guarda: a linha sobe até 0,8 px por bloco, o metrô 2. */
	public static final int SUBIDA = 2;
	/** O canto mais baixo fica de NIVEL_DE a NIVEL_DE + NIVEIS − 1 px acima do pé do bloco (1 a 16). */
	public static final int NIVEL_DE = 1;
	public static final int NIVEIS = 16;
	/** A oclusão vai no máximo até aqui (px): nunca o bloco cheio (a mesma regra do dono, GeometriaDoTrilho.TOPO_DA_OCLUSAO). */
	public static final int TOPO_DA_OCLUSAO = GeometriaDoTrilho.TOPO_DA_OCLUSAO;

	/** Os padrões: o código em base SUBIDA + 1 (d0 + b·d1 + b²·d2 + b³·d3) de cada um com algum canto em 0, em ordem crescente. */
	private static final int[] CODIGOS;
	private static final int[] INDICE;
	/** Quantos padrões (65 com a SUBIDA de 2). */
	public static final int PADROES;

	static {
		int b = SUBIDA + 1, todos = b * b * b * b;
		INDICE = new int[todos];
		List<Integer> l = new ArrayList<>();
		for (int c = 0; c < todos; c++) {
			INDICE[c] = -1;
			int[] d = digitos(c);
			if (Math.min(Math.min(d[0], d[1]), Math.min(d[2], d[3])) == 0) {
				INDICE[c] = l.size();
				l.add(c);
			}
		}
		CODIGOS = l.stream().mapToInt(Integer::intValue).toArray();
		PADROES = CODIGOS.length;
	}

	private CantosDoLastro() {
	}

	private static int[] digitos(int codigo) {
		int b = SUBIDA + 1;
		return new int[] {codigo % b, codigo / b % b, codigo / (b * b) % b, codigo / (b * b * b)};
	}

	/** ⚑ O padrão (o número salvo no estado) dos 4 cantos acima do mais baixo (px, de 0 a SUBIDA, um deles 0). */
	public static int padrao(int d0, int d1, int d2, int d3) {
		int b = SUBIDA + 1;
		for (int d : new int[] {d0, d1, d2, d3}) {
			if (d < 0 || d > SUBIDA) {
				throw new IllegalArgumentException("canto " + d + " px acima do mais baixo: o estado guarda até " + SUBIDA);
			}
		}
		int i = INDICE[d0 + b * d1 + b * b * d2 + b * b * b * d3];
		if (i < 0) {
			throw new IllegalArgumentException("nenhum canto no mais baixo: " + d0 + " " + d1 + " " + d2 + " " + d3);
		}
		return i;
	}

	/** Os 4 cantos acima do mais baixo (px) do padrão. */
	public static int[] deltas(int padrao) {
		return digitos(CODIGOS[padrao]);
	}

	/** O bloco (y) da coluna cujo canto mais baixo fica em 'menor' px absolutos: o nível de 1 a 16 px acima do pé dele. */
	public static int linha(int menor) {
		return Math.floorDiv(menor - NIVEL_DE, 16);
	}

	/** O nível (px acima do pé do bloco, de 1 a 16) do canto mais baixo 'menor'. */
	public static int nivel(int menor) {
		return menor - 16 * linha(menor);
	}

	/** Os 4 cantos (px acima do pé do bloco) do estado. */
	public static int[] noBloco(int nivel, int padrao) {
		int[] d = deltas(padrao);
		return new int[] {nivel + d[0], nivel + d[1], nivel + d[2], nivel + d[3]};
	}

	/** O mais alto dos cantos (px acima do pé), o topo do contorno. */
	public static int topo(int nivel, int padrao) {
		int[] c = noBloco(nivel, padrao);
		return Math.max(Math.max(c[0], c[1]), Math.max(c[2], c[3]));
	}

	/** A caixa da oclusão (px): o nível cortado em TOPO_DA_OCLUSAO, nunca o bloco cheio (o bloco nunca é opaco). */
	public static int topoDaOclusao(int nivel) {
		return Math.min(nivel, TOPO_DA_OCLUSAO);
	}

	/**
	 * Os cantos absolutos (px) aparados no que o estado guarda: um canto mais de SUBIDA px acima do mais baixo desce até lá (o
	 * vizinho que divide aquele canto fica com um degrau; o teste da beira conta que nunca acontece na malha nem no metrô).
	 */
	public static int[] aparados(int[] cantos) {
		int menor = Math.min(Math.min(cantos[0], cantos[1]), Math.min(cantos[2], cantos[3]));
		int[] c = new int[4];
		for (int i = 0; i < 4; i++) {
			c[i] = Math.min(cantos[i], menor + SUBIDA);
		}
		return c;
	}

	/** O padrão dos cantos absolutos (px) já aparados. */
	public static int padraoDe(int[] cantos) {
		int menor = Math.min(Math.min(cantos[0], cantos[1]), Math.min(cantos[2], cantos[3]));
		return padrao(cantos[0] - menor, cantos[1] - menor, cantos[2] - menor, cantos[3] - menor);
	}

	/**
	 * ⚑ A altura (px, na mesma referência dos cantos) da superfície no ponto (fx, fz) da coluna (de 0 a 1 a partir do canto 0),
	 * como o jogo desenha o topo: dois triângulos pela diagonal do canto 0 ao canto 2 (o 0-3-2 onde fz ≥ fx, o 0-1-2 onde
	 * fx ≥ fz). Na aresta, só os dois cantos dela contam: a emenda com o vizinho é exata.
	 */
	public static double altura(double[] c, double fx, double fz) {
		if (fz >= fx) {
			return c[0] + (c[2] - c[3]) * fx + (c[3] - c[0]) * fz;
		}
		return c[0] + (c[1] - c[0]) * fx + (c[2] - c[1]) * fz;
	}

	/** O mesmo, com os cantos inteiros. */
	public static double altura(int[] c, double fx, double fz) {
		return altura(new double[] {c[0], c[1], c[2], c[3]}, fx, fz);
	}

	/**
	 * Uma face do modelo: os 4 vértices (px no bloco, {x, y, z}) na ordem do FaceInfo do 1.20.1 para a direção dela, a UV de
	 * cada um (0 a 16, na textura) e a direção (o get3DDataValue do jogo: 1 cima, 2 norte, 3 sul, 4 oeste, 5 leste).
	 */
	public record Face(double[][] v, double[][] uv, int direcao) {
	}

	/** A direção (o get3DDataValue do jogo) de cada face, na ordem em que {@link #faces} as devolve. */
	public static final int CIMA = 1, NORTE = 2, SUL = 3, OESTE = 4, LESTE = 5;

	/**
	 * As faces do bloco no estado (nível, padrão): o topo pelos 4 cantos e os 4 lados, do pé até a aresta de cima, com a luz da
	 * via (os lados inclinados 1/128 px para dentro: GeometriaDoTrilho.inclinarParaALuz). A UV: no topo, x e z; nos lados, a
	 * linha da textura pela altura (16 − y, como as camadas do jogo), presa em 0 acima do bloco (o canto em 17 ou 18 estica 1/16
	 * ou 2/16). O cliente (ModelosDosTrilhos) monta os quads daqui, e o teste confere a luz e a emenda nesta conta.
	 */
	public static List<Face> faces(int nivel, int padrao) {
		int[] c = noBloco(nivel, padrao);
		// os vértices de cima de cada canto (x, z) e a altura dele
		double[][] canto = {{0, c[0], 0}, {16, c[1], 0}, {16, c[2], 16}, {0, c[3], 16}};
		List<Face> s = new ArrayList<>();
		// o topo: FaceInfo.UP = (x0, z0), (x0, z1), (x1, z1), (x1, z0) = os cantos 0, 3, 2, 1
		s.add(new Face(new double[][] {canto[0].clone(), canto[3].clone(), canto[2].clone(), canto[1].clone()},
				new double[][] {{0, 0}, {0, 16}, {16, 16}, {16, 0}}, CIMA));
		// os lados: o par de cantos de cima (o do vértice 0 e o do vértice 3 do FaceInfo) e a direção
		s.add(lado(canto[1], canto[0], NORTE, 2, -1));
		s.add(lado(canto[3], canto[2], SUL, 2, 1));
		s.add(lado(canto[0], canto[3], OESTE, 0, -1));
		s.add(lado(canto[2], canto[1], LESTE, 0, 1));
		return s;
	}

	/**
	 * Um lado: FaceInfo do 1.20.1 (o vértice 0 em cima do canto a, o 1 embaixo dele, o 2 embaixo do canto b, o 3 em cima dele),
	 * a UV (u 0 no canto a, 16 no b; v pela altura) e a luz da via (os vértices 0 e 1 para dentro).
	 */
	private static Face lado(double[] a, double[] b, int direcao, int eixo, int sentido) {
		double[][] v = {{a[0], a[1], a[2]}, {a[0], 0, a[2]}, {b[0], 0, b[2]}, {b[0], b[1], b[2]}};
		double[][] uv = {{0, vDoLado(a[1])}, {0, 16}, {16, 16}, {16, vDoLado(b[1])}};
		GeometriaDoTrilho.inclinarParaALuz(v, eixo, sentido);
		return new Face(v, uv, direcao);
	}

	private static double vDoLado(double y) {
		return Math.max(0, 16 - y);
	}
}
