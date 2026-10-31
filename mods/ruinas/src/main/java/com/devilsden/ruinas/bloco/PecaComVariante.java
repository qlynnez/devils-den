package com.devilsden.ruinas.bloco;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A PECA COM FORMA E VARIANTE (a decoração parte 3, a frente 3O, 31/10/2026; proposta do agente): a PecaComForma (a FACING e a FORMA de 0 a
 * 7) com a VARIANTE de 0 a 3, um segundo índice que cada bloco diz o que é (a cor da bomba e da bombona, a ferrugem da bobina, o porte do
 * carretel, a PARTE do pneu gigante e da porteira, a parte e a cor da peneira). O contorno e a colisão são os da forma (a variante não muda o
 * corpo). As formas e as variantes de cada bloco estão no javadoc do registro (BlocosDaIndustria, BlocosDaEnergia, BlocosDaMineradora,
 * BlocosDaCerca) e o desenho no lab/obras_3o.py.
 */
public class PecaComVariante extends PecaComForma {
	public static final IntegerProperty VARIANTE = IntegerProperty.create("variante", 0, 3);

	/** 'contornos' e 'colisoes' por forma, olhando para o norte (a colisão null é a do contorno). */
	public PecaComVariante(BlockBehaviour.Properties propriedades, VoxelShape[] contornos, VoxelShape[] colisoes) {
		super(propriedades, contornos, colisoes);
		this.registerDefaultState(this.defaultBlockState().setValue(VARIANTE, 0));
	}

	/** O mesmo, com a colisão do contorno em todas as formas. */
	public PecaComVariante(BlockBehaviour.Properties propriedades, VoxelShape... contornos) {
		this(propriedades, contornos, null);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(VARIANTE);
	}
}
