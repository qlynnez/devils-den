package com.devilsden.criaturas.noite;

import net.fabricmc.fabric.api.entity.event.v1.EntitySleepEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * SEM DORMIR (o dono, {@code docs/design/03-alpha-jogavel.md:34-36}: "A gente desabilita o recurso do jogador dormir, até porque, mesmo que
 * existam camas dentro do jogo, eu quero que ele não seja capaz de dormir. Ou seja, você é obrigado a passar a noite").
 * <p>
 * O {@code EntitySleepEvents.ALLOW_SLEEPING} da Fabric entra no começo do {@code Player.startSleepInBed} (o {@code super} do
 * {@code ServerPlayer.startSleepInBed}, {@code ServerPlayer.java:897}), DEPOIS do {@code setRespawnPosition} ({@code :877}): a cama marca o
 * ponto de renascer e não deixa dormir. O problema devolvido é o {@code OTHER_PROBLEM}, que o jogo não escreve
 * ({@code Player.java:2127-2133}): a nossa mensagem vai na barra de ação (PROPOSTA, na voz da lore: "Não dá para dormir. A noite tem de
 * passar."). De dia e com monstro perto, as mensagens do jogo vêm antes ({@code :878-895}), e fica assim. Vale em todo mundo (o dono não
 * limitou), o mundo plano do GameTest também.
 */
public final class Sono {
	/** A chave da mensagem no lang (pt_br e en_us). */
	public static final String MENSAGEM = "devilsden_criaturas.sono.sem_dormir";

	private Sono() {
	}

	public static void iniciar() {
		EntitySleepEvents.ALLOW_SLEEPING.register((jogador, cama) -> {
			jogador.displayClientMessage(Component.translatable(MENSAGEM), true);
			return Player.BedSleepingProblem.OTHER_PROBLEM;
		});
	}
}
