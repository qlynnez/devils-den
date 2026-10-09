package com.devilsden.ruinas.estrada;

import java.util.List;

import com.devilsden.ruinas.BlocosDoAeroporto;
import com.devilsden.ruinas.BlocosRuinas;
import com.devilsden.ruinas.bloco.Biruta;
import com.devilsden.ruinas.bloco.PecaDoPoste;
import com.devilsden.ruinas.cidade.PlantaDaPista;
import com.devilsden.ruinas.cidade.PlantaDaPista.Leito;
import com.devilsden.ruinas.cidade.PlantaDaPista.Objeto;
import com.devilsden.ruinas.cidade.PlantaDoAeroporto;
import com.devilsden.ruinas.povoado.Pistas;
import com.devilsden.terra.BlocosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A PISTA DE TERRA CONSTRUÍDA NO CHUNK (M4A2g, 09/10/2026; a planta é a PlantaDaPista), num passo só do Estrada.place (depois da
 * rotatória, antes das ruas: a trilha termina na beira da rodovia, e a Estrada faz o talude por cima dela), só nas colunas do chunk:
 * - o CHÃO: o núcleo em H (o aterro do bioma, o corte com o "derrubar" das árvores) e a volta ao natural na mistura (o bloco que já era
 *   o do chão), como o chão do aeroporto (ChaoDoAeroporto.aplainar);
 * - o LEITO: a pista de terra batida (o chão do acostamento do bioma: a terra grossa, a lama seca, o cascalho, a areia), com manchas do
 *   aterro do bioma, as duas TRILHAS DAS RODAS gastas (a terra, a terra grossa ou o cascalho), o acostamento com o bloco de antes, o pátio
 *   como a pista, a TRILHA de terra até a rodovia; os BURACOS (o ar em H), a DUNA (a cobertura do bioma em H e, no deserto, o monte em
 *   H + 1) e o MATO morto (o arbusto onde o bloco de baixo o segura). A PlantaDaPista.topo conta o mesmo (o chão dos aviões);
 * - a MOBÍLIA (no núcleo, longe das rodovias e dos trilhos: nada depois a apaga): a biruta (o poste com as peças da biruta do aeroporto,
 *   PlantaDoAeroporto.pecas, e a manga em cima; a caída, o toco e o cano no chão), os postes da cerca (o toco com as lascas), os pneus da
 *   beira e os tambores (no estrado de tábua ou no chão). Cada peça só em cima de chão firme e no lugar livre.
 * O hangarzinho é da Construcao (o Rodovias.plantasPerto), e os aviões, do mod Carros (NasPistasDeTerra).
 */
public final class ChaoDaPista {
	/** O mato morto, por leito (a fração das colunas). */
	static final double MATO_NA_PISTA = 0.015;
	static final double MATO_NA_RODA = 0.004;
	static final double MATO_NO_PATIO = 0.03;
	static final double MATO_NO_ACOSTAMENTO = 0.06;
	/** As manchas do aterro do bioma na pista e no pátio (o ruído de coluna abaixo disto). */
	static final double MANCHA = 0.22;

	private ChaoDaPista() {
	}

	/** O chão, o leito e a mobília das pistas de terra neste chunk; diz se mexeu em algo. */
	public static boolean construir(WorldGenLevel level, int x0, int z0, Rodovias rodovias) {
		List<PlantaDaPista> perto = rodovias.pistas().perto(x0, z0, x0 + 15, z0 + 15, 0);
		if (perto.isEmpty()) {
			return false;
		}
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		Desgaste d = rodovias.desgaste();
		boolean fez = false;
		for (PlantaDaPista p : perto) {
			for (int x = x0; x <= x0 + 15; x++) {
				for (int z = z0; z <= z0 + 15; z++) {
					if (p.noChao(x, z)) {
						fez |= coluna(level, pos, p, d, x, z);
					}
				}
			}
		}
		for (PlantaDaPista p : perto) {
			for (Objeto o : p.objetosEm(x0, z0, x0 + 15, z0 + 15)) {
				fez |= objeto(level, pos, p, o, x0, z0);
			}
		}
		return fez;
	}

