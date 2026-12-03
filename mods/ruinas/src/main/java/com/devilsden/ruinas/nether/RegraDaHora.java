package com.devilsden.ruinas.nether;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;

/**
 * O GANCHO DA NOITE (o Topo do Nether, etapa 2, seção 8): o {@link DiretorDoNether} pergunta antes de pôr cada mob. Hoje sempre pode (o dono
 * não deu regra de hora nem de luz para o nascer); a etapa 4 troca por "não nasce à noite" ({@link DiretorDoNether#regraDaHora}).
 */
@FunctionalInterface
public interface RegraDaHora {
	RegraDaHora SEMPRE = (level, tipo) -> true;

	boolean podeNascer(ServerLevel level, EntityType<?> tipo);
}
