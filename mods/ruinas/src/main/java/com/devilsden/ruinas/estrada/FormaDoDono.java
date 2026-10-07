package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.povoado.Desenho.Dono;
import com.devilsden.ruinas.povoado.Desenho.Perna;
import com.devilsden.ruinas.povoado.Roteador;

/**
 * A JUNÇÃO do desenho da rede com a tabela de formas (M4A1a, rodada 2): o Dono de uma coluna (Desenho) vira a forma
 * global do bloco dono (FormasDoTrilho), que o Trilhos põe com Trilho.estado (a reta no TRILHO, a corda e a dobra no
 * TRILHO_NA_CURVA) ou no TRILHO_NA_PASSAGEM. Conta pura.
 *
 * ⚠ O lado da dobra NÃO é a direita ou a esquerda de quem anda (FormasDoTrilho): sai dos passos de quem chega e de quem
 * sai do vértice (Dono.rumoQueChega e rumoQueSai, os rumo32 do Roteador), por FormasDoTrilho.dobra. O ladoDaDobra do
 * Dono (+1 ou −1, o lado da meia via que sai) é outra coisa: só diz qual dos dois sentidos da direção 'dobra' sai do
 * vértice. O FormaDoDonoTest confere as 64 viradas, nos dois sentidos, pelos braços da forma.
 */
public final class FormaDoDono {
	private FormaDoDono() {
	}

	/**
	 * A forma global (FormasDoTrilho) do dono. Na dobra, o par e o lado saem dos passos de quem chega e de quem sai; se a
	 * virada não for de uma direção só (o desenho nunca dá isso: as cordas viram de 22,5 em 22,5), fica a corda (ou a
	 * reta) da direção que sai, sem desvio.
	 */
	public static int forma(Dono d) {
		if (d.dobra() < 0) {
			return FormasDoTrilho.indice(d.direcao(), d.desvio(), -1, 0);
		}
		int[] chega = Roteador.vetor(d.rumoQueChega());
		int[] sai = Roteador.vetor(d.rumoQueSai());
		if (!vizinhas(d.rumoQueChega(), d.rumoQueSai())) {
			return semDobra(d.dobra());
		}
		return FormasDoTrilho.dobra(chega[0], chega[1], sai[0], sai[1]);
	}

	/** A virada é de um passo de rumo32 (22,5° no círculo das cordas)? */
	static boolean vizinhas(int r1, int r2) {
		int a = Math.floorMod(r2 - r1, 32);
		return a == 1 || a == 31;
	}

	/** A forma da direção (0 a 15) sem desvio: a reta, ou a corda de desvio 0. */
	static int semDobra(int direcao) {
		return FormasDoTrilho.indice(direcao, 0, -1, 0);
	}

	/** É a última coluna do trilho (a ponta B: o para-choque das vias do pátio e do ramal)? */
	public static boolean ultimo(Dono d, double comprimento) {
		return Math.abs(d.estacao() - comprimento) < 1e-6;
	}

	/** O rumo do para-choque (0 a 7, de 45 em 45° a partir de +x, girando para +z): para onde a última perna anda. */
	public static int rumoDoParaChoque(Perna ultima) {
		return Math.floorMod(Math.round(ultima.rumo() / 4.0F), 8);
	}
}
