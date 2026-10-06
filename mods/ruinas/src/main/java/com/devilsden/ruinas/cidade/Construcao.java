package com.devilsden.ruinas.cidade;

import java.util.List;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.cidade.Predio.Estilo;
import com.devilsden.ruinas.estrada.Desgaste;
import com.devilsden.ruinas.estrada.Estrada;
import com.devilsden.ruinas.estrada.Rodovias;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Põe os prédios das vilas e das ruínas no mundo, chunk a chunk, depois das estradas. O prédio já vem
 * desenhado inteiro, com o estrago (Arquiteto, guardado em Rodovias.volume); aqui só se escolhe o
 * bloco de cada peça (pelo estilo e pelo bioma) e se escreve a parte que cai neste chunk. Assim a
 * coluna de um chunk concorda com a do vizinho, seja qual for gerado primeiro.
 *
 * Em cada coluna do lote:
 * - a FUNDAÇÃO enche do chão até o piso (no prédio, com a base do estilo; no quintal, com o aterro
 *   do bioma). Na encosta, fica à mostra, como um muro de arrimo;
 * - acima do piso sai o morro e a árvore (com o "derrubar" das estradas);
 * - o desenho, peça por peça.
 * Fora dos lotes, em volta das explosões, o entulho espalhado no chão firme.
 */
public final class Construcao {
	private Construcao() {
	}

	/** Os blocos de cada estilo. */
	private record Materiais(BlockState parede, BlockState paredeGasta, BlockState pilar, BlockState piso, BlockState laje,
			BlockState telhado, BlockState base, BlockState faixa, Block escada) {
	}

	private static Materiais materiais(Estilo estilo) {
		BlockState concreto = BlocosRuinas.CONCRETO.defaultBlockState();
		BlockState rachado = BlocosRuinas.CONCRETO_RACHADO.defaultBlockState();
		BlockState tabuas = BlocosTerra.TABUAS_MORTAS.defaultBlockState();
		return switch (estilo) {
			case REBOCO -> new Materiais(BlocosRuinas.REBOCO.defaultBlockState(), BlocosRuinas.REBOCO_RACHADO.defaultBlockState(), concreto,
					concreto, concreto, concreto, rachado, concreto, BlocosRuinas.ESCADA_DE_CONCRETO);
			case TIJOLO -> new Materiais(BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState(), BlocosRuinas.REBOCO_RACHADO.defaultBlockState(),
					concreto, tabuas, concreto, rachado, Blocks.COBBLESTONE.defaultBlockState(), concreto, BlocosRuinas.ESCADA_DE_TABUAS_MORTAS);
			case CONCRETO -> new Materiais(concreto, rachado, concreto, concreto, concreto, rachado, rachado, rachado,
					BlocosRuinas.ESCADA_DE_CONCRETO);
			case MADEIRA -> new Materiais(tabuas, tabuas, BlocosTerra.TRONCO_MORTO.defaultBlockState(), tabuas, tabuas, tabuas,
					Blocks.COBBLESTONE.defaultBlockState(), BlocosTerra.TRONCO_MORTO.defaultBlockState(), BlocosRuinas.ESCADA_DE_TABUAS_MORTAS);
		};
	}

