package com.devilsden.criaturas.goals.abrigo;

import org.jetbrains.annotations.Nullable;

import com.devilsden.criaturas.entidade.CriaturaDoVirus;
import com.devilsden.criaturas.entidade.Fase;
import com.devilsden.criaturas.noite.JanelaDaNoite;

import net.minecraft.core.BlockPos;

/**
 * A PONTE com a entidade (a V4, pacote 2; o combinado com o integrador e o pacote 1, 20/11/2026): o abrigo lê a noite N ({@code noite()}) e a
 * noite pesada ({@code pesada()}) que o diretor (a V5) escreve na {@code CriaturaDoVirus}, e pede o enterrar a ela
 * ({@code enterrarEVoltar(int tiquesSumida, @Nullable BlockPos destino)}: ela se enterra, some invisível e invulnerável, a fase SUMIDA, e sai
 * da terra no destino). Desde o merge do pacote 1 (20/11/2026, o {@code ccf842f4}), cada método chama o da entidade; a ponte ficou para o
 * padrão da noite 0 (o {@code /summon}: a noite do relógio) e para o som de terra no destino.
 */
public final class PonteDaEntidade {
	private PonteDaEntidade() {
	}

	/** A noite N (de 1 em diante); a 0 (sem a ordem do diretor: o {@code /summon}, o GameTest sem noite) vira a noite do relógio + 1. */
	public static int noite(CriaturaDoVirus c) {
		int n = c.noite();
		return n > 0 ? n : noiteDoRelogio(c);
	}

	/** A noite do relógio do mundo (a 1ª noite do mundo é a N1). */
	static int noiteDoRelogio(CriaturaDoVirus c) {
		long n = JanelaDaNoite.noite(c.level().getDayTime()) + 1;
		return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, n));
	}

	/** A noite pesada (o roer 30% mais rápido). */
	public static boolean pesada(CriaturaDoVirus c) {
		return c.pesada();
	}

	/** Só os testes e o /dd (quem escreve de verdade é o diretor). */
	public static void definirNoite(CriaturaDoVirus c, int n) {
		c.setNoite(n);
	}

	/** Só os testes e o /dd. */
	public static void definirPesada(CriaturaDoVirus c, boolean pesada) {
		c.setPesada(pesada);
	}

	/**
	 * Ela se enterra, some e sai no destino (null: a escolha da entidade, perto do alvo e fora da vista). O som de terra no destino ANTES de
	 * ela sair (o aviso ao jogador: o cavar e a espera da volta levam ~3 s), com ela como quem faz (a silenciosa só a menos de 8 blocos: a 3ª
	 * onda da revisão independente, o D6). Devolve se começou (a entidade só enterra andando).
	 */
	public static boolean enterrarEVoltar(CriaturaDoVirus c, int tiquesSumida, @Nullable BlockPos destino) {
		boolean comecou = c.enterrarEVoltar(tiquesSumida, destino);
		if (comecou && destino != null) {
			SonsDoAbrigo.tocador().terra(c.level(), destino, c);
		}
		return comecou;
	}

	/** Ela está se enterrando ou sumida (a volta pedida)? */
	public static boolean enterrando(CriaturaDoVirus c) {
		Fase f = c.fase();
		return f == Fase.ENTERRANDO || f == Fase.SUMIDA;
	}
}
