package com.devilsden.ruinas.estatuas;

import java.util.List;

import com.devilsden.ruinas.cidade.Predio;
import com.devilsden.ruinas.cidade.Volume;

/**
 * ONDE FICAM OS ANJOS ADORMECIDOS (as criaturas novas, 04/12/2026; a especificação 08, seção 7.2, com a correção B3 da crítica). A conta pura,
 * testada sem o jogo: a igreja (diante da fachada, num dos lados ou nos fundos, a 1,5 ou mais do eixo da porta), a praça da vila e o parque
 * da metrópole, sorteados pela {@code semente} do prédio com o sal {@code "estatua/anjo"}, sem tocar no sorteio da planta. Os cemitérios ainda
 * não existem no gerador: quando vierem, chamam o {@link EstatuasNoChunk#anjoEm}.
 * <p>
 * A BASE (o ramo {@code novo-base}) deixa a conta VAZIA: a frente do anjo ({@code novo-anjo}) a preenche e escreve o
 * {@code LugaresDosAnjosTest}.
 */
public final class LugaresDosAnjos {
	/** O sal do sorteio dos anjos (o {@code SaisDasNovasTest} confere que nenhum sal repete). */
	public static final String SAL = "estatua/anjo";

	private LugaresDosAnjos() {
	}

	/** O prédio pode ter estátua (o passo só lê o volume deste)? Falso na base. */
	public static boolean podeTer(Predio predio) {
		return false;
	}

	/** Os pontos dos anjos deste prédio (vazio na base). */
	public static List<PontoDeEstatua> pontos(Predio predio, Volume volume) {
		return List.of();
	}
}
