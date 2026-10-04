package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A luminária do poste, pendurada debaixo do braço: uma caixa de metal com o vidro rachado por baixo.
 * Apagada: no ermo não há energia (a energia é a moeda do Devils Den). Ocupa só a parte de cima do
 * bloco.
 */
public class Luminaria extends Block {
	private static final VoxelShape FORMATO = Block.box(4.0, 11.0, 4.0, 12.0, 16.0, 12.0);

	public Luminaria(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return FORMATO;
	}
}
