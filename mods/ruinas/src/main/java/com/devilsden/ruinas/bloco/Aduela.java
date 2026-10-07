package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * A ADUELA (M4A1c): o segmento pré-moldado de concreto do revestimento do túnel fundo do metrô (os tubos em arco), com as
 * juntas do anel, os parafusos e as manchas de infiltração. RACHADA tem a trinca e a lasca no canto.
 */
public class Aduela extends Block {
	public static final BooleanProperty RACHADA = BooleanProperty.create("rachada");

	public Aduela(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RACHADA, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RACHADA);
	}
}
