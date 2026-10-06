package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O vergalhão: a barra de aço que fica para fora quando o concreto do pilar cai. Fina (2 pixels),
 * enferrujada; em pé ou deitada.
 */
public class Vergalhao extends RotatedPillarBlock {
	private static final VoxelShape EM_PE = Block.box(7.0, 0.0, 7.0, 9.0, 16.0, 9.0);
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0.0, 7.0, 7.0, 16.0, 9.0, 9.0);
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(7.0, 7.0, 0.0, 9.0, 9.0, 16.0);

	public Vergalhao(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return switch (estado.getValue(AXIS)) {
			case X -> AO_LONGO_DE_X;
			case Z -> AO_LONGO_DE_Z;
			default -> EM_PE;
		};
	}
}
