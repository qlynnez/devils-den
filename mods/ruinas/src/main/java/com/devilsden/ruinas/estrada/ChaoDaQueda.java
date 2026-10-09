package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Marca;
import com.devilsden.ruinas.estrada.QuedasDoMundo.Queda;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O CHÃO DAS QUEDAS DE AVIÃO FORA DOS AEROPORTOS (M4A2f, 09/10/2026; o estudo da destruição, 6.1; QuedasDoMundo), um passo do
 * Estrada.place logo depois do ChaoDoAeroporto.aplainar, só nas colunas do próprio chunk:
 * - no NÚCLEO da queda, o chão na SUPERFÍCIE PLANEJADA (o chão cru suavizado: QuedasDoMundo.Queda.alvoLiso; desde 09/10/2026, a regra
 *   dos assentos: o campo de destroços segue o chão, e só o ASSENTO do destroço principal fica plano, com a volta smoothstep; desde a
 *   segunda medida do jogo do mesmo dia, o CAMPO a até QuedasDoMundo.TETO_DO_CAMPO do chão cru de cada coluna: os cantos das células
 *   do chunk, e às vezes uma coluna, são medidos na primeira vez e ficam guardados na queda): o aterro do bioma até ela, o corte com o
 *   "derrubar" das árvores (Estrada.limparAcima), o que o gerador cavou tapado; o topo fica o bloco que já era o do chão;
 * - na BORDA (12 blocos), a volta ao chão de antes (smoothstep, da superfície planejada com o teto), também sem as árvores;
 * - por cima, a MARCA: o sulco (o ar até o fundo e a terra revirada do bioma no fundo; a terra jogada dos lados, um bloco do chão do
 *   bioma em cima), o buraco do nariz cravado (o fundo plano) e as craterinhas da cauda (o fundo revirado, a terra jogada em volta) e o CHÃO
 *   QUEIMADO no círculo do fogo (BlocosDoAeroporto.CHAO_QUEIMADO: o mesmo bloco do acidente do aeroporto; também o fundo e a terra
 *   jogada dentro dele).
 * O que fica no chão (as seções, as peças, os miúdos) é do mod Carros, no gancho DEPOIS: ele lê o topo de cada coluna do núcleo pela
 * mesma conta (QuedasDoMundo.Queda.topo). O chão do mundo é lido antes do primeiro bloco posto na coluna.
 */
public final class ChaoDaQueda {
	private ChaoDaQueda() {
	}

	/** O chão das quedas neste chunk; diz se mexeu em algo. */
	public static boolean aplainar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Queda> perto = rodovias.quedas().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Queda q : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					if (!q.noChao(x, z)) {
						continue;
					}
					fez |= coluna(level, pos, q, x, z);
				}
			}
		}
		return fez;
	}

	/** Uma coluna do chão da queda (o núcleo ou a borda). */
	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Queda q, int x, int z) {
		// o chão real (vê as crateras e as ravinas do gerador), lido antes do primeiro bloco posto na coluna
		int chao = Estrada.chao(level, pos, x, z);
		int alvo = q.alvo(x, z, chao);
		Marca marca = q.marca(x, z);
		Piso piso = Piso.de(level.getBiome(pos.set(x, alvo, z)));
		BlockState topo = level.getBlockState(pos.set(x, chao, z));
		if (!level.getFluidState(pos.set(x, chao + 1, z)).isEmpty() || topo.isAir()) {
			topo = piso.acostamento.defaultBlockState();
		}
		if (alvo > chao) {
			BlockState aterro = piso.aterro.defaultBlockState();
			for (int y = chao; y < alvo; y++) {
				level.setBlock(pos.set(x, y, z), aterro, 2);
			}
		}
		// o corte e as árvores (no núcleo e na borda: o avião derrubou o que estava de pé)
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		boolean queimado = marca != null && marca.fuligem();
		BlockState revirada = (queimado ? BlocosDoAeroporto.CHAO_QUEIMADO : piso.acostamento).defaultBlockState();
		level.setBlock(pos.set(x, alvo, z), queimado ? BlocosDoAeroporto.CHAO_QUEIMADO.defaultBlockState() : topo, 2);
		if (marca == null || marca.delta() == 0) {
			return true;
		}
		if (marca.delta() > 0) {
			// a terra jogada: um bloco do chão do bioma em cima (o lugar está livre: o limparAcima acabou de passar)
			if (level.getBlockState(pos.set(x, alvo + 1, z)).canBeReplaced()) {
				level.setBlock(pos, revirada, 2);
			}
			return true;
		}
		// o fundo (do sulco, do buraco, da craterinha): o ar até o topo planejado e a terra revirada no fundo
		for (int y = alvo + marca.delta() + 1; y <= alvo; y++) {
			level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(x, alvo + marca.delta(), z), revirada, 2);
		return true;
	}
}
