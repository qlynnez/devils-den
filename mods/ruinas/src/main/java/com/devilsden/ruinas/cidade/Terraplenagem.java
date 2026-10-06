package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O CHÃO APLAINADO da metrópole (M3c3, proposta do agente). Roda em cada chunk antes das ruas e dos
 * prédios (Estrada): cada coluna perto de uma metrópole vai para a altura que a planta dela pede
 * (PlantaDaMetropole.chaoAplainado), cortando o morro ou aterrando o buraco.
 * - No corte, sai tudo acima da altura nova (o morro, as árvores, com o "derrubar" das estradas).
 * - No aterro, o aterro do bioma enche até ela.
 * - O topo fica com o bloco que já era o do chão ali (a areia, a terra); onde havia líquido em cima,
 *   com o chão do bioma.
 * ⛑ 06/10/2026, rodada 1 (m3c3-metropoles): sem isto, a cidade ficava sobre o morro natural, com
 * montes de terra entre a calçada e os prédios e o miolo dos quarteirões em degraus.
 */
public final class Terraplenagem {
	private Terraplenagem() {
	}

	/** Aplaina as colunas deste chunk que ficam numa metrópole (ou na borda dela); diz se mexeu em algo. */
	public static boolean aplainar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDaMetropole> metropoles = rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, PlantaDaMetropole.FORA_DO_CHAO);
		if (metropoles.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDaMetropole planta : metropoles) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					int chao = Estrada.chao(level, pos, x, z);
					int alvo = planta.chaoAplainado(x, z, chao);
					if (alvo == chao) {
						continue;
					}
					BlockState topo = level.getBlockState(pos.set(x, chao, z));
					if (!level.getFluidState(pos.set(x, chao + 1, z)).isEmpty()) {
						topo = Estrada.chaoDoBioma(level, pos.set(x, alvo, z)).defaultBlockState();
					}
					if (alvo > chao) {
						BlockState aterro = Estrada.aterroDoBioma(level, pos.set(x, alvo, z)).defaultBlockState();
						for (int y = chao; y < alvo; y++) {
							level.setBlock(pos.set(x, y, z), aterro, 2);
						}
					}
					Estrada.limparAcima(level, pos, x, alvo + 1, z);
					level.setBlock(pos.set(x, alvo, z), topo, 2);
					fez = true;
				}
			}
		}
		return fez;
	}
}
