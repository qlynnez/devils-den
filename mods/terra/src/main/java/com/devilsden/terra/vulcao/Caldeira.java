package com.devilsden.terra.vulcao;

import com.devilsden.terra.fluido.FluidosTerra;
import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A caldeira no topo do vulcão: uma tigela de RAIO blocos cheia de magma radioativo, com a borda de
 * pedra-negra e escória radioativa onde queima o fogo verde. É o coração da "terra vulcânica
 * radioativa" (pedido do dono, 03/10/2026). No fundo, o Respiradouro de força 3: as erupções
 * grandes. A coluna de fumaça vem de FumacaDoVulcao.
 *
 * Roda em todo chunk do bioma vulcânico, mas só faz algo no chunk que contém o centro do vulcão. A
 * caldeira cabe a até 15 blocos do centro: dentro do limite que uma feature pode mexer.
 */
public class Caldeira extends Feature<NoneFeatureConfiguration> {
	static final int RAIO = 12;
	static final int BORDA = 3;
	static final int FUNDO = 10;

	public Caldeira(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource sorte = ctx.random();
		BlockPos origem = ctx.origin();
		Vulcoes.Centro vulcao = Vulcoes.centro(SalDosVulcoes.de(level.getLevel()), origem.getX(), origem.getZ());
		if (vulcao.x() >> 4 != origem.getX() >> 4 || vulcao.z() >> 4 != origem.getZ() >> 4) {
			return false;
		}
		int x = vulcao.x();
		int z = vulcao.z();
		int chao = CrateraDeLava.topo(level, x, z);
		int nivel = chao - 3;
		for (int dx = -RAIO - BORDA; dx <= RAIO + BORDA; dx++) {
			for (int dz = -RAIO - BORDA; dz <= RAIO + BORDA; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > RAIO + BORDA) {
					continue;
				}
				int px = x + dx;
				int pz = z + dz;
				int topoAqui = CrateraDeLava.topo(level, px, pz);
				if (d <= RAIO) {
					double t = d / RAIO;
					int fundoAqui = chao - (int) Math.round(FUNDO * (1 - t * t)) - 1;
					for (int y = fundoAqui + 1; y <= Math.max(topoAqui, chao + 2); y++) {
						level.setBlock(new BlockPos(px, y, pz), y <= nivel
								? FluidosTerra.BLOCO_MAGMA_RADIOATIVO.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
					}
					level.setBlock(new BlockPos(px, fundoAqui, pz), CrateraDeLava.parede(sorte, true), 2);
				} else {
					// A borda: sobe até 2 acima do platô, de pedra-negra com escória e fogo verde.
					int alturaAqui = Math.max(topoAqui, chao + (int) Math.round(2 * (1 - (d - RAIO) / BORDA)));
					for (int y = topoAqui + 1; y <= alturaAqui; y++) {
						level.setBlock(new BlockPos(px, y, pz), Blocks.BLACKSTONE.defaultBlockState(), 2);
					}
					if (sorte.nextFloat() < 0.4F) {
						level.setBlock(new BlockPos(px, alturaAqui, pz), BlocosVulcao.ESCORIA_RADIOATIVA.defaultBlockState(), 2);
						if (sorte.nextFloat() < 0.5F) {
							level.setBlock(new BlockPos(px, alturaAqui + 1, pz), BlocosVulcao.FOGO_RADIOATIVO.defaultBlockState(), 2);
						}
					}
				}
			}
		}
		level.setBlock(new BlockPos(x, chao - FUNDO - 1, z), BlocosVulcao.RESPIRADOURO.defaultBlockState().setValue(Respiradouro.FORCA, 3), 2);
		return true;
	}
}
