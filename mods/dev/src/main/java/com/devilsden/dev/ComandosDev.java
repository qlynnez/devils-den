package com.devilsden.dev;

import java.util.function.Predicate;

import com.devilsden.dev.mapa.AmostraBiomas;
import com.devilsden.dev.mapa.TarefaMapa;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.datafixers.util.Pair;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.biome.Biome;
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
										.then(camera(ComandosDev::ir)))))
				.then(Commands.literal("biomas")
						.then(Commands.argument("raio", IntegerArgumentType.integer(256, 32768))
								.then(Commands.argument("passo", IntegerArgumentType.integer(4, 256))
										.then(Commands.argument("nome", StringArgumentType.word())
												.executes(ComandosDev::biomas)))))
				.then(Commands.literal("ir_bioma")
						.then(Commands.argument("bioma", ResourceLocationArgument.id())
								.then(camera(ComandosDev::irBioma)))));
	}

	/** Os três argumentos de câmera comuns a ir e ir_bioma: altura acima do chão, yaw e pitch. */
	private static ArgumentBuilder<CommandSourceStack, ?> camera(com.mojang.brigadier.Command<CommandSourceStack> executar) {
		return Commands.argument("altura", IntegerArgumentType.integer(0, 300))
				.then(Commands.argument("yaw", FloatArgumentType.floatArg(-180, 180))
						.then(Commands.argument("pitch", FloatArgumentType.floatArg(-90, 90))
								.executes(executar)));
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

	private static int biomas(CommandContext<CommandSourceStack> ctx) {
		CommandSourceStack fonte = ctx.getSource();
		try {
			String resumo = AmostraBiomas.executar(fonte, IntegerArgumentType.getInteger(ctx, "raio"),
					IntegerArgumentType.getInteger(ctx, "passo"), StringArgumentType.getString(ctx, "nome"));
			fonte.sendSuccess(() -> Component.literal(resumo), false);
			return 1;
		} catch (Exception e) {
			fonte.sendFailure(Component.literal("[dd] amostra de biomas falhou: " + e));
			return 0;
		}
	}

	private static int ir(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		voar(ctx, IntegerArgumentType.getInteger(ctx, "x"), IntegerArgumentType.getInteger(ctx, "z"));
		return 1;
	}

	/**
	 * Vai até o bioma pedido mais próximo (a mesma busca do /locate biome) e anda mais 48 blocos para
	 * dentro dele, se continuar no mesmo bioma: a foto não sai na borda.
	 */
	private static int irBioma(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		ServerLevel level = fonte.getLevel();
		ResourceLocation id = ResourceLocationArgument.getId(ctx, "bioma");
		Predicate<Holder<Biome>> eOBioma = b -> b.unwrapKey().map(k -> k.location().equals(id)).orElse(false);
		BlockPos inicio = BlockPos.containing(fonte.getPosition());
		Pair<BlockPos, Holder<Biome>> achado = level.findClosestBiome3d(eOBioma, inicio, 6400, 32, 64);
		if (achado == null) {
			fonte.sendFailure(Component.literal("[dd] bioma não encontrado: " + id));
			return 0;
		}
		BlockPos alvo = achado.getFirst();
		double dx = alvo.getX() - inicio.getX();
		double dz = alvo.getZ() - inicio.getZ();
		double distancia = Math.sqrt(dx * dx + dz * dz);
		if (distancia > 1) {
			BlockPos dentro = BlockPos.containing(alvo.getX() + 48 * dx / distancia, alvo.getY(), alvo.getZ() + 48 * dz / distancia);
			if (eOBioma.test(level.getBiome(dentro))) {
				alvo = dentro;
			}
		}
		voar(ctx, alvo.getX(), alvo.getZ());
		BlockPos destino = alvo;
		fonte.sendSuccess(() -> Component.literal("[dd] em " + id + " (" + destino.getX() + ", " + destino.getZ() + ")"), false);
		return 1;
	}

	private static void voar(CommandContext<CommandSourceStack> ctx, int x, int z) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		ServerLevel level = jogador.serverLevel();
		// ChunkAccess.getHeight devolve o bloco do topo; o ar logo acima é +1.
		int topo = level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.WORLD_SURFACE, x & 15, z & 15);
		double y = topo + 1 + IntegerArgumentType.getInteger(ctx, "altura");
		jogador.getAbilities().flying = true;
		jogador.onUpdateAbilities();
		jogador.teleportTo(level, x + 0.5, y, z + 0.5,
				FloatArgumentType.getFloat(ctx, "yaw"), FloatArgumentType.getFloat(ctx, "pitch"));
	}
}
