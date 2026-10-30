package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A ÂNCORA DO ESTAI (as antenas da base, a frente 2B da decoração parte 3, 30/10/2026; proposta do agente): o bloco de concreto de 12 × 8 ×
 * 12 px com o olhal de aço em cima, a 8 do pé do mastro estaiado, que guarda os estais (o FiosBlockEntity: a ponta de baixo de cada cabo é
 * o olhal; a de cima, o mastro). Sem palavra.
 */
public class AncoraDoEstai extends Block implements EntityBlock {
	private static final VoxelShape FORMA = Shapes.or(Block.box(2, 0, 2, 14, 8, 14), Block.box(7, 8, 7, 9, 10, 9));

	public AncoraDoEstai(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMA;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new FiosBlockEntity(pos, estado);
	}
}
