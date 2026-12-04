package com.devilsden.criaturas.novas.dragao;

/**
 * AS DECISÕES DO MERGULHO, em conta pura (a frente {@code novo-dragao}, 04/12/2026; a especificação 08, seções 2.4 e 2.5): quando ele
 * começa e por que termina. Testada sem o jogo ({@code VooDoDragaoTest}); as metas só leem o mundo e chamam aqui.
 */
public final class ContaDoMergulho {
	/** Por que o mergulho acabou (ou {@link #SEGUE}). */
	public enum Fim {
		/** Segue mergulhando. */
		SEGUE,
		/** O alvo entrou na luz de bloco ≥ 8, ou o dragão entrou no facho dele: corta e foge da luz (a 2.5). */
		LUZ,
		/** A caixa tocou a do alvo: a mordida ou o arranhão. */
		GOLPE,
		/** Bateu na parede ({@code horizontalCollision}). */
		PAREDE,
		/** O jogador o acertou ({@code hurtTime > 0}). */
		ACERTADO,
		/** Passou dos 6 s. */
		TEMPO
	}

	private ContaDoMergulho() {
	}

	/**
	 * O mergulho começa? Só com TUDO valendo: o alvo válido, a céu aberto (o mapa {@code MOTION_BLOCKING} da coluna dele até a altura dos
	 * olhos), a linha COLLIDER livre do dragão ao meio do corpo do alvo, e a luz que não afasta (a luz de bloco nos olhos &lt; 8 e o dragão
	 * fora do facho). Senão a âncora vai para cima do alvo e ele espera o próximo turno: dentro dos prédios e nos becos fundos ele não entra.
	 */
	public static boolean podeMergulhar(boolean alvoValido, boolean aCeuAberto, boolean linhaLivre, boolean luzAfasta) {
		return alvoValido && aCeuAberto && linhaLivre && !luzAfasta;
	}

	/** A céu aberto: o 1º y livre acima do mapa da coluna do alvo não passa da altura dos olhos dele. */
	public static boolean aCeuAberto(int topoDaColuna, double yDosOlhos) {
		return topoDaColuna <= Math.floor(yDosOlhos) + 1;
	}

	/**
	 * O mergulho termina? A ordem conta: a LUZ vem antes do golpe (o facho a 8 blocos corta antes da mordida; a correção da 2.5 e o GameTest
	 * {@code oFachoAbortaOMergulho}); depois o golpe, a parede, o acerto e o tempo.
	 */
	public static Fim fim(boolean luzAfasta, boolean tocou, boolean parede, int hurtTime, int tiques) {
		if (luzAfasta) {
			return Fim.LUZ;
		}
		if (tocou) {
			return Fim.GOLPE;
		}
		if (parede) {
			return Fim.PAREDE;
		}
		if (hurtTime > 0) {
			return Fim.ACERTADO;
		}
		if (tiques >= ParametrosDoDragao.MERGULHO_MAX) {
			return Fim.TEMPO;
		}
		return Fim.SEGUE;
	}
}
