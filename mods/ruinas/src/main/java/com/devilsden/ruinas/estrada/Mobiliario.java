package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDaPolicia;
import com.devilsden.ruinas.BlocosDaRua;
import com.devilsden.ruinas.BlocosDaRua2R;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.DevilsDenRuinas;
import com.devilsden.ruinas.bloco.AsfaltoComFaixa;
import com.devilsden.ruinas.bloco.Banco;
import com.devilsden.ruinas.bloco.Bicicletario;
import com.devilsden.ruinas.bloco.Cobertura;
import com.devilsden.ruinas.bloco.FaixaDePedestre;
import com.devilsden.ruinas.bloco.PecaDeRua;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.bloco.Placa;
import com.devilsden.ruinas.bloco.PosteCaido;
import com.devilsden.ruinas.bloco.PosteTorto;
import com.devilsden.ruinas.bloco.Semaforo;
import com.devilsden.ruinas.cidade.VidroNaConstrucao;
import com.devilsden.ruinas.estrada.Sinalizacao.Bloco;
import com.devilsden.ruinas.estrada.Sinalizacao.Coisa;
import com.devilsden.ruinas.estrada.Sinalizacao.Objeto;
import com.devilsden.ruinas.estrada.Sinalizacao.Pintura;
import com.devilsden.ruinas.povoado.Povoados.Trecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Põe o MOBILIÁRIO DAS RUAS no mundo (o ajuste do M4a), chunk a chunk, depois dos prédios (o entulho
 * das explosões já caiu) e antes dos carros (que desviam dele). O que vai em cada lugar já vem decidido
 * pela conta (Sinalizacao, guardada em Rodovias); aqui só se traduz cada peça em bloco do jogo e se
 * escreve a parte que cai neste chunk. Nada é lido nem escrito fora dele.
 *
 * As regras de cada peça:
 * - a peça em pé (o poste, a cabeça, a placa, o vidro, o banco, a cobertura) troca o ar, a planta e o
 *   entulho (o poste estava lá antes de o entulho cair), nunca o que é firme;
 * - a SAPATA troca a laje da calçada por concreto (só a laje); a PLATAFORMA a troca por calçada inteira;
 * - a placa só fica de pé em chão firme (a cratera, a água: sem placa); o arco do bicicletário também;
 * - a peça deitada na pista (NO_CHAO) procura o chão firme da própria coluna (o buraco, a areia, o monte);
 * - o hidrante e o orelhão da parte 3 (a frente 1R, 18/10/2026), da lista à parte da Sinalizacao: como o arco, em chão firme (a concha
 *   de cima, em pé, em cima do poste);
 * - a pintura só troca um dos quatro asfaltos (o coberto, o buraco e a borda esfarelada ficam sem ela);
 *   na rua de meio bloco, a faixa de pedestre é a laje; a faixa amarela da parada, não (some ali).
 */
public final class Mobiliario {
	private Mobiliario() {
	}

