package com.devilsden.criaturas.noite;

/**
 * A JANELA DA NOITE, por faixa do relógio (a Alpha jogável; o plano da Alpha, 2.1 "O diretor da noite"): conta pura, sem o mundo.
 * <p>
 * O relógio é o {@code dayTime} do mundo módulo 24.000, NUNCA o {@code isNight()} (verdadeiro o dia todo na trovoada). A janela é uma
 * FAIXA, não um evento: qualquer relógio fora de [12.600, 23.459], por qualquer caminho (o {@code /time set day}, outro mod, o
 * {@code /time add}), quer dizer "nenhuma criatura agora", e o diretor recolhe na hora. Os números são PROPOSTA (o plano, a tabela dos
 * números):
 * <ul>
 * <li>a revelação do crepúsculo, de 12.600 a 13.200 (a única exceção ao "nada antes de 13.000"; a V5 encena a 1ª noite nela);</li>
 * <li>as caçadas, de 13.000 a 22.500 (só nelas o diretor põe criatura);</li>
 * <li>o fim da noite, de 23.000 a 23.459: todas cavam (a saída teatral) e nada nasce.</li>
 * </ul>
 * A noite inteira cabe num mesmo dia do relógio (23.459 &lt; 24.000): o número da noite é o do dia ({@link #noite(long)}).
 */
public final class JanelaDaNoite {
	public static final int DIA = 24_000;
	public static final int REVELACAO_INICIO = 12_600;
	public static final int REVELACAO_FIM = 13_200;
	public static final int CACADAS_INICIO = 13_000;
	public static final int CACADAS_FIM = 22_500;
	public static final int CAVAR_INICIO = 23_000;
	public static final int FIM = 23_459;

	/** O momento da noite, pelo relógio. */
	public enum Momento {
		/** fora da faixa: nenhuma criatura (recolhe na hora) */
		DIA,
		/** de 12.600 a 12.999: só a revelação */
		REVELACAO,
		/** de 13.000 a 22.500: as caçadas (de 13.000 a 13.200 a revelação ainda vale) */
		CACADAS,
		/** de 22.501 a 22.999: nada nasce, as que estão seguem */
		MADRUGADA,
		/** de 23.000 a 23.459: todas cavam */
		CAVAR
	}

	private JanelaDaNoite() {
	}

	/** O relógio do dia, de 0 a 23.999 (o {@code dayTime} pode passar de 24.000 e, por comando, ficar negativo). */
	public static int relogio(long dayTime) {
		return (int) Math.floorMod(dayTime, (long) DIA);
	}

	/** O número da noite (o dia do relógio): o mesmo da revelação até o fim da noite. */
	public static long noite(long dayTime) {
		return Math.floorDiv(dayTime, (long) DIA);
	}

	public static Momento momento(long dayTime) {
		int r = relogio(dayTime);
		if (r < REVELACAO_INICIO || r > FIM) {
			return Momento.DIA;
		}
		if (r < CACADAS_INICIO) {
			return Momento.REVELACAO;
		}
		if (r <= CACADAS_FIM) {
			return Momento.CACADAS;
		}
		if (r < CAVAR_INICIO) {
			return Momento.MADRUGADA;
		}
		return Momento.CAVAR;
	}

	/** Pode haver criatura agora? Fora da faixa [12.600, 23.459], não: recolhe na hora. */
	public static boolean podeHaver(long dayTime) {
		return momento(dayTime) != Momento.DIA;
	}

	/** O tempo da revelação (de 12.600 a 13.200). */
	public static boolean revelacao(long dayTime) {
		int r = relogio(dayTime);
		return r >= REVELACAO_INICIO && r <= REVELACAO_FIM;
	}

	/** O tempo das caçadas (de 13.000 a 22.500): só nele o diretor põe criatura. */
	public static boolean cacadas(long dayTime) {
		return momento(dayTime) == Momento.CACADAS;
	}

	/** O fim da noite (de 23.000 a 23.459): todas cavam. */
	public static boolean cavar(long dayTime) {
		return momento(dayTime) == Momento.CAVAR;
	}
}
