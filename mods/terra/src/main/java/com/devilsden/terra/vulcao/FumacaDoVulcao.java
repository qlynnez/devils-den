package com.devilsden.terra.vulcao;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A coluna de fumaça que sai da caldeira o tempo todo: a "assinatura" do vulcão, vista de longe
 * (pedido do dono, 03/10/2026: quem achar o bioma vê o vulcão central).
 *
 * A cada meio segundo, para cada jogador a até ALCANCE blocos de um vulcão cujo centro esteja
 * carregado, manda fumaça de fogueira de sinal em três alturas acima da caldeira. As partículas vão
 * só para esse jogador, com a opção de longe ligada (até 512 blocos).
 */
public final class FumacaDoVulcao {
	static final double ALCANCE = 600;

	private FumacaDoVulcao() {
	}

	public static void tick(ServerLevel level) {
		if (level.getGameTime() % 10 != 0 || level.players().isEmpty() || !DevilsDenTerra.ehMundoDevilsDen(level)) {
			return;
		}
		long sal = SalDosVulcoes.de(level);
		RandomSource sorte = level.getRandom();
		for (ServerPlayer jogador : level.players()) {
			Vulcoes.Centro c = Vulcoes.maisPerto(sal, jogador.getBlockX(), jogador.getBlockZ());
			BlockPos centro = new BlockPos(c.x(), 0, c.z());
			if (c.distancia(jogador.getX(), jogador.getZ()) > ALCANCE || !level.isLoaded(centro)) {
				continue;
			}
			// Level.getHeight devolve o ar logo acima do topo (a superfície do magma da caldeira).
			int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, c.x(), c.z());
			for (int andar = 0; andar < 3; andar++) {
				for (int i = 0; i < 3; i++) {
					level.sendParticles(jogador, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true,
							c.x() + 0.5 + sorte.nextGaussian() * 2.5, y + 1 + andar * 12 + sorte.nextDouble() * 4,
							c.z() + 0.5 + sorte.nextGaussian() * 2.5, 0, 0.0, 0.07, 0.0, 1.0);
				}
			}
		}
	}
}
