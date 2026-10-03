package com.devilsden.terra.vulcao;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Um foco radioativo: uma mancha de 1 a 3 blocos de raio de escória radioativa no chão, com fogo
 * verde em cima de parte dela. São os "pontos específicos" de fogo verde do pedido do dono
 * (03/10/2026). Perto do vulcão (no cone), a mancha sai maior.
 */
public class FocoRadioativo extends Feature<NoneFeatureConfiguration> {
	public FocoRadioativo(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource sorte = ctx.random();
		int x = ctx.origin().getX();
		int z = ctx.origin().getZ();
		Vulcoes.Centro vulcao = Vulcoes.centro(SalDosVulcoes.de(level.getLevel()), x, z);
		int raio = 1 + sorte.nextInt(3) + (vulcao.distancia(x, z) < Vulcoes.RAIO_CONE ? 1 : 0);
		boolean fez = false;
		for (int dx = -raio; dx <= raio; dx++) {
			for (int dz = -raio; dz <= raio; dz++) {
				if (dx * dx + dz * dz > raio * raio + sorte.nextInt(2)) {
					continue;
				}
				int px = x + dx;
				int pz = z + dz;
				BlockPos chao = new BlockPos(px, CrateraDeLava.topo(level, px, pz), pz);
				BlockState atual = level.getBlockState(chao);
				if (!atual.getFluidState().isEmpty() || !atual.isSolidRender(level, chao)) {
					continue;
				}
				level.setBlock(chao, BlocosVulcao.ESCORIA_RADIOATIVA.defaultBlockState(), 2);
				fez = true;
				if (sorte.nextFloat() < 0.4F && level.isEmptyBlock(chao.above())) {
					level.setBlock(chao.above(), BlocosVulcao.FOGO_RADIOATIVO.defaultBlockState(), 2);
				}
			}
		}
		return fez;
	}
}
