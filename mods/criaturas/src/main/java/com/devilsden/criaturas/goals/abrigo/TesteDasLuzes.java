package com.devilsden.criaturas.goals.abrigo;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * OS GANCHOS DOS GAMETESTS DAS LUZES QUE APAGAM (a J4, 26/11/2026; o molde do {@code TesteDoDiretor}): o que o {@code GameTestsTochas} do
 * mod de teste precisa e que é do pacote do abrigo.
 */
public final class TesteDasLuzes {
	private TesteDasLuzes() {
	}

	/**
	 * O pilar que afunda, sem a criatura: o mesmo caminho do roer da base no {@code RoerOAbrigo} (as luzes presas na base saem sem soltar
	 * item, a base sai e perde a marca, a coluna posta acima desce um bloco e as luzes voltam presas). Devolve se a coluna desceu.
	 */
	public static boolean afundar(ServerLevel level, BlockPos base) {
		List<RoerOAbrigo.LuzPresa> daBase = RoerOAbrigo.tirarSemSoltar(level, RoerOAbrigo.luzesPresas(level, List.of(base)));
		level.removeBlock(base, false);
		MarcaDoPosto.desmarcar(level, base);
		return RoerOAbrigo.afundarColuna(level, base, daBase);
	}
}
