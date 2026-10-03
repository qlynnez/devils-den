package com.devilsden.dev;

import com.devilsden.dev.mapa.TarefaMapa;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Os comandos de teste, todos debaixo de {@code /dd}:
 * <pre>
 * /dd mapa &lt;raio&gt; &lt;nome&gt;                     mapa + contagem de um quadrado em volta de quem chamou
 * /dd ir &lt;x&gt; &lt;z&gt; &lt;altura&gt; &lt;yaw&gt; &lt;pitch&gt;    voa até (x, z), "altura" blocos acima do chão, olhando para onde pedir
 * </pre>
 */
public final class ComandosDev {
	private ComandosDev() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("mapa")
						.then(Commands.argument("raio", IntegerArgumentType.integer(16, 2048))
								.then(Commands.argument("nome", StringArgumentType.word())
										.executes(ComandosDev::mapa))))
				.then(Commands.literal("ir")
						.then(Commands.argument("x", IntegerArgumentType.integer())
								.then(Commands.argument("z", IntegerArgumentType.integer())
										.then(Commands.argument("altura", IntegerArgumentType.integer(0, 300))
												.then(Commands.argument("yaw", FloatArgumentType.floatArg(-180, 180))
														.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
																.executes(ComandosDev::ir))))))));
	}

	private static int mapa(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		if (TarefaMapa.emAndamento()) {
			fonte.sendFailure(Component.literal("[dd] já tem um mapa em andamento"));
			return 0;
		}
		int raio = IntegerArgumentType.getInteger(ctx, "raio");
		String nome = StringArgumentType.getString(ctx, "nome");
		try {
			TarefaMapa.iniciar(fonte, BlockPos.containing(fonte.getPosition()), raio, nome);
		} catch (Exception e) {
			fonte.sendFailure(Component.literal("[dd] não deu para começar o mapa: " + e));
			return 0;
		}
		fonte.sendSuccess(() -> Component.literal("[dd] mapa '" + nome + "' começou (raio " + raio + ")"), false);
		return 1;
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		int x = IntegerArgumentType.getInteger(ctx, "x");
		int z = IntegerArgumentType.getInteger(ctx, "z");
		// ChunkAccess.getHeight devolve o bloco do topo; o ar logo acima é +1.
		int topo = level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
		double y = topo + 1 + IntegerArgumentType.getInteger(ctx, "altura");
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x + 0.5, y, z + 0.5,
				FloatArgumentType.getFloat(ctx, "yaw"), FloatArgumentType.getFloat(ctx, "pitch"));
		return 1;
	}
}
