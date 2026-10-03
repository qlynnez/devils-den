package com.devilsden.terra.vulcao;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Escória radioativa: rocha vulcânica escura com veios verdes que brilham de leve. É a base do fogo
 * verde (FogoRadioativo) e aparece em focos pelas terras vulcânicas e na borda da caldeira. Solta
 * um pó verde de vez em quando.
 */
public class EscoriaRadioativa extends Block {
	public EscoriaRadioativa(Properties propriedades) {
		super(propriedades);
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource sorte) {
		if (sorte.nextInt(10) == 0 && level.getBlockState(pos.above()).isAir()) {
			level.addParticle(new DustParticleOptions(FogoRadioativo.VERDE, 0.7F), pos.getX() + sorte.nextDouble(),
					pos.getY() + 1.05, pos.getZ() + sorte.nextDouble(), 0.0, 0.0, 0.0);
		}
	}
}
