package com.devilsden.ruinas.mineradora;

/**
 * ONDE FICA A MINERADORA (a decoração parte 3, a frente 1M; o esboço do commit de reserva da onda 1, 18/10/2026: compila e não faz nada). O pedido do dono (17/10/2026): as
 * mineradoras no mapa, com os veículos próprios e "a chance de aparição igual à dos terrenos sanitários". A conta pura do sítio, no molde
 * do AterrosSanitarios: só nas metrópoles, na franja, com a CHANCE calibrada no teste para a mesma fração de metrópoles do aterro
 * sanitário (~31%). O nível 7 da ordem de leitura: lê todos os sítios de antes (o aterro, a energia, as bases, os presídios, os distritos,
 * os aeroportos, as quedas, as pistas, a ferrovia), e nenhum de antes a lê. A pedreira de brita e o minério de ferro empobrecido nas
 * bancadas e nas pilhas (o dono, 18/10/2026); nenhum minério do jogo, e nada gerado solto no subsolo. o plano: docs/design/estudos/decoracao3/plano-onda1.md.
 */
public final class Mineradoras {
	/** O sal das contas da mineradora (o plano-onda1): os canais 2100 a 2114 o sítio, 2115 a 2149 a planta, os desenhos e os ruídos. */
	public static final long SAL_MINERADORA = 0x313E_7A0A_D0BA_2100L;

	private Mineradoras() {
	}
}
