package com.devilsden.ruinas.mineradora;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.world.level.WorldGenLevel;

/**
 * A MINERADORA CONSTRUÍDA NO CHUNK (a decoração parte 3, a frente 1M; o esboço do commit de reserva da onda 1, 18/10/2026: compila e não faz nada). Um passo do
 * Estrada.place, depois da energia (o nível 7), só nas colunas do chunk. Por enquanto, nada: devolve false sem tocar no mundo.
 */
public final class ObrasDaMineradora {
	private ObrasDaMineradora() {
	}

	/** A mineradora neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		return false;
	}
}
