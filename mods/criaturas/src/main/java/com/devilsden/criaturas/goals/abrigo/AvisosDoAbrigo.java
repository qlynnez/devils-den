package com.devilsden.criaturas.goals.abrigo;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.DevilsDenCriaturas;
import com.devilsden.criaturas.entidade.CriaturaDoVirus;

import net.minecraft.core.BlockPos;

/**
 * OS AVISOS DO ABRIGO (a V4, pacote 2; o contrato com a V5: o registro da noite, "a brecha aberta em X s"): cada coisa que o abrigo faz vai
 * ao log ({@code [abrigo] ...}, a prova da rodada) e a quem ouve (a V5 grava no CSV dela pelo {@link #ouvir}).
 */
public final class AvisosDoAbrigo {
	/** O que aconteceu. Tipo novo vai no fim. */
	public enum Tipo {
		/** um bloco posto saiu (o roer) */
		BRECHA,
		/** ela abriu a porta posta */
		PORTA,
		/** ela quebrou o vidro posto */
		VIDRO,
		/** ela arranhou ou bateu (a N1; a porta antes de abrir) */
		BATIDA,
		/** a luz na brecha, ou a troca de lugar da N1: ela largou a parede */
		TROCA_DE_PAREDE,
		/** o pilar: a coluna posta afundou um bloco */
		COLUNA_AFUNDOU,
		/** o buraco, o túnel: ela cavou para sair perto do alvo */
		CAVAR,
		/** presa: ela se enterrou e saiu longe */
		SAIDA_DE_EMERGENCIA,
		/** as flechas do alto: ela se enterrou e saiu do outro lado */
		FLECHAS,
		/** a fogueira apagou sem lenha */
		FOGUEIRA_APAGOU,
		/** ela saiu do raio da fogueira acesa */
		FUGIU_DO_CALOR,
		/** ela saiu da terra no destino */
		SAIU_DA_TERRA
	}

	/** Quem ouve. */
	@FunctionalInterface
	public interface Ouvinte {
		void aviso(@Nullable CriaturaDoVirus criatura, Tipo tipo, BlockPos onde, int tiques);
	}

	private static final List<Ouvinte> OUVINTES = new CopyOnWriteArrayList<>();

	private AvisosDoAbrigo() {
	}

	/** A V5 (o registro) ouve por aqui. */
	public static void ouvir(Ouvinte ouvinte) {
		OUVINTES.add(ouvinte);
	}

	public static void avisar(@Nullable CriaturaDoVirus criatura, Tipo tipo, BlockPos onde, int tiques) {
		String quem = criatura == null ? "-" : Long.toHexString(criatura.getSemente());
		String texto = String.format(Locale.ROOT, "[abrigo] %s em %d %d %d: %d tiques (%.1f s); a criatura %s", tipo.name().toLowerCase(Locale.ROOT),
				onde.getX(), onde.getY(), onde.getZ(), tiques, tiques / 20.0, quem);
		if (tipo == Tipo.BATIDA) {
			DevilsDenCriaturas.LOGGER.debug(texto);
		} else {
			DevilsDenCriaturas.LOGGER.info(texto);
		}
		for (Ouvinte o : OUVINTES) {
			o.aviso(criatura, tipo, onde, tiques);
		}
	}
}
