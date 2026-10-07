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

	/** A faixa da via a 'a' blocos do meio dela (a = |lado|). A mesma regra da Estrada.construir. */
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
