package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Trecho;
import com.devilsden.ruinas.povoado.Povoados.Via;

/**
 * O que a Estrada faz de uma coluna (x, z), pela conta: o trecho que fica com ela (o de menor |lado|; no
 * empate, o primeiro da lista, como na Estrada), a estação, o lado e a FAIXA (canteiro, pista, calçada ou
 * fora). Conta pura, sem nada do Minecraft: o mobiliário das ruas (Sinalizacao) pergunta aqui onde fica
 * a calçada e a pista sem ler o mundo, e a Estrada usa o mesmo 'faixa' para as duas nunca divergirem.
 *
 * Perto de uma esquina bastam as ruas que chegam nela, na ordem da planta (as paralelas ficam a um
 * quarteirão, 32 blocos ou mais). A rodovia não entra: o mobiliário fica longe dela.
 */
public record Leito(Trecho rua, double estacao, double lado, Faixa faixa) {
	/** A parte da via: o canteiro central (só a avenida), a pista, a calçada (o acostamento, na rodovia) ou fora dela (o talude). */
	public enum Faixa { CANTEIRO, PISTA, CALCADA, FORA }

	/** Abaixo disto (o ruído 14 da coluna), a calçada da rua perdeu a placa de cima: fica o chão (SEM_CALCADA) ou a base. */
	public static final double SEM_LAJE = 0.2;
	/** Abaixo disto, a calçada sumiu: fica a cobertura do bioma. */
	public static final double SEM_CALCADA = 0.12;

	/**
	 * O topo da calçada da rua na coluna (x, z), onde o greide é 'altura' (a mesma regra da Estrada.calcada): com a
	 * placa de cima, meio bloco acima da pista (a laje; no meio bloco, a calçada inteira); sem ela, o bloco de baixo.
	 * Os carros encostam a roda no meio-fio, e a moto da calçada se apoia nela.
	 */
	public static double topoDaCalcada(Desgaste d, int x, int z, double altura) {
		int h = (int) Math.floor(altura);
		if (d.ruido(x, z, 2.0, 14) < SEM_LAJE) {
			return h + 1;
		}
		return altura - h >= 0.5 ? h + 2 : h + 1.5;
	}

	/** O topo do canteiro da avenida (a mesma regra da Estrada.canteiro, sem as árvores). */
	public static double topoDoCanteiro(double altura) {
		int h = (int) Math.floor(altura);
		return altura - h >= 0.5 ? h + 2 : h + 1.5;
	}

	/**
	 * A árvore morta do canteiro na coluna da estação e do lado dados, pela conta (a regra do Estrada.canteiro, sem o mundo; desde o M4A2h-c,
	 * 10/10/2026): a altura do tronco (2 a 5), ou 0 (a coluna não tem árvore: fora do meio do canteiro, entre as árvores, ou a que caiu ou
	 * foi cortada).
	 */
	public static int arvoreDoCanteiro(Trecho t, double estacao, double lado, Desgaste d) {
		long k = (long) Math.floor(estacao / Estrada.ESPACO_ARVORE);
		double noTrecho = estacao - k * Estrada.ESPACO_ARVORE;
		boolean arvore = Math.abs(lado) < 0.5 && noTrecho >= Estrada.ESPACO_ARVORE / 2 && noTrecho < Estrada.ESPACO_ARVORE / 2 + 1
				&& d.dado(t.semente(), k, 42) < 0.7;
		return arvore ? 2 + (int) (d.dado(t.semente(), k, 43) * 4) : 0;
	}

	/**
	 * A coluna da via vira PONTE (o tabuleiro de concreto com os pilares, sem aterro)? O asfalto em h e o chão firme em 'chao' a mais de
	 * Estrada.VAO_DA_PONTE de vão; até isso, aterro (a regra de limiar do Estrada.construir, desde o M4A2h-c, 10/10/2026). Quem cava perto da
	 * rua cava depois dela (a queda: ObrasDaQueda); o ObrasDaQuedaTest confere com esta mesma conta.
	 */
	public static boolean ponte(int h, int chao) {
		return h - chao - 1 > Estrada.VAO_DA_PONTE;
	}

	/**
	 * A faixa da via a 'a' blocos do meio dela (a = |lado|). A mesma regra da Estrada.construir. Na FERROVIA (M4A1a),
	 * que a Estrada não constrói, a PISTA é o lastro e a CALCADA a berma: nenhum carro nem mobiliário pergunta por ela.
	 */
	public static Faixa faixa(Via via, double a) {
		if (a >= via.borda) {
			return Faixa.FORA;
		}
		if (via == Via.AVENIDA && a < Estrada.CANTEIRO) {
			return Faixa.CANTEIRO;
		}
		return a < via.meiaPista ? Faixa.PISTA : Faixa.CALCADA;
	}

	/**
	 * A coluna (x, z) entre as 'ruas' dadas: a que fica com ela (menor |lado|; no empate, a primeira da
	 * lista), ou null se nenhuma chega até ali (BORDA + TALUDE, como a Estrada).
	 */
	public static Leito em(List<Trecho> ruas, int x, int z) {
		Leito melhor = null;
		for (Trecho t : ruas) {
			Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
			if (p == null || Math.abs(p.lado()) >= t.via().borda + Estrada.TALUDE) {
				continue;
			}
			if (melhor == null || Math.abs(p.lado()) < Math.abs(melhor.lado())) {
				melhor = new Leito(t, p.estacao(), p.lado(), faixa(t.via(), Math.abs(p.lado())));
			}
		}
		return melhor;
	}
}
