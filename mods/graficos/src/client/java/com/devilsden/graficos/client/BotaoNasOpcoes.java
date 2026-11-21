package com.devilsden.graficos.client;

import java.util.List;

import com.devilsden.graficos.DevilsDenGraficos;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/**
 * O BOTÃO "Qualidade gráfica..." na tela de opções do jogo (a do título e a da pausa) (a G3, 21/11/2026), sem mixin: o
 * {@code ScreenEvents.AFTER_INIT} e o {@code Screens.getButtons} da Fabric API 0.92.12 (ScreenEvents.java:97, Screens.java:41). A tela de
 * opções do 1.20.1 não tem lugar vago na grade (OptionsScreen.java:60-84): o "Concluído" (200 de largura) vira dois na mesma linha, o nosso
 * à esquerda e o "Concluído" à direita, 150 cada. Se o "Concluído" não estiver lá (outro mod mudou a tela), o botão não entra e o log avisa.
 */
final class BotaoNasOpcoes {
	private static boolean avisou;

	private BotaoNasOpcoes() {
	}

	static void registrar() {
		ScreenEvents.AFTER_INIT.register((mc, tela, largura, altura) -> {
			if (!(tela instanceof OptionsScreen)) {
				return;
			}
			List<AbstractWidget> botoes = Screens.getButtons(tela);
			AbstractWidget concluido = null;
			for (AbstractWidget b : botoes) {
				if (b instanceof Button && CommonComponents.GUI_DONE.equals(b.getMessage())) {
					concluido = b;
				}
			}
			if (concluido == null) {
				if (!avisou) {
					avisou = true;
					DevilsDenGraficos.LOGGER.warn("[{}] a tela de opções sem o botão Concluído: o botão Qualidade gráfica não entrou", DevilsDenGraficos.MOD_ID);
				}
				return;
			}
			int y = concluido.getY();
			concluido.setWidth(150);
			concluido.setX(largura / 2 + 5);
			botoes.add(Button.builder(Component.translatable("devilsden_graficos.botao"), b -> mc.setScreen(new TelaQualidadeGrafica(tela)))
					.bounds(largura / 2 - 155, y, 150, 20).build());
		});
	}
}
