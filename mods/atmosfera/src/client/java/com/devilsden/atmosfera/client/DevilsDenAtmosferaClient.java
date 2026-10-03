package com.devilsden.atmosfera.client;

import com.devilsden.atmosfera.ParticulasAtmosfera;
import com.devilsden.atmosfera.rede.PacoteDoClima;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;

/**
 * O lado do cliente da Atmosfera: recebe o estado do clima do servidor, roda o Ceu a cada tick e
 * registra as partículas (areia, poeira e cinza, todas uma ParticulaAoVento).
 */
public class DevilsDenAtmosferaClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ParticleFactoryRegistry particulas = ParticleFactoryRegistry.getInstance();
		particulas.register(ParticulasAtmosfera.AREIA, sprites -> new ParticulaAoVento.Fabrica(sprites, ParticulaAoVento.Jeito.AREIA));
		particulas.register(ParticulasAtmosfera.POEIRA, sprites -> new ParticulaAoVento.Fabrica(sprites, ParticulaAoVento.Jeito.POEIRA));
		particulas.register(ParticulasAtmosfera.CINZA, sprites -> new ParticulaAoVento.Fabrica(sprites, ParticulaAoVento.Jeito.CINZA));

		ClientPlayNetworking.registerGlobalReceiver(PacoteDoClima.ID, (cliente, conexao, dados, resposta) -> {
			long[] restantes = PacoteDoClima.lerRestantes(dados);
			cliente.execute(() -> {
				if (cliente.level != null) {
					Ceu.recebido(restantes, cliente.level.getGameTime());
				}
			});
		});
		ClientTickEvents.END_CLIENT_TICK.register(Ceu::tick);
	}
}
