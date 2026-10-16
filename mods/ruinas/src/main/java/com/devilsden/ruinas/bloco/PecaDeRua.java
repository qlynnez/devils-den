package com.devilsden.ruinas.bloco;

import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Uma PEÇA DO BLOQUEIO POLICIAL (M4A3, 15/10/2026; proposta do agente): o CONE e o CAVALETE listrado, em pé ou CAÍDO (deitado no chão,
 * a ponta para o lado do FACING). A forma de cada um vem de quem registra (as duas, olhando para o norte); as outras três direções giram.
 */
public class PecaDeRua extends Letreiro {
	public static final BooleanProperty CAIDO = BooleanProperty.create("caido");
	private final Map<Direction, VoxelShape> emPe;
	private final Map<Direction, VoxelShape> caido;

	public PecaDeRua(BlockBehaviour.Properties propriedades, VoxelShape emPe, VoxelShape caido) {
		super(propriedades);
		this.emPe = Formas.nasQuatro(emPe);
		this.caido = Formas.nasQuatro(caido);
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(CAIDO, false));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, CAIDO);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return (estado.getValue(CAIDO) ? this.caido : this.emPe).get(estado.getValue(FACING));
	}
}
