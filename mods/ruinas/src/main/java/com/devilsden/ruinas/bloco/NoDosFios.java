package com.devilsden.ruinas.bloco;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O NÓ DOS FIOS (a base 7 da decoração parte 3, a frente 2B, 30/10/2026; proposta do agente): o segurador dos fios cujas PONTAS ficam FORA
 * DOS POSTES DA REDE (a fita zebrada entre dois cones, o cabo do gerador no chão até a barraca, o estai frouxo do mastro partido, o X da fita
 * na porta). É a célula de ar ao lado da ponta que guarda o FiosBlockEntity: não se vê (RenderShape.INVISIBLE), não tem contorno nem colisão
 * (não se mira nem se esbarra), não tapa a luz e é substituível (o jogador põe um bloco por cima, e os fios dele somem com o nó). Não dá item.
 */
public class NoDosFios extends Block implements EntityBlock {
	public NoDosFios(BlockBehaviour.Properties propriedades) {
		super(propriedades);
	}

	@Override
	public RenderShape getRenderShape(BlockState estado) {
		return RenderShape.INVISIBLE;
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Shapes.empty();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Shapes.empty();
	}

	@Override
	public boolean propagatesSkylightDown(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return true;
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return true;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new FiosBlockEntity(pos, estado);
	}
}
