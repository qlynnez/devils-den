package com.devilsden.terra.vulcao;

import com.devilsden.terra.fluido.FluidosTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;

/**
 * Uma erupção (pedido do dono, 03/10/2026): as crateras "devem provocar efeitos de erupção
 * ocasionalmente, mas sem espalhar lava por todo o bioma; a lava deve desaparecer eventualmente".
 *
 * Quem chama é o Respiradouro do fundo da cratera (ou o comando /dd erupcao). A erupção:
 * - estoura com som grave e solta lava, fumaça e chamas. As partículas vão para quem estiver a até
 *   512 blocos: dá para ver de longe;
 * - atira BOMBAS DE LAVA para os lados, que viram lava passageira onde caem e somem em minutos;
 * - faz a lava subir num borbotão de lava passageira, que transborda dentro da cratera e some;
 * - na caldeira (força 3), mais bombas, mais longe, borbotão maior e a nuvem de explosão grande.
 */
public final class Erupcao {
	private Erupcao() {
	}

	public static void erupcao(ServerLevel level, BlockPos respiradouro, int forca, RandomSource sorte) {
		// O topo: sobe pela lava da cratera até achar ar.
		BlockPos.MutableBlockPos p = respiradouro.mutable().move(Direction.UP);
		for (int i = 0; i < 24 && !level.getFluidState(p).isEmpty(); i++) {
			p.move(Direction.UP);
		}
		if (!level.getBlockState(p).isAir()) {
			return;
		}
		BlockPos topo = p.immutable();
		double x = topo.getX() + 0.5;
		double y = topo.getY() + 0.2;
		double z = topo.getZ() + 0.5;

		// ⛑ 03/10/2026 — na 1ª rodada (m1h), a erupção pequena quase não aparecia na foto: partículas
		// e bombas poucas e baixas. Agora tudo cresce com a força (a da caldeira é a maior).
		int[] escala = {0, 1, 2, 5};
		int e = escala[forca];
		float volume = 2.0F + 2.0F * forca;
		level.playSound(null, topo, SoundEvents.GENERIC_EXPLODE, SoundSource.BLOCKS, volume, 0.45F + sorte.nextFloat() * 0.15F);
		level.playSound(null, topo, SoundEvents.LAVA_POP, SoundSource.BLOCKS, volume, 0.7F);
		level.playSound(null, topo, SoundEvents.BLAZE_SHOOT, SoundSource.BLOCKS, volume * 0.6F, 0.5F);
		double espalha = 0.6 + 0.3 * forca;
		for (ServerPlayer jogador : level.players()) {
			level.sendParticles(jogador, ParticleTypes.LAVA, true, x, y, z, 30 * e, espalha, 0.5, espalha, 0.0);
			level.sendParticles(jogador, ParticleTypes.LARGE_SMOKE, true, x, y + 1, z, 30 * e, espalha, 2.0, espalha, 0.06);
			level.sendParticles(jogador, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x, y + 1, z, 6 * e, espalha, 1.0, espalha, 0.04);
			level.sendParticles(jogador, ParticleTypes.FLAME, true, x, y + 0.5, z, 20 * e, espalha, 1.0, espalha, 0.12);
			level.sendParticles(jogador, ParticleTypes.EXPLOSION, true, x, y + 0.5, z, e, 0.6, 0.6, 0.6, 0.0);
			if (forca == 3) {
				level.sendParticles(jogador, ParticleTypes.EXPLOSION_EMITTER, true, x, y + 1, z, 1, 0.0, 0.0, 0.0, 0.0);
			}
		}

		int bombas = forca == 3 ? 12 + sorte.nextInt(7) : 3 * forca + sorte.nextInt(3);
		for (int i = 0; i < bombas; i++) {
			BlockPos lancamento = topo.above(sorte.nextInt(2));
			if (!level.getBlockState(lancamento).isAir()) {
				continue;
			}
			FallingBlockEntity bomba = FallingBlockEntity.fall(level, lancamento, BlocosVulcao.BOMBA_DE_LAVA.defaultBlockState());
			double angulo = sorte.nextDouble() * Math.PI * 2;
			// rápidas o bastante para passar da borda da cratera (raio até 9 + borda até 5)
			double lado = 0.18 + sorte.nextDouble() * (0.15 + 0.12 * forca);
			double cima = 0.65 + sorte.nextDouble() * (0.3 + 0.2 * forca);
			bomba.setDeltaMovement(Math.cos(angulo) * lado, cima, Math.sin(angulo) * lado);
			bomba.dropItem = false;
			bomba.setHurtsEntities(2.0F, 20);
		}

		// O borbotão: lava passageira logo acima da lava da cratera, de 1 a 3 blocos conforme a força.
		// Cai de volta, transborda um pouco por cima da lava (a borda segura) e some sozinha.
		for (int i = 1; i <= forca; i++) {
			BlockPos jorro = topo.above(i);
			if (level.getBlockState(jorro).isAir()) {
				level.setBlock(jorro, FluidosTerra.BLOCO_LAVA_PASSAGEIRA.defaultBlockState(), 3);
			}
		}
	}
}
