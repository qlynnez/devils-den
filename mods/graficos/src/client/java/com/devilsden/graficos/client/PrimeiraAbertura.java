package com.devilsden.graficos.client;

import com.devilsden.graficos.DevilsDenGraficos;
import com.devilsden.graficos.Preferencias;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;

/**
 * O GATILHO DA 1ª ABERTURA (a G3, 21/11/2026): no 1º tique com a tela do título à vista e sem a tela de carregar por cima (o
 * {@code getOverlay()}), e sem o {@code config/devilsden/graficos.json}, abre a {@link TelaPrimeiraAbertura} sobre o título. Uma vez por sessão.
 * <p>
 * O jogo de teste das outras frentes (sem o graficos.json) também a vê: o roteiro cria o mundo no mesmo tique ou no seguinte, e a tela some
 * com o mundo (nada se grava sem o clique; o Desenho fica em 1,0, o shader como o iris.properties da rodada diz).
 */
final class PrimeiraAbertura {
	private static boolean conferida;

	private PrimeiraAbertura() {
	}

	static void registrar() {
		ClientTickEvents.END_CLIENT_TICK.register(PrimeiraAbertura::tique);
	}

	private static void tique(Minecraft mc) {
		if (conferida || mc.getOverlay() != null || !(mc.screen instanceof TitleScreen titulo)) {
			return;
		}
		conferida = true;
		if (Preferencias.existe(FabricLoader.getInstance().getConfigDir())) {
			return;
		}
		TelaPrimeiraAbertura tela = new TelaPrimeiraAbertura(titulo);
		DevilsDenGraficos.LOGGER.info("[{}] a 1ª abertura: sem o config/{}; a tela \"Escolha a qualidade gráfica\" aberta (a placa \"{}\", {}: a sugestão é o {}){}",
				DevilsDenGraficos.MOD_ID, Preferencias.ARQUIVO, tela.placa(), tela.tipo(), tela.sugestao().nome,
				ModsDeFora.IRIS ? "; o shader até a escolha: " + (PonteIris.ligado() ? "LIGADO" : "desligado") : "");
		mc.setScreen(tela);
	}
}
