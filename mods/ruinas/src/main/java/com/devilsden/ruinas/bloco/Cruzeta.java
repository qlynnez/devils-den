package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A CRUZETA do poste de madeira (a atualização de variação, a frente 1E, 17/10/2026): a travessa de madeira de 3 blocos de través da pista,
 * com um isolador de porcelana em cada bloco. O MEIO tem o alto do tronco (a travessa corre ao longo do eixo da FACING) e guarda os fios do
 * poste (FiosBlockEntity); a PONTA é a ponta da travessa, a FACING para fora (a travessa vem do lado de dentro e acaba a 3 pixels da
 * beira).
 */
public class Cruzeta extends Letreiro implements EntityBlock {
	/** O pedaço da cruzeta. */
	public enum Parte implements StringRepresentable {
		MEIO("meio"), PONTA("ponta");

		private final String nome;

		Parte(String nome) {
			this.nome = nome;
		}

		@Override
		public String getSerializedName() {
			return this.nome;
		}
	}

	public static final EnumProperty<Parte> PARTE = EnumProperty.create("parte", Parte.class);
	/** O meio (olhando para o norte: a travessa ao longo de z): o tronco e a travessa. */
	private static final Map<Direction, VoxelShape> MEIO = Formas.nasQuatro(Shapes.or(Block.box(5, 0, 5, 11, 13, 11), Block.box(6, 9, 0, 10, 12, 16)));
	/** A ponta (olhando para o norte: a travessa vem do sul e acaba a 3 da beira do norte). */
	private static final Map<Direction, VoxelShape> PONTA = Formas.nasQuatro(Block.box(6, 9, 3, 10, 12, 16));

	public Cruzeta(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PARTE, Parte.MEIO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, PARTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(PARTE) == Parte.MEIO ? MEIO : PONTA).get(estado.getValue(FACING));
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return estado.getValue(PARTE) == Parte.MEIO ? new FiosBlockEntity(pos, estado) : null;
	}
}
