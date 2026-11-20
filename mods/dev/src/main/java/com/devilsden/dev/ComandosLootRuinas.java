package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd loot} do vasculhar das Ruínas (a L3: o abrir e o vasculhar para a foto).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a L3 escreve
 * aqui (a família dev-l3). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("loot").then(...)))} (o Brigadier junta os ramos de mesmo nome). A raiz
 * sozinha ({@code /dd loot}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosLootRuinas {
	private ComandosLootRuinas() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
