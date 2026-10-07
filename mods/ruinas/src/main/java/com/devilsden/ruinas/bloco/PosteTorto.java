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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O pedaço de poste dobrado (o semáforo amassado, ajuste do M4a): o cano de 4 pixels inclinado a partir
 * do pé, para o lado do FACING. "meia" é 22,5° (a ponta passa um pouco do bloco); "forte" é 45°, e a
 * ponta cai no meio do pé do bloco de cima e da frente (o próximo pedaço emenda em escada). Vai no alto
 * de um toco de POSTE reto. Quebrado, solta o POSTE.
 */
public class PosteTorto extends Letreiro {
	public enum Inclinacao implements StringRepresentable {
		MEIA("meia"), FORTE("forte");

		private final String nome;

		Inclinacao(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Inclinacao> INCLINACAO = EnumProperty.create("inclinacao", Inclinacao.class);
	private static final Map<Direction, VoxelShape> MEIA = Formas.nasQuatro(Shapes.or(Block.box(6, 0, 2, 10, 8, 11), Block.box(6, 8, -1, 10, 16, 7),
			Block.box(6, 16, -4, 10, 22, 4)));
	private static final Map<Direction, VoxelShape> FORTE = Formas.nasQuatro(Shapes.or(Block.box(6, 0, 1, 10, 4, 11), Block.box(6, 4, -3, 10, 8, 7),
			Block.box(6, 8, -7, 10, 12, 3), Block.box(6, 12, -11, 10, 16, -1)));

	public PosteTorto(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(INCLINACAO, Inclinacao.MEIA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, INCLINACAO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(INCLINACAO) == Inclinacao.FORTE ? FORTE : MEIA).get(estado.getValue(FACING));
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
