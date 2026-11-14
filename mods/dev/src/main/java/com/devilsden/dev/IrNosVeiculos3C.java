package com.devilsden.dev;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.devilsden.carros.Veiculos3C;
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
 * A câmera e a contagem da frente 3C da decoração parte 3 (a onda 3, 31/10/2026; o Carros: Veiculos3C.achar):
 * <pre>
 * /dd veiculos3c ir COISA INDICE VISTA DIST ALT
 * /dd veiculos3c contar RAIO
 * </pre>
 * O "ir" acha as coisas a até o alcance da coisa (a busca seguinte só se a de antes não tem o INDICE-ésimo; o mais perto é o 0) e põe a câmera
 * como o /dd coleta ir (IrNaColeta.voar). Cada busca tem o seu limite (a lição o-chao-de-mentira-se-calibra-pelo-jogo: a varredura cresce com
 * a área): a mina até 48.000 (a grande mais perto da metrópole das rodadas fica a ~24.000; a lança partida e a pá sem a caçamba, raras, mais
 * longe), o arrombado da rodovia, a barricada, a interdição, a carroça sem roda e a depenada do bicicletário até 24.000, o resto da cidade até
 * 6.000.
 */
final class IrNosVeiculos3C {
	/** As buscas da cidade (blocos, em x e em z), da primeira para a mais larga. */
	static final int[] DA_CIDADE = {1500, 3000, 6000};
	/** As da mina e as da rodovia. */
	static final int[] DA_MINA = {4000, 16000, 32000, 48000};
	static final int[] DA_RODOVIA = {3000, 8000, 16000, 24000};

	private IrNosVeiculos3C() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		var ir = Commands.literal("ir");
		for (String coisa : Veiculos3C.COISAS) {
			ir = ir.then(Commands.literal(coisa).then(IrNaColeta.camera(c -> ir(c, coisa))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("veiculos3c").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(16, 4000)).executes(IrNosVeiculos3C::contar)))));
	}

	/** As buscas da coisa. */
	static int[] alcances(String coisa) {
		if (coisa.startsWith("escavadeira") || coisa.startsWith("pa") || coisa.startsWith("fora_de_estrada")) {
			return DA_MINA;
		}
		return coisa.equals("carro_forte_arrombado") || coisa.equals("carro_da_barricada") || coisa.equals("picape_da_interdicao")
				|| coisa.equals("carroca_sem_roda") || coisa.equals("carroca_tombada") || coisa.equals("carroca_na_reserva") || coisa.equals("carro_na_defensa_sem_rodas") || coisa.equals("bicicleta_no_bicicletario") ? DA_RODOVIA
						: DA_CIDADE;
	}

	/** Os alvos da primeira busca que tem o INDICE-ésimo, ou os da última (o "ir" e o Veiculos3CNasBuscasTest). */
	static List<Veiculos3C.Alvo> nasBuscas(Rodovias r, String coisa, int px, int pz, int indice) {
		List<Veiculos3C.Alvo> l = List.of();
		for (int busca : alcances(coisa)) {
			l = Veiculos3C.achar(r, coisa, px, pz, busca);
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
		List<Veiculos3C.Alvo> l = nasBuscas(r, coisa, jogador.getBlockX(), jogador.getBlockZ(), indice);
		if (indice >= l.size()) {
			int[] a = alcances(coisa);
			String falha = "[dd] só há " + l.size() + " (" + coisa + ") a até " + a[a.length - 1] + " blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		Veiculos3C.Alvo a = l.get(indice);
		return IrNaColeta.voar(ctx, jogador, new double[] {a.x(), a.y(), a.z()}, a.rumo(), a.texto(), "veiculos3c " + coisa + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		Rodovias r = Rodovias.de(fonte.getLevel());
		Map<String, Integer> conta = new TreeMap<>();
		for (String coisa : Veiculos3C.COISAS) {
			int n = Veiculos3C.achar(r, coisa, centro.getX(), centro.getZ(), raio).size();
			if (n > 0) {
				conta.put(coisa, n);
			}
		}
		String texto = String.format(java.util.Locale.ROOT, "[dd] veiculos3c contar (raio %d): %s; %.1f s", raio, conta, (System.nanoTime() - inicio) / 1e9);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
