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
		SAIU_DA_TERRA,
		/** a luz posta pelo jogador apagou (a J4: o tempo ou a chuva; o detalhe diz qual luz e a causa; os tiques são a idade dela) */
		TOCHA_APAGOU,
		/** a chama da tocha posta baixou: os últimos 20 a 40 s (a J4; os tiques são o resto) */
		CHAMA_BAIXOU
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
		avisar(criatura, tipo, onde, tiques, null);
	}

	/** O mesmo, com o {@code detalhe} no fim da linha do log (a J4: qual luz e a causa). */
	public static void avisar(@Nullable CriaturaDoVirus criatura, Tipo tipo, BlockPos onde, int tiques, @Nullable String detalhe) {
		String quem = criatura == null ? "-" : Long.toHexString(criatura.getSemente());
		String texto = String.format(Locale.ROOT, "[abrigo] %s em %d %d %d: %d tiques (%.1f s); a criatura %s%s", tipo.name().toLowerCase(Locale.ROOT),
				onde.getX(), onde.getY(), onde.getZ(), tiques, tiques / 20.0, quem, detalhe == null ? "" : "; " + detalhe);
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
