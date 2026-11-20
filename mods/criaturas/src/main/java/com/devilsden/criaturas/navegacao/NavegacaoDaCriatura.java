package com.devilsden.criaturas.navegacao;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;

/**
 * O ENCAIXE DA NAVEGAÇÃO (o contrato da V0 com a V4, pacote 2; a família V-n): a navegação nossa, com o avaliador que enxerga o calor e a luz
 * (a fogueira acesa e a luz de bloco ≥ 8 com custo) e a da aranha quando o gene escala ({@code Genoma.escalador()}).
 * <p>
 * Na V0, a navegação do chão do jogo. É chamado DUAS vezes: no construtor do {@code Mob} (o {@code createNavigation}, antes do genoma: o
 * genoma ainda é o da semente 0) e no {@code aplicarGenoma()} (com o genoma de verdade, só no servidor).
 */
public final class NavegacaoDaCriatura {
	private NavegacaoDaCriatura() {
	}

	public static PathNavigation criar(CriaturaDoVirus criatura, Level level) {
		return new GroundPathNavigation(criatura, level);
	}
}
