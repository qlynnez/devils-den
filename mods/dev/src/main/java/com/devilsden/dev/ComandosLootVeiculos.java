package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd loot} do loot nos veículos (a L2: o abrir de cada compartimento).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a L2 escreve
 * aqui (a família dev-l2). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(...)))} (o Brigadier junta os ramos de mesmo nome). A raiz
 * sozinha ({@code /dd loot}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosLootVeiculos {
	private ComandosLootVeiculos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
