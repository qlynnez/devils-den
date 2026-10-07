package com.devilsden.ruinas.bloco;

import java.util.Locale;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A LUMINÁRIA DE TETO das estações do metrô (M4A1c): a calha das lâmpadas fluorescentes, de chapa, com o difusor
 * rachado. Apagada: não há energia (a energia é a moeda do Devils Den). O EIXO é o comprimento da calha (x ou z). O
 * ESTADO: INTEIRA, colada no teto; PENDURADA, com uma ponta solta (caída 22,5° do teto, presa pela outra); CAIDA, deitada
 * no chão. Sem colisão: é só o desenho (não segura nada nem prende quem passa).
 */
public class LuminariaDeTeto extends Block {
	public enum Estado implements StringRepresentable {
		INTEIRA, PENDURADA, CAIDA;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	private static final VoxelShape INTEIRA_X = Block.box(1.0, 13.0, 5.0, 15.0, 16.0, 11.0);
	private static final VoxelShape INTEIRA_Z = Block.box(5.0, 13.0, 1.0, 11.0, 16.0, 15.0);
	private static final VoxelShape PENDURADA_X = Block.box(1.0, 7.0, 5.0, 15.0, 16.0, 11.0);
	private static final VoxelShape PENDURADA_Z = Block.box(5.0, 7.0, 1.0, 11.0, 16.0, 15.0);
	private static final VoxelShape CAIDA_X = Block.box(1.0, 0.0, 5.0, 15.0, 3.0, 11.0);
	private static final VoxelShape CAIDA_Z = Block.box(5.0, 0.0, 1.0, 11.0, 3.0, 15.0);

	public LuminariaDeTeto(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(EIXO, Direction.Axis.X).setValue(ESTADO, Estado.INTEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EIXO, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		boolean x = estado.getValue(EIXO) == Direction.Axis.X;
		return switch (estado.getValue(ESTADO)) {
			case INTEIRA -> x ? INTEIRA_X : INTEIRA_Z;
			case PENDURADA -> x ? PENDURADA_X : PENDURADA_Z;
			case CAIDA -> x ? CAIDA_X : CAIDA_Z;
		};
	}

	/** Colocada à mão: ao longo de onde o jogador olha, colada no teto. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(EIXO, contexto.getHorizontalDirection().getAxis());
	}
}
