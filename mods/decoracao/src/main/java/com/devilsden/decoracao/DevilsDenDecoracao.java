package com.devilsden.decoracao;

import com.devilsden.ruinas.estrada.Estrada;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.minecraft.resources.ResourceLocation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Decoração: os móveis dos interiores das cidades (a 1ª leva, 15/10/2026; o pedido do dono: "Concentre-se nos interiores das cidades, como
 * nos escritórios, nas vendinhas, nos mercados, etc. e itens típicos de farmácias, hospitais, shoppings, praças"). Os blocos:
 * BlocosDaDecoracao; os cômodos: Comodos; o que vai em cada um: Interiores; como entram no mundo: Mobiliar, pelo gancho das Ruínas
 * (Estrada.DEPOIS), depois dos prédios. Como funciona: docs/arquitetura/14-a-decoracao.md.
 */
public class DevilsDenDecoracao implements ModInitializer {
	public static final String MOD_ID = "devilsden_decoracao";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		BlocosDaDecoracao.iniciar();
		Estrada.DEPOIS.add(new Mobiliar());
		// o desenho dos prédios depende da chave da queda na metrópole (é do mundo): os móveis guardados recomeçam a cada mundo aberto
		ServerWorldEvents.LOAD.register((servidor, mundo) -> Mobiliar.esquecer());
		LOGGER.info("[{}] carregado", MOD_ID);
	}

	public static ResourceLocation id(String caminho) {
		return new ResourceLocation(MOD_ID, caminho);
	}
}
