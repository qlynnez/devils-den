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
 * A VARA da estrutura das barracas e dos varais (17/10/2026; proposta do agente): o pau descascado de 3 px, de pé (eixo Y: o pé da
 * cumeeira, o poste do varal) ou deitado (X ou Z). O modelo sai do lab/gera_militar.py.
 */
public class Vara extends RotatedPillarBlock {
	private static final VoxelShape EM_Y = Block.box(6.5, 0, 6.5, 9.5, 16, 9.5);
	private static final VoxelShape EM_X = Block.box(0, 6.5, 6.5, 16, 9.5, 9.5);
	private static final VoxelShape EM_Z = Block.box(6.5, 6.5, 0, 9.5, 9.5, 16);

	public Vara(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		Direction.Axis a = estado.getValue(AXIS);
		return a == Direction.Axis.X ? EM_X : a == Direction.Axis.Z ? EM_Z : EM_Y;
	}
}