	/** Os prédios e o entulho deste chunk; diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<Planta> plantas = rodovias.plantasPerto(x0, z0, x0 + 15, z0 + 15);
		if (plantas.isEmpty()) {
			return false;
		}
		Desgaste desgaste = rodovias.desgaste();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (!p.encosta(x0, z0, x0 + 15, z0 + 15, 0)) {
					continue;
				}
				Volume v = rodovias.volume(p, planta.explosoes());
				// ⛑ 06/10/2026 — o esqueleto no estilo madeira saiu de tronco e tábua (rodada m3c1): a estrutura
				// é sempre de concreto, seja qual for o estilo da vila
				Materiais m = materiais(p.tipo() == Predio.Tipo.ESQUELETO ? Estilo.CONCRETO : p.estilo());
				for (int x = Math.max(x0, p.x0()); x <= Math.min(x0 + 15, p.x1()); x++) {
					for (int z = Math.max(z0, p.z0()); z <= Math.min(z0 + 15, p.z1()); z++) {
						coluna(level, pos, x, z, p, v, m);
						fez = true;
					}
				}
			}
		}
		for (Planta planta : plantas) {
			for (Explosao e : planta.explosoes()) {
				fez |= entulhoEspalhado(level, pos, x0, z0, e, plantas, desgaste);
			}
		}
		return fez;
	}

	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int z, Predio p, Volume v, Materiais m) {
		int lx = x - p.x0();
		int lz = z - p.z0();
		int piso = p.piso();
		int chao = Estrada.chao(level, pos, x, z);
		Peca embaixo = v.em(lx, 0, lz);
		BlockState enchimento = embaixo == Peca.CHAO || embaixo == Peca.NADA ? Estrada.aterroDoBioma(level, pos.set(x, piso, z)).defaultBlockState()
				: m.base;
		for (int y = chao + 1; y < piso; y++) {
			level.setBlock(pos.set(x, y, z), enchimento, 2);
		}
		Estrada.limparAcima(level, pos, x, piso + 1, z);
		BlockState chaoDoQuintal = Estrada.chaoDoBioma(level, pos.set(x, piso, z)).defaultBlockState();
		for (int ly = 0; ly < v.altura; ly++) {
			Peca peca = v.em(lx, ly, lz);
			if (peca == Peca.NADA || peca == Peca.AR) {
				continue;
			}
			level.setBlock(pos.set(x, piso + ly, z), bloco(peca, m, chaoDoQuintal), 2);
		}
	}

	/** O bloco do jogo de cada peça. */
	private static BlockState bloco(Peca peca, Materiais m, BlockState chaoDoQuintal) {
		return switch (peca) {
			case CHAO -> chaoDoQuintal;
			case PISO -> m.piso;
			case LAJE, LAJE_VIGA_X, LAJE_VIGA_Z -> m.laje;
			case TELHADO -> m.telhado;
			case PAREDE -> m.parede;
			case PAREDE_GASTA -> m.paredeGasta;
			case BASE -> m.base;
			case PILAR -> m.pilar;
			case FAIXA -> m.faixa;
			case CALCADA -> BlocosRuinas.CALCADA.defaultBlockState();
			case VIDRO_X -> painel(BlocosRuinas.VIDRO_SUJO, true);
			case VIDRO_Z -> painel(BlocosRuinas.VIDRO_SUJO, false);
			case VIDRO_QUEBRADO_X -> painel(BlocosRuinas.VIDRO_QUEBRADO, true);
			case VIDRO_QUEBRADO_Z -> painel(BlocosRuinas.VIDRO_QUEBRADO, false);
			case GRADE_X -> painel(BlocosRuinas.GRADE_ENFERRUJADA, true);
			case GRADE_Z -> painel(BlocosRuinas.GRADE_ENFERRUJADA, false);
			case VIGA_X -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.X);
			case VIGA_Y -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.Y);
			case VIGA_Z -> eixo(BlocosRuinas.VIGA_DE_METAL, Direction.Axis.Z);
			case VERGALHAO -> BlocosRuinas.VERGALHAO.defaultBlockState();
			case ESCADA_N -> escada(m.escada, Direction.NORTH);
			case ESCADA_L -> escada(m.escada, Direction.EAST);
			case ESCADA_S -> escada(m.escada, Direction.SOUTH);
			case ESCADA_O -> escada(m.escada, Direction.WEST);
			case TELHA -> BlocosRuinas.TELHA.defaultBlockState();
			case TELHA_N -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.NORTH);
			case TELHA_L -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.EAST);
			case TELHA_S -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.SOUTH);
			case TELHA_O -> escada(BlocosRuinas.ESCADA_DE_TELHA, Direction.WEST);
			case TELHA_LAJE -> BlocosRuinas.LAJE_DE_TELHA.defaultBlockState();
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case ENTULHO_LAJE -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			case CHAPA -> BlocosRuinas.CHAPA_ENFERRUJADA.defaultBlockState();
			case AR_CONDICIONADO -> BlocosRuinas.AR_CONDICIONADO.defaultBlockState();
			case CHAMINE -> BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState();
			case POSTE -> BlocosRuinas.POSTE.defaultBlockState();
			case LUMINARIA -> BlocosRuinas.LUMINARIA.defaultBlockState();
			case TRONCO -> BlocosTerra.TRONCO_MORTO.defaultBlockState();
			default -> Blocks.AIR.defaultBlockState();
		};
	}

	/** Um painel (vidro, grade) ligado ao longo da parede: em X, de leste a oeste; em Z, de norte a sul. */
	private static BlockState painel(Block bloco, boolean emX) {
		BlockState estado = bloco.defaultBlockState();
		return emX ? estado.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
				: estado.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
	}

	private static BlockState eixo(Block bloco, Direction.Axis eixo) {
		return bloco.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo);
	}

	/** A escada que sobe para o lado 'para' (o degrau alto fica desse lado). */
	private static BlockState escada(Block bloco, Direction para) {
		return bloco.defaultBlockState().setValue(StairBlock.FACING, para);
	}

	/** O entulho que a explosão espalhou no chão em volta, fora dos lotes: mais perto, mais. */
	private static boolean entulhoEspalhado(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x0, int z0, Explosao e, List<Planta> plantas,
			Desgaste desgaste) {
		double alcance = e.raio() * 1.7;
		int xa = Math.max(x0, (int) Math.floor(e.x() - alcance));
		int xb = Math.min(x0 + 15, (int) Math.ceil(e.x() + alcance));
		int za = Math.max(z0, (int) Math.floor(e.z() - alcance));
		int zb = Math.min(z0 + 15, (int) Math.ceil(e.z() + alcance));
		boolean fez = false;
		for (int x = xa; x <= xb; x++) {
			for (int z = za; z <= zb; z++) {
				double d = e.distancia(x, z);
				if (d >= alcance || dentroDeAlgum(plantas, x, z)) {
					continue;
				}
				double chance = 0.5 * Math.pow(1 - d / alcance, 2);
				double r = desgaste.dado(x * 0x632BE59BL + z, (int) e.y(), 78);
				if (r >= chance) {
					continue;
				}
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
				if (!level.getBlockState(pos.set(x, topo, z)).isFaceSturdy(level, pos, Direction.UP)) {
					continue;
				}
				level.setBlock(pos.set(x, topo + 1, z), (r < chance * 0.5 ? BlocosRuinas.ENTULHO : BlocosRuinas.LAJE_DE_ENTULHO).defaultBlockState(), 2);
				fez = true;
			}
		}
		return fez;
	}

	private static boolean dentroDeAlgum(List<Planta> plantas, int x, int z) {
		for (Planta planta : plantas) {
			for (Predio p : planta.predios()) {
				if (p.contem(x, z)) {
					return true;
				}
			}
		}
		return false;
	}
}
