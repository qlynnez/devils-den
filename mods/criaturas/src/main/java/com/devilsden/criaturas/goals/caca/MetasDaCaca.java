package com.devilsden.criaturas.goals.caca;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.world.entity.ai.goal.GoalSelector;

/**
 * O ENCAIXE DAS METAS DA CAÇA (o contrato da V0 com a V4, pacote 1; a família V-e): a percepção (a visão pela luz, o ouvinte de vibrações),
 * caçar, rondar fora da vista, a espreita, a busca pelo som, o bote com o aviso, o flanco fora do facho, os degraus do atordoado e a volta
 * mudada.
 * <p>
 * VAZIO na V0. A V4 escreve só aqui (e em {@code goals/caca/*}): o {@code CriaturaDoVirus.registerGoals()} chama este método uma vez.
 * ⚑ Ele roda DENTRO do construtor do {@code Mob} (o {@code Mob.java:131-133}), ANTES dos campos da criatura e do genoma: a meta não lê o genoma
 * nem a máquina no construtor dela, só no {@code canUse}/{@code tick} (o plano da Alpha, 2.1 "O genoma" [crit-tec B1]); e pede a navegação
 * sempre pelo {@code getNavigation()}, porque o {@code aplicarGenoma()} troca o campo depois.
 */
public final class MetasDaCaca {
	private MetasDaCaca() {
	}

	/** As metas (o {@code goalSelector}) e os alvos (o {@code targetSelector}) da caça. */
	public static void registrar(CriaturaDoVirus criatura, GoalSelector metas, GoalSelector alvos) {
	}
}
