package com.devilsden.graficos.client;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import java.util.Optional;

import com.devilsden.graficos.Degrau;
import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.SugestaoDaPlaca;
import com.devilsden.nucleo.client.Desenho;
import com.mojang.blaze3d.platform.GlUtil;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;

import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.network.chat.Component;

/**
 * O COMANDO DE CLIENTE {@code ddc graficos} (a G3, 21/11/2026). A raiz é a {@code ddc}, nunca a {@code dd}: com ela, o cliente tomaria todo
 * {@code /dd} do roteiro e nenhum chegaria ao servidor (a nota do integrador no pedido da G3). O roteiro o chama pelo passo {@code comando}:
 * a Fabric intercepta o {@code sendCommand} do jogador (o ClientPlayNetworkHandlerMixin do fabric-command-api-v2) e roda aqui.
 * <pre>
 * ddc graficos                     o estado: o degrau guardado, o "Personalizado" e o que difere, o FPS, a placa, o shader, o Desenho
 * ddc graficos degrau NOME         aplica o degrau (minimo, baixo, medio, alto, ultra; o mesmo caminho do botão) e grava a escolha
 * ddc graficos tela                abre a tela "Qualidade gráfica"
 * ddc graficos primeira            abre a tela da 1ª abertura (para a foto; a escolha nela aplica e grava)
 * ddc graficos opcoes              abre a tela de opções do jogo (a foto do botão "Qualidade gráfica...")
 * </pre>
 * O {@code degrau} fecha a nossa tela, se aberta (a do roteiro, que não clica): a próxima abertura mostra o degrau novo.
 * O aplicar e as telas vão pelo {@code Minecraft.tell} (no começo do tique seguinte): fora do meio do evento do tique, e depois de a tela do
 * chat fechar.
 */
final class ComandoGraficos {
	private ComandoGraficos() {
	}

	static void registrar(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("ddc").then(literal("graficos")
				.executes(ComandoGraficos::estado)
				.then(literal("estado").executes(ComandoGraficos::estado))
				.then(literal("degrau").then(argument("nome", StringArgumentType.word())
						.suggests((ctx, b) -> {
							for (Degrau d : Degrau.values()) {
								b.suggest(d.nome);
							}
							return b.buildFuture();
						})
						.executes(ComandoGraficos::degrau)))
				.then(literal("tela").executes(ctx -> abrir(ctx, false)))
				.then(literal("primeira").executes(ctx -> abrir(ctx, true)))
				.then(literal("opcoes").executes(ComandoGraficos::opcoes))));
	}

	private static int degrau(CommandContext<FabricClientCommandSource> ctx) {
		Optional<Degrau> d = Degrau.porNome(StringArgumentType.getString(ctx, "nome"));
		if (d.isEmpty()) {
			ctx.getSource().sendError(Component.literal("[graficos] degrau desconhecido; os 5: minimo, baixo, medio, alto, ultra"));
			return 0;
		}
		Minecraft mc = ctx.getSource().getClient();
		mc.tell(() -> {
			AplicaDegrau.Resultado r = AplicaDegrau.aplicar(mc, d.get(), "o comando");
			if (mc.screen instanceof TelaPrimeiraAbertura || mc.screen instanceof TelaQualidadeGrafica) {
				mc.setScreen(null);
			}
			mc.gui.getChat().addMessage(Component.literal("[graficos] o degrau " + d.get().nome + " aplicado"
					+ (r.avisos().isEmpty() ? "" : "; avisos: " + r.avisos().stream().map(Component::getString).toList())));
		});
		return 1;
	}

	private static int abrir(CommandContext<FabricClientCommandSource> ctx, boolean primeira) {
		Minecraft mc = ctx.getSource().getClient();
		mc.tell(() -> mc.setScreen(primeira ? new TelaPrimeiraAbertura(mc.screen) : new TelaQualidadeGrafica(mc.screen)));
		return 1;
	}

	private static int opcoes(CommandContext<FabricClientCommandSource> ctx) {
		Minecraft mc = ctx.getSource().getClient();
		mc.tell(() -> mc.setScreen(new OptionsScreen(mc.screen, mc.options)));
		return 1;
	}

	/** O estado do Iris em texto (o código interno que mudou vira texto, nunca a queda do jogo). */
	static String iris() {
		if (!ModsDeFora.IRIS) {
			return "ausente";
		}
		try {
			return "carregado, o shader " + (PonteIris.ligado() ? "ligado" : "desligado") + ", o pacote \"" + PonteIris.pacote() + "\", em uso "
					+ PonteIris.emUso();
		} catch (RuntimeException | LinkageError e) {
			return "carregado, ilegível (" + e + ")";
		}
	}

	private static int estado(CommandContext<FabricClientCommandSource> ctx) {
		Minecraft mc = ctx.getSource().getClient();
		EstadoAtual.Estado e = EstadoAtual.ler(mc);
		String renderer = GlUtil.getRenderer();
		String[] linhas = {
				"[graficos] o degrau guardado: " + e.guardado().map(d -> d.nome).orElse("nenhum (a 1ª abertura pergunta)")
						+ (e.personalizado() ? " (PERSONALIZADO: " + String.join("; ", e.diferencas()) + ")" : ""),
				"[graficos] " + mc.getFps() + " FPS; a placa \"" + renderer + "\" (" + SugestaoDaPlaca.tipo(renderer, GlUtil.getVendor()) + ", a sugestão "
						+ SugestaoDaPlaca.sugestao(renderer, GlUtil.getVendor()).nome + ")",
				"[graficos] a distância " + mc.options.renderDistance().get() + ", a simulação " + mc.options.simulationDistance().get() + ", as entidades "
						+ mc.options.entityDistanceScaling().get() + ", o brilho " + mc.options.gamma().get(),
				"[graficos] o Sodium " + (ModsDeFora.SODIUM ? "carregado" : "ausente") + "; o Iris " + iris(),
				"[graficos] o Desenho: veículo " + Desenho.fator(Desenho.Tipo.VEICULO) + ", avião " + Desenho.fator(Desenho.Tipo.AVIAO) + ", fios "
						+ Desenho.fator(Desenho.Tipo.FIOS) + ", cancela " + Desenho.fator(Desenho.Tipo.CANCELA)};
		for (String l : linhas) {
			ctx.getSource().sendFeedback(Component.literal(l));
			DevilsDenGraficos.LOGGER.info(l);
		}
		return 1;
	}
}
