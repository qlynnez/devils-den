package com.devilsden.criaturas.blocos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A TOCHA QUEIMADA no chão (a D3 da J4, 26/11/2026): o toco que fica onde a luz estava, a luz 0, sem chama nem fumaça (a fumaça sobe só ao
 * apagar, do servidor). É o rastro de onde o jogador esteve. Quebrado, solta um graveto (a tabela de loot). Ela fica de pé como a tocha (a
 * forma e o apoio da {@code TorchBlock}).
 */
public class TochaQueimada extends TorchBlock {
	public TochaQueimada(Properties propriedades) {
		super(propriedades, ParticleTypes.SMOKE);
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource r) {
	}
}
