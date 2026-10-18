package com.devilsden.decoracao;

import java.util.Map;
import java.util.Set;

import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.world.level.WorldGenLevel;

/**
 * O METRÔ NA DECORAÇÃO: o chão da plataforma, do mezanino e dos acessos, a via e as paredes de azulejo, pela base 10 das Ruínas (PlantaDoMetro.chaoEm e paredesEm) (a decoração parte 3, a frente 1F; o esboço do commit de reserva da onda 1, 18/10/2026: compila e não faz nada). A receita
 * de cada ambiente da família (a PLATAFORMA_DO_METRO, o MEZANINO_DO_METRO, o ACESSO_DO_METRO e a VIA_DO_METRO), chamada pelo Interiores.mobiliar, e a tabela da complementaridade dela (o ONDE: os ambientes
 * de cada móvel novo; o Interiores.ONDE_DA_PARTE_3 junta as das famílias). Só a 1F mexe aqui; o plano: docs/design/estudos/decoracao3/plano-onda1.md.
 */
public final class InterioresDoMetro {
	/** Os ambientes de cada móvel novo da família (o teste da 1F reprova o móvel fora da lista dele). Por enquanto, nenhum. */
	static final Map<Mobilia, Set<Ambiente>> ONDE = Map.of();

	private InterioresDoMetro() {
	}

	/** A receita do cômodo do ambiente (o Arranjo de hoje, n células). Por enquanto, nada: o cômodo fica vazio. */
	static void receita(Interiores.Arranjo a, Ambiente amb, int n) {
	}

	/** O sal do metrô na decoração (reservado no plano-onda1, a 1F). */
	static final long SAL = 0x3E70_DEC0_3000_0002L;

	/** O que é da família no chunk de canto (x0, z0), fora dos Predio (chamado pelo Mobiliar.construir); diz se pôs algo. Por enquanto, nada. */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		return false;
	}
}
