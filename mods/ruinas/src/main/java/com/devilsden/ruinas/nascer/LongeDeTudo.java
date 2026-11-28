package com.devilsden.ruinas.nascer;

import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.povoado.Ferrovias;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Posicao;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

/**
 * O "MEIO DO NADA" DO HARDCORE (a frente J1, 26/11/2026; o padrão do integrador, das propostas do escopo, G1): um ponto do anel do
 * Hardcore só serve longe de tudo, pela conta (sem gerar chunk). É recusado:
 * <ul>
 * <li>na região do vulcão (o proibido dos povoados);</li>
 * <li>a menos de DAS_CIDADES (1.000) da borda de uma vila ou metrópole;</li>
 * <li>a menos de DAS_RUINAS (200) da borda de uma ruína (as 3 × 3 células de ruína em volta, sem raio fixo);</li>
 * <li>a menos de DAS_VIAS (300) de uma rodovia (as da rede, os acessos dos aeroportos e as ruas de quem estiver perto: o
 * Rodovias.trechosPerto, a lista da Estrada) ou de um trilho (o Ferrovias.trilhosPerto);</li>
 * <li>a menos de DOS_SITIOS (200) de outro sítio: as plantas de perto (os aeroportos, os terminais, as estações, as pistas de terra, os
 * presídios, os postos de beira de estrada, as ruínas), as quedas de avião do ermo e as reservas do terreno (o TerrenoReservado da Terra:
 * as indústrias, as bases militares, os presídios, os aterros, as subestações, as torres das linhas, os helicópteros e as minas).</li>
 * </ul>
 * Lê o mapa SEMPRE pelo Rodovias do mundo (o comum-jogabilidade, item 6): o mundo da J2 entra sozinho.
 */
public final class LongeDeTudo {
	public static final int DAS_CIDADES = 1000;
	public static final int DAS_RUINAS = 200;
	public static final int DAS_VIAS = 300;
	public static final int DOS_SITIOS = 200;
	/** A folga que o plantasPerto já soma ao retângulo (as plantas com algo a até 40 blocos dele). */
	private static final int FOLGA_DAS_PLANTAS = 40;

	/** As reservas do terreno fora da conta das Ruínas (no jogo, o TerrenoReservado; nos testes, nenhuma). */
	@FunctionalInterface
	public interface Reservas {
		boolean encosta(int x0, int z0, int x1, int z1);

		Reservas NENHUMA = (x0, z0, x1, z1) -> false;
	}

	private LongeDeTudo() {
	}

	/** O motivo da recusa do ponto (x, z), ou null: ele está longe de tudo. Da conta mais barata para a mais cara. */
	public static String recusa(Rodovias rodovias, Reservas reservas, int x, int z) {
		Povoados povoados = rodovias.povoados();
		if (povoados.proibido(x, z)) {
			return "o vulcão";
		}
		// as vilas e as metrópoles: as 3 × 3 células de vila em volta cobrem 2.048 de cada lado, no mínimo, ou seja, a borda de qualquer
		// cidade de raio até 1.048 (hoje 520; ~590 com os 30% na área da J2): pelo centro, sem raio fixo
		for (Povoado no : povoados.nosPerto(x, z, 1)) {
			if (no.distancia(x, z) - no.raio() < DAS_CIDADES) {
				return no.tipo() == Povoados.Tipo.METROPOLE ? "a metrópole" : "a vila";
			}
		}
		// as ruínas: as 3 × 3 células de ruína em volta do ponto (640 de cada lado, no mínimo), SEM RAIO FIXO (a revisão independente da J1,
		// 28/11/2026). O alcance de antes (200 + 34, o maior raio de hoje) já era seguro pela margem do sorteio (o centro da ruína fica a
		// raio + 40 da borda da célula dela: a ruína de uma célula de fora tinha a borda a mais de 274 do ponto, mesmo com o raio 39 da J2),
		// mas dependia do raio e dessa margem. Assim vale para qualquer raio de ruína até 440: pelo centro, nunca pelo raio (o item 6 do
		// comum-jogabilidade)
		int cx0 = Math.floorDiv(x, Povoados.CELULA_RUINA);
		int cz0 = Math.floorDiv(z, Povoados.CELULA_RUINA);
		for (int cx = cx0 - 1; cx <= cx0 + 1; cx++) {
			for (int cz = cz0 - 1; cz <= cz0 + 1; cz++) {
				Povoado r = povoados.ruinaDaCelula(cx, cz);
				if (r != null && r.distancia(x, z) - r.raio() < DAS_RUINAS) {
					return "a ruína";
				}
			}
		}
		for (Trecho t : rodovias.trechosPerto(x - DAS_VIAS, z - DAS_VIAS, x + DAS_VIAS, z + DAS_VIAS)) {
			if (distancia(t, x, z) < DAS_VIAS) {
				return t.rua() ? "a rua" : "a rodovia";
			}
		}
		for (Ferrovias.Trilho t : rodovias.ferrovias().trilhosPerto(x - DAS_VIAS, z - DAS_VIAS, x + DAS_VIAS, z + DAS_VIAS, 0)) {
			if (distancia(t.trecho(), x, z) < DAS_VIAS) {
				return "o trilho";
			}
		}
		int s = DOS_SITIOS - FOLGA_DAS_PLANTAS;
		if (!rodovias.plantasPerto(x - s, z - s, x + s, z + s).isEmpty()) {
			return "um sítio (as plantas)";
		}
		if (!rodovias.quedas().perto(x - DOS_SITIOS, z - DOS_SITIOS, x + DOS_SITIOS, z + DOS_SITIOS, 0).isEmpty()) {
			return "a queda de avião";
		}
		if (reservas.encosta(x - DOS_SITIOS, z - DOS_SITIOS, x + DOS_SITIOS, z + DOS_SITIOS)) {
			return "um sítio (a reserva do terreno)";
		}
		return null;
	}

	/** A distância de (x, z) até a curva do trecho (depois das pontas, até a ponta). */
	public static double distancia(Trecho t, int x, int z) {
		Posicao p = Povoados.posicao(t, x + 0.5, z + 0.5);
		return p == null ? Double.MAX_VALUE : Math.abs(p.lado());
	}
}
