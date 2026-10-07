package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A faixa de pedestre (o mobiliário das ruas, ajuste do M4a, pedido do dono de 06/10/2026: "aqui e ali,
 * sem saturar"): o PRÓPRIO asfalto da rua, pintado. Não é uma camada por cima: a altura da rua, a
 * colisão e o que os carros enxergam não mudam. O piso é o asfalto do bioma (o deserto continua
 * arenoso por baixo da tinta) e, na rua em meio bloco, a faixa é a laje (laje=true).
 * A listra corre ao longo do eixo da rua ("axis"): lado a lado, os blocos fazem a zebra. O desgaste
 * da tinta é sorteado pela posição no blockstate (nenhum bloco igual ao vizinho).
 * Quebrada, solta o asfalto (ou a laje) do piso: a tinta não se aproveita.
 */
public class FaixaDePedestre extends Block {
	/** O asfalto debaixo da tinta, um para cada asfalto do bioma. */
	public enum Piso implements StringRepresentable {
		ASFALTO("asfalto"), RACHADO("rachado"), ARENOSO("arenoso"), EMPOEIRADO("empoeirado");

		private final String nome;

		Piso(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Piso> PISO = EnumProperty.create("piso", Piso.class);
	public static final BooleanProperty LAJE = BooleanProperty.create("laje");
	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	private static final VoxelShape MEIO_BLOCO = Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);

	public FaixaDePedestre(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(PISO, Piso.ASFALTO).setValue(LAJE, false).setValue(EIXO, Direction.Axis.Z));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(PISO, LAJE, EIXO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(LAJE) ? MEIO_BLOCO : Shapes.block();
	}

	/** Como a laje do jogo (SlabBlock): a luz passa pela metade de cima. */
	@Override
	public boolean useShapeForLightOcclusion(BlockState estado) {
		return estado.getValue(LAJE);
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
