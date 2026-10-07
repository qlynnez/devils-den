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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A cobertura do ponto de ônibus da metrópole (o mobiliário das ruas, ajuste do M4a): a chapa ondulada
 * encostada no FUNDO do bloco (os pilares de baixo encostam nela; caída, deita no chão). Na fileira da
 * frente, a testeira colorida desce para o lado do FACING (a rua). torta: a frente cedeu 22,5°.
 */
public class Cobertura extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRA("inteira"), TORTA("torta");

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
	public static final BooleanProperty FRENTE = BooleanProperty.create("frente");
	private static final VoxelShape CHAPA = Block.box(0, 0, 0, 16, 2, 16);
	private static final Map<Direction, VoxelShape> COM_TESTEIRA = Formas.nasQuatro(Shapes.or(CHAPA, Block.box(0, -3, 0, 16, 2, 1)));

	public Cobertura(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRA).setValue(FRENTE, true));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO, FRENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(FRENTE) ? COM_TESTEIRA.get(estado.getValue(FACING)) : CHAPA;
	}
}
