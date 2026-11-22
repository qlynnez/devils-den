package com.devilsden.graficos.client;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Os mods de fora que a G3 usa, se estiverem no jogo (a G3, 21/11/2026): o Sodium 0.5.13 e o Iris 1.7.6. As pontes ({@link PonteSodium},
 * {@link PonteIris}) só se tocam quando o flag daqui é verdadeiro; o flag mora fora delas para que a classe-ponte nunca se carregue sem o mod
 * (o verificador da JVM pode pedir as classes que ela cita). Sem os dois, o menu, os degraus do jogo, o Desenho e a 1ª abertura funcionam.
 */
final class ModsDeFora {
	static final boolean SODIUM = FabricLoader.getInstance().isModLoaded("sodium");
	static final boolean IRIS = FabricLoader.getInstance().isModLoaded("iris");

	private ModsDeFora() {
	}
}
