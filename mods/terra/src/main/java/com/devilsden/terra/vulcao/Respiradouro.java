package com.devilsden.terra.vulcao;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * O respiradouro: fica no fundo de cada cratera de lava e da caldeira, debaixo da lava. É ele que
 * faz a cratera entrar em erupção "ocasionalmente" (pedido do dono, 03/10/2026).
 *
 * Usa o "tick aleatório" do jogo: cada bloco recebe um, em média, a cada 68 s, e só nos chunks
 * perto de algum jogador. A cada tick, a chance de erupção é CHANCE_CRATERA (força 1 e 2) ou
 * CHANCE_CALDEIRA (força 3). Em média, cada cratera explode a cada ~38 min, e a caldeira a cada
 * ~8 min. Perto do vulcão há dezenas de crateras ao alcance: alguma explode a cada minuto ou dois.
 */
public class Respiradouro extends Block {
	/** 1 = cratera pequena, 2 = média, 3 = a caldeira do vulcão. */
	public static final IntegerProperty FORCA = IntegerProperty.create("forca", 1, 3);
	static final float CHANCE_CRATERA = 0.03F;
	static final float CHANCE_CALDEIRA = 0.15F;

	public Respiradouro(Properties propriedades) {
		super(propriedades);
		this.registerDefaultState(this.stateDefinition.any().setValue(FORCA, 1));
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> construtor) {
		construtor.add(FORCA);
	}

	@Override
	public void randomTick(BlockState estado, ServerLevel level, BlockPos pos, RandomSource sorte) {
		int forca = estado.getValue(FORCA);
		if (sorte.nextFloat() < (forca == 3 ? CHANCE_CALDEIRA : CHANCE_CRATERA)) {
			Erupcao.erupcao(level, pos, forca, sorte);
		}
	}
}
