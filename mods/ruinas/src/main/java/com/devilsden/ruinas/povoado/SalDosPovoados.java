package com.devilsden.ruinas.povoado;

import java.util.Map;
import java.util.WeakHashMap;

import com.devilsden.terra.vulcao.SalDosVulcoes;
import com.devilsden.terra.vulcao.Vulcoes;

import net.minecraft.server.level.ServerLevel;

/**
 * Os Povoados de um mundo: a mesma fonte de semente dos vulcões (SalDosVulcoes, ver a lição
 * semente-no-terreno-vem-de-um-ruido), misturada com um número próprio para os povoados não
 * seguirem os vulcões. Nada nasce dentro das regiões vulcânicas. Um objeto por mundo, guardado
 * (o Povoados guarda as vilas já calculadas).
 */
public final class SalDosPovoados {
	private static final Map<ServerLevel, Povoados> POR_MUNDO = new WeakHashMap<>();

	private SalDosPovoados() {
	}

	public static synchronized Povoados de(ServerLevel level) {
		return POR_MUNDO.computeIfAbsent(level, mundo -> {
			long salDosVulcoes = SalDosVulcoes.de(mundo);
			return new Povoados(Povoados.mistura(salDosVulcoes ^ 0x50F0AD05_C1DADE5L),
					(x, z) -> Vulcoes.naRegiao(salDosVulcoes, x, z));
		});
	}
}
