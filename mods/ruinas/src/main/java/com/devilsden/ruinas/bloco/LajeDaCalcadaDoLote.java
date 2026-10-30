package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * A LAJE DA CALÇADA DE CADA LOTE (a frente 2R, 30/10/2026): a mesma laje da calçada de hoje (a SlabBlock de baixo, o meio-fio meio bloco acima
 * da pista), no material e no desgaste do lote (CalcadaDoLote.MATERIAL e DESGASTE). Por ser SlabBlock, a decoração reconhece a laje (a camada
 * fina do lixo, Mobiliar.cabeNaLaje) e o mobiliário das ruas a troca pela sapata de concreto debaixo das peças em pé, como a de antes.
 */
public class LajeDaCalcadaDoLote extends SlabBlock {
	public LajeDaCalcadaDoLote(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.defaultBlockState().setValue(CalcadaDoLote.MATERIAL, 0).setValue(CalcadaDoLote.DESGASTE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(CalcadaDoLote.MATERIAL, CalcadaDoLote.DESGASTE);
	}
}
