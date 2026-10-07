package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O poste deitado NO CHÃO (o semáforo caído, ajuste do M4a): o mesmo cano do POSTE, de 4 pixels, mas
 * encostado no fundo do bloco. O POSTE deitado fica na meia altura (é o braço) e, no chão, flutuaria.
 * "axis" é o eixo do cano. Quebrado, solta o POSTE.
 */
public class PosteCaido extends Block {
	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0.0, 0.0, 6.0, 16.0, 4.0, 10.0);
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(6.0, 0.0, 0.0, 10.0, 4.0, 16.0);

	public PosteCaido(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(EIXO, Direction.Axis.X));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EIXO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(EIXO) == Direction.Axis.Z ? AO_LONGO_DE_Z : AO_LONGO_DE_X;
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
