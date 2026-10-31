package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDaColeta;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Cacamba;
import com.devilsden.ruinas.bloco.Lixeira;
import com.devilsden.ruinas.cidade.PontosDeColeta;
import com.devilsden.ruinas.cidade.PontosDeColeta.Ponto;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * AS LIXEIRAS E AS CAÇAMBAS NO CHUNK (a atualização de variação, a frente 1L, 17/10/2026). Um passo do Estrada.place, depois do Mobiliario
 * (lê as reservas da Sinalizacao sem mudá-la) e antes das peças dos bloqueios: põe os pontos do PontosDeColeta (o plano da cidade, pela
 * conta) que caem nas colunas do chunk. Cada um só onde o mundo deixa: o lugar com ar (o entulho do prédio desabado ganha), o bloco de cima
 * livre (o modelo passa de 16 px) e o chão firme; na calçada de laje de meio bloco, a laje vira a SAPATA de calçada inteira (o jeito dos
 * postes e dos bicicletários: nada meio bloco no ar). Fora das ruas das cidades, nada: devolve false sem tocar no mundo.
 */
public final class ColetaNoChunk {
	private ColetaNoChunk() {
	}

	/** As lixeiras e as caçambas neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, List<Trecho> trechos) {
		boolean temRua = false;
		for (Trecho t : trechos) {
			temRua |= t.rua();
		}
		if (!temRua) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Ponto p : PontosDeColeta.perto(rodovias, x0, z0, x0 + 15, z0 + 15)) {
			if (p.tipo() != PontosDeColeta.Tipo.ENTULHO) {
				fez |= por(level, pos, p);
			}
		}
		// a caçamba de entulho (a 3R, 31/10/2026): as 6 partes (e o entulho da tombada) que caem neste chunk, o ponto pode estar no vizinho
		for (Ponto p : PontosDeColeta.perto(rodovias, x0 - 3, z0 - 3, x0 + 18, z0 + 18)) {
			if (p.tipo() == PontosDeColeta.Tipo.ENTULHO) {
				for (int[] c : PontosDeColeta.celulas(p)) {
					if (c[0] >= x0 && c[0] <= x0 + 15 && c[1] >= z0 && c[1] <= z0 + 15) {
						fez |= parteDoEntulho(level, pos, p, c);
					}
				}
			}
		}
		return fez;
	}

	/** Uma parte da caçamba de entulho (ou o entulho espalhado da tombada) na célula c ({x, z, parte}). */
	private static boolean parteDoEntulho(WorldGenLevel level, BlockPos.MutableBlockPos pos, Ponto p, int[] c) {
		pos.set(c[0], p.y(), c[1]);
		if (level.isOutsideBuildHeight(pos) || !livre(level.getBlockState(pos))) {
			return false;
		}
		BlockState baixo = level.getBlockState(pos.set(c[0], p.y() - 1, c[1]));
		if (baixo.getBlock() instanceof SlabBlock && baixo.getValue(SlabBlock.TYPE) == SlabType.BOTTOM && !p.naPista()) {
			level.setBlock(pos, BlocosRuinas.CALCADA.defaultBlockState(), 2);
			baixo = level.getBlockState(pos);
		}
		if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
			return false;
		}
		BlockState s;
		if (c[2] < 0) {
			s = (c[0] + c[1]) % 2 == 0 ? BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState() : BlocosRuinas.ENTULHO.defaultBlockState();
		} else {
			Direction frente = switch (p.rumo() & 3) {
				case 1 -> Direction.EAST;
				case 2 -> Direction.SOUTH;
				case 3 -> Direction.WEST;
				default -> Direction.NORTH;
			};
			s = com.devilsden.ruinas.BlocosDaRua3R.CACAMBA_DE_ENTULHO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(com.devilsden.ruinas.BlocosDaRua3R.PARTE_6, c[2]).setValue(com.devilsden.ruinas.BlocosDaRua3R.COR_5, p.modelo() % 5)
					.setValue(com.devilsden.ruinas.BlocosDaRua3R.ESTADO_5, p.estado() % 5);
		}
		level.setBlock(pos.set(c[0], p.y(), c[1]), s, 2);
		return true;
	}

	/** O bloco do ponto (a lixeira pelo modelo, a forma, a ferrugem e a sacola; a caçamba pelo estado), virado pelo rumo. */
	public static BlockState estado(Ponto p) {
		Direction frente = switch (p.rumo() & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
		if (p.tipo() == PontosDeColeta.Tipo.CACAMBA) {
			return BlocosDaColeta.CACAMBA_DE_LIXO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(Cacamba.ESTADO, Cacamba.Estado.values()[p.estado() & 3]);
		}
		return BlocosDaColeta.LIXEIRAS.get(Math.max(0, Math.min(2, p.modelo()))).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
				.setValue(Lixeira.ESTADO, Lixeira.Estado.values()[PontosDeColeta.forma(p.estado())])
				.setValue(Lixeira.FERRUGEM, PontosDeColeta.ferrugem(p.estado())).setValue(Lixeira.CHEIA, PontosDeColeta.cheia(p.estado()));
	}

	private static boolean livre(BlockState s) {
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty();
	}

	private static boolean por(WorldGenLevel level, BlockPos.MutableBlockPos pos, Ponto p) {
		pos.set(p.x(), p.y(), p.z());
		if (level.isOutsideBuildHeight(pos) || !livre(level.getBlockState(pos)) || !livre(level.getBlockState(pos.set(p.x(), p.y() + 1, p.z())))) {
			return false;
		}
		BlockState baixo = level.getBlockState(pos.set(p.x(), p.y() - 1, p.z()));
		if (!p.naPista() && baixo.getBlock() instanceof SlabBlock && baixo.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
			// a laje da calçada vira a sapata (a calçada inteira): a lixeira não fica meio bloco no ar
			level.setBlock(pos, BlocosRuinas.CALCADA.defaultBlockState(), 2);
			baixo = level.getBlockState(pos);
		}
		if (!baixo.isFaceSturdy(level, pos, Direction.UP)) {
			return false;
		}
		level.setBlock(pos.set(p.x(), p.y(), p.z()), estado(p), 2);
		return true;
	}
}
