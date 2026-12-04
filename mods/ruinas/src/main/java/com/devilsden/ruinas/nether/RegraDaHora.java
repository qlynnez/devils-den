package com.devilsden.ruinas.nether;

import com.devilsden.terra.NoiteDoNether;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;

/**
 * O GANCHO DA NOITE (o Topo do Nether, etapa 2, seção 8): o {@link DiretorDoNether} pergunta antes de pôr cada mob. Hoje sempre pode (o dono
 * não deu regra de hora nem de luz para o nascer); a etapa 4 (02/12/2026) troca por "não nasce à noite" ({@link #FORA_DA_NOITE}, o padrão
 * provisório do {@link DiretorDoNether#regraDaHora}; a pergunta 5 da especificação 04-etapa4).
 */
@FunctionalInterface
public interface RegraDaHora {
	RegraDaHora SEMPRE = (level, tipo) -> true;
	/**
	 * Fora da janela da noite do Nether ([12.000, 23.459]: o {@link NoiteDoNether#noite}, pelo relógio que vale no mundo). O dragão deformado
	 * nasce também de noite (as criaturas novas, 04/12/2026; a especificação 08, A3: ele caça de noite).
	 */
	RegraDaHora FORA_DA_NOITE = (level, tipo) -> DiretorDoNether.mobDe(tipo) == PopulacaoDoNether.Mob.DRAGAO
			|| foraDaNoite(NoiteDoNether.relogioDe(level));

	/** A conta pura do {@link #FORA_DA_NOITE} (o RegraDaHoraTest). */
	static boolean foraDaNoite(long dayTime) {
		return !NoiteDoNether.noite(dayTime);
	}

	boolean podeNascer(ServerLevel level, EntityType<?> tipo);
}
