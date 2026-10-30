package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * A CALÇADA DE CADA LOTE, o bloco inteiro (a decoração parte 3, a onda 2, a frente 2R, 30/10/2026; a calcada_de_cada_lote, RU 34; ⚑ proposta
 * do agente): o retalho da calçada brasileira, o material que o dono de cada lote escolheu. O MATERIAL (0 a 20: o ladrilho hidráulico em 4
 * desenhos × 3 cores, a pedra portuguesa das ondas e a geométrica, a lajota vermelha, o caco, o concreto com as juntas e a terra batida dos 4
 * chãos) e o DESGASTE (0 inteiro, 1 as peças faltando, 2 rachado, 3 remendado de cimento). O mesmo formato do bloco de calçada de hoje (o cubo
 * inteiro): quem pousa nela (o lixo, os miúdos, as peças da rua, a moto) assenta como antes. A laje é a LajeDaCalcadaDoLote.
 */
public class CalcadaDoLote extends Block {
	public static final IntegerProperty MATERIAL = IntegerProperty.create("material", 0, 20);
	public static final IntegerProperty DESGASTE = IntegerProperty.create("desgaste", 0, 3);

	public CalcadaDoLote(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(MATERIAL, 0).setValue(DESGASTE, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(MATERIAL, DESGASTE);
	}
}
