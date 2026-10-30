package com.devilsden.ruinas.estrada;

import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Banco;
import com.devilsden.ruinas.bloco.FaixaDePedestre;
import com.devilsden.ruinas.bloco.Luminaria;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.bloco.PosteTorto;
import com.devilsden.ruinas.cidade.PlantaDaMetropole;
import com.devilsden.ruinas.cidade.Rotatoria;
import com.devilsden.ruinas.cidade.Rotatoria.Coluna;
import com.devilsden.ruinas.cidade.Rotatoria.Faixa;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * AS OBRAS DA ROTATÓRIA no chunk (07/10/2026): escreve o plano de cada coluna da rotatória do centro da metrópole (Rotatoria,
 * a conta pura) no mundo, no passo das ruas do Estrada.place, depois do chão aplainado e no lugar da avenida (a coluna da
 * rotatória sai da lista do Estrada, e os postes dela também). Só mexe nas colunas do próprio chunk; o mundo só é lido na
 * própria coluna (o chão, para o aterro, e o bioma: o asfalto, o chão, a cobertura). O centro da ilha (a fonte, o monumento)
 * é um Predio, e a Construcao o põe depois; a placa de dê a preferência e as faixas de pedestre das bocas são do mobiliário
 * (Sinalizacao, Mobiliario). Nada de água: nenhum material vira líquido ([[agua-nao-gerada]]). Os postes de luz saem com as
 * juntas dos postes da rua (Rotatoria.poste, pelo PostesDeLuz.pecas: o cotovelo, a ponta com a luminária pendurada, o toco
 * com as lascas e o caído no chão; as juntas em toda parte, 07/10/2026).
 */
public final class ObrasDaRotatoria {
	private ObrasDaRotatoria() {
	}

