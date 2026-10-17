package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.world.level.WorldGenLevel;

/**
 * AS LIXEIRAS E AS CAÇAMBAS NO CHUNK (a atualização de variação, a frente 1L; o esboço do commit de reserva, 16/10/2026: compila e não faz
 * nada). Um passo do Estrada.place, depois do Mobiliario (lê as reservas da Sinalizacao sem mudá-la) e antes das peças dos bloqueios: põe
 * os pontos do PontosDeColeta nas colunas do chunk. Por enquanto, nada: devolve false sem tocar no mundo.
 */
public final class ColetaNoChunk {
	private ColetaNoChunk() {
	}

	/** As lixeiras e as caçambas neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, List<Trecho> trechos) {
		return false;
	}
}
