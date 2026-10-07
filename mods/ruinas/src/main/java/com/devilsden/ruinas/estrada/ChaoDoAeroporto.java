package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Biruta;
import com.devilsden.ruinas.bloco.Equipamento;
import com.devilsden.ruinas.bloco.LuzDePista;
import com.devilsden.ruinas.bloco.PlacaDeConcreto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Base;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Cerca;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto.Superficie;
import com.devilsden.ruinas.povoado.Aeroportos;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * O AEROPORTO CONSTRUÍDO NO CHUNK (M4A1d), em dois passos do Estrada.place (só nas colunas do próprio chunk):
 * - aplainar (logo depois da Terraplenagem, antes das ruas e do acesso): o chão num nível só, H, dentro da cerca (o aterro do
 *   bioma, o corte com o "derrubar" das árvores, a sub-base de cascalho debaixo do pavimento), e a volta ao natural em 48
 *   blocos fora dela (a mistura); a superfície de cada coluna (a PlantaDoAeroporto: a pista e as pinturas, a taxiway, o
 *   pátio, a terra), as dunas de areia por cima, os arbustos mortos e as crateras (o fundo de rocha destruída ou cascalho,
 *   a borda rachada com o entulho, os pedaços arremessados);
 * - mobiliar (depois das ruas, dos trilhos e dos postes, antes dos prédios): a cerca de alambrado, os mastros de luz do
 *   pátio, as luzes de borda da pista, as birutas, as luzes de aproximação (as de fora da cerca, no chão natural) e os
 *   equipamentos de solo. Nada fica voando: cada peça só nasce em cima de chão firme e no lugar livre.
 * As ruas de dentro e o acesso são trechos (a Estrada os constrói, vendo o chão já em H); os prédios, da Construcao.
 */
public final class ChaoDoAeroporto {
	private ChaoDoAeroporto() {
	}

