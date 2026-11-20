package com.devilsden.nucleo.client;

import java.util.Arrays;

/**
 * O DESENHO (a Alpha jogável, a R-A1, 19/11/2026; o plano da Alpha, 2.4 e 4.1, a família N): o fator da distância de desenho dos nossos
 * desenhistas de bloco, um por tipo. Hoje todos 1,0: as distâncias de sempre (os veículos 128 e os aviões 256, CarroRenderer.java:56-57; a
 * cancela 96; os fios 128 nos postes e 256 nas torres).
 * <p>
 * Um fator POR TIPO porque a tabela dos degraus (o plano, 2.4) não anda igual nos três: no Ultra, os veículos 160 (×1,25), os aviões 256
 * (×1) e os fios 256 (×2); no Mínimo, 64, 128 e 64 (×0,5). A cancela não está na tabela (fica com a G3).
 * <p>
 * <b>O contrato:</b> quem escreve é SÓ a G3 (o degrau da qualidade gráfica), pelo {@link #definir}. Quem lê são os desenhistas (o gancho da
 * R-A2: o CarroRenderer, o CancelaRenderer e o FiosRenderer), pelo {@link #distancia} ou pelo {@link #fator}. Só o cliente usa.
 */
public final class Desenho {
	/** Os desenhistas que o fator alcança. ⚠ O tipo novo vai no fim. */
	public enum Tipo {
		/** Os veículos (o CarroRenderer, menos os aviões): hoje 128 blocos. */
		VEICULO,
		/** Os aviões (o CarroRenderer): hoje 256 blocos. */
		AVIAO,
		/** Os fios (o FiosRenderer): hoje 128 nos postes e 256 nas torres. */
		FIOS,
		/** A cancela (o CancelaRenderer): hoje 96 blocos. */
		CANCELA
	}

	/** Os limites do fator (o pedido fora deles fica na beira). */
	public static final double MINIMO = 0.25;
	public static final double MAXIMO = 4.0;

	/** Um fator por tipo, do tamanho do enum (o tipo novo no fim já nasce com 1,0). */
	private static final double[] FATORES = new double[Tipo.values().length];

	static {
		Arrays.fill(FATORES, 1.0);
	}

	private Desenho() {
	}

	/** O fator do tipo (1,0 = a distância de hoje). */
	public static double fator(Tipo tipo) {
		return FATORES[tipo.ordinal()];
	}

	/** A distância do tipo para a distância de hoje {@code blocos}: blocos × o fator, arredondado. */
	public static int distancia(Tipo tipo, int blocos) {
		return (int) Math.round(blocos * fator(tipo));
	}

	/** O mesmo, em double (para a conta com a distância ao quadrado, por exemplo). */
	public static double distancia(Tipo tipo, double blocos) {
		return blocos * fator(tipo);
	}

	/** Muda o fator do tipo. Só a G3 chama (o degrau). O NaN volta a 1,0; o resto fica entre {@link #MINIMO} e {@link #MAXIMO}. */
	public static void definir(Tipo tipo, double fator) {
		FATORES[tipo.ordinal()] = Double.isNaN(fator) ? 1.0 : Math.max(MINIMO, Math.min(MAXIMO, fator));
	}
}
