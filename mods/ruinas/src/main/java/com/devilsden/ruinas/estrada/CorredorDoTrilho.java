package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.povoado.Ferrovias.Trilho;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;

/**
 * O CORREDOR DO TRILHO (M4A1a, rodada 2): até Trilho.folga() do eixo (a berma, o talude de 16 e 2,5 de folga: 22 na
 * linha) nada mais nasce. As plantas que põem lotes fora das cidades (PlantaDaRodovia: os postos; PlantaDaRuina: os
 * prédios e o estabelecimento solto) recusam o lote que encosta nele; as vilas e as metrópoles não mudam (o pátio fica
 * fora da cidade, e as linhas passam a raio + 40 ou mais delas). Só geometria, pelos trilhos de Ferrovias.trilhosPerto
 * (que não pede o perfil). Conta pura.
 */
public final class CorredorDoTrilho {
	/** A folga da pergunta à Ferrovias: a maior Trilho.folga() (22) e um pouco. */
	static final double PERGUNTA = 24;
	/** O lote fica a mais disto de uma reserva do terminal ou da estação (M4A1b). */
	public static final double LONGE_DA_RESERVA = 8;
	/** De quanto em quanto se confere o contorno do lote (bem menos que a folga). */
	private static final double PASSO = 2;

	private CorredorDoTrilho() {
	}

	/**
	 * O lote {x0, z0, x1, z1} (blocos, inclusivos) fica todo fora do corredor de todos os trilhos, e a mais de LONGE_DA_RESERVA
	 * das reservas do M4A1b (o terminal de carga, a estação: FonteDeTrilhos.reservado)? Sem fonte, sempre.
	 */
	public static boolean longe(int[] lote, PerfilDoTrilho.FonteDeTrilhos fonte) {
		if (fonte == null) {
			return true;
		}
		if (fonte.reservado(lote[0], lote[1], lote[2], lote[3], LONGE_DA_RESERVA)) {
			return false;
		}
		for (Trilho t : fonte.perto(lote[0], lote[1], lote[2], lote[3], PERGUNTA)) {
			if (encosta(lote, t)) {
				return false;
			}
		}
		return true;
	}

	/** O lote encosta no corredor do trilho? O contorno a cada PASSO blocos e o meio (o eixo que atravessa o lote cruza o contorno). */
	static boolean encosta(int[] lote, Trilho t) {
		double folga = t.folga();
		double x0 = lote[0];
		double z0 = lote[1];
		double x1 = lote[2] + 1;
		double z1 = lote[3] + 1;
		int[] j = Povoados.indicesPerto(t.trecho(), x0, z0, x1, z1, folga + Povoados.PASSO);
		if (j == null) {
			return false;
		}
		int nx = Math.max(1, (int) Math.ceil((x1 - x0) / PASSO));
		int nz = Math.max(1, (int) Math.ceil((z1 - z0) / PASSO));
		for (int i = 0; i <= nx; i++) {
			double x = x0 + (x1 - x0) * i / nx;
			if (perto(t, x, z0, j, folga) || perto(t, x, z1, j, folga)) {
				return true;
			}
		}
		for (int k = 0; k <= nz; k++) {
			double z = z0 + (z1 - z0) * k / nz;
			if (perto(t, x0, z, j, folga) || perto(t, x1, z, j, folga)) {
				return true;
			}
		}
		return perto(t, (x0 + x1) / 2, (z0 + z1) / 2, j, folga);
	}

	private static boolean perto(Trilho t, double x, double z, int[] j, double folga) {
		Posicao p = Povoados.posicao(t.trecho(), x, z, j[0], j[1]);
		return p != null && Math.abs(p.lado()) < folga;
	}
}
