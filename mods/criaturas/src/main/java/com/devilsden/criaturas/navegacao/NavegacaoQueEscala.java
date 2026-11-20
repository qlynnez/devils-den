package com.devilsden.criaturas.navegacao;

import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.WallClimberNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;

/**
 * A NAVEGAÇÃO DE QUEM ESCALA (a V4, pacote 2; a família V-n): a da aranha ({@code WallClimberNavigation}: sem caminho, ela vai reto até o
 * alvo e sobe a parede pela física, {@code WallClimberNavigation.java:43-60}), com o avaliador nosso. A subida em si é da entidade (o
 * {@code onClimbable} e a marca ESCALANDO, o pacote 1); o gene é da V2 ({@code Genoma.escalador()}).
 */
public class NavegacaoQueEscala extends WallClimberNavigation implements NavegacaoDaCriatura.ComCalor {
	public NavegacaoQueEscala(Mob mob, Level level) {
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
