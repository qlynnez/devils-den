package com.devilsden.ruinas.presidio;

import java.util.List;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.PrediosDoPresidio;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Mobiliario;
import com.devilsden.ruinas.estrada.Sinalizacao;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.presidio.PlantaDoPresidio.Chao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O PRESÍDIO FORA DA CIDADE NO CHUNK (17/10/2026; a planta é a PlantaDoPresidio), em dois passos do Estrada.place:
 * <ul>
 * <li>construir (depois das bases militares, antes das ruas: o acesso termina na beira da rodovia, e a Estrada faz o talude dela por cima):
 * o CHÃO (o núcleo em H, o acesso na rampa dele, o talude e a mistura voltando ao natural; o topo do acesso é o asfalto). O prédio do lote
 * (a cerca, a faixa, a esplanada e o presídio murado) é da Construcao, depois, pelo Rodovias.plantasPerto, como todo prédio;</li>
 * <li>pecas (no fim, depois do mobiliário: o prédio já está pronto): as peças do BLOQUEIO POLICIAL da esplanada (os cones, os cavaletes e
 * a barreira: PrediosDoPresidio.bloqueio), cada uma em cima do chão do lote, onde está livre.</li>
 * </ul>
 * Fora do alcance de algum presídio, nada: devolve false sem tocar no mundo. Os veículos são do mod Carros (NoPresidio).
 */
public final class ObrasDoPresidio {
	private ObrasDoPresidio() {
	}

	/** O chão dos presídios neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, PresidiosDoMundo mundo) {
		List<PlantaDoPresidio> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		Povoados povo = mundo.povoados();
		for (PlantaDoPresidio p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Chao c = p.chao(x, z);
					if (c != Chao.FORA) {
						fez |= coluna(level, pos, p, povo, c, x, z);
					}
				}
			}
		}
		return fez;
	}

	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoPresidio p, Povoados povo, Chao c, int x, int z) {
		int natural = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, natural);
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
			topo = Blocks.GRAVEL.defaultBlockState();
		}
		if (c == Chao.MISTURA && alvo == natural) {
			return false;
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		for (int y = natural + 1; y < alvo; y++) {
			level.setBlock(pos.set(x, y, z), aterro, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		double r = povo.dado(x, z, Presidios.R_RACHADO);
		double mancha = ObrasDaIndustria.ruido(povo, x, z, 6, Presidios.R_MANCHA);
		BlockState novo = c == Chao.ACESSO
				? (r < 0.35 ? BlocosRuinas.ASFALTO_RACHADO : mancha < 0.1 ? topo.getBlock() : BlocosRuinas.ASFALTO).defaultBlockState()
				: topo;
		level.setBlock(pos.set(x, alvo, z), novo, 2);
		if (c == Chao.MISTURA && povo.dado(x, z, Presidios.R_MATO) < 0.025) {
			BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
			if (arbusto.canSurvive(level, pos.set(x, alvo + 1, z)) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, arbusto, 2);
			}
		}
		return true;
	}

	/** As peças do bloqueio policial da esplanada dos presídios neste chunk, em cima do chão do lote; diz se pôs alguma. */
	public static boolean pecas(WorldGenLevel level, int x0, int z0, PresidiosDoMundo mundo) {
		List<PlantaDoPresidio> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDoPresidio p : perto) {
			if (!p.predio().encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
				continue;
			}
			for (Sinalizacao.Bloco b : PrediosDoPresidio.bloqueio(p.predio()).pecas()) {
				if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
					fez |= peca(level, pos, b, p.predio().piso());
				}
			}
		}
		return fez;
	}

	/** A peça no chão do lote (o piso; o entulho do estrago sai do lugar dela), só se o lugar está livre e o chão é firme. */
	private static boolean peca(WorldGenLevel level, BlockPos.MutableBlockPos pos, Sinalizacao.Bloco b, int piso) {
		BlockState chao = level.getBlockState(pos.set(b.x(), piso, b.z()));
		if (!chao.isFaceSturdy(level, pos, Direction.UP)) {
			return false;
		}
		BlockState atual = level.getBlockState(pos.set(b.x(), piso + 1, b.z()));
		boolean livre = atual.isAir() || atual.canBeReplaced() && atual.getFluidState().isEmpty() || atual.is(BlocosRuinas.ENTULHO)
				|| atual.is(BlocosRuinas.LAJE_DE_ENTULHO);
		if (!livre) {
			return false;
		}
		level.setBlock(pos, Mobiliario.estado(b), 2);
		return true;
	}
}
