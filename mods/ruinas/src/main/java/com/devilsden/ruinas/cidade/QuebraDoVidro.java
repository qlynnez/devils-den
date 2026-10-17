package com.devilsden.ruinas.cidade;

import com.devilsden.ruinas.bloco.VidroQuebravel.Estagio;
import com.devilsden.ruinas.povoado.Povoados;

/**
 * O GOLPE NO VIDRO (a atualização de variação, a frente 2G, 17/10/2026; o pedido do dono, item 4: em vez de blocos inteiros, "gerar formas
 * circulares/geométricas no ponto exato do impacto — com níveis de quebra (um clique pode rachar pela metade, ou estourar de primeira com
 * certa probabilidade)"). Conta pura, sem o jogo: o VidroQuebravel a chama no attack (o servidor) e o /dd vidro golpe também.
 * <p>
 * O PONTO: os 9 pontos de dentro da placa (o corte do plano da variação, §6.1: os 8 de borda e de canto, que emendam as janelas de 1 × 2 e
 * 2 × 2, ficaram fora), em px do MODELO: u ao longo da placa (o x do modelo; no eixo z, o z do mundo), v para cima; 4, 8 e 12 nos dois
 * sentidos. O ponto p é a coluna p % 3 e a fileira p / 3 (o 0 embaixo, no u menor). O golpe vai para o mais perto: perto da borda, o furo fica
 * até ~4 px para dentro do lugar exato (a sugestão 29 da crítica, dita ao dono no doc 19).
 * <p>
 * A TABELA (proposta do agente, EVD A3; comum / fumê; a cada clique, do estágio de agora):
 * <pre>
 * de \ para     trincado  furado   metade   estilhaçado  vão
 * inteiro       45 / 40   25 / 5   15 / 5    5 / 15      10 / 35
 * trincado         —      40 / 0   30 / 10  10 / 30      20 / 60
 * furado           —        —      50 / 30  25 / 30      25 / 40
 * metade           —        —        —      60 / 50      40 / 50
 * estilhaçado      —        —        —        —         100
 * </pre>
 * A média até o vão: 2,88 cliques no comum e 1,89 no fumê (a conta da cadeia, mediaDeCliques). O ponto do 1º golpe fica; o golpe a mais de
 * 6 px dele soma 20% ao vão (o vidro não aguenta dois impactos); a ferramenta na mão dobra o vão do inteiro. Nada cai.
 */
public final class QuebraDoVidro {
	/** Os pontos de impacto (3 × 3 por dentro). */
	public static final int PONTOS = 9;
	/** A distância (px) do ponto do 1º golpe a partir da qual o golpe novo soma VAO_LONGE ao vão. */
	public static final double LONGE = 6;
	/** O que o golpe longe do ponto soma ao vão. */
	public static final double VAO_LONGE = 0.20;
	/** O índice do vão (o vidro some) na linha da tabela; os 4 primeiros são o trincado, o furado, a metade e o estilhaçado. */
	public static final int VAO = 4;
	/** A tabela do golpe: [0 o comum, 1 o fumê][o estágio de agora][trincado, furado, metade, estilhaçado, vão]. */
	static final double[][][] TABELA = {
			{
					{0.45, 0.25, 0.15, 0.05, 0.10},
					{0, 0.40, 0.30, 0.10, 0.20},
					{0, 0, 0.50, 0.25, 0.25},
					{0, 0, 0, 0.60, 0.40},
					{0, 0, 0, 0, 1.0}},
			{
					{0.40, 0.05, 0.05, 0.15, 0.35},
					{0, 0, 0.10, 0.30, 0.60},
					{0, 0, 0.30, 0.30, 0.40},
					{0, 0, 0, 0.50, 0.50},
					{0, 0, 0, 0, 1.0}}};

	private QuebraDoVidro() {
	}

	/**
	 * As chances do golpe a partir do estágio 'de' (as 5 da linha: trincado, furado, metade, estilhaçado, vão; somam 1), com os dois
	 * modificadores: 'longe' (o golpe a mais de 6 px do ponto do 1º: +20% no vão) e 'ferramenta' (no inteiro: o vão dobra). O que o vão ganha
	 * sai dos outros na proporção deles.
	 */
	public static double[] chances(Estagio de, boolean fume, boolean longe, boolean ferramenta) {
		double[] c = TABELA[fume ? 1 : 0][de.ordinal()].clone();
		double vao = c[VAO];
		double novo = vao;
		if (ferramenta && de == Estagio.INTEIRO) {
			novo = Math.min(1, 2 * novo);
		}
		if (longe && de != Estagio.INTEIRO) {
			novo = Math.min(1, novo + VAO_LONGE);
		}
		if (novo != vao) {
			double resto = vao >= 1 ? 0 : (1 - novo) / (1 - vao);
			for (int k = 0; k < VAO; k++) {
				c[k] *= resto;
			}
			c[VAO] = novo;
		}
		return c;
	}

