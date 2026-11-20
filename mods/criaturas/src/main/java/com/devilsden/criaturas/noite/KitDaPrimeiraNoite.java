package com.devilsden.criaturas.noite;

import com.devilsden.terra.DevilsDenTerra;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * O KIT DA 1ª NOITE (a V5, pacote 1, 20/11/2026; a família V-adv; o pedido da V5, 4.10; a Q21 no padrão do plano, a opção a): na 1ª vez que
 * o jogador entra no mundo Devils Den, 4 tochas e 2 pães. NÃO é loot (o loot da Alpha é comida, espadas, armaduras e o escudo, nos móveis e
 * nos veículos): é a luz da 1ª noite, porque a tocha pede o carvão da Floresta Morta e o loot estrito a tira [crit-ter A6]. A marca fica no
 * estado do jogador ({@link EstadoDaNoite.Jogador#kit}): nunca duas vezes, nem depois de morrer. Na entrada também sai o critério da raiz da
 * aba "Devils Den" ({@link ConquistasDaNoite#ENTROU}).
 */
public final class KitDaPrimeiraNoite {
	public static final String MENSAGEM = "devilsden_criaturas.noite.kit";

	private KitDaPrimeiraNoite() {
	}

	/** O jogador entrou no servidor (o {@code ServerPlayConnectionEvents.JOIN}). */
	static void aoEntrar(ServerPlayer jogador) {
		ServerLevel mundo = jogador.server.overworld();
		if (!DevilsDenTerra.ehMundoDevilsDen(mundo)) {
			return;
		}
		ConquistasDaNoite.ENTROU.trigger(jogador);
		EstadoDaNoite estado = EstadoDaNoite.de(mundo);
		if (darSeFalta(jogador, estado.jogador(jogador.getUUID()))) {
			estado.setDirty();
			RegistroDaNoite.evento(mundo, jogador, 1, 0F, "kit", -1.0, ParametrosDaNoite.KIT_TOCHAS + " tochas e " + ParametrosDaNoite.KIT_PAES
					+ " pães, a 1ª vez no mundo");
		}
	}

	/** Dá o kit se o jogador ainda não ganhou; devolve se deu. O que não cabe no inventário cai no chão ao lado dele. */
	public static boolean darSeFalta(ServerPlayer jogador, EstadoDaNoite.Jogador ej) {
		if (ej.kit) {
			return false;
		}
		ej.kit = true;
		jogador.getInventory().placeItemBackInInventory(new ItemStack(Items.TORCH, ParametrosDaNoite.KIT_TOCHAS));
		jogador.getInventory().placeItemBackInInventory(new ItemStack(Items.BREAD, ParametrosDaNoite.KIT_PAES));
		jogador.displayClientMessage(Component.translatable(MENSAGEM), true);
		return true;
	}
}
