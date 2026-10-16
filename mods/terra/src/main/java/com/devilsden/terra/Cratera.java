package com.devilsden.terra;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Uma cratera pequena no leito seco (pedido do dono: "um terreno mais destruído, com crateras"):
 * uma tigela de 4 a 9 blocos de raio e 2 a 4 de fundo, com borda levantada de cascalho e rocha
 * destruída, e alguns pedaços soltos em volta. NÃO são as crateras das bombas (mod Crateras, M5):
 * estas são cicatrizes menores do terreno.
 *
 * Tudo cabe a até 13 blocos da origem: dentro do limite que uma feature pode mexer. Por isso ela passa para os chunks vizinhos, e a
 * que encosta no TERRENO RESERVADO (o chão aplainado das metrópoles: TerrenoReservado) não nasce, inteira (11/10/2026).
 */
public class Cratera extends Feature<NoneFeatureConfiguration> {
	public Cratera(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		BlockPos centro = ctx.origin();
		RandomSource sorte = ctx.random();
		int raio = 4 + sorte.nextInt(6);
		int fundo = 2 + sorte.nextInt(3);
		// a cratera inteira (a tigela, a borda e os pedaços em volta: até raio + 4) longe do terreno reservado, senão nenhum bloco dela (o
		// vizinho já pronto ficaria com o escombro voando no chão de antes: TerrenoReservado)
		if (TerrenoReservado.reservado(level, centro.getX() - raio - 4, centro.getZ() - raio - 4, centro.getX() + raio + 4, centro.getZ() + raio + 4)) {
			return false;
		}
		for (int dx = -raio - 4; dx <= raio + 4; dx++) {
			for (int dz = -raio - 4; dz <= raio + 4; dz++) {
				double d = Math.sqrt(dx * dx + dz * dz) / raio;
				int x = centro.getX() + dx;
				int z = centro.getZ() + dz;
				// ⚠ No mundo em geração, getHeight devolve o AR acima do chão (aprendizados/getheight-do-chunk-ja-e-o-topo).
				int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, x, z) - 1;
				if (d < 1.0) {
					int cavar = (int) Math.round(fundo * (1.0 - d * d));
					for (int i = 0; i < cavar; i++) {
						level.setBlock(new BlockPos(x, topo - i, z), Blocks.AIR.defaultBlockState(), 2);
					}
					if (cavar > 0) {
						level.setBlock(new BlockPos(x, topo - cavar, z), sorte.nextFloat() < 0.3F ? escombro(sorte) : Blocks.GRAVEL.defaultBlockState(), 2);
					}
				} else if (d < 1.35 && sorte.nextFloat() < 0.75F) {
					level.setBlock(new BlockPos(x, topo + 1, z), escombro(sorte), 2);
				} else if (d < 1.9 && sorte.nextFloat() < 0.06F) {
					level.setBlock(new BlockPos(x, topo + 1, z), escombro(sorte), 2);
				}
			}
		}
		return true;
	}

	private static BlockState escombro(RandomSource sorte) {
		Block[] opcoes = {Blocks.GRAVEL, BlocosTerra.ROCHA_DESTRUIDA, Blocks.PACKED_MUD, Blocks.COBBLESTONE};
		return opcoes[sorte.nextInt(opcoes.length)].defaultBlockState();
	}
}
