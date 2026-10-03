package com.devilsden.terra.vulcao;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Uma cratera de lava das terras vulcânicas: "pequenas e médias em formato circular, com lava no
 * interior" (pedido do dono, 03/10/2026).
 * - Raio de 3 a 5 (pequena, 60%) ou de 6 a 9 (média), com uma borda de basalto e pedra-negra
 *   levantada em volta e uma tigela funda no meio.
 * - A lava enche a tigela até um bloco abaixo do chão em volta. No fundo, debaixo da lava, fica o
 *   Respiradouro, que faz a erupção.
 * - Não nasce no alto do vulcão nem em encosta íngreme (ficaria torta): mede o desnível em 8
 *   pontos em volta e desiste se passar do limite.
 *
 * Tudo cabe a até 14 blocos da origem: dentro do limite que uma feature pode mexer.
 */
public class CrateraDeLava extends Feature<NoneFeatureConfiguration> {
	public CrateraDeLava(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		RandomSource sorte = ctx.random();
		int x = ctx.origin().getX();
		int z = ctx.origin().getZ();
		Vulcoes.Centro vulcao = Vulcoes.centro(SalDosVulcoes.de(level.getLevel()), x, z);
		if (vulcao.distancia(x, z) < Vulcoes.RAIO_TOPO + 30) {
			return false;
		}
		boolean media = sorte.nextFloat() < 0.4F;
		int raio = media ? 6 + sorte.nextInt(4) : 3 + sorte.nextInt(3);
		int borda = 2 + raio / 3;
		int alturaDaBorda = 1 + raio / 4;
		int fundo = 2 + raio / 2;
		int chao = topo(level, x, z);

		int minimo = chao;
		int maximo = chao;
		for (int k = 0; k < 8; k++) {
			double angulo = k * Math.PI / 4;
			int h = topo(level, x + (int) Math.round((raio + 1) * Math.cos(angulo)), z + (int) Math.round((raio + 1) * Math.sin(angulo)));
			minimo = Math.min(minimo, h);
			maximo = Math.max(maximo, h);
		}
		if (maximo - minimo > 3 + raio / 3) {
			return false;
		}

		int nivelDaLava = chao - 1;
		for (int dx = -raio - borda; dx <= raio + borda; dx++) {
			for (int dz = -raio - borda; dz <= raio + borda; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz);
				if (d > raio + borda) {
					continue;
				}
				int px = x + dx;
				int pz = z + dz;
				int topoAqui = topo(level, px, pz);
				if (d <= raio) {
					double t = d / raio;
					int fundoAqui = chao - (int) Math.round(fundo * (1 - t * t));
					for (int y = fundoAqui + 1; y <= Math.max(topoAqui, chao + alturaDaBorda); y++) {
						level.setBlock(new BlockPos(px, y, pz), y <= nivelDaLava ? Blocks.LAVA.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
					}
					level.setBlock(new BlockPos(px, fundoAqui, pz), parede(sorte, fundoAqui < nivelDaLava), 2);
				} else {
					double t = (d - raio) / borda;
					int alturaAqui = chao + (int) Math.round(alturaDaBorda * (1 - t));
					for (int y = topoAqui + 1; y <= alturaAqui; y++) {
						level.setBlock(new BlockPos(px, y, pz), parede(sorte, false), 2);
					}
				}
			}
		}
		level.setBlock(new BlockPos(x, chao - fundo, z), BlocosVulcao.RESPIRADOURO.defaultBlockState()
				.setValue(Respiradouro.FORCA, media ? 2 : 1), 2);
		return true;
	}

	/**
	 * O bloco do topo em (x, z). getHeight devolve o ar acima (aprendizados/getheight-do-chunk-ja-e-o-topo).
	 * Na geração, o mapa de alturas é o "_WG"; com o jogo rodando (a grande erupção abre crateras
	 * perto do jogador, mod Atmosfera), só o normal existe.
	 */
	static int topo(WorldGenLevel level, int x, int z) {
		Heightmap.Types tipo = level instanceof WorldGenRegion ? Heightmap.Types.WORLD_SURFACE_WG : Heightmap.Types.WORLD_SURFACE;
		return level.getHeight(tipo, x, z) - 1;
	}

	/** Basalto e pedra-negra; perto da lava, também bloco de magma. */
	static BlockState parede(RandomSource sorte, boolean pertoDaLava) {
		float r = sorte.nextFloat();
		if (pertoDaLava && r < 0.3F) {
			return Blocks.MAGMA_BLOCK.defaultBlockState();
		}
		return r < 0.65F ? Blocks.BASALT.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y)
				: Blocks.BLACKSTONE.defaultBlockState();
	}
}
