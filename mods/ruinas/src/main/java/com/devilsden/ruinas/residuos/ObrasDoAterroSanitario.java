package com.devilsden.ruinas.residuos;

import java.util.List;

import com.devilsden.ruinas.BlocosDoAterroSanitario;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.ruinas.industria.Obra;
import com.devilsden.ruinas.industria.ObrasDaIndustria;
import com.devilsden.ruinas.industria.PlantaDaIndustria.Colocada;
import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario.Chao;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O ATERRO SANITÁRIO CONSTRUÍDO NO CHUNK (a atualização de variação, a frente 1L, 17/10/2026; a planta é a PlantaDoAterroSanitario), num
 * passo do Estrada.place (depois dos presídios e antes da energia: o nível 5 antes do 6; antes das ruas: o acesso termina na beira da
 * rodovia, e a Estrada faz o talude dela por cima), só nas colunas do chunk:
 * <ul>
 * <li>o CHÃO de cada coluna pela conta (o alvo da planta): o pátio, a pista de dentro e a balança em H; o MACIÇO em degraus, por dentro 2
 * de lixo compactado e 1 de terra (quem cava vê), por cima o chão do bioma (a célula fechada) com o mato seco e a canaleta de meia laje na
 * berma; a RAMPA de cascalho; a FRENTE DE TRABALHO com o lixo à mostra; as LAGOAS secas (a manta preta no talude, rasgada pelo estrago, e
 * o lodo seco no fundo); o acesso de asfalto, o talude e a mistura voltando ao natural. O que estava acima sai (o morro, a árvore inteira:
 * Estrada.limparAcima);</li>
 * <li>o que fica em cima: o ALAMBRADO (os mourões a cada 4 e o painel, com os buracos), os DRENOS de gás (o tubo, a tampa apagada, a coroa
 * de brita; o caído só com a tampa no chão), o tubo deitado da lagoa e as árvores mortas do CINTURÃO;</li>
 * <li>as OBRAS pequenas (a guarita, a cancela de tubo, a cabine da balança e a administração), giradas pela frente do sítio.</li>
 * </ul>
 * Fora do alcance de algum aterro, nada: devolve false sem tocar no mundo. Os caminhões são do mod Carros (NoAterroSanitario); os sacos da
 * frente de trabalho, da decoração.
 */
public final class ObrasDoAterroSanitario {
	private ObrasDoAterroSanitario() {
	}

