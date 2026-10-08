package com.devilsden.ruinas.bloco;

import com.devilsden.ruinas.estrada.FormasDoTrilho;
import com.devilsden.ruinas.estrada.GeometriaDoTrilho;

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
 * (a ALTURA, com a rampa de −1 a 1 px: a curva fica na linha e no ramal, até 1 em 30; o DORMENTE, a colisão do lastro),
 * sem o trilho arrancado (na curva, sobra só o lastro) e sem item: só a geração e o /dd ferrovia vitrine o põem. Não gira
 * com a estrutura: as formas inclinadas não fecham com o giro de 90°.
 */
public class TrilhoNaCurva extends Block {
	public static final IntegerProperty FORMA = IntegerProperty.create("forma", 0, FormasDoTrilho.NA_CURVA - 1);
	/** O nível e a rampa (GeometriaDoTrilho.altura(true, nivel, rampa)): 48 valores. */
	public static final IntegerProperty ALTURA = IntegerProperty.create("altura", 0, GeometriaDoTrilho.alturas(true) - 1);

	public TrilhoNaCurva(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FORMA, 0).setValue(ALTURA, GeometriaDoTrilho.altura(true, 16, 0)).setValue(Trilho.DORMENTE,
				Trilho.Dormente.MADEIRA));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FORMA, ALTURA, Trilho.DORMENTE);
	}

	@Override
	public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Trilho.CONTORNO[1][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
		return Trilho.LASTRO[1][estado.getValue(ALTURA)];
	}

	/** A caixa do lastro cortada em 15 px, como no TRILHO: o dono nunca é opaco (GeometriaDoTrilho.TOPO_DA_OCLUSAO). */
	@Override
	public VoxelShape getOcclusionShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return Trilho.OCLUSAO[1][estado.getValue(ALTURA)];
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return Trilho.LASTRO[1][estado.getValue(ALTURA)];
	}

	/** A luz do céu desce sempre pelo dono, como no TRILHO (a luz da via: o contorno de 16 px a seguraria). */
	@Override
	public boolean propagatesSkylightDown(BlockState estado, BlockGetter mundo, BlockPos pos) {
		return true;
	}
}
