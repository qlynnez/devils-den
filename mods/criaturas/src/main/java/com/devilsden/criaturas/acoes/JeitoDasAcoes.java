package com.devilsden.criaturas.acoes;

/**
 * O JEITO DE CADA CRIATURA nas ações presas à fase (a V3; o conserto da revisão independente, 21/11/2026): o lado (o espelho) e a amplitude do
 * tremor pela semente.
 * <p>
 * ESTADO DE ANTES (o comportamento que a revisão achou): as ações da fase nunca espelham e o tremor não varia.
 */
public final class JeitoDasAcoes {
	private JeitoDasAcoes() {
	}

	/** O espelho da ação presa à fase (o atordoado, o levantar). */
	public static boolean espelhoNaFase(long semente, Acao acao) {
		return false;
	}

	/** A amplitude do tremor da criatura. */
	public static float amplitudeDoTremor(long semente) {
		return 1.0F;
	}
}
