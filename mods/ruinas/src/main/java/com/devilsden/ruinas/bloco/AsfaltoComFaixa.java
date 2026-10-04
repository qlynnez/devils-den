package com.devilsden.ruinas.bloco;

import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * Asfalto com a faixa amarela do meio da pista, desbotada. A faixa corre ao longo do eixo X ou Z
 * (a propriedade "axis"); colocado à mão, segue para onde o jogador olha.
 */
public class AsfaltoComFaixa extends Block {
	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;

	public AsfaltoComFaixa(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(EIXO, Direction.Axis.Z));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EIXO);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(EIXO, contexto.getHorizontalDirection().getAxis());
	}

	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		if (rotacao == Rotation.CLOCKWISE_90 || rotacao == Rotation.COUNTERCLOCKWISE_90) {
			return estado.setValue(EIXO, estado.getValue(EIXO) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
		}
		return estado;
	}
}
