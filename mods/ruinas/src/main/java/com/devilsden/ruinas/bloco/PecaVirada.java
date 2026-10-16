package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Um bloco menor que o cubo, com a frente (FACING): a BARREIRA de concreto do bloqueio e o HOLOFOTE apagado da guarita (M4A3, 15/10/2026).
 * A forma vem de quem registra, olhando para o norte.
 */
public class PecaVirada extends Letreiro {
	private final Map<Direction, VoxelShape> formas;

	public PecaVirada(BlockBehaviour.Properties propriedades, VoxelShape norte) {
		super(propriedades);
		this.formas = Formas.nasQuatro(norte);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return this.formas.get(estado.getValue(FACING));
	}
}