	/** Uma coluna do chão da pista: o aterro ou o corte até o alvo e o topo pelo leito. */
	private static boolean coluna(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaPista p, Desgaste d, int x, int z) {
		// o chão real (vê as crateras e as ravinas do gerador), lido antes do primeiro bloco posto na coluna
		int chao = Estrada.chao(level, pos, x, z);
		int alvo = p.alvo(x, z, chao);
		Leito leito = p.leito(x, z);
		if (leito == null && alvo == chao) {
			return false;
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
		if (leito == null) {
			// a mistura: o bloco que já era o do chão
			level.setBlock(pos.set(x, alvo, z), topo, 2);
			return true;
		}
		if (leito == Leito.TRILHA) {
			level.setBlock(pos.set(x, alvo, z), roda(piso).defaultBlockState(), 2);
			return true;
		}
		int h = p.altura();
		BlockState base = switch (leito) {
			case ACOSTAMENTO -> topo;
			case RODA -> roda(piso).defaultBlockState();
			default -> (d.ruido(x, z, 4.0, Pistas.R_LEITO) < MANCHA ? piso.aterro : piso.acostamento).defaultBlockState();
		};
		level.setBlock(pos.set(x, h, z), base, 2);
		if (leito == Leito.LOTE) {
			return true;
		}
		boolean arenoso = piso == Piso.ARENOSO;
		boolean coberta = p.coberta(x, z, arenoso);
		if (p.buraco(x, z) && !coberta) {
			// o buraco: o ar em H, o fundo com o leito
			level.setBlock(pos.set(x, h - 1, z), base, 2);
			level.setBlock(pos.set(x, h, z), Blocks.AIR.defaultBlockState(), 2);
			return true;
		}
		if (coberta) {
			level.setBlock(pos.set(x, h, z), piso.cobertura.defaultBlockState(), 2);
			if (p.monte(x, z, arenoso) && piso.monte != null) {
				level.setBlock(pos.set(x, h + 1, z), piso.monte.defaultBlockState(), 2);
			}
			return true;
		}
		double mato = switch (leito) {
			case PISTA -> MATO_NA_PISTA;
			case RODA -> MATO_NA_RODA;
			case PATIO -> MATO_NO_PATIO;
			default -> MATO_NO_ACOSTAMENTO;
		};
		if (!p.objetoNa(x, z) && d.dado(x, z, Pistas.R_MATO) < mato) {
			BlockState arbusto = Blocks.DEAD_BUSH.defaultBlockState();
			if (arbusto.canSurvive(level, pos.set(x, h + 1, z)) && level.getBlockState(pos).isAir()) {
				level.setBlock(pos, arbusto, 2);
			}
		}
		return true;
	}

	/** O bloco das trilhas das rodas (e da trilha até a rodovia): a terra gasta pelo bioma (proposta do agente). */
	static Block roda(Piso piso) {
		return switch (piso) {
			case DE_TERRA, DE_LAMA -> Blocks.DIRT;
			case ARENOSO -> Blocks.GRAVEL;
			default -> Blocks.COARSE_DIRT;
		};
	}

	// ============================================================================================ a mobília
	private static boolean objeto(WorldGenLevel level, BlockPos.MutableBlockPos pos, PlantaDaPista p, Objeto o, int x0, int z0) {
		int h = p.altura();
		boolean noChunk = o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15;
		switch (o.coisa()) {
			case BIRUTA -> {
				return biruta(level, pos, o, h, x0, z0);
			}
			case POSTE -> {
				if (!noChunk || !firme(level, pos, o.x(), h, o.z())) {
					return false;
				}
				boolean fez = false;
				for (int y = h + 1; y <= h + o.altura(); y++) {
					// o toco: o alto partido, com as lascas (as juntas em toda parte)
					BlockState poste = o.estado() == 1 && y == h + o.altura() ? BlocosRuinas.PECA_DO_POSTE.defaultBlockState()
							.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue((o.rumo() + 2) & 3))
							.setValue(PecaDoPoste.FORMA, PecaDoPoste.Forma.TOCO) : BlocosRuinas.POSTE.defaultBlockState();
					if (!colocarSeLivre(level, pos.set(o.x(), y, o.z()), poste)) {
						break;
					}
					fez = true;
				}
				return fez;
			}
			case PNEUS, ESTRADO, TAMBOR -> {
				int y = h + o.altura();
				if (!noChunk || !firme(level, pos, o.x(), y - 1, o.z())) {
					return false;
				}
				Block b = o.coisa() == PlantaDaPista.Coisa.PNEUS ? BlocosRuinas.PNEUS
						: o.coisa() == PlantaDaPista.Coisa.ESTRADO ? BlocosTerra.TABUAS_MORTAS : BlocosRuinas.TAMBOR;
				return colocarSeLivre(level, pos.set(o.x(), y, o.z()), b.defaultBlockState());
			}
			default -> {
				return false;
			}
		}
	}

	/**
	 * A BIRUTA pelas peças da do aeroporto (PlantaDoAeroporto.pecas): de pé, o cano no chunk do pé, só em chão firme, e a biruta em cima
	 * do cano que chegou inteiro, virada para o vento (a manga sai 1 bloco para o rumo); caída, o toco no pé e o cano no chão, nas colunas
	 * que a planta decidiu (cada uma no chão firme do chunk dela).
	 */
	private static boolean biruta(WorldGenLevel level, BlockPos.MutableBlockPos pos, Objeto o, int h, int x0, int z0) {
		boolean noChunk = o.x() >= x0 && o.x() <= x0 + 15 && o.z() >= z0 && o.z() <= z0 + 15;
		PlantaDoAeroporto.Objeto comoNoAeroporto = new PlantaDoAeroporto.Objeto(PlantaDoAeroporto.Coisa.BIRUTA, o.x(), o.z(), o.altura(), o.estado(),
				o.rumo(), false, o.deitado(), 0);
		boolean emPe = noChunk && firme(level, pos, o.x(), h, o.z());
		boolean fez = false;
		for (PostesDeLuz.Peca c : PlantaDoAeroporto.pecas(comoNoAeroporto, o.altura())) {
			int x = o.x() + c.dx();
			int z = o.z() + c.dz();
			if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) {
				continue;
			}
			int y = h + 1 + c.dy();
			switch (c.parte()) {
				case POSTE -> {
					if (emPe) {
						emPe = colocarSeLivre(level, pos.set(x, y, z), Estrada.estadoDaPeca(c, false));
						fez |= emPe;
					}
				}
				case DEITADO -> {
					if (firme(level, pos, x, h, z)) {
						fez |= colocarSeLivre(level, pos.set(x, y, z), Estrada.estadoDaPeca(c, false));
					}
				}
				default -> {
				}
			}
		}
		if (emPe && o.estado() < 3) {
			Biruta.Estado e = o.estado() == 0 ? Biruta.Estado.INTEIRA : o.estado() == 1 ? Biruta.Estado.RASGADA : Biruta.Estado.SEM_PANO;
			colocarSeLivre(level, pos.set(o.x(), h + o.altura() + 1, o.z()), BlocosDoAeroporto.BIRUTA.defaultBlockState()
					.setValue(HorizontalDirectionalBlock.FACING, Direction.from2DDataValue((o.rumo() + 2) & 3)).setValue(Biruta.ESTADO, e));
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
