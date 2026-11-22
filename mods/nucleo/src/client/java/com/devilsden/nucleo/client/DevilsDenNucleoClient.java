package com.devilsden.nucleo.client;

import com.devilsden.nucleo.Medo;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;

/**
 * O lado do cliente do núcleo (a Alpha jogável, a R-A1, 19/11/2026): o receptor do {@link Medo} (o pacote do diretor da noite) e o tique
 * que deixa o nível cair ({@link MedoNoCliente}). O {@link Desenho} não precisa de nada aqui (é só o fator, lido pelos desenhistas). Desde
 * 21/11/2026, a lei do ganho pela distância com ou sem o Sound Physics Remastered ({@link SoundPhysicsNoCliente}).
 */
public class DevilsDenNucleoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientPlayNetworking.registerGlobalReceiver(Medo.CANAL, (cliente, conexao, dados, resposta) -> {
			Medo.Recado recado = Medo.ler(dados);
			cliente.execute(() -> MedoNoCliente.receber(recado));
		});
		ClientTickEvents.END_CLIENT_TICK.register(MedoNoCliente::tique);
		SoundPhysicsNoCliente.ligar();
	}
}
