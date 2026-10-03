package com.devilsden.terra.vulcao;

import com.devilsden.terra.fluido.FluidosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A bomba de lava que a erupção atira (Erupcao). Voa como bloco caindo, com a cara do bloco de
 * magma, e ao cair vira LAVA PASSAGEIRA, que some sozinha depois de um tempo: a lava da erupção
 * não fica para sempre nem se espalha pelo bioma (pedido do dono, 03/10/2026).
 *
 * Se cair dentro de um líquido (a lava da própria cratera), devolve o líquido: senão as erupções
 * secariam as crateras aos poucos. Não tem item: não se pega nem se coloca.
 */
public class BombaDeLava extends Block implements Fallable {
	public BombaDeLava(Properties propriedades) {
		super(propriedades);
	}

	@Override
	public void onLand(Level level, BlockPos pos, BlockState bomba, BlockState substituido, FallingBlockEntity entidade) {
		if (!substituido.getFluidState().isEmpty()) {
			level.setBlock(pos, substituido, 3);
			return;
		}
		level.setBlock(pos, FluidosTerra.BLOCO_LAVA_PASSAGEIRA.defaultBlockState(), 3);
		level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 1.0F, 0.8F + level.random.nextFloat() * 0.4F);
	}
}
