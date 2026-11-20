package com.devilsden.dev;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

import com.devilsden.criaturas.noite.DiretorDaNoite;
import com.devilsden.criaturas.noite.ParametrosDaNoite;
import com.devilsden.criaturas.noite.RegistroDaNoite;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

/**
 * Os subcomandos de {@code /dd criatura} do diretor da noite (a V5, pacote 1, 20/11/2026; a família dev-v5):
 * <pre>
 * /dd criatura registrar NOME     liga o CSV do diretor em saida/NOME/noite.csv (cada sinal, vulto, nascimento, contato, pista, enterro, Medo,
 *                                 Escuridão, morte, título e fim de noite, com a hora, a distância, a luz, a fome e o degrau; o RegistroDaNoite)
 * /dd criatura registrar parar    desliga o CSV (o log continua com as linhas [noite])
 * /dd criatura diretor            o que o diretor decidiu e por quê: o degrau, a sequência, o plano da noite, as vagas, a intensidade, o Medo,
 *                                 as contas e as últimas decisões de cada jogador
 * /dd criatura noite N            o degrau da escalada de quem chama (1: a N1 encenada; 4: a noite pesada pode vir; 8: duas caçando); com a
 *                                 noite aberta, o plano se refaz com ele
 * /dd criatura encenar TIPO       agora, para quem chama: sinal (um sinal do mundo), vulto, revelacao, caca (a caçada, com o aviso), ensino (a
 *                                 caçada de ensino, que acaba com a vista quebrada ou pelo tempo)
 * </pre>
 * A raiz sozinha ({@code /dd criatura}) é do RaizesDaAlpha: aqui não se põe executes na raiz. O diretor é o do Overworld (o mundo Devils Den).
 */
final class ComandosCriaturaDiretor {
	static final List<String> ENCENAR = List.of("sinal", "vulto", "revelacao", "caca", "ensino");

	private ComandosCriaturaDiretor() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("dd").then(Commands.literal("criatura")
				.then(Commands.literal("registrar")
						.then(Commands.literal("parar").executes(ComandosCriaturaDiretor::parar))
						.then(Commands.argument("nome", StringArgumentType.word()).executes(ComandosCriaturaDiretor::registrarCsv)))
				.then(Commands.literal("diretor").executes(ComandosCriaturaDiretor::diretor))
				.then(Commands.literal("noite")
						.then(Commands.argument("n", IntegerArgumentType.integer(1, ParametrosDaNoite.DEGRAU_MAX))
								.executes(ComandosCriaturaDiretor::noite)))
				.then(Commands.literal("encenar")
						.then(Commands.argument("tipo", StringArgumentType.word())
								.suggests((ctx, b) -> SharedSuggestionProvider.suggest(ENCENAR, b))
								.executes(ComandosCriaturaDiretor::encenar)))));
	}

	static int registrarCsv(CommandContext<CommandSourceStack> ctx) {
		String nome = StringArgumentType.getString(ctx, "nome");
		Path arquivo = ctx.getSource().getServer().getServerDirectory().toPath().resolve("saida").resolve(nome).resolve("noite.csv");
		try {
			RegistroDaNoite.ligar(arquivo);
		} catch (IOException e) {
			ctx.getSource().sendFailure(Component.literal("[dd] criatura registrar: não deu para abrir " + arquivo + ": " + e));
			return 0;
		}
		return dizer(ctx, "[dd] criatura registrar: o CSV do diretor em " + arquivo);
	}

	static int parar(CommandContext<CommandSourceStack> ctx) {
		Path antes = RegistroDaNoite.arquivo();
		RegistroDaNoite.desligar();
		return dizer(ctx, "[dd] criatura registrar parar: " + (antes == null ? "já estava desligado" : "fechado " + antes));
	}

	static int diretor(CommandContext<CommandSourceStack> ctx) {
		ServerLevel mundo = ctx.getSource().getServer().overworld();
		List<String> linhas = DiretorDaNoite.descrever(mundo);
		for (String l : linhas) {
			DevilsDenDev.LOGGER.info("[dd] criatura diretor: {}", l);
			ctx.getSource().sendSuccess(() -> Component.literal(l), false);
		}
		return linhas.size();
	}

	static int noite(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		int n = IntegerArgumentType.getInteger(ctx, "n");
		DiretorDaNoite.definirDegrau(ctx.getSource().getServer().overworld(), jogador, n);
		return dizer(ctx, String.format(Locale.ROOT, "[dd] criatura noite: o degrau de %s agora é %d", jogador.getGameProfile().getName(), n));
	}

	static int encenar(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		ServerPlayer jogador = ctx.getSource().getPlayerOrException();
		String tipo = StringArgumentType.getString(ctx, "tipo");
		String feito = DiretorDaNoite.encenarAgora(ctx.getSource().getServer().overworld(), jogador, tipo);
		return dizer(ctx, "[dd] criatura encenar " + tipo + ": " + feito);
	}

	private static int dizer(CommandContext<CommandSourceStack> ctx, String texto) {
		DevilsDenDev.LOGGER.info(texto);
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}
}
