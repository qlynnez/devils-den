package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd loot} do loot nos móveis (a L1: o abrir para a foto, abrir X Y Z); o loot CATEGORIA VEZES NOME da M3d e o
 * censo são da L0 (o ComandosLoot).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a L1 escreve
 * aqui (a família dev-l1). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(...)))} (o Brigadier junta os ramos de mesmo nome). A raiz
 * sozinha ({@code /dd loot}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosLootMoveis {
	private ComandosLootMoveis() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
