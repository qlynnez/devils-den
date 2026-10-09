package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.povoado.Povoados;

/**
 * O CHÃO DE RELEVO de mentira (07/10/2026, a terraplenagem do terminal): o chão ondulado dos outros testes (±3 a cada ~60
 * blocos) enganou a medida do terminal (4,67 galpões por terminal e 2 de 145 sem galpão, contra 1,0 e 12 de 19 no jogo). Este é
 * um ruído de valor em 7 oitavas (de 2.048 a 32 blocos; o valor sorteado nos cantos de cada quadrado e a curva suave entre
 * eles), com a RUGOSIDADE (um campo de 6.000 blocos que deixa umas regiões planas e outras de morro, como o Leito Seco e o Ermo)
 * e os PICOS (a parte de cima de um ruído de 600 blocos, ao quadrado: as cristas). CALIBRADO PELO JOGO (proposta do agente):
 * - o desvio do chão cru até H nos aeroportos (o /dd aeroporto contar, 07/10/2026, dois aeroportos de ~1.100 × 407: média 3,8
 *   e 10,7; p90 8 e 23; o maior 17 e 67): aqui, em 400 cercas sorteadas do mesmo tamanho (o PlantaDoTerminalTest), as duas do
 *   jogo caem entre o décimo e o nonagésimo percentil (a média do desvio: p10 3,5, p50 7,2, p90 18,3; o p90: 7, 15, 37);
 * - o terminal com a regra antiga (o chão cru a ±4 do piso), que no jogo deu 12 de 19 terminais sem galpão e 1,0 galpão por
 *   terminal: aqui a mesma regra dá 99 de 145 (68%) e 0,88 (o PlantaDoTerminalTest imprime e confere). As oitavas curtas (de 256
 *   a 32) pesam mais que num ruído comum: com as de 7 a 1,5 (o primeiro ensaio), a regra antiga deixava só 41% vazios.
 * O chão é o y do bloco do topo (o do Greide.Chao), em volta de 64, como o do jogo (94% das colunas entre 48 e 79).
 */
public final class RelevoDeMentira {
	/** As oitavas: {o tamanho do quadrado (blocos), a amplitude}. */
	static final double[][] OITAVAS = {{2048, 20}, {1024, 14}, {512, 12}, {256, 14}, {128, 13}, {64, 9}, {32, 4.5}};
	/** A rugosidade vai de RUGOSIDADE_DE (a região plana) a RUGOSIDADE_DE + RUGOSIDADE_A (a de morro). */
	static final double RUGOSIDADE_DE = 0.4;
	static final double RUGOSIDADE_A = 1.8;
	/** Os picos: o ruído de PICO blocos acima de 0,3, ao quadrado, vezes PICO_ALTURA. */
	static final int PICO = 600;
	static final double PICO_ALTURA = 50;

	private RelevoDeMentira() {
	}

	/** O y do bloco do topo do chão em (x, z). */
	public static int chao(int x, int z) {
		return chao(x, z, OITAVAS, PICO_ALTURA);
	}

	/**
	 * O RELEVO NAS CÉLULAS DO GERADOR (09/10/2026, a revisão das quedas de avião): o chão de cada coluna interpolado (bilinear,
	 * arredondado) entre o deste relevo nos 4 cantos da célula de 4 dela (QuedasDoMundo.CELULA_DO_GERADOR, os cantos nos múltiplos de 4),
	 * como o gerador do 1.20.1 dá o chão cru: a densidade interpolada na célula, e o chão de cada coluna entre o canto mais baixo e o mais
	 * alto. O relevo puro (chao) é uma curva suave entre os cantos dos quadrados das oitavas, e uma coluna pode passar um pouco dos cantos
	 * da célula dela; este não passa nunca (o teste do teto de cada coluna o usa).
	 */
	public static int nasCelulas(int x, int z) {
		int x0 = Math.floorDiv(x, 4) * 4;
		int z0 = Math.floorDiv(z, 4) * 4;
		double fx = (x - x0) / 4.0;
		double fz = (z - z0) / 4.0;
		double a = chao(x0, z0);
		double b = chao(x0 + 4, z0);
		double c = chao(x0, z0 + 4);
		double d = chao(x0 + 4, z0 + 4);
		return (int) Math.round((a + (b - a) * fx) * (1 - fz) + (c + (d - c) * fx) * fz);
	}

	/** O chão com outras oitavas e outra altura dos picos (a calibração). */
	public static int chao(int x, int z, double[][] oitavas, double picoAltura) {
		double r = 0.5 + 0.5 * ruido(x, z, 6000, 77);
		r = Math.max(0, Math.min(1, (r - 0.2) / 0.6));
		double fator = RUGOSIDADE_DE + RUGOSIDADE_A * r * r;
		double h = 0;
		for (int i = 0; i < oitavas.length; i++) {
			h += oitavas[i][1] * ruido(x, z, (int) oitavas[i][0], 1000 + i);
		}
		h *= fator;
		double q = Math.max(0, ruido(x, z, PICO, 500) - 0.3) / 0.7;
		h += picoAltura * fator * q * q;
		return 64 + (int) Math.round(h);
	}

	/** O ruído de valor: de −1 a 1, o valor sorteado nos cantos do quadrado de 'lado' blocos e a curva suave entre eles. */
	static double ruido(int x, int z, int lado, long semente) {
		int gx = Math.floorDiv(x, lado);
		int gz = Math.floorDiv(z, lado);
		double fx = (x - (double) gx * lado) / lado;
		double fz = (z - (double) gz * lado) / lado;
		double sx = fx * fx * (3 - 2 * fx);
		double sz = fz * fz * (3 - 2 * fz);
		double v00 = valor(gx, gz, semente);
		double v10 = valor(gx + 1, gz, semente);
		double v01 = valor(gx, gz + 1, semente);
		double v11 = valor(gx + 1, gz + 1, semente);
		double a = v00 + (v10 - v00) * sx;
		double b = v01 + (v11 - v01) * sx;
		return a + (b - a) * sz;
	}

	private static double valor(long gx, long gz, long semente) {
		long h = Povoados.mistura(semente ^ gx * 0x632BE59BD9B4E019L ^ gz * 0x9E3779B97F4A7C15L);
		return (h >>> 11) * 0x1.0p-53 * 2 - 1;
	}
}
