package com.devilsden.criaturas.novas.comum;

import com.devilsden.terra.NoiteDoNether;
import com.devilsden.terra.ProtecaoDoInicio;

import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;

/**
 * O RELÓGIO DAS ESTÁTUAS (a gárgula e o anjo; 04/12/2026; a especificação 08, quadro, item 5, e seções 3.3, 3.5 e 4.2). A conta pura,
 * testada sem o jogo, mais a leitura do mundo. O relógio é o MESMO da fuga dos mobs do Nether: a janela do {@link NoiteDoNether#emPanico}
 * (de 12.000 mais a rampa do UUID, 0 a 299, até 23.459 mais a saída do UUID, ≤ 24.000), pelo relógio que vale no mundo
 * ({@link NoiteDoNether#relogioDe}: o do tipo do ermo, o forçado dos GameTests; fora do ermo, o meio-dia, e ninguém acorda).
 * <ul>
 * <li>a estátua acorda dentro da janela, fora da bolha do início ativa e fora do Pacífico;</li>
 * <li>a gárgula volta ao poleiro de 22.500 mais a rampa em diante, ainda na janela;</li>
 * <li>o sono pula o relógio: a conta é sempre sobre o relógio de agora (o que acordou e dormiu sai da janela no tique seguinte).</li>
 * </ul>
 */
public final class EstadoDaEstatua {
	private EstadoDaEstatua() {
	}

	/** A estátua deste hash está acordada neste relógio (a bolha e o Pacífico seguram)? */
	public static boolean acordada(int hash, long dayTime, boolean naBolha, boolean pacifico) {
		return !naBolha && !pacifico && NoiteDoNether.emPanico(hash, dayTime);
	}

	/** A gárgula deste hash já deve voltar ao poleiro (de 22.500 mais a rampa, ainda na janela)? */
	public static boolean horaDeVoltar(int hash, long dayTime) {
		return NoiteDoNether.emPanico(hash, dayTime) && NoiteDoNether.relogio(dayTime) >= ParametrosDasNovas.VOLTA_AO_POLEIRO
				+ NoiteDoNether.rampa(hash);
	}

	/** A leitura do mundo: a estátua (pelo UUID) está acordada agora, onde ela está? */
	public static boolean acordada(Entity e) {
		return acordada(e.getUUID().hashCode(), NoiteDoNether.relogioDe(e.level()), ProtecaoDoInicio.bloqueia(e.level(), e.getX(), e.getZ()),
				e.level().getDifficulty() == Difficulty.PEACEFUL);
	}

	/** A leitura do mundo: a gárgula já deve voltar? */
	public static boolean horaDeVoltar(Entity e) {
		return horaDeVoltar(e.getUUID().hashCode(), NoiteDoNether.relogioDe(e.level()));
	}
}
