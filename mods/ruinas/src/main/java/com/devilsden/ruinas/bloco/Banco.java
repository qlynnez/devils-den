package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O banco de chapa furada do ponto de ônibus (o mobiliário das ruas, ajuste do M4a): quem senta olha
 * para o FACING (a rua); o encosto fica atrás. Às vezes sem encosto (sorteado pela posição); quebrado,
 * o pé de um lado sumiu e o assento desceu.
 */
public class Banco extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRO("inteiro"), QUEBRADO("quebrado");

		private final String nome;

		Estado(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Estado> ESTADO = EnumProperty.create("estado", Estado.class);
	private static final Map<Direction, VoxelShape> FORMATO = Formas.nasQuatro(Shapes.or(Block.box(0, 0, 3, 16, 9, 12), Block.box(0, 9, 12, 16, 15, 13)));

	public Banco(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATO.get(estado.getValue(FACING));
	}
}
