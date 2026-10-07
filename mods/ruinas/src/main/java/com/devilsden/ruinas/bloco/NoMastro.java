package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Uma peça presa no mastro da passagem de nível (o M4A1a): o sinal das duas luzes e a cruz da ferrovia. O pedaço do
 * mastro passa reto pelo meio do bloco (o cano de 4 pixels, o mesmo do POSTE) e o resto gira em 16 passos de 22,5°
 * (ROTACAO, o ROTATION_16 do jogo, na convenção do letreiro em pé: a frente olha para o rumo r × 22,5, 0 sul, 4
 * oeste, 8 norte, 12 leste; PoseDaCancela.rotacao16). A colisão é a do cano; o contorno, o do desenho.
 */
public abstract class NoMastro extends Block {
	public static final IntegerProperty ROTACAO = BlockStateProperties.ROTATION_16;
	private static final VoxelShape MASTRO = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);

	protected NoMastro(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return MASTRO;
	}

	/** Posta à mão, a frente olha para quem pôs (como o letreiro em pé do jogo). */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		return this.defaultBlockState().setValue(ROTACAO, RotationSegment.convertToSegment(contexto.getRotation() + 180.0F));
	}

	@Override
	public BlockState rotate(BlockState estado, Rotation giro) {
		return estado.setValue(ROTACAO, giro.rotate(estado.getValue(ROTACAO), 16));
	}

	@Override
	public BlockState mirror(BlockState estado, Mirror espelho) {
		return estado.setValue(ROTACAO, espelho.mirror(estado.getValue(ROTACAO), 16));
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
