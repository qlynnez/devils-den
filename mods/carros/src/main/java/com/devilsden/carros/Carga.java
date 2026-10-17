package com.devilsden.carros;

import java.util.List;

import com.devilsden.ruinas.estrada.Rodovias;

/**
 * A CARGA DOS VEÍCULOS (a atualização de variação, a frente 1V; o esboço do commit de reserva, 16/10/2026: compila e não faz nada): as
 * malas, os tambores e os pallets que o Estacionar põe no passo dos miúdos em volta dos veículos das variações, e as MANCHAS que a
 * decoração enche (o contrato do plano da variação, §8.3: chamam o LixoNasRuas ou o Mobiliar, da frente 1L, e o dev). Pela conta, o mesmo
 * jeito do Estacionar.veiculosDoChunk, que a decoração já chama. A dona pode acrescentar à API; trocar, só com o integrador.
 * <p>
 * O sorteio: o SAL, 0xCA77_0041 (reservado no plano §9.4). Por enquanto, nenhuma mancha: o manchasPerto devolve a lista vazia.
 */
public final class Carga {
	/** O sal da carga (plano §9.4). */
	public static final long SAL = 0xCA77_0041L;

	/** O que a carga espalhada é. */
	public enum Tipo {
		BAGAGEM, MUDANCA, MERCADORIA, LIXO
	}

	/** Uma mancha de carga no chão: o círculo (x, z, raio), o tipo, a semente e as células que o Carros enche ('ocupadas'). */
	public record Mancha(double x, double z, double raio, Tipo tipo, long semente, List<int[]> ocupadas) {
	}

	private Carga() {
	}

	/** As manchas cujo círculo encosta no chunk, de qualquer veículo (também do chunk vizinho); 'ocupadas': as células que o Carros enche. */
	public static List<Mancha> manchasPerto(Rodovias rodovias, int x0, int z0, QuedasNaMetropole.NoChunk metropole) {
		return List.of();
	}
}
