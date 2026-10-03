package com.devilsden.terra;

import com.mojang.serialization.Codec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * A árvore morta: um tronco seco, sem nenhuma folha, às vezes torto, com alguns galhos quebrados.
 * Um quarto delas é só um toco (1 a 2 blocos). Tudo cabe a até 4 blocos do ponto de origem, dentro
 * do limite que uma feature pode mexer sem invadir chunks não gerados.
 */
public class ArvoreMorta extends Feature<NoneFeatureConfiguration> {
	public ArvoreMorta(Codec<NoneFeatureConfiguration> codec) {
		super(codec);
	}

	@Override
	public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
		WorldGenLevel level = ctx.level();
		BlockPos base = ctx.origin();
		RandomSource sorte = ctx.random();
		if (!level.getBlockState(base.below()).isFaceSturdy(level, base.below(), Direction.UP) || !podeColocar(level, base)) {
			return false;
		}
		boolean toco = sorte.nextFloat() < 0.25F;
		int altura = toco ? 1 + sorte.nextInt(2) : 4 + sorte.nextInt(5);
		Direction torto = !toco && sorte.nextFloat() < 0.4F ? Direction.Plane.HORIZONTAL.getRandomDirection(sorte) : null;
		BlockState vertical = BlocosTerra.TRONCO_MORTO.defaultBlockState();
		BlockPos.MutableBlockPos p = base.mutable();
		for (int i = 0; i < altura; i++) {
			if (torto != null && i == altura / 2 + 1) {
				p.move(torto);
			}
			if (!podeColocar(level, p)) {
				break;
			}
			level.setBlock(p, vertical, 2);
			if (!toco && i >= 2 && i < altura - 1 && sorte.nextFloat() < 0.35F) {
				this.galho(level, sorte, p.immutable());
			}
			p.move(Direction.UP);
		}
		if (!toco && sorte.nextBoolean()) {
			this.galho(level, sorte, p.below().immutable());
		}
		return true;
	}

	/** Um galho seco de 1 a 3 blocos para um lado, às vezes subindo. */
	private void galho(WorldGenLevel level, RandomSource sorte, BlockPos de) {
		Direction lado = Direction.Plane.HORIZONTAL.getRandomDirection(sorte);
		BlockState deitado = BlocosTerra.TRONCO_MORTO.defaultBlockState().setValue(RotatedPillarBlock.AXIS, lado.getAxis());
		BlockPos.MutableBlockPos p = de.mutable();
		int comprimento = 1 + sorte.nextInt(3);
		for (int i = 0; i < comprimento; i++) {
			p.move(lado);
			if (i > 0 && sorte.nextFloat() < 0.3F) {
				p.move(Direction.UP);
			}
			if (!podeColocar(level, p)) {
				return;
			}
			level.setBlock(p, deitado, 2);
		}
	}

	private static boolean podeColocar(WorldGenLevel level, BlockPos p) {
		BlockState estado = level.getBlockState(p);
		return estado.isAir() || estado.canBeReplaced();
	}
}
