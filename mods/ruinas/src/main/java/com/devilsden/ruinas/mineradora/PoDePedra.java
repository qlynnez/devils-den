package com.devilsden.ruinas.mineradora;

import com.devilsden.ruinas.bloco.Camadas;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * O PÓ DE PEDRA (a decoração parte 3, a frente 1M): as camadas de 2 px do cascalho das Ruínas (Camadas: a pilha cônica sem degrau) e, desde
 * a revisão de 18/10/2026, a ROCHA da mina (PedraDaMina.ROCHA: o pó do granito, do basalto ou do calcário, "as 3 cores de rocha" da lista
 * 3.7). Na mão, as camadas se completam como as do cascalho, na mesma rocha.
 */
public class PoDePedra extends Camadas {
	public PoDePedra(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(PedraDaMina.ROCHA, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(PedraDaMina.ROCHA);
	}
}
