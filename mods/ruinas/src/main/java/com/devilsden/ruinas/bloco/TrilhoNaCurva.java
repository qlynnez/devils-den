package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.FormasDoTrilho;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * O TRILHO_NA_CURVA (M4A1a): o bloco dono das 72 formas de curva (as 40 cordas e as 32 dobras de FormasDoTrilho; FORMA é a
 * forma global − 4). ⚑ O número da FORMA fica salvo no chunk: a ordem da tabela é contrato. Igual ao TRILHO no resto
 * (NIVEL, DORMENTE, a colisão do lastro), sem o trilho arrancado (na curva, sobra só o lastro) e sem item: só a geração e
 * o /dd ferrovia vitrine o põem. Não gira com a estrutura: as formas inclinadas não fecham com o giro de 90°.
 */
public class TrilhoNaCurva extends Block {
	public static final IntegerProperty FORMA = IntegerProperty.create("forma", 0, FormasDoTrilho.NA_CURVA - 1);

	public TrilhoNaCurva(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FORMA, 0).setValue(Trilho.NIVEL, 0).setValue(Trilho.DORMENTE,
				Trilho.Dormente.MADEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FORMA, Trilho.NIVEL, Trilho.DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Trilho.CONTORNO[estado.getValue(Trilho.NIVEL)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Trilho.LASTRO[estado.getValue(Trilho.NIVEL)];
	}

	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return Trilho.LASTRO[estado.getValue(Trilho.NIVEL)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return Trilho.LASTRO[estado.getValue(Trilho.NIVEL)];
	}
}
