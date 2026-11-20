package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd criatura} do diretor da noite (a V5: registrar, diretor, noite N).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a V5 escreve
 * aqui (a família dev-v5). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("criatura").then(...)))} (o Brigadier junta os ramos de mesmo nome). A
 * raiz sozinha ({@code /dd criatura}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosCriaturaDiretor {
	private ComandosCriaturaDiretor() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