	/**
	 * As colunas da rotatória neste chunk de canto (x0, z0): escreve cada uma e apaga a coluna da lista das ruas ('colunas', o
	 * índice lz·16 + lx; pode ser null), para o Estrada não pôr a avenida nem o poste dela por cima. Diz se pôs algo.
	 */
	static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, Estrada.Coluna[] colunas) {
		boolean fez = false;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		for (PlantaDaMetropole planta : rodovias.metropolesPerto(x0, z0, x0 + 15, z0 + 15, 0)) {
			Rotatoria r = planta.rotatoria();
			if (r == null || !r.encosta(x0, z0, x0 + 15, z0 + 15)) {
				continue;
			}
			for (int lz = 0; lz < 16; lz++) {
				for (int lx = 0; lx < 16; lx++) {
					Coluna c = r.coluna(x0 + lx, z0 + lz);
					if (c == null) {
						continue;
					}
					if (colunas != null) {
						colunas[lz * 16 + lx] = null;
					}
					coluna(level, pos, rodovias.desgaste(), c, CalcadaDosLotes.pedraDaRotatoria(r.semente()));
					fez = true;
				}
			}
		}
		return fez;
	}

	private static void coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, Desgaste d, Coluna c, int pedra) {
		int x = c.x();
		int z = c.z();
		Piso piso = Piso.de(level.getBiome(pos.set(x, c.base(), z)));
		// por baixo, o aterro do bioma até a base; por cima, sai tudo (o morro, a árvore), menos o que a estrada pôs
		int chao = Estrada.chao(level, pos, x, z);
		for (int y = chao + 1; y < c.base(); y++) {
			level.setBlock(pos.set(x, y, z), piso.aterro.defaultBlockState(), 2);
		}
		Estrada.limparAcima(level, pos, x, c.base(), z);
		// o asfalto da coluna: o do bioma ou a alternativa em manchas (a regra da Estrada.pista)
		Block asfalto = d.ruido(x, z, 6.0, 10) < piso.chanceAsfalto ? piso.asfalto : piso.alternativa;
		boolean primeira = true;
		for (Faixa f : c.faixas()) {
			BlockState b = bloco(f, piso, asfalto);
			if (b == null) {
				continue;
			}
			// os cantos da rotatória de pedra portuguesa (a calçada de cada lote, a 2R: 30% das metrópoles): o bloco de cima do calçamento
			if (pedra >= 0 && !primeira && c.zona() == Rotatoria.Zona.CANTO
					&& (f.material() == Rotatoria.Material.CALCADA || f.material() == Rotatoria.Material.LAJE_DE_CALCADA)) {
				b = CalcadaDosLotes.bloco(b, pedra, CalcadaDosLotes.desgastePorPosicao(c.zona().ordinal() * 31L + pedra, x, z));
			}
			primeira = false;
			for (int y = f.y0(); y <= f.y1(); y++) {
				level.setBlock(pos.set(x, y, z), b, 2);
			}
		}
	}

	/** O bloco do jogo de cada faixa; null onde não há (o monte do bioma que não tem monte). */
	static BlockState bloco(Faixa f, Piso piso, Block asfalto) {
		int v = f.v();
		return switch (f.material()) {
			case ATERRO -> piso.aterro.defaultBlockState();
			case SOLO -> piso.acostamento.defaultBlockState();
			case COBERTURA -> piso.cobertura.defaultBlockState();
			case MONTE -> piso.monte == null ? null : piso.monte.defaultBlockState();
			case BURACO -> piso.buraco.defaultBlockState();
			case ASFALTO -> asfalto.defaultBlockState();
			case LAJE_DE_ASFALTO -> {
				Block laje = BlocosRuinas.lajeDe(asfalto);
				yield laje == null ? null : laje.defaultBlockState();
			}
			case TINTA -> {
				FaixaDePedestre.Piso p = Mobiliario.pisoDoAsfalto(asfalto);
				yield BlocosRuinas.FAIXA_DE_PEDESTRE.defaultBlockState().setValue(FaixaDePedestre.PISO, p == null ? FaixaDePedestre.Piso.ASFALTO : p)
						.setValue(FaixaDePedestre.LAJE, (v & 2) != 0).setValue(FaixaDePedestre.EIXO, (v & 1) == 0 ? Direction.Axis.X : Direction.Axis.Z);
			}
			case FAIXA_AMARELA -> BlocosRuinas.ASFALTO_COM_FAIXA.defaultBlockState().setValue(AsfaltoComFaixa.EIXO,
					(v & 1) == 0 ? Direction.Axis.X : Direction.Axis.Z);
			case CALCADA -> BlocosRuinas.CALCADA.defaultBlockState();
			case LAJE_DE_CALCADA -> BlocosRuinas.LAJE_DE_CALCADA.defaultBlockState();
			case CONCRETO -> BlocosRuinas.CONCRETO.defaultBlockState();
			case CONCRETO_RACHADO -> BlocosRuinas.CONCRETO_RACHADO.defaultBlockState();
			case ENTULHO -> BlocosRuinas.ENTULHO.defaultBlockState();
			case LAJE_DE_ENTULHO -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			case TRONCO -> BlocosTerra.TRONCO_MORTO.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo(v));
			case POSTE -> BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo(v));
			case POSTE_TORTO -> BlocosRuinas.POSTE_TORTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v & 3))
					.setValue(PosteTorto.INCLINACAO, (v & 4) != 0 ? PosteTorto.Inclinacao.FORTE : PosteTorto.Inclinacao.MEIA);
			// as juntas em toda parte (07/10/2026): a luminária pende do braço; a peça do poste (o cotovelo, a ponta, o toco, o pé
			// do caído) e o cano caído no chão, como os da rua
			case LUMINARIA -> BlocosRuinas.LUMINARIA.defaultBlockState().setValue(Luminaria.PRESA, v == 1 ? Luminaria.Presa.BRACO : Luminaria.Presa.TETO);
			case PECA_DO_POSTE -> BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v & 3))
					.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[v >> 2]);
			case POSTE_CAIDO -> BlocosRuinas.POSTE_CAIDO.defaultBlockState().setValue(PosteCaido.EIXO, v == 0 ? Direction.Axis.X : Direction.Axis.Z);
			case BANCO -> BlocosRuinas.BANCO_DO_PONTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, direcao(v & 3))
					.setValue(Banco.ESTADO, (v & 4) != 0 ? Banco.Estado.QUEBRADO : Banco.Estado.INTEIRO);
		};
	}

	private static Direction.Axis eixo(int v) {
		return v == 0 ? Direction.Axis.X : v == 2 ? Direction.Axis.Z : Direction.Axis.Y;
	}

	/** 0 norte, 1 leste, 2 sul, 3 oeste. */
	private static Direction direcao(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}
}
