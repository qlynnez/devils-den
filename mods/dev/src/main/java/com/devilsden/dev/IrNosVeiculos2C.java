package com.devilsden.dev;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Veiculos2C;
import com.devilsden.ruinas.estrada.Rodovias;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem da frente 2C da decoração parte 3 (a onda 2, 30/10/2026; o Carros: Veiculos2C):
 * <pre>
 * /dd veiculos2c ir COISA INDICE VISTA DIST ALT
 * /dd veiculos2c contar RAIO
 * </pre>
 * O "ir" acha as coisas a até ALCANCES blocos de onde o jogador está (a busca seguinte só se a de antes não tem o INDICE-ésimo; o mais perto é o
 * 0) e põe a câmera como o /dd coleta ir (IrNaColeta.voar). As coisas: Veiculos2C.COISAS. O "contar" soma cada uma no raio.
 */
final class IrNosVeiculos2C {
	/** As buscas (blocos, em x e em z), da primeira para a mais larga. */
	static final int[] ALCANCES = {2000, 6000, 16000, 32000};

	private IrNosVeiculos2C() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : Veiculos2C.COISAS) {
			ir = ir.then(Commands.literal(coisa).then(IrNaColeta.camera(c -> ir(c, coisa))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos2c").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000)).executes(IrNosVeiculos2C::contar)))));
	}

	/** Os alvos da primeira busca que tem o INDICE-ésimo, ou os da última (o "ir" e o Veiculos2CNasBuscasTest). */
	static List<Veiculos2C.Alvo> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<Veiculos2C.Alvo> l = List.of();
		for (int busca : ALCANCES) {
			l = Veiculos2C.achar(r, coisa, px, pz, busca);
			if (indice < l.size()) {
				break;
			}
		}
		return l;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String coisa) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		Rodovias r = Rodovias.de(jogador.serverLevel());
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<Veiculos2C.Alvo> l = nasBuscas(r, coisa, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (indice >= l.size()) {
			String falha = "[dd] só há " + l.size() + " (" + coisa + ") a até " + ALCANCES[ALCANCES.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Veiculos2C.Alvo a = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x(), a.y(), a.z()}, a.rumo(), a.texto(), "veiculos2c " + coisa + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String coisa : Veiculos2C.COISAS) {
			int n = Veiculos2C.achar(r, coisa, centro.getX(), centro.getZ(), raio).size();
			if (n > 0) {
				conta.put(coisa, n);
			}
		}
		String texto = String.format(java.util.Locale.ROOT, "[dd] veiculos2c contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
