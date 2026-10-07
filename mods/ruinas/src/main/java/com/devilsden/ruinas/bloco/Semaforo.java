package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A cabeça do semáforo apagado (o mobiliário das ruas, ajuste do M4a; o dono pediu, em 06/10/2026,
 * semáforos "desativados por falta de energia, danos, amassados ou até totalmente destruídos, restando
 * apenas a estrutura de ferro"). A caixa preta com as três lentes apagadas olha para o FACING.
 * - pendurado: presa debaixo do braço (o POSTE deitado do bloco de cima), pelo gancho; senão, sentada
 *   no alto do poste (a coluna simples);
 * - estado: inteiro (as lentes apagadas; algumas quebradas, sorteado pela posição), torto (balança no
 *   gancho, ou tombou no poste), carcaca (só a caixa, sem as lentes) ou caido (deitado no chão).
 * O poste e o braço são o POSTE da iluminação; o poste dobrado e o deitado no chão, PosteTorto e PosteCaido.
 */
public class Semaforo extends Letreiro {
	public enum Estado implements StringRepresentable {
		INTEIRO("inteiro"), TORTO("torto"), CARCACA("carcaca"), CAIDO("caido");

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
	public static final BooleanProperty PENDURADO = BooleanProperty.create("pendurado");
	private static final Map<Direction, VoxelShape> NO_POSTE = Formas.nasQuatro(Shapes.or(Block.box(5, 0, 6, 11, 16, 10), Block.box(5, 5, 3, 11, 16, 6)));
	private static final Map<Direction, VoxelShape> NO_GANCHO = Formas.nasQuatro(Shapes.or(Block.box(5, 0, 6, 11, 16, 10), Block.box(5, 5, 3, 11, 16, 6),
			Block.box(7, 16, 7, 9, 22, 9)));
	private static final Map<Direction, VoxelShape> NO_CHAO = Formas.nasQuatro(Block.box(5, 0, 0, 11, 4, 16));

	public Semaforo(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(ESTADO, Estado.INTEIRO)
				.setValue(PENDURADO, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, ESTADO, PENDURADO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction lado = estado.getValue(FACING);
		if (estado.getValue(ESTADO) == Estado.CAIDO) {
			return NO_CHAO.get(lado);
		}
		return (estado.getValue(PENDURADO) ? NO_GANCHO : NO_POSTE).get(lado);
	}

	/** Posta à mão debaixo de um braço (o POSTE deitado, ou a ponta e a abraçadeira dele: PecaDoPoste), fica pendurada nele. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		BlockState acima = contexto.getLevel().getBlockState(contexto.getClickedPos().above());
		boolean braco = acima.getBlock() instanceof Poste && acima.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y
				|| acima.getBlock() instanceof PecaDoPoste;
		return super.getStateForPlacement(contexto).setValue(PENDURADO, braco);
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
