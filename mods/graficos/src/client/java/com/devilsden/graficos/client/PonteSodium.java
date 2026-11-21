package com.devilsden.graficos.client;

import java.io.IOException;

import com.devilsden.graficos.Degrau;

import me.jellysquid.mods.sodium.client.SodiumClientMod;
import me.jellysquid.mods.sodium.client.gui.SodiumGameOptions;
import me.jellysquid.mods.sodium.client.gui.SodiumOptionsGUI;
import net.minecraft.client.gui.screens.Screen;

/**
 * A PONTE DO SODIUM 0.5.13 (a G3, 21/11/2026; o código interno do Sodium, sem API estável: seguro enquanto o pack ficar no 0.5.13, o último do
 * 1.20.1). <b>Só se toca com o Sodium carregado</b> ({@link ModsDeFora#SODIUM}, fora desta classe: carregar esta classe sem o Sodium poderia
 * pedir as classes dele ao verificador): sem ele, nenhuma classe daqui se carrega e o jogo abre igual. Compila
 * contra o jar do cache (o modCompileOnly do mods/graficos/build.gradle, a família build).
 * <p>
 * FATO (o jar do cache, pelo javap): {@code SodiumClientMod.options()}; os campos públicos {@code quality.weatherQuality},
 * {@code quality.leavesQuality} (o enum GraphicsQuality: DEFAULT, FANCY, FAST) e {@code quality.enableVignette}; o
 * {@code SodiumGameOptions.writeToDisk(options)}, que lança IOException e, com a configuração só de leitura ({@code isReadOnly()}), o
 * IllegalStateException; o {@code SodiumOptionsGUI.createScreen(Screen)} (o construtor é privado).
 */
final class PonteSodium {
	private PonteSodium() {
	}

	/** O resultado do aplicar no Sodium. */
	record Aplicado(boolean mudouAsFolhas, String aviso) {
	}

	/** A chuva, as folhas e a vinheta do degrau; grava. O "só leitura" vira aviso (o jogo segue com o Sodium como estava no arquivo). */
	static Aplicado aplicar(Degrau d) {
		SodiumGameOptions o = SodiumClientMod.options();
		SodiumGameOptions.GraphicsQuality folhas = qualidade(d.folhas);
		boolean mudouAsFolhas = o.quality.leavesQuality != folhas;
		o.quality.weatherQuality = qualidade(d.chuva);
		o.quality.leavesQuality = folhas;
		o.quality.enableVignette = d.vinheta;
		if (o.isReadOnly()) {
			return new Aplicado(mudouAsFolhas, "o Sodium está com a configuração só de leitura: a chuva, as folhas e a vinheta valem até fechar o jogo");
		}
		try {
			SodiumGameOptions.writeToDisk(o);
			return new Aplicado(mudouAsFolhas, null);
		} catch (IllegalStateException e) {
			return new Aplicado(mudouAsFolhas, "o Sodium recusou gravar (só leitura): " + e.getMessage());
		} catch (IOException e) {
			return new Aplicado(mudouAsFolhas, "o Sodium não gravou a configuração: " + e.getMessage());
		}
	}

	/** As opções do Sodium batem com o degrau? (o "Personalizado"). */
	static boolean igual(Degrau d) {
		SodiumGameOptions o = SodiumClientMod.options();
		return o.quality.weatherQuality == qualidade(d.chuva) && o.quality.leavesQuality == qualidade(d.folhas) && o.quality.enableVignette == d.vinheta;
	}

	/** O que difere do degrau, em texto curto (vazio se nada). */
	static String diferencas(Degrau d) {
		SodiumGameOptions o = SodiumClientMod.options();
		StringBuilder s = new StringBuilder();
		if (o.quality.weatherQuality != qualidade(d.chuva)) {
			s.append(" chuva do Sodium=").append(o.quality.weatherQuality);
		}
		if (o.quality.leavesQuality != qualidade(d.folhas)) {
			s.append(" folhas do Sodium=").append(o.quality.leavesQuality);
		}
		if (o.quality.enableVignette != d.vinheta) {
			s.append(" vinheta=").append(o.quality.enableVignette);
		}
		return s.toString().strip();
	}

	/** A tela de vídeo do Sodium. */
	static Screen tela(Screen pai) {
		return SodiumOptionsGUI.createScreen(pai);
	}

	private static SodiumGameOptions.GraphicsQuality qualidade(Degrau.Qualidade q) {
		return q == Degrau.Qualidade.DETALHADA ? SodiumGameOptions.GraphicsQuality.FANCY : SodiumGameOptions.GraphicsQuality.FAST;
	}
}
