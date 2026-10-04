package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um pedaço de poste de iluminação: um cano de metal enferrujado, de 4 pixels de grossura. Em pé
 * (eixo Y) é o poste; deitado (X ou Z) é o braço que segura a luminária, ou o poste caído. O
 * formato de colisão é o do cano, não o do bloco inteiro.
 */
public class Poste extends RotatedPillarBlock {
	private static final VoxelShape EM_PE = Block.box(6.0, 0.0, 6.0, 10.0, 16.0, 10.0);
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0.0, 6.0, 6.0, 16.0, 10.0, 10.0);
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(6.0, 6.0, 0.0, 10.0, 10.0, 16.0);

	public Poste(BlockBehaviour.Properties propriedades) {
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

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}
}
