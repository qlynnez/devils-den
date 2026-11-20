package com.devilsden.criaturas.navegacao;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;

/**
 * A NAVEGAÇÃO DO CHÃO dela (a V4, pacote 2; a família V-n): a do jogo ({@code GroundPathNavigation}) com o avaliador nosso
 * ({@link AvaliadorDaCriatura}: o calor e a luz) e a medida de cada busca. O {@link #createPathFinder} roda DENTRO do construtor do
 * {@code PathNavigation} (antes dos campos desta classe): por isso o avaliador guarda as fontes e a medida, não a navegação.
 */
public class NavegacaoDoChao extends GroundPathNavigation implements NavegacaoDaCriatura.ComCalor {
	public NavegacaoDoChao(Mob mob, Level level) {
		super(mob, level);
	}

	@Override
	protected PathFinder createPathFinder(int maxNos) {
		AvaliadorDaCriatura avaliador = new AvaliadorDaCriatura(false);
		avaliador.setCanPassDoors(true);
		this.nodeEvaluator = avaliador;
		return new PathFinder(avaliador, maxNos);
	}

	@Override
	public AvaliadorDaCriatura avaliador() {
		return (AvaliadorDaCriatura) this.nodeEvaluator;
	}

	@Override
	public void tick() {
		NavegacaoDaCriatura.atualizarFontes(this.mob, this.avaliador(), this.getTargetPos());
		super.tick();
	}

	@Override
	@Nullable
	protected Path createPath(Set<BlockPos> alvos, int folga, boolean deCima, int alcance, float seguir) {
		return NavegacaoDaCriatura.medir(this.mob, this.avaliador(), alvos,
				() -> super.createPath(alvos, folga, deCima, alcance, seguir));
	}
}
