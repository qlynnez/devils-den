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
 * <p>
 * A ESPADA DE MADEIRA (o Topo do Nether, etapa 2, 02/12/2026; o pedido do dono: "o jogador nasce com pelo menos uma espada de madeira, só ao
 * criar o mundo"; a decisão 5): junto do kit, {@link ParametrosDaNoite#KIT_ESPADAS} espada nova, só no tipo do ermo (os mundos criados
 * desde a etapa 1). O booleano sai no {@link #aoEntrar} ({@link #comEspada}) e entra no {@link #darSeFalta}: o GameTest o confere. Os
 * mundos da 0.2.4 não ganham a espada (lá o kit já foi dado e o tipo é outro); o amigo que entra depois ganha, como ganha o kit.
 */
public final class KitDaPrimeiraNoite {
	public static final String MENSAGEM = "devilsden_criaturas.noite.kit";
	/** O texto do kit com a espada (o tipo do ermo). */
	public static final String MENSAGEM_COM_ESPADA = "devilsden_criaturas.noite.kit_espada";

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
		boolean espada = comEspada(mundo);
		if (darSeFalta(jogador, estado.jogador(jogador.getUUID()), espada)) {
			estado.setDirty();
			RegistroDaNoite.evento(mundo, jogador, 1, 0F, "kit", -1.0, ParametrosDaNoite.KIT_TOCHAS + " tochas e " + ParametrosDaNoite.KIT_PAES
					+ " pães" + (espada ? " e " + ParametrosDaNoite.KIT_ESPADAS + " espada de madeira" : "") + ", a 1ª vez no mundo");
			DevilsDenTerra.LOGGER.info("[kit] {}: {} tochas, {} pães{}", jogador.getGameProfile().getName(), ParametrosDaNoite.KIT_TOCHAS,
					ParametrosDaNoite.KIT_PAES, espada ? ", " + ParametrosDaNoite.KIT_ESPADAS + " wooden_sword" : "");
		}
	}

	/** O kit leva a espada de madeira neste mundo? (só no tipo do ermo: os mundos criados desde a etapa 1 do Topo do Nether) */
	public static boolean comEspada(ServerLevel mundo) {
		return DevilsDenTerra.ehTipoDoErmo(mundo);
	}

	/** O kit sem a espada (o de antes da etapa 2; os GameTests da V5). */
	public static boolean darSeFalta(ServerPlayer jogador, EstadoDaNoite.Jogador ej) {
		return darSeFalta(jogador, ej, false);
	}

	/** Dá o kit se o jogador ainda não ganhou; devolve se deu. O que não cabe no inventário cai no chão ao lado dele. */
	public static boolean darSeFalta(ServerPlayer jogador, EstadoDaNoite.Jogador ej, boolean espada) {
		if (ej.kit) {
			return false;
		}
		ej.kit = true;
		jogador.getInventory().placeItemBackInInventory(new ItemStack(Items.TORCH, ParametrosDaNoite.KIT_TOCHAS));
		jogador.getInventory().placeItemBackInInventory(new ItemStack(Items.BREAD, ParametrosDaNoite.KIT_PAES));
		if (espada) {
			jogador.getInventory().placeItemBackInInventory(new ItemStack(Items.WOODEN_SWORD, ParametrosDaNoite.KIT_ESPADAS));
		}
		jogador.displayClientMessage(Component.translatable(espada ? MENSAGEM_COM_ESPADA : MENSAGEM), true);
		return true;
	}
}
