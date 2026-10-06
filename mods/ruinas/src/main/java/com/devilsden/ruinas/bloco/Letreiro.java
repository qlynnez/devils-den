package com.devilsden.ruinas.bloco;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * O letreiro de um estabelecimento (M3c2): a caixa de metal com o desenho dele (a cruz, a bomba, o
 * carrinho...) nas duas faces, a da frente (facing) e a de trás, para servir também de placa para fora
 * da parede. Colocado à mão, a frente fica virada para quem colocou.
 */
public class Letreiro extends HorizontalDirectionalBlock {
	public Letreiro(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(FACING, contexto.getHorizontalDirection().getOpposite());
	}
}