	/** O aterro sanitário neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		AterrosSanitariosDoMundo mundo = AterrosSanitariosDoMundo.de(rodovias);
		List<PlantaDoAterroSanitario> perto = mundo.perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		Povoados povo = mundo.povoados();
		for (PlantaDoAterroSanitario p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Chao c = p.chao(x, z);
					if (c != Chao.FORA) {
						fez |= coluna(level, pos, p, povo, c, x, z);
					}
				}
			}
		}
		for (PlantaDoAterroSanitario p : perto) {
			for (Colocada c : p.obras()) {
				fez |= obra(level, pos, c, x0, z0);
			}
		}
		return fez;
	}

	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAterroSanitario p, Povoados povo, Chao c, int x, int z) {
		int natural = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, natural);
		BlockState topo = level.getBlockState(pos.set(x, natural, z));
		if (!level.getFluidState(pos.set(x, natural + 1, z)).isEmpty() || topo.isAir()) {
			topo = Blocks.GRAVEL.defaultBlockState();
		}
		int arvore = c == Chao.MISTURA ? p.arvore(x, z, povo) : 0;
		if (c == Chao.MISTURA && alvo == natural && arvore == 0) {
			return false;
		}
		BlockState embaixo = level.getBlockState(pos.set(x, natural - 1, z));
		BlockState aterro = embaixo.isAir() || !embaixo.getFluidState().isEmpty() ? topo : embaixo;
		boolean doLixo = c == Chao.MACICO || c == Chao.RAMPA || c == Chao.FRENTE;
		int h = p.altura();
		for (int y = natural + 1; y < alvo; y++) {
			BlockState b = doLixo && y > h && !p.camadaDeTerra(y) ? BlocosDoAterroSanitario.LIXO_COMPACTADO.defaultBlockState() : aterro;
			level.setBlock(pos.set(x, y, z), b, 2);
		}
		Estrada.limparAcima(level, pos, x, alvo + 1, z);
		double r = povo.dado(x, z, PlantaDoAterroSanitario.R_RACHADO);
		double mancha = ObrasDaIndustria.ruido(povo, x, z, 6, PlantaDoAterroSanitario.R_MANCHA);
		BlockState novo = switch (c) {
			case ACESSO, PISTA -> (r < 0.3 ? BlocosRuinas.ASFALTO_RACHADO : mancha < 0.12 ? Blocks.GRAVEL : BlocosRuinas.ASFALTO).defaultBlockState();
			case BALANCA -> BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState();
			case PATIO, CERCA -> mancha < 0.35 ? topo : (r < 0.5 ? Blocks.GRAVEL : Blocks.COARSE_DIRT).defaultBlockState();
			case RAMPA -> Blocks.GRAVEL.defaultBlockState();
			case FRENTE -> BlocosDoAterroSanitario.LIXO_COMPACTADO.defaultBlockState();
			case LAGOA -> p.lagoaEm(x, z) == 2 ? BlocosDoAterroSanitario.LODO_SECO.defaultBlockState() : aterro;
			case MACICO -> alvo > h && p.coroa(x, z) ? Blocks.GRAVEL.defaultBlockState()
					: p.canaleta(x, z) ? BlocosRuinas.LAJE_DE_CONCRETO.defaultBlockState() : topo;
			default -> topo;
		};
		level.setBlock(pos.set(x, alvo, z), novo, 2);
		// o que fica em cima da coluna
		switch (c) {
			case CERCA -> cerca(level, pos, p, povo, x, z, alvo);
			case LAGOA -> {
				// a manta preta no talude da lagoa, rasgada pelo estrago (nada líquido)
				if (p.lagoaEm(x, z) == 1 && ObrasDaIndustria.ruido(povo, x, z, 3, PlantaDoAterroSanitario.R_MANTA) >= (1 - p.sitio().estado()) * 0.35) {
					level.setBlock(pos.set(x, alvo + 1, z), BlocosDoAterroSanitario.MANTA_DE_PEAD.defaultBlockState(), 2);
				}
			}
			case MACICO, PATIO -> {
				PlantaDoAterroSanitario.Dreno dr = p.dreno(x, z);
				if (dr != null) {
					dreno(level, pos, dr, x, z, alvo);
				} else if (c == Chao.MACICO && alvo > h && !p.canaleta(x, z) && povo.dado(x, z, PlantaDoAterroSanitario.R_MATO) < 0.035) {
					BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
					if (arbusto.canSurvive(level, pos.set(x, alvo + 1, z)) && level.getBlockState(pos).isAir()) {
						level.setBlock(pos, arbusto, 2);
					}
				}
				Boolean emX = p.tuboDaLagoa(x, z);
				if (emX != null && c == Chao.PATIO) {
					level.setBlock(pos.set(x, alvo + 1, z), BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS,
							emX ? Direction.Axis.X : Direction.Axis.Z), 2);
				}
			}
			case MISTURA -> {
				for (int y = alvo + 1; y <= alvo + arvore; y++) {
					level.setBlock(pos.set(x, y, z), BlocosTerra.TRONCO_MORTO.defaultBlockState(), 2);
				}
			}
			default -> {
			}
		}
		return true;
	}

	/** O dreno de gás: o tubo de pé e a tampa apagada em cima; o caído, só a tampa no chão (o tubo quebrou rente). */
	private static void dreno(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAterroSanitario.Dreno dr, int x, int z, int alvo) {
		if (dr.caido()) {
			level.setBlock(pos.set(x, alvo + 1, z), BlocosDoAterroSanitario.TAMPA_DE_DRENO.defaultBlockState(), 2);
			return;
		}
		for (int y = alvo + 1; y <= alvo + dr.altura(); y++) {
			level.setBlock(pos.set(x, y, z), BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
		}
		level.setBlock(pos.set(x, alvo + dr.altura() + 1, z), BlocosDoAterroSanitario.TAMPA_DE_DRENO.defaultBlockState(), 2);
	}

	/** O alambrado na coluna da cerca: o mourão de 2 ou o painel de 2 (o de cima some nos rasgos), com os buracos pelo ruído. */
	private static void cerca(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAterroSanitario p, Povoados povo, int x, int z, int h) {
		int qual = p.alambrado(x, z);
		double buraco = ObrasDaIndustria.ruido(povo, x, z, 4, PlantaDoAterroSanitario.R_BURACO);
		if (qual == 0 || buraco < 0.18) {
			return;
		}
		for (int y = h + 1; y <= h + 2; y++) {
			if (qual == 1) {
				level.setBlock(pos.set(x, y, z), BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y), 2);
			} else if (buraco > 0.3 || y == h + 1) {
				level.setBlock(pos.set(x, y, z), ObrasDaIndustria.painel(BlocosRuinas.ALAMBRADO, qual == 2), 2);
			}
		}
	}

	/** A obra posta nas colunas do chunk: cada célula pelo material, girada pela frente da colocada. */
	private static boolean obra(WorldGenLevel level, BlockPos.MutableBlockPos pos, Colocada c, int x0, int z0) {
		int[] r = c.retangulo();
		boolean fez = false;
		for (int x = Math.max(x0, r[0]); x <= Math.min(x0 + 15, r[2]); x++) {
			for (int z = Math.max(z0, r[1]); z <= Math.min(z0 + 15, r[3]); z++) {
				int[] uv = c.local(x, z);
				short[] coluna = c.obra().coluna(uv[0], uv[1]);
				if (coluna == null) {
					continue;
				}
				for (int i = 0; i < coluna.length; i += 2) {
					int codigo = coluna[i + 1] & 0xFFFF;
					level.setBlock(pos.set(x, c.y0() + coluna[i], z), ObrasDaIndustria.estado(Obra.material(codigo), Obra.dir(codigo), Obra.extra(codigo), c, x, c.y0() + coluna[i], z), 2);
					fez = true;
				}
			}
		}
		return fez;
	}
}
