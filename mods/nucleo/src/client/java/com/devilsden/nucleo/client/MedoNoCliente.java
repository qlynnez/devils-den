package com.devilsden.nucleo.client;

import com.devilsden.nucleo.Medo;

import net.minecraft.client.Minecraft;

/**
 * O nível do {@link Medo} no cliente (a Alpha jogável, a R-A1, 19/11/2026): de 0 a 1, o último que o diretor da noite mandou, segurado o
 * tempo pedido e depois caindo pela meia-vida ({@link Medo#decair}). Com o jogo pausado, não cai; fora do mundo, zera.
 * <p>
 * <b>O contrato:</b> quem lê é SÓ a S2 (o motor do vento), pelo {@link #nivel()}. Quem escreve é só o receptor do núcleo
 * ({@link DevilsDenNucleoClient}), com o que o servidor mandou.
 */
public final class MedoNoCliente {
	private static float nivel;
	private static int segurar;

	private MedoNoCliente() {
	}

	/** O nível do medo agora, de 0 a 1. */
	public static float nivel() {
		return nivel;
	}

	static void receber(Medo.Recado recado) {
		nivel = recado.nivel();
		segurar = recado.segurarTiques();
	}

	static void tique(Minecraft cliente) {
		if (cliente.level == null) {
			nivel = 0F;
			segurar = 0;
			return;
		}
		if (cliente.isPaused()) {
			return;
		}
		if (segurar > 0) {
			segurar--;
			return;
		}
		nivel = Medo.decair(nivel, 1);
	}
}
