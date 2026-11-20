package com.devilsden.dev;

import com.mojang.brigadier.CommandDispatcher;

import net.minecraft.commands.CommandSourceStack;

/**
 * Os subcomandos de {@code /dd graficos} (os gráficos: o degrau da qualidade, as medidas).
 * <p>
 * O comando do {@code /dd} roda no SERVIDOR. O que mexe no cliente vai por um destes dois caminhos: pelo servidor (o
 * {@code /dd graficos degrau N} manda um pacote ao jogador, e o receptor fica no cliente do {@code mods/graficos}), ou por um comando
 * de cliente com OUTRA raiz ({@code ddc graficos ...}), no próprio mod da frente. Um comando de cliente nunca usa a raiz {@code dd}:
 * com ela, o cliente toma todo {@code /dd} do roteiro e nenhum chega ao servidor.
 * <p>
 * A classe nasceu vazia na R-A1 (a Alpha jogável, 19/11/2026), já ligada no DevilsDenDev, para nenhuma frente mexer nele: SÓ uma frente dos
 * gráficos por vez (a G0 a G3) escreve aqui (a família dev-graficos). O molde é o registrar do IrNaDecoracao:
 * {@code dispatcher.register(Commands.literal("dd").then(Commands.literal("graficos").then(...)))} (o Brigadier junta os ramos de mesmo
 * nome). A raiz sozinha ({@code /dd graficos}) é do RaizesDaAlpha: ela lista os subcomandos; aqui não se põe executes na raiz.
 */
final class ComandosGraficos {
	private ComandosGraficos() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
	}
}
