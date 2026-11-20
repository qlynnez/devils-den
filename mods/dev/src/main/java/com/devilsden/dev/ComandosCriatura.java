package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd criatura} do tronco da criatura (a V0: invocar SEMENTE ESTADO DIST, vitrine N [SEMENTE], contar RAIO).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ a V0 escreve
 * aqui (a família dev-v0). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("criatura").then(...)))} (o Brigadier junta os ramos de mesmo nome). A
 * raiz sozinha ({@code /dd criatura}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosCriatura {
	private ComandosCriatura() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
