package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A bandeira rasgada no alto do mastro (M3c2), desbotada até ninguém saber de onde era: um pano fino
 * que sai do mastro para o lado do facing. Não segura ninguém (sem colisão).
 */
public class Bandeira extends Letreiro {
	private static final VoxelShape AO_LONGO_DE_Z = Block.box(7.0, 2.0, 0.0, 9.0, 16.0, 16.0);
	private static final VoxelShape AO_LONGO_DE_X = Block.box(0.0, 2.0, 7.0, 16.0, 16.0, 9.0);

	public Bandeira(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return estado.getValue(FACING).getAxis() == Direction.Axis.Z ? AO_LONGO_DE_Z : AO_LONGO_DE_X;
	}

	/** Colocada à mão no lado de um mastro, sai dele para fora. */
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext contexto) {
		Direction face = contexto.getClickedFace();
		return this.defaultBlockState().setValue(FACING, face.getAxis().isHorizontal() ? face : contexto.getHorizontalDirection().getOpposite());
	}
}
