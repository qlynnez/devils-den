package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd som} (o som: o material, o vento, o eco).
 * <p>
 * O comando do {@code /dd} roda no SERVIDOR. O que mexe no cliente vai por um destes dois caminhos: pelo servidor (o {@code /dd som ...}
 * manda um pacote ao jogador, e o receptor fica no cliente do mod da frente; o motor do vento mora no cliente da Atmosfera), ou por um
 * comando de cliente com OUTRA raiz ({@code ddc som ...}), no próprio mod da frente. Um comando de cliente nunca usa a raiz {@code dd}: com
 * ela, o cliente toma todo {@code /dd} do roteiro e nenhum chega ao servidor.
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ uma frente do
 * som por vez (a S0, a S1, a S2) escreve aqui (a família dev-som). O molde é o registrar do IrNaDecoracao: {@code
 * dispatcher.register(Commands.literal("dd").then(Commands.literal("som").then(...)))} (o Brigadier junta os ramos de mesmo nome). A raiz
 * sozinha ({@code /dd som}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosSom {
	private ComandosSom() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
