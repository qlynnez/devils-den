package com.devilsden.ruinas.bloco;

import java.util.Locale;

import com.devilsden.ruinas.estrada.GeometriaDoTrilho;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O TRILHO_SOLTO (M4A1a): um pedaço de trilho de 1,75 bloco largado na berma, onde a via foi arrancada, ou no fundo do
 * vão que caiu. RUMO (0 a 15) é o giro de 22,5 em 22,5 graus na volta inteira, a partir de x, girando para z (o erguido
 * levanta a ponta para o rumo: os 16 cobrem a bússola toda, GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO); POSE é deitado no
 * chão ou erguido (encostado, uma ponta no chão e a outra a 10,7 px). O modelo é feito em código (o rumo vai no giro do
 * modelo inteiro). Não solta nada por enquanto (a sucata é o M4c).
 */
public class TrilhoSolto extends Block {
	public enum Pose implements StringRepresentable {
		DEITADO, ERGUIDO;

		@Override
		public String getSerializedName() {
			return this.name().toLowerCase(Locale.ROOT);
		}
	}

	public static final IntegerProperty RUMO = IntegerProperty.create("rumo", 0, GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO - 1);
	public static final EnumProperty<Pose> POSE = EnumProperty.create("pose", Pose.class);
	private static final VoxelShape DEITADO = Block.box(1.0, 0.0, 1.0, 15.0, 2.0, 15.0);
	private static final VoxelShape ERGUIDO = Block.box(1.0, 0.0, 1.0, 15.0, 10.0, 15.0);

	public TrilhoSolto(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(RUMO, 0).setValue(POSE, Pose.DEITADO));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(RUMO, POSE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(POSE) == Pose.ERGUIDO ? ERGUIDO : DEITADO;
	}

	/** Ao longo do olhar do jogador, arredondado para 22,5 graus (a ponta levantada do erguido para onde ele olha). */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		float yaw = contexto.getRotation();
		double x = -Mth.sin(yaw * Mth.DEG_TO_RAD), z = Mth.cos(yaw * Mth.DEG_TO_RAD);
		int rumo = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(z, x)) / 22.5), GeometriaDoTrilho.RUMOS_DO_TRILHO_SOLTO);
		return this.defaultBlockState().setValue(RUMO, rumo);
	}
}
