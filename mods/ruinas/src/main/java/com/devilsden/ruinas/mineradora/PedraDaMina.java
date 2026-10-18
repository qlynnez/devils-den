package com.devilsden.ruinas.mineradora;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O RACHÃO na cor da rocha da mina (a decoração parte 3, a frente 1M; a revisão de 18/10/2026: "as 3 cores de rocha" da linha das pilhas de
 * brita, a lista 3.7): a ROCHA de 0 a 2 (o índice da Mineradoras: 0 o granito, 1 o basalto, 2 o calcário); o padrão é o granito. O pó de
 * pedra usa a mesma propriedade (PoDePedra). As texturas saem do lab/gera_mineradora.py.
 */
public class PedraDaMina extends Block {
	public static final IntegerProperty ROCHA = IntegerProperty.create("rocha", 0, 2);

	public PedraDaMina(BlockBehaviour.Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(ROCHA, 0));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(ROCHA);
	}

	/** O estado do bloco na rocha (0 o granito, 1 o basalto, 2 o calcário; fora disso, o granito). */
	public static BlockState naRocha(Block bloco, int rocha) {
		BlockState e = bloco.defaultBlockState();
		return e.hasProperty(ROCHA) ? e.setValue(ROCHA, rocha >= 0 && rocha <= 2 ? rocha : 0) : e;
	}
}
