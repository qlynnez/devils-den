package com.devilsden.dev.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.Minecraft;

public class DevilsDenDevClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ClientLifecycleEvents.CLIENT_STARTED.register(ExecutorRoteiro::iniciarSeHouver);
		ClientTickEvents.START_CLIENT_TICK.register(ExecutorRoteiro::ignorarTecladoEMouse);
		// a E1 da Alpha (19/11/2026): o movimento do roteiro (andar, correr, olhar) e o jogador de teste pedem a entrada do jogador no começo
		// do tique, depois de o roteiro soltar as teclas e antes do aiStep do jogador; o giro do olhar anda a cada quadro
		ClientTickEvents.START_CLIENT_TICK.register(ExecutorRoteiro::movimentoNoInicioDoTique);
		ClientTickEvents.START_CLIENT_TICK.register(JogadorDeTeste::tick);
		ClientTickEvents.END_CLIENT_TICK.register(ExecutorRoteiro::tickGlobal);
		WorldRenderEvents.START.register(contexto -> ExecutorRoteiro.aCadaQuadro(Minecraft.getInstance()));
		ClientLifecycleEvents.CLIENT_STOPPING.register(JogadorDeTeste::fechar);
		// o /dd teste jogador: um comando do servidor do jogo de um jogador, registrado pelo cliente, porque move o jogador deste cliente (o
		// servidor dedicado não tem jogador para mover; o registro dos outros /dd fica no DevilsDenDev)
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> JogadorDeTeste.registrar(dispatcher));
	}
}
