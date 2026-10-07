package com.devilsden.carros;

/**
 * QUE VEÍCULO aparece em cada lugar (ajuste do M4a, os veículos novos; os pesos em mil são proposta do agente,
 * do desenho de 06/10/2026): na rodovia, carros, caminhões e o ônibus rodoviário; no engarrafamento, mais
 * caminhões; na cidade, mais motos, bicicletas e o ônibus urbano; nos lotes, carros e motos (o caminhão só no
 * posto e, desde o M4A1b, na DOCA do terminal de carga: caminhões ~70% e picapes). A quantidade de veículos por lugar não muda (o dono aprovou): a moto e a bicicleta ocupam meia vaga.
 */
public final class Mistura {
	/** Onde o veículo está. */
	public enum Lugar {
		RODOVIA, FILA, AVENIDA, RUA_METROPOLE, RUA_VILA, VAGA, BOMBA,
		/** O pátio de manobra do armazém e o pátio de carga do terminal (M4A1b): caminhões ~70% e picapes. */
		DOCA
	}

	/** Os pesos (em mil) de cada tipo, na ordem do TipoDeCarro, por lugar (as colunas somam 1000). */
	private static final int[][] PESOS = {
		// RODOVIA, FILA, AVENIDA, RUA da metrópole, RUA da vila, VAGA, BOMBA, DOCA (M4A1b)
		{205, 190, 282, 323, 279, 330, 265, 10}, // HATCH
		{200, 190, 269, 230, 160, 290, 220, 0}, // SEDA
		{110, 90, 50, 60, 120, 80, 110, 150}, // PICAPE
		{70, 60, 60, 60, 50, 60, 60, 60}, // VAN
		{100, 90, 60, 60, 80, 90, 100, 70}, // PICAPE_DUPLA
		{12, 12, 15, 15, 10, 0, 0, 0}, // POLICIA
		{6, 6, 8, 8, 5, 0, 0, 0}, // AMBULANCIA
		{30, 40, 60, 15, 8, 0, 0, 0}, // ONIBUS
		{90, 120, 30, 20, 15, 0, 45, 300}, // CAMINHAO_BAU
		{30, 40, 5, 2, 2, 0, 0, 80}, // CAMINHAO_TANQUE
		{60, 70, 10, 15, 40, 0, 50, 200}, // CAMINHAO_ABERTO
		{25, 30, 8, 5, 10, 0, 0, 120}, // BASCULANTE
		{2, 2, 3, 2, 1, 0, 0, 0}, // BOMBEIRO
		{50, 60, 120, 140, 150, 150, 150, 10}, // MOTO
		{10, 0, 20, 45, 70, 0, 0, 0}, // BICICLETA
	};

	private Mistura() {
	}

	/**
	 * O peso do tipo no lugar (em mil). Os tipos dos trilhos e do pátio (M4A1b: Categoria.daRua) não aparecem na rua: peso 0
	 * (⚑ e a tabela, que só tem as linhas dos de rua, não é lida com o ordinal deles: o tipo novo no fim do enum dava
	 * ArrayIndexOutOfBounds; a crítica do M4A1, 2.8).
	 */
	public static int peso(TipoDeCarro t, Lugar l) {
		if (!t.categoria.daRua()) {
			return 0;
		}
		return PESOS[t.ordinal()][l.ordinal()];
	}

	/** O tipo sorteado pelos pesos do lugar (u de 0 a 1: um sorteio só). */
	public static TipoDeCarro sortear(Lugar l, double u) {
		int total = 0;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			total += peso(t, l);
		}
		double alvo = u * total;
		for (TipoDeCarro t : TipoDeCarro.values()) {
			alvo -= peso(t, l);
			if (alvo < 0) {
				return t;
			}
		}
		return TipoDeCarro.HATCH;
	}
}
