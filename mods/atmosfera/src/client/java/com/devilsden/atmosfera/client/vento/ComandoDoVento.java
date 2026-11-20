package com.devilsden.atmosfera.client.vento;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

/**
 * O comando de CLIENTE do motor do vento (a S2 da Alpha jogável, o pacote 2, 20/11/2026). A raiz é {@code ddc}, nunca {@code dd}: com
 * ela, o cliente tomaria todo {@code /dd} do roteiro, e nenhum chegaria ao servidor (o integrador, 20/11/2026).
 * <pre>
 * ddc som                              o estado do motor (o segmento, a exposição, o volume, o Medo, a queda, a noite, os canais, a música)
 * ddc som registro [liga|desliga]      as linhas [vento] no log a cada segmento, rajada e troca (sem argumento: alterna)
 * ddc som teste medo &lt;nível&gt; [segundos]  um Medo DE TESTE só do motor (segura e cai como o do núcleo; o MedoNoCliente não muda)
 * </pre>
 */
public final class ComandoDoVento {
	private ComandoDoVento() {
	}

	public static void registrar(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("ddc").then(literal("som")
				.executes(ComandoDoVento::estado)
				.then(literal("estado").executes(ComandoDoVento::estado))
				.then(literal("registro")
						.executes(ctx -> registro(ctx, null))
						.then(literal("liga").executes(ctx -> registro(ctx, Boolean.TRUE)))
						.then(literal("desliga").executes(ctx -> registro(ctx, Boolean.FALSE))))
				.then(literal("teste").then(literal("medo").then(argument("nivel", FloatArgumentType.floatArg(0F, 1F))
						.executes(ctx -> medo(ctx, 0))
						.then(argument("segundos", IntegerArgumentType.integer(0, 600))
								.executes(ctx -> medo(ctx, IntegerArgumentType.getInteger(ctx, "segundos")))))))));
	}

	private static int estado(CommandContext<FabricClientCommandSource> ctx) {
		for (String linha : MotorDoVento.estado(ctx.getSource().getClient())) {
			ctx.getSource().sendFeedback(Component.literal(linha));
			com.devilsden.atmosfera.DevilsDenAtmosfera.LOGGER.info(linha);
		}
		return 1;
	}

	private static int registro(CommandContext<FabricClientCommandSource> ctx, Boolean liga) {
		boolean agora = MotorDoVento.alternarRegistro(liga);
		ctx.getSource().sendFeedback(Component.literal("[vento] o registro " + (agora ? "ligado" : "desligado")));
		return 1;
	}

	private static int medo(CommandContext<FabricClientCommandSource> ctx, int segundos) {
		float nivel = FloatArgumentType.getFloat(ctx, "nivel");
		MotorDoVento.testeDeMedo(nivel, segundos);
		ctx.getSource().sendFeedback(Component.literal("[vento] o Medo de teste " + nivel + " por " + segundos + " s"));
		return 1;
	}
}
