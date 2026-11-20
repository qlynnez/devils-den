package com.devilsden.dev.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.client.Minecraft;

/**
 * Os ganchos da E1 da Alpha no cliente (19/11/2026). O {@code DevilsDenDevClient} é da família dev e chama esta classe por UMA linha (a
 * regra do integrador de 20/11/2026); o pacote 2 da E1 escreve aqui, sem tocar o registro.
 * <ul>
 * <li>o movimento do roteiro ({@code andar}, {@code correr}, {@code olhar}) e o jogador de teste pedem a entrada do jogador no começo do
 * tique: depois de o roteiro soltar as teclas (o {@code ExecutorRoteiro.ignorarTecladoEMouse}, registrado antes, no
 * {@code DevilsDenDevClient}: a ordem dos ouvintes do mesmo evento é a do registro) e antes do {@code aiStep} do jogador;</li>
 * <li>o giro do {@code olhar} anda a cada quadro (o começo do desenho do mundo), liso;</li>
 * <li>o jogador de teste fecha o CSV quando o jogo fecha;</li>
 * <li>o {@code /dd teste jogador} é um comando do SERVIDOR (o {@code CommandRegistrationCallback}, o dispatcher do servidor; não é um
 * comando do cliente, então nenhum {@code /dd} do roteiro fica no cliente). Ele é registrado daqui, pelo cliente, para existir só no jogo
 * de um jogador: ele move o jogador deste cliente (o pedido passa do comando, na linha do servidor, ao {@link JogadorDeTeste}, na do
 * cliente, no mesmo processo), e o servidor dedicado não tem jogador para mover.</li>
 * </ul>
 */
public final class GanchosDaE1 {
	private GanchosDaE1() {
	}

	public static void registrar() {
		ClientTickEvents.START_CLIENT_TICK.register(ExecutorRoteiro::movimentoNoInicioDoTique);
		ClientTickEvents.START_CLIENT_TICK.register(JogadorDeTeste::tick);
		WorldRenderEvents.START.register(contexto -> ExecutorRoteiro.aCadaQuadro(Minecraft.getInstance()));
		ClientLifecycleEvents.CLIENT_STOPPING.register(JogadorDeTeste::fechar);
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, ambiente) -> JogadorDeTeste.registrar(dispatcher));
	}
}
