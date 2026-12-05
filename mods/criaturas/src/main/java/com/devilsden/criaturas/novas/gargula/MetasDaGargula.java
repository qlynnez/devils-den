package com.devilsden.criaturas.novas.gargula;

import net.minecraft.world.entity.ai.goal.FloatGoal;

/**
 * As metas da gárgula (as criaturas novas, 04/12/2026). O comportamento (o alvo, o planar, o golpe, a volta, a vigia e o recuo da luz) NÃO
 * roda como meta: roda na máquina de estados do {@link Gargula#tick} (o porquê: na pedra e nas transições o {@code isImmobile} desliga as
 * metas, e o acordar precisa rodar ali; o planar é pela velocidade direta, tique a tique, como o {@code VooDoDragao}; o desvio da
 * especificação 08, seção 3.1, está no doc 21, na 13.3). Aqui fica só o boiar na água, para ela não afundar acordada.
 */
public final class MetasDaGargula {
	private MetasDaGargula() {
	}

	public static void registrar(Gargula g) {
		g.metas().addGoal(0, new FloatGoal(g));
	}
}
