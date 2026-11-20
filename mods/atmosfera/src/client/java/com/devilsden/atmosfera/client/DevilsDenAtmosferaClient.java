package com.devilsden.atmosfera.client;

import com.devilsden.atmosfera.ParticulasAtmosfera;
import com.devilsden.atmosfera.client.vento.CatalogoNoCliente;
import com.devilsden.atmosfera.client.vento.ComandoDoVento;
import com.devilsden.atmosfera.client.vento.MotorDoVento;
import com.devilsden.atmosfera.rede.PacoteDoClima;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.server.packs.PackType;

/**
 * O lado do cliente da Atmosfera: recebe o estado do clima do servidor, roda o Ceu a cada tick,
 * registra as partículas (areia, poeira e cinza, todas uma ParticulaAoVento) e liga o motor do vento
 * (a S2 da Alpha jogável, o pacote 2, 20/11/2026: o tique depois do Ceu, o manifesto a cada carga dos
 * recursos e o comando de cliente {@code ddc som}).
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
		// o motor do vento: depois do Ceu (lê a tempestade dele no mesmo tique)
		ClientTickEvents.END_CLIENT_TICK.register(MotorDoVento::tique);
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new CatalogoNoCliente());
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, contexto) -> ComandoDoVento.registrar(dispatcher));
	}
}
