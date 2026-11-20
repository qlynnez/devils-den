package com.devilsden.dev;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.CommandNode;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

/**
 * As RAÍZES do /dd da Alpha jogável (a R-A1, 19/11/2026; o plano da Alpha, 4.1: as famílias dev-&lt;id&gt;): {@code /dd criatura},
 * {@code /dd loot}, {@code /dd som} e {@code /dd graficos}. Cada raiz sozinha lista o que existe debaixo dela, lido da árvore na hora (a
 * lista não envelhece quando as frentes põem os subcomandos).
 * <p>
 * Os subcomandos são das frentes, cada uma na sua classe, já ligada no DevilsDenDev: o ComandosCriatura (a V0), o ComandosCriaturaDiretor
 * (a V5), o ComandosLoot (a L0: o {@code /dd loot CATEGORIA VEZES NOME} da M3d mora no ComandosDev), o ComandosLootMoveis (a L1), o
 * ComandosLootVeiculos (a L2), o ComandosLootRuinas (a L3), o ComandosSom (as frentes do som, uma por vez) e o ComandosGraficos (as dos
 * gráficos, uma por vez). As raízes são do integrador: as frentes não põem executes nelas (o Brigadier junta os ramos de mesmo nome, e o
 * último executes registrado num nó troca o anterior).
 */
final class RaizesDaAlpha {
	static final List<String> RAIZES = List.of("criatura", "loot", "som", "graficos");

	private RaizesDaAlpha() {
	}

	static void registrar(CommandDispatcher<CommandSourceStack> dispatcher) {
		for (String raiz : RAIZES) {
			dispatcher.register(Commands.literal("dd").requires(fonte -> fonte.hasPermission(2))
					.then(Commands.literal(raiz).executes(ctx -> listar(dispatcher, raiz, ctx))));
		}
	}

	/** O que há debaixo de /dd RAIZ, na ordem da árvore: o literal pelo nome, o argumento entre &lt; &gt;. */
	static List<String> filhos(CommandDispatcher<CommandSourceStack> dispatcher, String raiz) {
		List<String> nomes = new ArrayList<>();
		CommandNode<CommandSourceStack> dd = dispatcher.getRoot().getChild("dd");
		CommandNode<CommandSourceStack> no = dd == null ? null : dd.getChild(raiz);
		if (no != null) {
			for (CommandNode<CommandSourceStack> filho : no.getChildren()) {
				nomes.add(filho instanceof ArgumentCommandNode ? "<" + filho.getName() + ">" : filho.getName());
			}
		}
		return nomes;
	}

	private static int listar(CommandDispatcher<CommandSourceStack> dispatcher, String raiz, CommandContext<CommandSourceStack> ctx) {
		List<String> nomes = filhos(dispatcher, raiz);
		String texto = "[dd] " + raiz + ": " + (nomes.isEmpty() ? "nenhum subcomando ainda" : String.join(", ", nomes));
		ctx.getSource().sendSuccess(() -> Component.literal(texto), false);
		return nomes.size();
	}
}
