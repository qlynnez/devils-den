package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Um bloco menor que o cubo, sem direção: a pilha de pneus e o tambor de óleo (M3c2). */
public class Forma extends Block {
	private final VoxelShape formato;

	public Forma(BlockBehaviour.Properties propriedades, VoxelShape formato) {
		super(propriedades);
		this.formato = formato;
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.formato;
	}
}
