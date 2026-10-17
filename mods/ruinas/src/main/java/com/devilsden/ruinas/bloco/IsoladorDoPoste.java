package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O BLOCO DO ALTO QUE GUARDA OS FIOS (a atualização de variação, a frente 1E, 17/10/2026; FiosBlockEntity): o ISOLADOR do poste de metal
 * da rede (a mão-francesa curta no alto do cotovelo, com os dois isoladores de través da pista, ao longo do eixo da FACING) e a PONTA DA
 * TORRE de alta tensão (o mastro do para-raios no alto da torre, que guarda os cabos dos dois meios-vãos). O mesmo bloco, a forma de cada
 * um.
 */
public class IsoladorDoPoste extends Letreiro implements EntityBlock {
	private final Map<Direction, VoxelShape> formas;

	public IsoladorDoPoste(BlockBehaviour.Properties propriedades, VoxelShape norte) {
		super(propriedades);
		this.formas = Formas.nasQuatro(norte);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.formas.get(estado.getValue(FACING));
	}

	@Override
	public boolean isPathfindable(BlockState estado, BlockGetter mundo, BlockPos pos, PathComputationType tipo) {
		return false;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
		return new FiosBlockEntity(pos, estado);
	}
}
