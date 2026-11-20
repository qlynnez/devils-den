package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd graficos} dos gráficos. ⚠ O comando do /dd roda no servidor: o que mexe no cliente (as opções, o degrau)
 * pede um comando do cliente (o ClientCommandRegistrationCallback, no conjunto client do dev, com o integrador).
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ uma frente dos
 * gráficos por vez (a G0 a G3) escreve aqui (a família dev-graficos). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("graficos").then(...)))} (o Brigadier junta os ramos de mesmo nome). A
 * raiz sozinha ({@code /dd graficos}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosGraficos {
	private ComandosGraficos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
