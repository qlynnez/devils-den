package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O toldo listrado da loja, desbotado e rasgado (M3c2): a lona presa no alto da parede, descendo para
 * o lado do facing. Ocupa só a parte de cima do bloco: passa-se por baixo.
 */
public class Toldo extends Letreiro {
	private static final VoxelShape FORMATO = Block.box(0.0, 9.0, 0.0, 16.0, 16.0, 16.0);

	public Toldo(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATO;
	}
}
