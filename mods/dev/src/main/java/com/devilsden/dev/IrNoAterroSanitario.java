package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.devilsden.ruinas.povoado.Povoados;
import com.devilsden.ruinas.povoado.Povoados.Povoado;
import com.devilsden.ruinas.residuos.AterrosSanitarios;
import com.devilsden.ruinas.residuos.AterrosSanitariosDoMundo;
import com.devilsden.ruinas.residuos.PlantaDoAterroSanitario;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * A câmera e a contagem dos aterros sanitários (a atualização de variação, a frente 1L, 17/10/2026), com os comandos reservados no plano da
 * variação (§9.5):
 * <pre>
 * /dd aterro_sanitario ir CENA INDICE VISTA DIST ALT   a câmera a DIST blocos da CENA do INDICE-ésimo aterro mais perto, ALT acima dela
 * /dd aterro_sanitario contar RAIO                     as metrópoles a até RAIO, as sorteadas, as com aterro e cada aterro (o núcleo, os
 *                                                      níveis, os drenos, as lagoas, o acesso), no chat e no log
 * </pre>
 * CENA: inteiro, portaria, balanca, administracao, degraus, rampa, frente, drenos, lagoa, cinturao (os marcos da planta; drenos e lagoa: o
 * mais perto deles no aterro). VISTA: lado, outro_lado, frente, tras, diagonal, diagonal_tras e cima. Procura a até 4.000 blocos e, se não
 * acha, a até 16.000.
 */
final class IrNoAterroSanitario {
	private static final List<String> CENAS = List.of("inteiro", "portaria", "balanca", "administracao", "degraus", "rampa", "frente", "drenos", "lagoa",
			"cinturao");

	private IrNoAterroSanitario() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		LiteralArgumentBuilder<CommandSourceStack> ir = Commands.literal("ir");
		for (String cena : CENAS) {
			ir.then(Commands.literal(cena).then(IrNaColeta.camera(c -> ir(c, cena))));
		}
		dispatcher.register(Commands.literal("dd").then(Commands.literal("aterro_sanitario").then(ir)
				.then(Commands.literal("contar").then(Commands.argument("raio", IntegerArgumentType.integer(64, 16000))
						.executes(IrNoAterroSanitario::contar)))));
	}

	private static List<PlantaDoAterroSanitario> perto(AterrosSanitariosDoMundo m, int px, int pz, int raio) {
		List<PlantaDoAterroSanitario> l = new ArrayList<>(m.perto(px - raio, pz - raio, px + raio, pz + raio, 0));
		l.sort((a, b) -> Double.compare(distancia(a, px, pz), distancia(b, px, pz)));
		return l;
	}

	private static double distancia(PlantaDoAterroSanitario p, int px, int pz) {
		AterrosSanitarios.Sitio s = p.sitio();
		return Math.hypot((s.x0() + s.x1()) / 2.0 - px, (s.z0() + s.z1()) / 2.0 - pz);
	}

	private static int ir(CommandContext<CommandSourceStack> ctx, String cena) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		AterrosSanitariosDoMundo m = AterrosSanitariosDoMundo.de(jogador.serverLevel());
		int px = jogador.getBlockX();
		int pz = jogador.getBlockZ();
		int indice = IntegerArgumentType.getInteger(ctx, "indice");
		List<PlantaDoAterroSanitario> l = perto(m, px, pz, 4000);
		if (l.size() <= indice) {
			l = perto(m, px, pz, 16000);
		}
		if (l.size() <= indice) {
			String falha = "[dd] só há " + l.size() + " aterros sanitários a até 16000 blocos";
			DevilsDenDev.LOGGER.info(falha);
			ctx.getSource().sendFailure(Component.literal(falha));
			return 0;
		}
		PlantaDoAterroSanitario p = l.get(indice);
		PlantaDoAterroSanitario.Marco melhor = null;
		for (PlantaDoAterroSanitario.Marco k : p.marcos()) {
			if (k.nome().equals(cena) && (melhor == null || Math.hypot(k.x() - px, k.z() - pz) < Math.hypot(melhor.x() - px, melhor.z() - pz))) {
				melhor = k;
			}
		}
		if (melhor == null) {
			ctx.getSource().sendFailure(Component.literal("[dd] o aterro " + indice + " não tem " + cena));
			return 0;
		}
		return IrNaColeta.voar(ctx, jogador, new double[] {melhor.x(), melhor.y(), melhor.z()}, melhor.rumo(), p.toString(),
				"aterro_sanitario " + cena + " " + indice);
	}

	private static int contar(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		BlockPos centro = BlockPos.containing(fonte.getPosition());
		long inicio = System.nanoTime();
		AterrosSanitariosDoMundo m = AterrosSanitariosDoMundo.de(fonte.getLevel());
		int metropoles = 0;
		int sorteadas = 0;
		for (Povoado c : m.povoados().nosPerto(centro.getX(), centro.getZ(), raio / Povoados.CELULA_VILA + 1)) {
			if (c.tipo() == Povoados.Tipo.METROPOLE && c.distancia(centro.getX(), centro.getZ()) <= raio) {
				metropoles++;
				sorteadas += AterrosSanitarios.sorteada(m.povoados(), c) ? 1 : 0;
			}
		}
		List<PlantaDoAterroSanitario> l = perto(m, centro.getX(), centro.getZ(), raio);
		StringBuilder lista = new StringBuilder();
		for (PlantaDoAterroSanitario p : l) {
			lista.append(String.format(Locale.ROOT, "%n  %.0f blocos daqui: %s", distancia(p, centro.getX(), centro.getZ()), p));
		}
		String texto = String.format(Locale.ROOT, "[dd] aterro_sanitario contar (raio %d): %d metrópoles, %d sorteadas, %d aterros; os motivos no jogo: %s;"
				+ " %.1f s%s", raio, metropoles, sorteadas, l.size(), AterrosSanitarios.motivos(), (System.nanoTime() - inicio) / 1e9, lista);
		DevilsDenDev.LOGGER.info(texto);
		fonte.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
