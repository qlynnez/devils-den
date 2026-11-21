package com.devilsden.criaturas.noite;

import static com.devilsden.criaturas.noite.ParametrosDaNoite.*;

/**
 * A ESCALADA da noite (a V5, pacote 1, 20/11/2026; o plano da Alpha, 2.1 "A noite como jogo", item 8, e a 1.2): as contas puras do degrau, da
 * noite pesada, da contagem, do grupo e da atração por ficar. Sem o mundo: o {@code EscaladaTest} e as 1.000 noites as conferem.
 * <p>
 * O DEGRAU é o passo da escalada do jogador (a N1 encenada, a N2, a N3...): começa em 1 e sobe uma vez por noite CONTADA; a noite em que
 * ela o pegou faz a seguinte vir um degrau abaixo (a graça; nunca abaixo de {@link ParametrosDaNoite#DEGRAU_DEPOIS_DA_MORTE_MIN}). A
 * SEQUÊNCIA é outra conta (as noites sobrevividas seguidas, a do título): a morte a zera.
 */
public final class Escalada {
	private Escalada() {
	}

	/** O degrau desta noite: o do jogador, um à frente no Difícil e mais a atração por ficar (0 a 2). */
	public static int degrauDaNoite(int degrauDoJogador, int dificuldade, int ficou) {
		int d = Math.max(1, degrauDoJogador) + (dificuldade == DIFICIL ? DIFICIL_DEGRAUS : 0) + Math.max(0, Math.min(ATRACAO_TETO, ficou));
		return Math.min(DEGRAU_MAX, d);
	}

	/**
	 * O degrau do jogador para a noite seguinte. Pego (ela o alcançou de noite): um abaixo, nunca abaixo do mínimo. Contada (≥ 90% presente,
	 * em sobrevivência, sem o Pacífico e sem comando de tempo): +1. Senão, fica.
	 */
	public static int proximoDegrau(int degrau, boolean contada, boolean pego) {
		if (pego) {
			return Math.max(DEGRAU_DEPOIS_DA_MORTE_MIN, degrau - 1);
		}
		return contada ? Math.min(DEGRAU_MAX, degrau + 1) : degrau;
	}

	/** A noite contou? Presente em ≥ 90% da noite (12.600 a 23.459), em sobrevivência, sem o Pacífico e sem comando de tempo. */
	public static boolean contou(int tiquesPresente, boolean pacifico, boolean salto) {
		return !pacifico && !salto && tiquesPresente >= Math.ceil(PRESENCA_MINIMA * TIQUES_DA_NOITE);
	}

	/**
	 * A noite pesada agora? Só com o degrau da noite ≥ 4, quando a vez marcada chegou (em noites contadas) e nunca seguida da anterior.
	 *
	 * @param noitesContadas as noites contadas do jogador até esta
	 * @param proximaPesada  a vez marcada (as noites contadas), ou −1 se ainda não marcada
	 * @param ultimaPesada   as noites contadas na última pesada (ou muito negativo)
	 */
	public static boolean pesada(int degrauDaNoite, int noitesContadas, int proximaPesada, int ultimaPesada) {
		return degrauDaNoite >= PESADA_DESDE && proximaPesada >= 0 && noitesContadas >= proximaPesada && noitesContadas - ultimaPesada > 1;
	}

	/** A 1ª vez marcada, ao chegar à N4: de 0 a 4 noites contadas depois desta. */
	public static int primeiraPesada(int noitesContadas, Sorte sorte) {
		return noitesContadas + sorte.entre(0, PESADA_PRIMEIRA_ATE);
	}

	/** A vez seguinte, depois de uma pesada: de 5 a 9 noites contadas depois (nunca seguidas). */
	public static int proximaPesada(int noitesContadas, Sorte sorte) {
		return noitesContadas + sorte.entre(PESADA_A_CADA_MIN, PESADA_A_CADA_MAX);
	}

	/** Quantas caçam na noite: as do degrau, +1 na noite pesada, o teto 3. */
	public static int cacadoras(int degrauDaNoite, boolean pesada) {
		Degrau d = ParametrosDaNoite.degrau(degrauDaNoite);
		if (d.cacadoras() <= 0) {
			return 0;
		}
		return Math.min(CACADORAS_TETO, d.cacadoras() + (pesada ? 1 : 0));
	}

	/**
	 * O teto de caçadoras de um grupo (os jogadores a &lt; 16 blocos uns dos outros): +1 a cada 2 jogadores sobre o maior plano do grupo, o
	 * teto 3. Um jogador sozinho: o próprio plano.
	 */
	public static int tetoDoGrupo(int maiorPlano, int jogadores) {
		int base = Math.max(1, maiorPlano);
		return Math.min(Math.max(CACADORAS_TETO, base), base + Math.max(0, jogadores) / 2);
	}

	/** A atração por ficar: +1 por noite seguida a ≤ 64 blocos da âncora, o teto 2; longe, zera. */
	public static int ficou(int ficou, boolean perto) {
		return perto ? Math.min(ATRACAO_TETO, ficou + 1) : 0;
	}

	/**
	 * O "salto no dia" (o dia da noite em que o relógio pulou: a noite que abre nele não conta) depois de um pulo do relógio (a reverificação,
	 * 21/11/2026, N17): o pulo que cai DENTRO da noite marca a noite de agora; o relógio que VOLTA para fora da noite esquece a marca (a noite
	 * que vem é jogada do começo, e conta: antes, depois de um /time set night e de um /time set day, toda noite 0 nascia como salto); o pulo
	 * para a frente fora da noite não mexe.
	 */
	public static long saltoNoDia(long saltoNoDia, long antes, long dt) {
		int r = JanelaDaNoite.relogio(dt);
		if (r >= NOITE_DE && r <= NOITE_ATE) {
			return JanelaDaNoite.noite(dt);
		}
		return dt < antes ? Long.MIN_VALUE : saltoNoDia;
	}

	/** A chance de caçada da noite (o Fácil × 0,7); a noite pesada sempre tem. */
	public static double chanceDeCacada(int degrauDaNoite, int dificuldade, boolean pesada) {
		if (dificuldade == PACIFICO) {
			return 0.0;
		}
		Degrau d = ParametrosDaNoite.degrau(degrauDaNoite);
		if (d.cacadoras() <= 0) {
			return 0.0;
		}
		if (pesada) {
			return 1.0;
		}
		return d.chanceDeCacada() * (dificuldade == FACIL ? FACIL_CACADAS : 1.0);
	}
}
