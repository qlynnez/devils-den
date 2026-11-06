package com.devilsden.dev;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Veiculos4C;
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
 * A câmera e a contagem da frente 4C da decoração parte 3 (a onda 4, 05/11/2026; o Carros: Veiculos4C.achar):
 * <pre>
 * /dd veiculos4c ir COISA INDICE VISTA DIST ALT
 * /dd veiculos4c contar RAIO
 * </pre>
 * O "ir" acha as coisas a até o alcance da coisa (a busca seguinte só se a de antes não tem o INDICE-ésimo; o mais perto é o 0) e põe a câmera
 * como o /dd coleta ir (IrNaColeta.voar). Cada busca tem o seu limite (a lição o-chao-de-mentira-se-calibra-pelo-jogo: a varredura cresce com
 * a área; 64.000 travou o servidor): as bases, as minas e os aeroportos até 48.000 (a planta de cada um é guardada); as delegacias, os quartéis
 * e o resgate na rodovia até 48.000 (⛑ 06/11/2026: a 6.000 da metrópole das rodadas não havia viatura nem quartel com a frota; as cidades
 * célula a célula, Veiculos4C.plantasDasCidades); as calçadas (a bicicleta infantil) até 24.000. No roteiro, a câmera vai antes ao ponto que o Veiculos4CNasBuscasTest achou (o /dd ir) e a busca do jogo
 * parte de lá (a busca longa no jogo leva minutos).
 */
final class IrNosVeiculos4C {
	/** As buscas da calçada (blocos, em x e em z), da primeira para a mais larga. */
	static final int[] DA_CIDADE = {1500, 3000, 6000, 12000, 24000};
	/** As das delegacias, dos quartéis e do resgate na rodovia. */
	static final int[] DOS_QUARTEIS = {1500, 3000, 6000, 12000, 24000, 48000};
	/** As das bases, das minas e dos aeroportos. */
	static final int[] DOS_LUGARES = {4000, 12000, 24000, 32000, 48000};

	private IrNosVeiculos4C() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : Veiculos4C.COISAS) {
			ir = ir.then(Commands.literal(coisa).then(IrNaColeta.camera(c -> ir(c, coisa))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos4c").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000)).executes(IrNosVeiculos4C::contar)))));
	}

	/** As buscas da coisa. */
	static int[] alcances(String coisa) {
		if (coisa.startsWith("bicicleta_infantil")) {
			return DA_CIDADE;
		}
		boolean doQuartel = coisa.startsWith("viatura") || coisa.startsWith("persianas") || coisa.startsWith("auto_") || coisa.equals("picape_de_comando");
		return doQuartel ? DOS_QUARTEIS : DOS_LUGARES;
	}

	/** Os alvos da primeira busca que tem o INDICE-ésimo, ou os da última (o "ir" e o Veiculos4CNasBuscasTest). */
	static List<Veiculos4C.Alvo> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<Veiculos4C.Alvo> l = List.of();
		for (int busca : alcances(coisa)) {
			l = Veiculos4C.achar(r, coisa, px, pz, busca);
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
		List<Veiculos4C.Alvo> l = nasBuscas(r, coisa, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (indice >= l.size()) {
			int[] a = alcances(coisa);
			String falha = "[dd] só há " + l.size() + " (" + coisa + ") a até " + a[a.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Veiculos4C.Alvo a = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x(), a.y(), a.z()}, a.rumo(), a.texto(), "veiculos4c " + coisa + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String coisa : Veiculos4C.COISAS) {
			int n = Veiculos4C.achar(r, coisa, centro.getX(), centro.getZ(), raio).size();
			if (n > 0) {
				conta.put(coisa, n);
			}
		}
		String texto = String.format(java.util.Locale.ROOT, "[dd] veiculos4c contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