	/** O mobiliário das cidades e das rodovias ('trechos': as do chunk) no chunk de canto (x0, z0); diz se pôs algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias, List<Trecho> trechos) {
		List<Sinalizacao> sinais = rodovias.sinalizacoesPerto(x0, z0, x0 + 15, z0 + 15, trechos);
		if (sinais.isEmpty()) {
			// sem cidade nem rodovia perto, também sem bloqueio (o bloqueio é das ruas das cidades)
			return false;
		}
		int cx = x0 >> 4;
		int cz = z0 >> 4;
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		boolean fez = false;
		for (Sinalizacao s : sinais) {
			for (Pintura p : s.pinturasNoChunk(cx, cz)) {
				fez |= pintar(level, pos, rodovias.desgaste(), p);
			}
			for (Objeto o : s.noChunk(cx, cz)) {
				for (Bloco b : o.blocos()) {
					if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
						fez |= colocar(level, pos, b);
					}
				}
			}
			// a rua da parte 3 (a decoração parte 3, a frente 1R, 18/10/2026): os hidrantes e os orelhões, da lista à parte
			for (Objeto o : s.parte3NoChunk(cx, cz)) {
				for (Bloco b : o.blocos()) {
					if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
						fez |= colocar(level, pos, b);
					}
				}
			}
			// a rua da 2R (a frente 2R, 30/10/2026): a sirene, a banca, o abrigo, a estação dos compartilhados (a lista à parte) e as tampas
			for (Objeto o : s.parte2RNoChunk(cx, cz)) {
				for (Bloco b : o.blocos()) {
					if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
						fez |= colocar(level, pos, b);
					}
				}
			}
			for (Sinalizacao.Tampa tp : s.tampasNoChunk(cx, cz)) {
				fez |= tampar(level, pos, tp, x0, z0);
			}
		}
		// os bloqueios policiais das cidades (M4A3): as mesmas regras da peça deitada no chão (o chão firme da própria coluna)
		for (Bloqueios.Bloqueio bq : rodovias.bloqueiosPerto(x0, z0, x0 + 15, z0 + 15)) {
			for (Bloco b : bq.blocos()) {
				if (b.x() >= x0 && b.x() <= x0 + 15 && b.z() >= z0 && b.z() <= z0 + 15) {
					fez |= colocar(level, pos, b);
				}
			}
		}
		return fez;
	}

	// --------------------------------------------------------------------------------- o chão pintado
	private static boolean pintar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Desgaste d, Pintura p) {
		FaixaDePedestre.Piso piso = pisoDoAsfalto(level.getBlockState(pos.set(p.x(), p.y(), p.z())).getBlock());
		// a tinta que já saiu: manchas pelo ruído (de 35% a 95% das colunas pintadas, conforme o gasto da faixa)
		if (piso == null || d.ruido(p.x(), p.z(), 1.5, 899) < p.gasto()) {
			return false;
		}
		Direction.Axis eixo = p.emX() ? Direction.Axis.X : Direction.Axis.Z;
		FaixaDePedestre.Piso daLaje = pisoDaLaje(level.getBlockState(pos.set(p.x(), p.y() + 1, p.z())).getBlock());
		if (daLaje != null) {
			if (!p.zebra()) {
				return false;
			}
			level.setBlock(pos, faixa(daLaje, true, eixo), 2);
			return true;
		}
		level.setBlock(pos.set(p.x(), p.y(), p.z()), p.zebra() ? faixa(piso, false, eixo)
				: BlocosRuinas.ASFALTO_COM_FAIXA.defaultBlockState().setValue(AsfaltoComFaixa.EIXO, eixo), 2);
		return true;
	}

	private static BlockState faixa(FaixaDePedestre.Piso piso, boolean laje, Direction.Axis eixo) {
		return BlocosRuinas.FAIXA_DE_PEDESTRE.defaultBlockState().setValue(FaixaDePedestre.PISO, piso).setValue(FaixaDePedestre.LAJE, laje)
				.setValue(FaixaDePedestre.EIXO, eixo);
	}

	/** O piso da faixa para o asfalto da pista (null: não é um dos quatro asfaltos). */
	static FaixaDePedestre.Piso pisoDoAsfalto(Block b) {
		if (b == BlocosRuinas.ASFALTO) {
			return FaixaDePedestre.Piso.ASFALTO;
		}
		if (b == BlocosRuinas.ASFALTO_RACHADO) {
			return FaixaDePedestre.Piso.RACHADO;
		}
		if (b == BlocosRuinas.ASFALTO_ARENOSO) {
			return FaixaDePedestre.Piso.ARENOSO;
		}
		return b == BlocosRuinas.ASFALTO_EMPOEIRADO ? FaixaDePedestre.Piso.EMPOEIRADO : null;
	}

	/** O piso da faixa para a laje de asfalto (a rua de meio bloco); null se não é uma delas. */
	static FaixaDePedestre.Piso pisoDaLaje(Block b) {
		if (b == BlocosRuinas.LAJE_DE_ASFALTO) {
			return FaixaDePedestre.Piso.ASFALTO;
		}
		if (b == BlocosRuinas.LAJE_DE_ASFALTO_RACHADO) {
			return FaixaDePedestre.Piso.RACHADO;
		}
		if (b == BlocosRuinas.LAJE_DE_ASFALTO_ARENOSO) {
			return FaixaDePedestre.Piso.ARENOSO;
		}
		return b == BlocosRuinas.LAJE_DE_ASFALTO_EMPOEIRADO ? FaixaDePedestre.Piso.EMPOEIRADO : null;
	}

