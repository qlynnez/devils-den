package com.devilsden.criaturas.blocos;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A TOCHA BAIXA no chão (a D5 da J4, 26/11/2026): a chama que baixa nos últimos 20 a 40 s antes de apagar. A luz é a do registro
 * ({@link BlocosDasLuzes}); aqui, o que se vê e se ouve no cliente: a chama pequena que vacila (nem todo quadro), mais fumaça que a tocha
 * acesa e o estalo de vez em quando. "O pavor de ver o escuro chegar, com tempo para reagir."
 */
public class TochaBaixa extends TorchBlock {
	public TochaBaixa(Properties propriedades, ParticleOptions chama) {
		super(propriedades, chama);
	}

	@Override
	public void animateTick(BlockState estado, Level level, BlockPos pos, RandomSource r) {
		baixa(level, pos.getX() + 0.5, pos.getY() + 0.64, pos.getZ() + 0.5, this.flameParticle, r);
	}

	/** A chama baixa num ponto (a do chão e a da parede): a chama em 1 de 3 quadros, a fumaça sempre, o estalo em 1 de 8. */
	static void baixa(Level level, double x, double y, double z, ParticleOptions chama, RandomSource r) {
		if (r.nextInt(3) == 0) {
			level.addParticle(chama, x, y, z, 0.0, 0.0, 0.0);
		}
		level.addParticle(ParticleTypes.SMOKE, x, y + 0.05, z, 0.0, 0.01, 0.0);
		if (r.nextInt(8) == 0) {
			level.playLocalSound(x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS, 0.3F + r.nextFloat() * 0.25F, 0.9F + r.nextFloat()
					* 0.3F, false);
		}
	}
}