	/** O chão, o pavimento, as pinturas, as dunas e as crateras dos aeroportos neste chunk; diz se mexeu em algo. */
	public static boolean aplainar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDoAeroporto> perto = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste d = rodovias.desgaste();
		boolean fez = false;
		for (PlantaDoAeroporto p : perto) {
			int h = p.altura();
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					if (!p.noChao(x, z)) {
						continue;
					}
					// o chão real (vê as crateras e as ravinas do gerador), lido antes do primeiro bloco posto na coluna
					int chao = Estrada.chao(level, pos, x, z);
					int alvo = p.alvo(x, z, chao);
					boolean dentro = p.dentro(x, z);
					if (!dentro && alvo == chao) {
						continue;
					}
					Piso piso = Piso.de(level.getBiome(pos.set(x, alvo, z)));
					BlockState topo = level.getBlockState(pos.set(x, chao, z));
					if (!level.getFluidState(pos.set(x, chao + 1, z)).isEmpty()) {
						topo = piso.acostamento.defaultBlockState();
					}
					if (alvo > chao) {
						BlockState aterro = piso.aterro.defaultBlockState();
						for (int y = chao; y < alvo; y++) {
							level.setBlock(pos.set(x, y, z), aterro, 2);
						}
					}
					Estrada.limparAcima(level, pos, x, alvo + 1, z);
					fez = true;
					if (!dentro) {
						level.setBlock(pos.set(x, alvo, z), topo, 2);
						continue;
					}
					superficie(level, pos, p, d, piso, x, h, z);
				}
			}
		}
		return fez;
	}

	/** O topo de uma coluna de dentro da cerca, em H: o pavimento (com a sub-base), a tinta, a duna, o arbusto e a cratera. */
	private static void superficie(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDoAeroporto p, Desgaste d, Piso piso, int x, int h,
			int z) {
		Superficie s = p.superficie(x, z);
		if (s.pavimento()) {
			level.setBlock(pos.set(x, h - 1, z), Blocks.GRAVEL.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(x, h, z), bloco(s, piso, d, x, z), 2);
		// a duna que atravessa a pista (a areia que engoliu: mais no deserto) e, onde é grossa, o monte por cima
		double duna = p.duna(x, z, piso == Piso.ARENOSO);
		if (duna > 0 && d.ruido(x, z, 2.0, Aeroportos.R_DUNA) < duna) {
			level.setBlock(pos.set(x, h, z), piso.cobertura.defaultBlockState(), 2);
			if (piso.monte != null && duna > 0.5 && d.ruido(x, z, 3.0, Aeroportos.R_MONTE) < duna - 0.35) {
				level.setBlock(pos.set(x, h + 1, z), piso.monte.defaultBlockState(), 2);
			}
		} else if (s.base() == Base.TERRA && piso == Piso.DE_TERRA && d.dado(x, z, Aeroportos.R_ARBUSTO) < 0.015) {
			level.setBlock(pos.set(x, h + 1, z), Blocks.DEAD_BUSH.defaultBlockState(), 2);
		}
		int[] c = p.crateraEm(x, z);
		if (c == null) {
			return;
		}
		if (c[0] > 0) {
			// o miolo: o ar até H (e o que estava em cima), o fundo de rocha destruída ou cascalho (sempre sobre chão firme)
			int fundo = h - c[0];
			for (int y = fundo + 1; y <= h + 1; y++) {
				level.setBlock(pos.set(x, y, z), Blocks.AIR.defaultBlockState(), 2);
			}
			double r = d.dado(x, z, Aeroportos.R_FUNDO);
			level.setBlock(pos.set(x, fundo, z), (r < 0.55 ? BlocosTerra.ROCHA_DESTRUIDA : Blocks.GRAVEL).defaultBlockState(), 2);
			if (c[0] >= 2 && r > 0.8) {
				level.setBlock(pos.set(x, fundo + 1, z), BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
			}
			return;
		}
		if (c[1] > 0 && s.pavimento()) {
			level.setBlock(pos.set(x, h, z), (s.base() == Base.PLACA ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.ASFALTO_RACHADO).defaultBlockState(), 2);
		}
		if (c[1] == 2 && level.getBlockState(pos.set(x, h + 1, z)).isAir()) {
			level.setBlock(pos, BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState(), 2);
		} else if (c[2] > 0 && level.getBlockState(pos.set(x, h + 1, z)).isAir()) {
			level.setBlock(pos, BlocosRuinas.CONCRETO_RACHADO.defaultBlockState(), 2);
		}
	}

	/** O bloco do topo pela superfície da planta e pelo bioma (o asfalto, o buraco e a terra são os da rodovia do bioma). */
	static BlockState bloco(Superficie s, Piso piso, Desgaste d, int x, int z) {
		if (s.base() == Base.TERRA) {
			return piso.acostamento.defaultBlockState();
		}
		boolean placa = s.base() == Base.PLACA;
		switch (s.tinta()) {
			case BRANCA:
				return BlocosDoAeroporto.PINTURA_BRANCA.defaultBlockState();
			case AMARELA:
				return BlocosDoAeroporto.PINTURA_AMARELA.defaultBlockState();
			case FAIXA_EM_X:
			case FAIXA_EM_Z:
				Direction.Axis eixo = s.tinta() == PlantaDoAeroporto.Tinta.FAIXA_EM_X ? Direction.Axis.X : Direction.Axis.Z;
				return (placa ? BlocosDoAeroporto.FAIXA_AMARELA : BlocosRuinas.ASFALTO_COM_FAIXA).defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixo);
			default:
				break;
		}
		if (s.buraco()) {
			return piso.buraco.defaultBlockState();
		}
		if (placa) {
			return s.rachado() ? BlocosRuinas.CONCRETO_RACHADO.defaultBlockState()
					: BlocosDoAeroporto.PLACA_DE_CONCRETO.defaultBlockState().setValue(PlacaDeConcreto.JUNTA, PlacaDeConcreto.Junta.deBits(s.junta()));
		}
		if (s.rachado()) {
			return BlocosRuinas.ASFALTO_RACHADO.defaultBlockState();
		}
		Block asfalto = d.ruido(x, z, 6.0, 10) < piso.chanceAsfalto ? piso.asfalto : piso.alternativa;
		return asfalto.defaultBlockState();
	}

	// ============================================================================================ a mobília
	/** A cerca e a mobília dos aeroportos neste chunk; diz se pôs algo. */
	public static boolean mobiliar(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDoAeroporto> perto = rodovias.aeroportos().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (PlantaDoAeroporto p : perto) {
			int h = p.altura();
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					Cerca c = p.cerca(x, z);
					if (c == null || !firme(level, pos, x, h, z)) {
						continue;
					}
					for (int y = h + 1; y <= h + c.poste(); y++) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), BlocosRuinas.POSTE.defaultBlockState());
					}
					BlockState painel = BlocosRuinas.ALAMBRADO.defaultBlockState();
					painel = c.emX() ? painel.setValue(IronBarsBlock.EAST, true).setValue(IronBarsBlock.WEST, true)
							: painel.setValue(IronBarsBlock.NORTH, true).setValue(IronBarsBlock.SOUTH, true);
					for (int y = h + 1; y <= h + c.painel(); y++) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), painel);
					}
				}
			}
			for (Objeto o : p.objetosEm(x0, z0, x0 + 15, z0 + 15)) {
				fez |= objeto(level, pos, o, h, x0, z0);
			}
		}
		return fez;
	}

	private static boolean objeto(WorldGenLevel level, BlockPos.MutableBlockPos pos, Objeto o, int h, int x0, int z0) {
		boolean noChunk = o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15;
		BlockState poste = BlocosRuinas.POSTE.defaultBlockState();
		Direction rumo = Direction.from2DDataValue((o.rumo() + 2) & 3);
		switch (o.coisa()) {
			case MASTRO -> {
				if (o.estado() == 2) {
					return deitado(level, pos, o, h, x0, z0, true);
				}
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				boolean fez = false;
				for (int y = h + 1; y <= h + o.altura(); y++) {
					if (!colocarSeLivre(level, pos.set(o.x(), y, o.z()), poste)) {
						return fez;
					}
					fez = true;
				}
				if (o.estado() == 0) {
					// as luminárias em volta do alto, algumas caídas
					int k = 0;
					// (só nas colunas do próprio chunk: no mastro da borda, a luminária do lado de lá não nasce)
					for (Direction lado : Direction.Plane.HORIZONTAL) {
						int lx = o.x() + lado.getStepX();
						int lz = o.z() + lado.getStepZ();
						if (((o.rumo() + k++) & 3) != 3 && lx >= x0 && lx <= x0 + 15 && lz >= z0 && lz <= z0 + 15) {
							colocarSeLivre(level, pos.set(lx, h + o.altura(), lz), BlocosRuinas.LUMINARIA.defaultBlockState());
						}
					}
				}
				return fez;
			}
			case APROXIMACAO -> {
				if (!noChunk) {
					return false;
				}
				int chao = o.fora() ? Estrada.chao(level, pos, o.x(), o.z()) : h;
				if (!firme(level, pos, o.x(), chao, o.z())) {
					return false;
				}
				int topo = o.estado() == 0 ? Math.max(chao + 3, h + 3) : chao + 2 + ((o.x() + o.z()) & 1);
				for (int y = chao + 1; y < topo; y++) {
					if (!colocarSeLivre(level, pos.set(o.x(), y, o.z()), poste)) {
						return true;
					}
				}
				if (o.estado() == 0) {
					colocarSeLivre(level, pos.set(o.x(), topo, o.z()), BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState());
				}
				return true;
			}
			case LUZ -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				return colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()), BlocosDoAeroporto.LUZ_DE_PISTA.defaultBlockState()
						.setValue(LuzDePista.ESTADO, o.estado() == 1 ? LuzDePista.Estado.QUEBRADA : LuzDePista.Estado.INTEIRA));
			}
			case BIRUTA -> {
				if (o.estado() == 3) {
					return deitado(level, pos, o, h, x0, z0, false);
				}
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				for (int y = h + 1; y <= h + o.altura(); y++) {
					if (!colocarSeLivre(level, pos.set(o.x(), y, o.z()), poste)) {
						return true;
					}
				}
				Biruta.Estado e = o.estado() == 0 ? Biruta.Estado.INTEIRA : o.estado() == 1 ? Biruta.Estado.RASGADA : Biruta.Estado.SEM_PANO;
				colocarSeLivre(level, pos.set(o.x(), h + o.altura() + 1, o.z()), BlocosDoAeroporto.BIRUTA.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, rumo).setValue(Biruta.ESTADO, e));
				return true;
			}
			case CARRETA, ESCADA -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				Block bloco = o.coisa() == PlantaDoAeroporto.Coisa.CARRETA ? BlocosDoAeroporto.CARRETA_DE_BAGAGEM : BlocosDoAeroporto.ESCADA_DE_EMBARQUE;
				return colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()), bloco.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, rumo)
						.setValue(Equipamento.ESTADO, o.estado() == 1 ? Equipamento.Estado.VIRADA : Equipamento.Estado.INTEIRA));
			}
			case TAMBOR, PNEUS -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				return colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()),
						(o.coisa() == PlantaDoAeroporto.Coisa.TAMBOR ? BlocosRuinas.TAMBOR : BlocosRuinas.PNEUS).defaultBlockState());
			}
			default -> {
				return false;
			}
		}
	}

	/**
	 * O mastro (ou o poste da biruta) caído: o toco de 1 em pé e o resto deitado no chão para o rumo, nas o.deitado() colunas
	 * que a planta decidiu (PlantaDoAeroporto.deitar: o chão firme e livre em H pela conta); no mastro deitado inteiro, a
	 * luminária na ponta. Cada coluna só no próprio chunk. O comprimento não sai do mundo: um chunk não vê se o caminho
	 * falhou antes, no vizinho (a ponta ficava solta, longe do toco). Aqui, a coluna que o mundo não deixa (o que a conta
	 * não sabe) só fica sem a peça.
	 */
	private static boolean deitado(WorldGenLevel level, BlockPos.MutableBlockPos pos, Objeto o, int h, int x0, int z0, boolean luminaria) {
		boolean fez = false;
		if (o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15 && firme(level, pos, o.x(), h, o.z())) {
			fez = colocarSeLivre(level, pos.set(o.x(), h + 1, o.z()), BlocosRuinas.POSTE.defaultBlockState());
		}
		int[] passo = PlantaDoAeroporto.passo(o.rumo());
		BlockState deitado = BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, passo[0] != 0 ? Direction.Axis.X : Direction.Axis.Z);
		boolean comLuminaria = luminaria && o.deitado() == o.inteiro();
		for (int i = 1; i <= o.deitado(); i++) {
			int x = o.x() + passo[0] * i;
			int z = o.z() + passo[1] * i;
			if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15 || !firme(level, pos, x, h, z)) {
				continue;
			}
			BlockState peca = comLuminaria && i == o.deitado() ? BlocosRuinas.LUMINARIA.defaultBlockState() : deitado;
			fez |= colocarSeLivre(level, pos.set(x, h + 1, z), peca);
		}
		return fez;
	}

	/** O bloco em (x, y, z) é firme por cima e o de cima está livre? */
	private static boolean firme(WorldGenLevel level, BlockPos.MutableBlockPos pos, int x, int y, int z) {
		BlockState embaixo = level.getBlockState(pos.set(x, y, z));
		return embaixo.isFaceSturdy(level, pos, Direction.UP) && level.getBlockState(pos.set(x, y + 1, z)).canBeReplaced();
	}

	/** Põe o bloco se o lugar estiver livre (ar ou planta, sem líquido); diz se pôs. */
	private static boolean colocarSeLivre(WorldGenLevel level, BlockPos pos, BlockState estado) {
		BlockState atual = level.getBlockState(pos);
		if (!atual.canBeReplaced() || !atual.getFluidState().isEmpty()) {
			return false;
		}
		level.setBlock(pos, estado, 2);
		return true;
	}
}