	// --------------------------------------------------------------------------------- as peças
	private static boolean colocar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Bloco b) {
		int y = b.y();
		if (b.coisa() == Coisa.ATERRO2R) {
			return aterro2R(level, pos, b);
		}
		if (b.coisa() == Coisa.TRILHA) {
			return trilha(level, pos, b);
		}
		if (y == Sinalizacao.NO_CHAO) {
			// deitada no chão: o chão firme da própria coluna (pula o ar e as plantas; na água, nada)
			int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, b.x(), b.z()) - 1;
			BlockState s = level.getBlockState(pos.set(b.x(), topo, b.z()));
			while (topo > level.getMinBuildHeight() && (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty())) {
				topo--;
				s = level.getBlockState(pos.set(b.x(), topo, b.z()));
			}
			if (!s.getFluidState().isEmpty() || !s.isFaceSturdy(level, pos, Direction.UP)) {
				return false;
			}
			y = topo + 1;
		}
		BlockState atual = level.getBlockState(pos.set(b.x(), y, b.z()));
		switch (b.coisa()) {
			case SAPATA -> {
				// a laje da calçada de hoje ou a de um lote (a 2R): a sapata de concreto debaixo da peça em pé
				if (!BlocosDaRua2R.lajeDeCalcada(atual)) {
					return false;
				}
				level.setBlock(pos, BlocosRuinas.CONCRETO.defaultBlockState(), 2);
				return true;
			}
			case PLATAFORMA -> {
				if (!BlocosDaRua2R.lajeDeCalcada(atual) && !livre(atual)) {
					return false;
				}
				level.setBlock(pos, BlocosRuinas.CALCADA.defaultBlockState(), 2);
				return true;
			}
			case LIVRE -> {
				if (atual.isAir() || !livre(atual)) {
					return false;
				}
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
				return true;
			}
			default -> {
				if (!livre(atual)) {
					return false;
				}
				boolean firme = b.coisa() == Coisa.BICICLETARIO || b.coisa() == Coisa.HIDRANTE || b.coisa() == Coisa.ORELHAO && !b.marca()
						|| b.coisa() == Coisa.ORELHAO && b.estado() % 8 == BlocosDaRua.ORELHAO_CAIDO || firme2R(b);
				if (b.coisa() == Coisa.PINTURA_NO_CHAO && !pinturaAssenta(level, pos, b, y)) {
					return false;
				}
				if (firme
						&& !level.getBlockState(pos.set(b.x(), y - 1, b.z())).isFaceSturdy(level, pos.set(b.x(), y - 1, b.z()), Direction.UP)) {
					// o arco do bicicletário fica em chão firme (a sapata de concreto já entrou: vem antes na lista)
					return false;
				}
				if (b.coisa() == Coisa.ORELHAO && b.marca() && b.estado() % 8 != BlocosDaRua.ORELHAO_CAIDO
						&& !level.getBlockState(pos.set(b.x(), y - 1, b.z())).is(BlocosDaRua.ORELHAO)) {
					// a concha de cima só em cima do poste dela (o poste que não coube deixa a concha sem nascer, nunca voando)
					return false;
				}
				if (b.coisa().placa()) {
					// a placa de pé tem o pé (por onde desce a haste) livre e o chão firme debaixo dele
					boolean dePe = b.estado() == Sinalizacao.PLACA_INTEIRA || b.estado() == Sinalizacao.PLACA_TORTA;
					int chao = dePe ? y - 2 : y - 1;
					if (dePe && !livre(level.getBlockState(pos.set(b.x(), y - 1, b.z())))
							|| !level.getBlockState(pos.set(b.x(), chao, b.z())).isFaceSturdy(level, pos.set(b.x(), chao, b.z()), Direction.UP)) {
						return false;
					}
				}
				level.setBlock(pos.set(b.x(), y, b.z()), estado(b), 2);
				return true;
			}
		}
	}

	/**
	 * A peça da 2R que fica em chão firme (como o arco do bicicletário): a caixa de comando no pé do poste da sirene, a cabeça caída, a trava, o
	 * totem e o poste de recarga, o bloco de baixo da banca e a porta dela no chão.
	 */
	private static boolean firme2R(Bloco b) {
		return switch (b.coisa()) {
			case CAIXA_DE_COMANDO, TRAVA, RECARGA -> true;
			case SIRENE -> !b.marca();
			case TOTEM -> (b.estado() >> 4 & 1) == 0 || (b.estado() & 3) == 3;
			case BANCA -> (b.estado() >> 3 & 1) == 0;
			default -> false;
		};
	}

	/** A pintura do chão assenta: na laje (desenhada meio bloco abaixo), a laje de baixo da calçada; no bloco inteiro, a face firme. */
	private static boolean pinturaAssenta(WorldGenLevel level, BlockPos.MutableBlockPos pos, Bloco b, int y) {
		BlockState baixo = level.getBlockState(pos.set(b.x(), y - 1, b.z()));
		if ((b.estado() >> 3 & 1) == 1) {
			return baixo.getBlock() instanceof net.minecraft.world.level.block.SlabBlock
					&& baixo.getValue(net.minecraft.world.level.block.SlabBlock.TYPE) == net.minecraft.world.level.block.state.properties.SlabType.BOTTOM;
		}
		return baixo.isFaceSturdy(level, pos, Direction.UP);
	}

	/**
	 * A coluna do chão até o y (a 2R: a baia e o chão do abrigo da beira da rodovia): o aterro do bioma do chão firme até y − 1, no y o asfalto
	 * do bioma (estado 0) ou o concreto (1), e o ar em cima até y + 4 (o talude que sobe é cortado). Lê só a própria coluna.
	 */
	private static boolean aterro2R(WorldGenLevel level, BlockPos.MutableBlockPos pos, Bloco b) {
		int y = b.y();
		Piso piso = Piso.de(level.getBiome(pos.set(b.x(), y, b.z())));
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, b.x(), b.z()) - 1;
		for (int yy = Math.min(topo, y + 6); yy > y; yy--) {
			BlockState s = level.getBlockState(pos.set(b.x(), yy, b.z()));
			if (!s.isAir() && s.getFluidState().isEmpty()) {
				level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
			}
		}
		int chao = Math.min(topo, y - 1);
		BlockState s = level.getBlockState(pos.set(b.x(), chao, b.z()));
		while (chao > y - 12 && (s.isAir() || s.canBeReplaced())) {
			chao--;
			s = level.getBlockState(pos.set(b.x(), chao, b.z()));
		}
		for (int yy = chao + 1; yy < y; yy++) {
			level.setBlock(pos.set(b.x(), yy, b.z()), piso.aterro.defaultBlockState(), 2);
		}
		level.setBlock(pos.set(b.x(), y, b.z()), (b.estado() == 1 ? BlocosRuinas.CONCRETO : piso.asfalto).defaultBlockState(), 2);
		return true;
	}

	/** A trilha de terra (a 2R): o bloco de cima do chão da própria coluna vira a terra batida, se for o chão natural (nunca o asfalto nem a obra). */
	private static boolean trilha(WorldGenLevel level, BlockPos.MutableBlockPos pos, Bloco b) {
		int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, b.x(), b.z()) - 1;
		BlockState s = level.getBlockState(pos.set(b.x(), topo, b.z()));
		while (topo > level.getMinBuildHeight() && (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty())) {
			topo--;
			s = level.getBlockState(pos.set(b.x(), topo, b.z()));
		}
		boolean terra = s.is(net.minecraft.tags.BlockTags.DIRT);
		boolean chao = terra || s.is(com.devilsden.terra.BlocosTerra.AREIA_QUEIMADA) || s.is(com.devilsden.terra.BlocosTerra.ROCHA_DESTRUIDA)
				|| s.is(Blocks.GRAVEL) || s.is(Blocks.PACKED_MUD);
		if (!s.getFluidState().isEmpty() || !s.isFaceSturdy(level, pos, Direction.UP) || !chao) {
			return false;
		}
		// a terra batida que contrasta com o chão: no chão de terra, a lama batida; nos outros, a terra grossa
		level.setBlock(pos, (terra ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT).defaultBlockState(), 2);
		return true;
	}

	/**
	 * A TAMPA no chão (a 2R): troca o bloco do asfalto da pista (um dos quatro) ou o topo inteiro da calçada (a de hoje ou a de um lote) pelo
	 * bloco da tampa no mesmo piso; a sumida abre o poço (o ar no lugar, o fundo com o lixo embaixo e, no de 2, o degrau de ferro na parede, de
	 * subir) só se o chão embaixo for cheio (nunca na ponte), e o anel de concreto nas paredes do poço dentro do chunk; senão, fica a deslocada.
	 */
	private static boolean tampar(WorldGenLevel level, BlockPos.MutableBlockPos pos, Sinalizacao.Tampa tp, int x0, int z0) {
		BlockState atual = level.getBlockState(pos.set(tp.x(), tp.y(), tp.z()));
		int piso;
		if (tp.forma() == BlocosDaRua2R.CAIXA) {
			if (!atual.is(BlocosRuinas.CALCADA) && !atual.is(BlocosDaRua2R.CALCADA_DO_LOTE)) {
				return false;
			}
			piso = 4;
		} else {
			FaixaDePedestre.Piso p = pisoDoAsfalto(atual.getBlock());
			if (p == null) {
				return false;
			}
			piso = p.ordinal();
		}
		if (!level.getBlockState(pos.set(tp.x(), tp.y() + 1, tp.z())).isAir()) {
			return false;
		}
		Direction frente = lado(tp.rumo());
		int estado = tp.estado();
		if (tp.poco() > 0) {
			boolean cheio = true;
			for (int d = 1; d <= tp.poco() + 1; d++) {
				BlockState s = level.getBlockState(pos.set(tp.x(), tp.y() - d, tp.z()));
				cheio &= !s.isAir() && s.getFluidState().isEmpty() && s.isFaceSturdy(level, pos, Direction.UP);
			}
			if (cheio) {
				level.setBlock(pos.set(tp.x(), tp.y(), tp.z()), Blocks.AIR.defaultBlockState(), 2);
				int fundo = tp.y() - tp.poco();
				level.setBlock(pos.set(tp.x(), fundo, tp.z()), BlocosDaRua2R.FUNDO_DE_BUEIRO.defaultBlockState()
						.setValue(HorizontalDirectionalBlock.FACING, frente).setValue(BlocosDaRua2R.ESTADO_2, 0), 2);
				if (tp.poco() == 2) {
					level.setBlock(pos.set(tp.x(), tp.y() - 1, tp.z()), BlocosDaRua2R.FUNDO_DE_BUEIRO.defaultBlockState()
							.setValue(HorizontalDirectionalBlock.FACING, frente).setValue(BlocosDaRua2R.ESTADO_2, 1), 2);
				}
				for (Direction d : Direction.Plane.HORIZONTAL) {
					int nx = tp.x() + d.getStepX();
					int nz = tp.z() + d.getStepZ();
					if (nx < x0 || nx > x0 + 15 || nz < z0 || nz > z0 + 15) {
						continue;
					}
					for (int yy = fundo; yy < tp.y(); yy++) {
						BlockState s = level.getBlockState(pos.set(nx, yy, nz));
						if (!s.isAir() && s.getFluidState().isEmpty()) {
							level.setBlock(pos, (yy == fundo ? BlocosRuinas.CONCRETO_RACHADO : BlocosRuinas.CONCRETO).defaultBlockState(), 2);
						}
					}
				}
				return true;
			}
			estado = 3;
		}
		level.setBlock(pos.set(tp.x(), tp.y(), tp.z()), BlocosDaRua2R.TAMPA_DE_BUEIRO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
				.setValue(BlocosDaRua2R.PISO, piso).setValue(BlocosDaRua2R.FORMA_3, tp.forma()).setValue(BlocosDaRua.ESTADO_4, Math.min(3, estado)), 2);
		return true;
	}

	/** O bloco do abrigo de alvenaria (a 2R) pelo índice do plano (Sinalizacao: REBOCO a ENTULHO_SOLTO). */
	static BlockState parede2R(int i) {
		return switch (i) {
			case 1 -> BlocosRuinas.REBOCO_RACHADO.defaultBlockState();
			case 2 -> BlocosRuinas.TIJOLO_QUEIMADO.defaultBlockState();
			case 3 -> com.devilsden.terra.BlocosTerra.TABUAS_MORTAS.defaultBlockState();
			case 4 -> BlocosRuinas.PAINEL_AMARELO.defaultBlockState();
			case 5 -> BlocosRuinas.PAINEL_VERDE.defaultBlockState();
			case 6 -> BlocosRuinas.PAINEL_AZUL.defaultBlockState();
			case 8, 9 -> com.devilsden.ruinas.BlocosDoMetro.LAJE_DE_CONCRETO.defaultBlockState();
			case 10 -> BlocosRuinas.LAJE_DE_TELHA.defaultBlockState();
			case 11 -> BlocosRuinas.LAJE_DE_ENTULHO.defaultBlockState();
			default -> BlocosRuinas.REBOCO.defaultBlockState();
		};
	}

	/** O lugar está livre para uma peça: ar, planta (sem água) ou o entulho das explosões. */
	private static boolean livre(BlockState s) {
		return s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() || s.is(BlocosRuinas.ENTULHO) || s.is(BlocosRuinas.LAJE_DE_ENTULHO);
	}

	private static Direction lado(int rumo) {
		return switch (rumo & 3) {
			case 1 -> Direction.EAST;
			case 2 -> Direction.SOUTH;
			case 3 -> Direction.WEST;
			default -> Direction.NORTH;
		};
	}

	private static Direction.Axis eixo(int rumo) {
		return (rumo & 1) == 1 ? Direction.Axis.X : Direction.Axis.Z;
	}

	/**
	 * O bloco do jogo de cada peça (público para a vitrine dos postes do devilsden_dev). O POSTE, o BRACO e o POSTE_CAIDO
	 * com o estado acima de 0 são as peças que unem o cano (JuntasDoPoste.Forma, na ordem do PecaDoPoste.Forma), viradas
	 * para o rumo.
	 */
	public static BlockState estado(Bloco b) {
		Direction frente = lado(b.rumo());
		if ((b.coisa() == Coisa.POSTE || b.coisa() == Coisa.BRACO || b.coisa() == Coisa.POSTE_CAIDO) && b.estado() > 0) {
			return BlocosRuinas.PECA_DO_POSTE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.values()[b.estado()]);
		}
		return switch (b.coisa()) {
			case BRACO -> BlocosRuinas.POSTE.defaultBlockState().setValue(RotatedPillarBlock.AXIS, eixo(b.rumo()));
			case SEMAFORO -> BlocosRuinas.SEMAFORO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(Semaforo.ESTADO, Semaforo.Estado.values()[b.estado()]).setValue(Semaforo.PENDURADO, b.marca());
			case POSTE_TORTO -> BlocosRuinas.POSTE_TORTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(PosteTorto.INCLINACAO, PosteTorto.Inclinacao.values()[b.estado()]);
			case POSTE_CAIDO -> BlocosRuinas.POSTE_CAIDO.defaultBlockState().setValue(PosteCaido.EIXO, eixo(b.rumo()));
			case PLACA_PARE, PLACA_PEDESTRE, PLACA_ATENCAO, PLACA_ONIBUS, PLACA_PREFERENCIA -> placa(b.coisa()).defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, frente).setValue(Placa.ESTADO, Placa.Estado.values()[b.estado()])
					.setValue(Placa.FURADA, b.marca()).setValue(Placa.FERRUGEM, Mth.clamp(b.ferrugem(), 1, 3));
			case COBERTURA -> BlocosRuinas.COBERTURA_DO_PONTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(Cobertura.ESTADO, Cobertura.Estado.values()[b.estado()]).setValue(Cobertura.FRENTE, b.marca());
			case BANCO -> BlocosRuinas.BANCO_DO_PONTO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(Banco.ESTADO, Banco.Estado.values()[b.estado()]);
			case BICICLETARIO -> BlocosRuinas.BICICLETARIO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(Bicicletario.ESTADO, Bicicletario.Estado.values()[Sinalizacao.formaDoBicicletario(b.estado())])
					.setValue(Bicicletario.FERRUGEM, Sinalizacao.ferrugemDoBicicletario(b.estado()));
			// o vidro do abrigo (a frente 2G, 17/10/2026): a vidraça; o temperado quebrado craquela ou desaba em cacos, pelo dado da posição
			case VIDRO_SUJO, VIDRO_QUEBRADO -> BlocosRuinas.vidraca(VidroNaConstrucao.doAbrigo(b.coisa() == Coisa.VIDRO_QUEBRADO,
					eixo(b.rumo()) == Direction.Axis.X, b.x(), b.y(), b.z()));
			// o bloqueio policial (M4A3): o cone e o cavalete em pé ou caídos, a barreira de concreto
			case CONE -> BlocosDaPolicia.CONE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(PecaDeRua.CAIDO, b.estado() == 1);
			case CAVALETE -> BlocosDaPolicia.CAVALETE.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(PecaDeRua.CAIDO, b.estado() == 1);
			case BARREIRA -> BlocosDaPolicia.BARREIRA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente);
			// a rua da parte 3 (a frente 1R, 18/10/2026): o hidrante e o orelhão (o estado do orelhão leva a cor: estado + 8 × cor)
			case HIDRANTE -> BlocosDaRua.HIDRANTE_DE_COLUNA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua.ESTADO_5, Mth.clamp(b.estado(), 0, 4)).setValue(BlocosDaRua.PRATA, b.marca())
					.setValue(BlocosDaRua.FERRUGEM, Mth.clamp(b.ferrugem(), 1, 3));
			case ORELHAO -> BlocosDaRua.ORELHAO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua.ESTADO_7, Mth.clamp(b.estado() % 8, 0, 6)).setValue(BlocosDaRua.COR, Mth.clamp(b.estado() / 8, 0, 3))
					.setValue(BlocosDaRua.CIMA, b.marca());
			// a rua da 2R (a frente 2R, 30/10/2026): a sirene, a banca, o pictograma, a pintura, a estação e o abrigo
			case SIRENE -> BlocosDaRua2R.SIRENE_DE_ALERTA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.FORMA_5, Mth.clamp(b.estado() & 7, 0, 4)).setValue(BlocosDaRua.FERRUGEM, Mth.clamp(b.estado() >> 3, 1, 3));
			case CAIXA_DE_COMANDO -> BlocosDaRua2R.CAIXA_DE_COMANDO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.ESTADO_2, b.estado() & 1);
			case BANCA -> BlocosDaRua2R.BANCA_DE_JORNAL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.PARTE_7, Mth.clamp(b.estado() & 7, 0, 6)).setValue(BlocosDaRua.CIMA, (b.estado() >> 3 & 1) == 1)
					.setValue(BlocosDaRua.ESTADO_5, Mth.clamp(b.estado() >> 4 & 7, 0, 4)).setValue(BlocosDaRua2R.COR_6, Mth.clamp(b.estado() >> 7 & 7, 0, 5));
			case PICTOGRAMA -> BlocosDaRua2R.PICTOGRAMA_PINTADO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.DESENHO, Mth.clamp(b.estado() & 3, 0, 2)).setValue(BlocosDaRua2R.ESTADO_2, b.estado() >> 2 & 1);
			case PINTURA_NO_CHAO -> BlocosDaRua2R.PINTURA_NO_CHAO.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.FORMA_3, Mth.clamp(b.estado() & 3, 0, 2)).setValue(BlocosDaRua2R.ESTADO_2, b.estado() >> 2 & 1)
					.setValue(BlocosDaRua2R.LAJE, (b.estado() >> 3 & 1) == 1);
			case TRAVA -> BlocosDaRua2R.TRAVA_DE_BICICLETA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua.ESTADO_3, Mth.clamp(b.estado() & 3, 0, 2)).setValue(BlocosDaRua.COR, b.estado() >> 2 & 3);
			case TOTEM -> BlocosDaRua2R.TOTEM_DE_ALUGUEL.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua.ESTADO_4, b.estado() & 3).setValue(BlocosDaRua.COR, b.estado() >> 2 & 3)
					.setValue(BlocosDaRua.CIMA, (b.estado() >> 4 & 1) == 1);
			case RECARGA -> BlocosDaRua2R.POSTE_DE_RECARGA.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente)
					.setValue(BlocosDaRua2R.ESTADO_2, b.estado() & 1).setValue(BlocosDaRua.COR, b.estado() >> 1 & 3);
			case PAREDE2R -> b.estado() == 8 || b.estado() == 9 || b.estado() == 10 || b.estado() == 11
					? parede2R(b.estado()).setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.BOTTOM)
					: parede2R(b.estado());
			default -> BlocosRuinas.POSTE.defaultBlockState();
		};
	}

	/**
	 * O bloco de cada placa, pelo nome que a conta dá (Sinalizacao.blocoDaPlaca: a PARE é a escrita, com
	 * STOP, desde 07/10/2026; o PlacasTest confere que cada nome tem o blockstate).
	 */
	private static Block placa(Coisa coisa) {
		return BuiltInRegistries.BLOCK.get(DevilsDenRuinas.id(Sinalizacao.blocoDaPlaca(coisa)));
	}
}
