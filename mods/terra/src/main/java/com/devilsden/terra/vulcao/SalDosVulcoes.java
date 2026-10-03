package com.devilsden.terra.vulcao;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

/**
 * O "sal" dos vulcões: o número que muda com a semente do mundo e decide onde cada vulcão fica.
 *
 * Uma função de densidade não recebe a semente, só ruídos já ligados a ela. Por isso o sal sai de
 * três amostras de um ruído nosso (data/devilsden_terra/worldgen/noise/vulcao.json), longe uma da
 * outra. O relevo chega a esse ruído pelo terreno (DensidadeVulcao), e as features e o servidor
 * chegam pelo RandomState: os dois caminhos devolvem o mesmo ruído, então o mesmo sal.
 */
public final class SalDosVulcoes {
	public static final ResourceKey<NormalNoise.NoiseParameters> RUIDO = ResourceKey.create(Registries.NOISE, DevilsDenTerra.id("vulcao"));

	private SalDosVulcoes() {
	}

	public static long de(NormalNoise ruido) {
		return Vulcoes.salDeAmostras(ruido.getValue(0.5, 0.0, 0.5), ruido.getValue(10000.25, 0.0, -30000.75),
				ruido.getValue(-77777.5, 0.0, 55555.5));
	}

	public static long de(ServerLevel level) {
		return de(level.getChunkSource().randomState().getOrCreateNoise(RUIDO));
	}
}
