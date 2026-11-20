package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.noite.JanelaDaNoite;

import net.minecraft.core.BlockPos;

/**
 * A PONTE PROVISÓRIA com a entidade (a V4, pacote 2; o combinado com o integrador e o pacote 1, 20/11/2026 ~02:45): o pacote 1 (a família
 * V-e) põe na {@code CriaturaDoVirus} a noite N ({@code noite()}, {@code setNoite(int)}), a noite pesada ({@code pesada()},
 * {@code setPesada(boolean)}; quem escreve é o diretor, a V5) e o enterrar ({@code enterrarEVoltar(int tiquesSumida, @Nullable BlockPos
 * destino)}: ela se enterra, some invisível e invulnerável, e sai da terra no destino, ou perto do alvo e fora da vista dele).
 * <p>
 * Até o merge, o abrigo lê e escreve aqui (no {@link EstadoDoAbrigo}), e o enterrar é a meta provisória {@link TocaProvisoria}. NO MERGE,
 * cada método passa a chamar o da entidade (uma linha cada; os que só os testes usam, {@link #definirNoite} e {@link #definirPesada}, também),
 * e a {@code TocaProvisoria} sai do {@code MetasDoAbrigo.registrar}.
 */
public final class PonteDaEntidade {
	private PonteDaEntidade() {
	}

	/** A noite N (de 1 em diante). No merge: {@code c.noite()} (com o mesmo padrão para o 0: a noite do relógio + 1). */
	public static int noite(CriaturaDoVirus c) {
		int n = MetasDoAbrigo.estado(c).noite;
		return n > 0 ? n : noiteDoRelogio(c);
	}

	/** A noite do relógio do mundo (a 1ª noite do mundo é a N1): o padrão sem a ordem do diretor (o /summon). */
	static int noiteDoRelogio(CriaturaDoVirus c) {
		long n = JanelaDaNoite.noite(c.level().getDayTime()) + 1;
		return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, n));
	}

	/** A noite pesada (o roer 30% mais rápido). No merge: {@code c.pesada()}. */
	public static boolean pesada(CriaturaDoVirus c) {
		return MetasDoAbrigo.estado(c).pesada;
	}

	/** Só os testes e o /dd (quem escreve de verdade é o diretor). No merge: {@code c.setNoite(n)}. */
	public static void definirNoite(CriaturaDoVirus c, int n) {
		MetasDoAbrigo.estado(c).noite = n;
	}

	/** Só os testes e o /dd. No merge: {@code c.setPesada(pesada)}. */
	public static void definirPesada(CriaturaDoVirus c, boolean pesada) {
		MetasDoAbrigo.estado(c).pesada = pesada;
	}

	/**
	 * Ela se enterra, some e sai no destino (null: perto do alvo, fora da vista). No merge: {@code c.enterrarEVoltar(tiquesSumida, destino)}.
	 */
	public static void enterrarEVoltar(CriaturaDoVirus c, int tiquesSumida, @Nullable BlockPos destino) {
		MetasDoAbrigo.estado(c).toca = new EstadoDoAbrigo.Toca(tiquesSumida, destino == null ? null : destino.immutable());
	}

	/** Ela está se enterrando, sumida ou com o enterrar pendente? No merge: o estado do enterrar da entidade. */
	public static boolean enterrando(CriaturaDoVirus c) {
		EstadoDoAbrigo e = MetasDoAbrigo.estado(c);
		return e.toca != null || e.enterrandoAgora;
	}
}
