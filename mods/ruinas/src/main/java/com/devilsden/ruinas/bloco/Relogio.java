package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O RELÓGIO PARADO da estação (M4A1b): a caixa de metal (como a do Letreiro) com o mostrador branco sujo nas duas faces, os
 * ponteiros parados numa de quatro horas (HORA, de 0 a 3; a Construcao sorteia pela semente da estação), o vidro trincado.
 * Sem número nem palavra: os traços das horas. Não há energia, e o tempo parou ali.
 */
public class Relogio extends Letreiro {
	public static final IntegerProperty HORA = IntegerProperty.create("hora", 0, 3);

	public Relogio(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(HORA, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(HORA);
	}
}
