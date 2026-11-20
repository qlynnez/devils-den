package com.devilsden.dev.client;

import java.util.HashSet;
import java.util.Set;

import net.minecraft.client.Minecraft;

/**
 * A interface do jogo (o F1, o {@code options.hideGui}) escondida por quem pede (o pacote 2 da E1, 20/11/2026): a foto, o
 * {@code medir_fps} livre e o {@code gravar} podem se cruzar (a medida no fundo durante a gravação), e a interface só volta ao que era
 * quando o último dono a devolve. Antes, cada um guardava e devolvia o próprio "antes", e a medida que acabava no meio da gravação
 * mostraria a interface no resto do vídeo.
 */
final class InterfaceEscondida {
	private static final Set<Object> DONOS = new HashSet<>();
	private static boolean antes;

	private InterfaceEscondida() {
	}

	static void esconder(Minecraft mc, Object dono) {
		if (DONOS.isEmpty()) {
			antes = mc.options.hideGui;
		}
		DONOS.add(dono);
		mc.options.hideGui = true;
	}

	static void devolver(Minecraft mc, Object dono) {
		if (DONOS.remove(dono) && DONOS.isEmpty()) {
			mc.options.hideGui = antes;
		}
	}
}
