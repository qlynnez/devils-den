package com.devilsden.ruinas.estatuas;

import java.util.List;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * ONDE FICAM AS GÁRGULAS (as criaturas novas, 04/12/2026; a especificação 08, seção 7.2, com a correção B3 da crítica). A conta pura, testada
 * sem o jogo: os pontos de um prédio pelo tipo, pelo estado (o telhado de pé) e pelo {@link Volume} (o do {@code rodovias.volume(p,
 * planta.explosoes())}), sorteados pela {@code semente} do prédio com o sal {@code "estatua/gargula"}, sem tocar no sorteio da planta.
 * <p>
 * A BASE (o ramo {@code novo-base}) deixa a conta VAZIA: a frente da gárgula ({@code novo-gargula}) a preenche (as chances por tipo, a borda
 * do telhado, o meio da borda e o degrau da torre, o giro para fora) e escreve o {@code PoleirosDasGargulasTest}.
 */
public final class PoleirosDasGargulas {
	/** O sal do sorteio das gárgulas (o {@code SaisDasNovasTest} confere que nenhum sal repete). */
	public static final String SAL = "estatua/gargula";

	private PoleirosDasGargulas() {
	}

	/** O prédio pode ter estátua (o passo só lê o volume deste)? Falso na base. */
	public static boolean podeTer(Predio predio) {
		return false;
	}

	/** Os pontos das gárgulas deste prédio (vazio na base). */
	public static List<PontoDeEstatua> pontos(Predio predio, Volume volume) {
		return List.of();
	}
}
