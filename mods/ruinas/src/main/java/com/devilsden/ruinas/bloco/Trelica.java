package com.devilsden.ruinas.bloco;

import java.util.Locale;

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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A TRELICA (M4A1a): o painel de aço da parede da ponte treliçada (a Warren), 2 px de espessura no meio do bloco, com a
 * barra diagonal de canto a canto (a textura de recorte: o resto é vão). "axis" é o eixo da parede; PECA é a barra que
 * SOBE, a que DESCE e a CRUZ (as duas). A convenção vale pelo MUNDO: a SOBE sobe para +x no eixo x e para +z no eixo z
 * (o blockstate gira o modelo y = 90, que leva +x para +z); a DESCE, o contrário. Quem olha a parede do eixo x de +z, ou
 * a do eixo z de −x, vê a SOBE subir para a direita (⛑ 07/10/2026, a revisão da rodada 1b: "olhando de +x" estava
 * errado, de +x ela sobe para a esquerda). Em fila, as diagonais emendam de bloco a bloco: a Warren põe a SOBE onde a
 * altura cresce com a coordenada da parede.
 */
public class Trelica extends Block {
	public enum PecaDaTrelica implements StringRepresentable {
		SOBE, DESCE, CRUZ;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final EnumProperty<Direction.Axis> EIXO = BlockStateProperties.HORIZONTAL_AXIS;
	public static final EnumProperty<PecaDaTrelica> PECA = EnumProperty.create("peca", PecaDaTrelica.class);
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0.0, 0.0, 7.0, 16.0, 16.0, 9.0);
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(7.0, 0.0, 0.0, 9.0, 16.0, 16.0);

	public Trelica(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(EIXO, Direction.Axis.X).setValue(PECA, PecaDaTrelica.SOBE));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(EIXO, PECA);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(EIXO) == Direction.Axis.Z ? AO_LONGO_DE_Z : AO_LONGO_DE_X;
	}

	/** A parede de través ao olhar do jogador. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(EIXO, contexto.getHorizontalDirection().getClockWise().getAxis());
	}

	@Override
	public BlockState rotate(BlockState estado, Rotation rotacao) {
		if (rotacao == Rotation.CLOCKWISE_90 || rotacao == Rotation.COUNTERCLOCKWISE_90) {
			return estado.setValue(EIXO, estado.getValue(EIXO) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
		}
		return estado;
	}
}
