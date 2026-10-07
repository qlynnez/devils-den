package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.estrada.TerraplenagemDoTerminal.Coluna;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O CHÃO DO TERMINAL DE CARGA NO CHUNK (07/10/2026): o passo do Estrada.place logo depois do chão aplainado da metrópole e do
 * chão do aeroporto, antes das ruas, dos trilhos e dos prédios. A conta é da TerraplenagemDoTerminal (o núcleo no nível do
 * terminal, H − 1, e o talude de 45° de volta ao chão cru); aqui, só nas colunas do próprio chunk e lendo só a própria coluna:
 * - o chão de verdade (Estrada.chao: vê as crateras e as ravinas), lido antes do primeiro bloco posto na coluna;
 * - no aterro, o aterro do bioma do chão até debaixo do alvo; no corte, sai tudo acima do alvo (o morro, as árvores, com o
 *   "derrubar" das estradas);
 * - o topo: no núcleo, o chão do bioma (o do acostamento: o pátio de terra batida entre os lotes e as ruas); no talude, o talude
 *   do bioma (o da rampa da rodovia e do trilho).
 * Os lotes (Construcao), as ruas (Estrada) e os trilhos (Trilhos) vêm depois e se assentam nesse chão: o lote tem o piso em H,
 * um acima do topo do núcleo, e a rua do terminal tem o asfalto em H − 1, no lugar dele.
 */
public final class ChaoDoTerminal {
	private ChaoDoTerminal() {
	}

	/** O chão dos terminais neste chunk; 'colunas' são as das rodovias (Estrada.colunas, ou null). Diz se mexeu em algo. */
	public static boolean aplainar(WorldGenLevel level, int x0, int z0, Rodovias rodovias, Estrada.Coluna[] colunas) {
		Coluna[] plano = TerraplenagemDoTerminal.plano(rodovias, x0, z0, Trilhos.converter(colunas));
		if (plano == null) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Coluna c : plano) {
			if (c == null) {
				continue;
			}
			int x = c.x();
			int z = c.z();
			int chao = Estrada.chao(level, pos, x, z);
			int alvo = c.alvo(chao);
			if (!c.nucleo() && alvo == chao) {
				continue;
			}
			Piso piso = Piso.de(level.getBiome(pos.set(x, alvo, z)));
			if (alvo > chao) {
				BlockState aterro = piso.aterro.defaultBlockState();
				for (int y = chao + 1; y < alvo; y++) {
					level.setBlock(pos.set(x, y, z), aterro, 2);
				}
			}
			Estrada.limparAcima(level, pos, x, alvo + 1, z);
			level.setBlock(pos.set(x, alvo, z), (c.nucleo() ? piso.acostamento : piso.talude).defaultBlockState(), 2);
			fez = true;
		}
		return fez;
	}
}
