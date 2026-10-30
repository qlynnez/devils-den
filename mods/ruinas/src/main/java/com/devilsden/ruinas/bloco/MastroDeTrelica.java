package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O MASTRO DE TRELIÇA (as antenas da base, a frente 2B da decoração parte 3, 30/10/2026; proposta do agente): o pedaço de 1 bloco da coluna
 * de treliça (os 4 montantes nos cantos de um quadrado de 8 px e o X do contraventamento nas 4 faces), de pé ou deitado (o AXIS, como a Vara:
 * o mastro partido e o caído). O desenho é do lab/gera_militar.py; o aço galvanizado com a ferrugem nas emendas.
 */
public class MastroDeTrelica extends RotatedPillarBlock {
	private static final VoxelShape EM_Y = Block.box(4, 0, 4, 12, 16, 12);
	private static final VoxelShape EM_X = Block.box(0, 0, 4, 16, 8, 12);
	private static final VoxelShape EM_Z = Block.box(4, 0, 0, 12, 8, 16);

	public MastroDeTrelica(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction.Axis a = estado.getValue(AXIS);
		return a == Direction.Axis.X ? EM_X : a == Direction.Axis.Z ? EM_Z : EM_Y;
	}
}
