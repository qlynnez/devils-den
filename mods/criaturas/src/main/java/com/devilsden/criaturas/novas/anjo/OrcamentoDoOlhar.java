package com.devilsden.criaturas.novas.anjo;

import java.util.Locale;

import com.devilsden.criaturas.DevilsDenCriaturas;

/**
 * O ORÇAMENTO E O RELÓGIO DO OLHAR DOS ANJOS (as criaturas novas, 04/12/2026; a especificação 08, seções 4.3 e 10). No máximo
 * {@link ParametrosDoAnjo#RAIOS_POR_TIQUE} raios por tique (todos os anjos juntos): o anjo que pede raio com o orçamento esgotado conta como
 * olhado (na dúvida, congela). O relógio soma o tempo da conta do olhar em cada tique e vai ao log a cada 60 s:
 * {@code [anjos] o olhar: média X ms, pior Y ms em 1200 tiques; N acordados com alvo; R raios por tique (pior)}.
 * <p>
 * Só o servidor (a thread dele) chama daqui; nada roda no construtor nem no salvar (o risco 11.1).
 */
public final class OrcamentoDoOlhar {
	/** O orçamento de um tique (a conta pura: o {@code OlharSobreOAnjoTest} o esgota). */
	public static final class Tique {
		private final int teto;
		private int gastos;

		public Tique(int teto) {
			this.teto = teto;
		}

		/** Gasta 1 raio; falso se o orçamento já acabou. */
		public boolean gastar() {
			if (this.gastos >= this.teto) {
				return false;
			}
			this.gastos++;
			return true;
		}

		public int gastos() {
			return this.gastos;
		}
	}

	private static long tique = Long.MIN_VALUE;
	private static Tique atual = new Tique(ParametrosDoAnjo.RAIOS_POR_TIQUE);
	private static long nanosDoTique;
	private static int comAlvoNoTique;
	// a janela do relógio
	private static int tiquesNaJanela;
	private static long nanosNaJanela;
	private static long piorNanos;
	private static int piorRaios;
	private static int piorComAlvo;
	private static String ultimoRelatorio = "o olhar dos anjos: nenhuma janela fechada ainda (nenhum anjo acordado com alvo)";

	private OrcamentoDoOlhar() {
	}

	/** O orçamento deste tique (o 1º pedido de um tique novo fecha o tique de antes no relógio). */
	public static Tique doTique(long gameTime) {
		virar(gameTime);
		return atual;
	}

	/** Soma o tempo da conta de um anjo neste tique (e conta o anjo acordado com alvo). */
	public static void somar(long gameTime, long nanos) {
		virar(gameTime);
		nanosDoTique += nanos;
		comAlvoNoTique++;
	}

	private static void virar(long gameTime) {
		if (gameTime == tique) {
			return;
		}
		if (tique != Long.MIN_VALUE && comAlvoNoTique > 0) {
			tiquesNaJanela++;
			nanosNaJanela += nanosDoTique;
			piorNanos = Math.max(piorNanos, nanosDoTique);
			piorRaios = Math.max(piorRaios, atual.gastos());
			piorComAlvo = Math.max(piorComAlvo, comAlvoNoTique);
			if (tiquesNaJanela >= ParametrosDoAnjo.RELOGIO_A_CADA) {
				ultimoRelatorio = String.format(Locale.ROOT,
						"o olhar: média %.4f ms, pior %.4f ms em %d tiques; %d acordados com alvo; %d raios por tique (pior)",
						nanosNaJanela / 1e6 / tiquesNaJanela, piorNanos / 1e6, tiquesNaJanela, piorComAlvo, piorRaios);
				DevilsDenCriaturas.LOGGER.info("[anjos] {}", ultimoRelatorio);
				tiquesNaJanela = 0;
				nanosNaJanela = 0L;
				piorNanos = 0L;
				piorRaios = 0;
				piorComAlvo = 0;
			}
		}
		tique = gameTime;
		atual = new Tique(ParametrosDoAnjo.RAIOS_POR_TIQUE);
		nanosDoTique = 0L;
		comAlvoNoTique = 0;
	}

	/** O relatório do {@code /dd novas olhar}: a última janela fechada e a de agora. */
	public static String relatorio() {
		String agora = tiquesNaJanela == 0 ? "a janela de agora vazia"
				: String.format(Locale.ROOT, "a janela de agora: média %.4f ms, pior %.4f ms em %d tiques; %d com alvo; %d raios (pior)",
						nanosNaJanela / 1e6 / tiquesNaJanela, piorNanos / 1e6, tiquesNaJanela, piorComAlvo, piorRaios);
		return "[anjos] " + ultimoRelatorio + "; " + agora + "; o teto: " + ParametrosDoAnjo.RAIOS_POR_TIQUE + " raios por tique";
	}
}
