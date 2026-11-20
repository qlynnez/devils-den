package com.devilsden.criaturas.goals.abrigo;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.world.entity.ai.goal.GoalSelector;

/**
 * O ENCAIXE DAS METAS DO ABRIGO (o contrato da V0 com a V4, pacote 2; a família V-f): o roer pela dureza (a marca do posto), as portas e o
 * vidro por noite, a fogueira, as trapaças (o pilar, o buraco, o túnel de 1 de altura) e a saída de emergência.
 * <p>
 * VAZIO na V0. A V4 (pacote 2) escreve só aqui (e em {@code goals/abrigo/*}), em paralelo ao pacote 1 (a caça): o
 * {@code CriaturaDoVirus.registerGoals()} chama este método uma vez, depois do {@code MetasDaCaca.registrar}. As mesmas regras do construtor
 * valem aqui (o javadoc do {@code MetasDaCaca}).
 */
public final class MetasDoAbrigo {
	private MetasDoAbrigo() {
	}

	/** As metas do abrigo (o {@code goalSelector}). */
	public static void registrar(CriaturaDoVirus criatura, GoalSelector metas) {
	}
}
