package com.devilsden.atmosfera;

import com.devilsden.atmosfera.evento.Agenda;
import com.devilsden.atmosfera.evento.Eventos;
import com.devilsden.atmosfera.evento.TipoDeEvento;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * O comando /clima (operador): força e encerra os eventos, para testar e fotografar.
 * <pre>
 * /clima evento &lt;tipo&gt; [segundos]   começa agora (a erupção vai para o vulcão mais perto)
 * /clima parar &lt;tipo&gt;                encerra agora
 * /clima estado                       o que está acontecendo e quando cada evento volta
 * /clima raio                         um raio seco 15 blocos à frente de quem chamou
 * </pre>
 * Os tipos: tempestade_de_areia, tempestade_de_poeira, raios_secos, terremoto, grande_erupcao.
 */
public final class ComandoClima {
	private ComandoClima() {
	}

	public static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("clima")
				.requires(fonte -> fonte.hasPermission(2))
				.then(Commands.literal("evento")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.suggests((ctx, sugestoes) -> SharedSuggestionProvider.suggest(nomes(), sugestoes))
								.executes(ctx -> evento(ctx, -1))
								.then(Commands.argument("segundos", IntegerArgumentType.integer(1, 3600))
										.executes(ctx -> evento(ctx, IntegerArgumentType.getInteger(ctx, "segundos"))))))
				.then(Commands.literal("parar")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.suggests((ctx, sugestoes) -> SharedSuggestionProvider.suggest(nomes(), sugestoes))
								.executes(ComandoClima::parar)))
				.then(Commands.literal("estado").executes(ComandoClima::estado))
				.then(Commands.literal("raio").executes(ComandoClima::raio)));
	}

	private static String[] nomes() {
		TipoDeEvento[] tipos = TipoDeEvento.values();
		String[] nomes = new String[tipos.length];
		for (int i = 0; i < tipos.length; i++) {
			nomes[i] = tipos[i].nome();
		}
		return nomes;
	}

	private static TipoDeEvento tipo(CommandContext<CommandSourceStack> ctx) {
		TipoDeEvento tipo = TipoDeEvento.peloNome(StringArgumentType.getString(ctx, "tipo"));
		if (tipo == null) {
			ctx.getSource().sendFailure(Component.literal("[clima] evento desconhecido. Os tipos: " + String.join(", ", nomes())));
		}
		return tipo;
	}

	private static int evento(CommandContext<CommandSourceStack> ctx, int segundos) {
		TipoDeEvento tipo = tipo(ctx);
		if (tipo == null) {
			return 0;
		}
		ServerLevel level = ctx.getSource().getLevel();
		long duracao = segundos > 0 ? segundos * 20L : tipo.duracao(level.getRandom().nextDouble());
		Eventos.forcar(level, tipo, duracao, BlockPos.containing(ctx.getSource().getPosition()));
		ctx.getSource().sendSuccess(() -> Component.literal("[clima] " + tipo.nome() + " por " + duracao / 20 + " s"), true);
		return 1;
	}

	private static int parar(CommandContext<CommandSourceStack> ctx) {
		TipoDeEvento tipo = tipo(ctx);
		if (tipo == null) {
			return 0;
		}
		Eventos.parar(ctx.getSource().getLevel(), tipo);
		ctx.getSource().sendSuccess(() -> Component.literal("[clima] " + tipo.nome() + " encerrado"), true);
		return 1;
	}

	private static int estado(CommandContext<CommandSourceStack> ctx) {
		ServerLevel level = ctx.getSource().getLevel();
		Agenda agenda = Eventos.agenda(level);
		long agora = level.getGameTime();
		for (TipoDeEvento tipo : TipoDeEvento.values()) {
			String linha = agenda.ativo(tipo, agora)
					? tipo.nome() + ": ACONTECENDO, faltam " + agenda.restante(tipo, agora) / 20 + " s"
					: tipo.nome() + ": volta em " + Math.max(0, agenda.proximo(tipo) - agora) / 20 / 60 + " min";
			ctx.getSource().sendSuccess(() -> Component.literal("[clima] " + linha), false);
		}
		return 1;
	}

	private static int raio(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		CommandSourceStack fonte = ctx.getSource();
		Vec3 olhar = Vec3.directionFromRotation(0, fonte.getRotation().y);
		Vec3 alvo = fonte.getPosition().add(olhar.scale(15));
		Eventos.raioEm(fonte.getLevel(), BlockPos.containing(alvo));
		return 1;
	}
}
