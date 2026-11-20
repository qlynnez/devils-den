package com.devilsden.nucleo.som;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.SoundType;

/**
 * Os SONS DE CADA MATERIAL (a Alpha jogável, a R-A1, 19/11/2026; o plano da Alpha, 2.3 e 4.1, a família N): o SoundType (o passo, o
 * quebrar, o pôr, o bater) e o abrir e o fechar de cada {@link Material}.
 * <p>
 * A R-A1 deixou o comportamento de HOJE: a {@link Material#MADEIRA} soa WOOD e todo o resto METAL (a regra da decoração, madeira ou não,
 * BlocosDaDecoracao.java:38-40); o abrir e o fechar de todos são os do barril (o GuardadoBlockEntity, :33 e :38). A S0 enche pela pesquisa
 * do som (§7.4 e §7.5): os SoundTypes do jogo primeiro, os nossos com os eventos do jogo em outro tom, o abrir e o fechar por material.
 * Quem chama: o registro da decoração e o BlocoMovel ({@link #tipo}, a R-A2); a L1, a L2 e a L3 no abrir ({@link #abrir} e
 * {@link #fechar}). Ninguém mais escreve aqui.
 */
public final class SonsDosMateriais {
	private SonsDosMateriais() {
	}

	/** O SoundType do material. Hoje: a madeira soa WOOD; o resto, METAL (o de hoje). */
	public static SoundType tipo(Material material) {
		return material == Material.MADEIRA ? SoundType.WOOD : SoundType.METAL;
	}

	/** O som de abrir o que guarda, pelo material do que guarda. Hoje, o do barril para todos. */
	public static SoundEvent abrir(Material material) {
		return SoundEvents.BARREL_OPEN;
	}

	/** O som de fechar o que guarda, pelo material. Hoje, o do barril para todos. */
	public static SoundEvent fechar(Material material) {
		return SoundEvents.BARREL_CLOSE;
	}

	/**
	 * Chamado no início do núcleo: carrega a classe. Os eventos de som que a S0 puser aqui (o registro do SoundEvent) ficam registrados antes
	 * dos blocos dos outros mods, que guardam o SoundType no Properties.sound(...).
	 */
	public static void iniciar() {
	}
}
