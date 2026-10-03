package com.devilsden.terra.fluido;

import java.util.function.Supplier;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;

/**
 * A lava passageira: a lava que a erupção espalha (vulcao/Erupcao, vulcao/BombaDeLava). É lava do
 * jogo em tudo (aparência, queimadura, fogo em volta, pedra com água), menos numa coisa: a fonte
 * SOME sozinha. A cada tick aleatório (em média um a cada 68 s), há CHANCE_DE_SUMIR de a fonte
 * virar ar; sem a fonte, a lava que escorreu dela seca. Em média, some em ~2 min.
 * Pedido do dono (03/10/2026): "a lava deve desaparecer eventualmente".
 *
 * Só a fonte muda: a parte que escorre é a de MagmaToxico, que já é lava com outra identidade.
 */
public class LavaPassageira extends MagmaToxico.Parada {
	static final float CHANCE_DE_SUMIR = 0.5F;

	public LavaPassageira(Supplier<FlowingFluid> parada, Supplier<FlowingFluid> corrente, Supplier<Item> balde, Supplier<Block> bloco) {
		super(parada, corrente, balde, bloco);
	}

	@Override
	public void randomTick(Level level, BlockPos pos, FluidState estado, RandomSource sorte) {
		super.randomTick(level, pos, estado, sorte);
		if (sorte.nextFloat() < CHANCE_DE_SUMIR && level.getFluidState(pos).getType() == this) {
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
		}
	}
}