	/** O estágio depois do golpe pelo sorteio (0 a 1), ou null: o vão (o vidro some). */
	public static Estagio proximo(Estagio de, boolean fume, boolean longe, boolean ferramenta, double sorteio) {
		double[] c = chances(de, fume, longe, ferramenta);
		double soma = 0;
		for (int k = 0; k < VAO; k++) {
			soma += c[k];
			if (sorteio < soma) {
				return Estagio.values()[k + 1];
			}
		}
		return null;
	}

	/** A média de cliques do inteiro até o vão, sem os modificadores (a conta da cadeia, de trás para a frente). */
	public static double mediaDeCliques(boolean fume) {
		double[][] t = TABELA[fume ? 1 : 0];
		double[] e = new double[5];
		for (int de = 4; de >= 0; de--) {
			double soma = 1;
			for (int k = 0; k < VAO; k++) {
				soma += t[de][k] * e[k + 1];
			}
			e[de] = soma;
		}
		return e[0];
	}

	/** O u do ponto (px do modelo, ao longo da placa). */
	public static int u(int ponto) {
		return 4 + 4 * (ponto % 3);
	}

	/** O v do ponto (px do modelo, para cima). */
	public static int v(int ponto) {
		return 4 + 4 * (ponto / 3);
	}

	/** O ponto de dentro mais perto do acerto (u, v em px do modelo, de 0 a 16). */
	public static int pontoMaisPerto(double u, double v) {
		int i = (int) Math.max(0, Math.min(2, Math.round((u - 4) / 4)));
		int j = (int) Math.max(0, Math.min(2, Math.round((v - 4) / 4)));
		return i + 3 * j;
	}

	/** A distância (px) do acerto ao ponto. */
	public static double distancia(int ponto, double u, double v) {
		return Math.hypot(u - u(ponto), v - v(ponto));
	}

	/**
	 * O acerto do mundo (hx, hy, hz) em px do modelo (u, v) no bloco (bx, by, bz): a placa do eixo x corre ao longo do x do mundo; a do eixo z
	 * é o mesmo modelo girado 90° (o y 90 do blockstate leva o x do modelo para o z do mundo).
	 */
	public static double[] noModelo(double hx, double hy, double hz, int bx, int by, int bz, boolean emX) {
		double u = ((emX ? hx - bx : hz - bz)) * 16;
		double v = (hy - by) * 16;
		return new double[] {Math.max(0, Math.min(16, u)), Math.max(0, Math.min(16, v))};
	}

	/**
	 * A METADE: a linha da quebra corta a placa ao meio do lado do ponto; a metade com o ponto caiu e fica a longe dele (o lab/gera_vidro.py
	 * desenha a mesma regra). Vertical na fileira do meio (o do centro também) e nos cantos da diagonal (0 e 8); horizontal na coluna do meio e
	 * nos outros dois cantos (2 e 6).
	 */
	public static boolean metadeVertical(int ponto) {
		int i = ponto % 3;
		int j = ponto / 3;
		return j == 1 || i != 1 && i == j;
	}

	/** Na metade, caiu a parte do u (vertical) ou do v (horizontal) menor que 8? */
	public static boolean metadeCaiNoMenor(int ponto) {
		return metadeVertical(ponto) ? ponto % 3 <= 1 : ponto / 3 == 0;
	}

	/** O retângulo da metade que sobrou: {u0, v0, u1, v1} em px do modelo. */
	public static int[] metadeQueSobrou(int ponto) {
		boolean menor = metadeCaiNoMenor(ponto);
		if (metadeVertical(ponto)) {
			return menor ? new int[] {8, 0, 16, 16} : new int[] {0, 0, 8, 16};
		}
		return menor ? new int[] {0, 8, 16, 16} : new int[] {0, 0, 16, 8};
	}

	/** O desenho do estilhaçado (3 artes) pelo ponto. */
	public static int arteDoEstilhacado(int ponto) {
		return ponto % 3;
	}

	/** O sorteio de um golpe pelo lugar e pelo estágio (0 a 1): o /dd vidro golpe, para a foto sair a mesma em todo mundo novo. */
	public static double dadoDoLugar(long lugar, Estagio de, int vez) {
		long h = Povoados.mistura(lugar * 0x9E3779B97F4A7C15L ^ (de.ordinal() + 1L) * 0xBF58476D1CE4E5B9L ^ vez * 0x632BE59BD9B4E019L);
		return (h >>> 11) * 0x1.0p-53;
	}
}
