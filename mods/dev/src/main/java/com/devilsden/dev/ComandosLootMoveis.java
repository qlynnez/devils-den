package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos da L1 debaixo de um literal só dela: {@code /dd loot moveis ...} (o loot nos móveis; por exemplo, o abrir para a foto,
 * {@code /dd loot moveis abrir X Y Z}).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a L1 escreve
 * aqui (a família dev-l1). O molde é o registrar do IrNaDecoracao:
 * {@code dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(Commands.literal("moveis").then(...))))} (o
 * Brigadier junta os ramos de mesmo nome; o último executes registrado num nó troca o anterior). Por isso cada frente do loot fica no seu
 * literal: os da L0 ({@code censo}, {@code vasculhar}, {@code chunk}, {@code conferir} e o {@code /dd loot CATEGORIA VEZES NOME}
 * da M3d) e os das outras frentes ({@code veiculos} da L2, {@code ruinas} da L3) não se repetem. A raiz sozinha ({@code /dd loot}) é do
 * RaizesDaAlpha: ela lista o que há debaixo dela; aqui não se põe executes na raiz.
 */
final class ComandosLootMoveis {
	private ComandosLootMoveis() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
